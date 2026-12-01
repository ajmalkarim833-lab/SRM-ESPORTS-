-- SRM ESPORTS: Additive migration for Achievement Badges, Configurable Auto-Award Rules, and Player Tactical Role
-- Preserves all existing tables, data, admin roles, and RLS policies. Does NOT recreate or modify public.is_srm_admin().

-- 0. Preflight verification (read-only assertions before making additive schema changes)
DO $$
DECLARE
    v_fn_oid oid;
    v_is_secdef boolean;
    v_fn_def text;
    v_has_profiles_pk boolean;
BEGIN
    SELECT p.oid, p.prosecdef, pg_get_functiondef(p.oid)
    INTO v_fn_oid, v_is_secdef, v_fn_def
    FROM pg_proc p
    JOIN pg_namespace n ON n.oid = p.pronamespace
    WHERE n.nspname = 'public'
      AND p.proname = 'is_srm_admin'
      AND p.pronargs = p.pronargdefaults
    LIMIT 1;

    IF v_fn_oid IS NULL THEN
        RAISE EXCEPTION 'Preflight check failed: function public.is_srm_admin() does not exist.';
    END IF;

    IF NOT v_is_secdef THEN
        RAISE EXCEPTION 'Preflight check failed: public.is_srm_admin() is not SECURITY DEFINER.';
    END IF;

    IF v_fn_def NOT ILIKE '%srm_user_roles%' THEN
        RAISE EXCEPTION 'Preflight check failed: public.is_srm_admin() does not reference srm_user_roles.';
    END IF;

    SELECT EXISTS (
        SELECT 1
        FROM pg_constraint c
        JOIN pg_class t ON t.oid = c.conrelid
        JOIN pg_namespace n ON n.oid = t.relnamespace
        JOIN pg_attribute a ON a.attrelid = t.oid AND a.attnum = c.conkey[1]
        WHERE n.nspname = 'public'
          AND t.relname = 'profiles'
          AND c.contype IN ('p', 'u')
          AND array_length(c.conkey, 1) = 1
          AND a.attname = 'id'
    ) INTO v_has_profiles_pk;

    IF NOT v_has_profiles_pk THEN
        RAISE EXCEPTION 'Preflight check failed: public.profiles(id) lacks a PRIMARY KEY or UNIQUE constraint required for foreign keys.';
    END IF;
END
$$;

-- 1. Optional tactical/gameplay role on profiles (keeps profiles.role untouched)
ALTER TABLE public.profiles
    ADD COLUMN IF NOT EXISTS gameplay_role text;

-- 2. Achievement Badges awarded to players (manual admin awards + verified automatic awards)
CREATE TABLE IF NOT EXISTS public.player_badges (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    player_id uuid NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    badge_code text NOT NULL CHECK (
        badge_code IN (
            'PRO',
            'BEST_IGL',
            'BEST_RUSHER',
            'BEST_SNIPER',
            'TOP_FRAGGER',
            'MONTHLY_CHAMPION',
            'MVP',
            'BEST_SUPPORT'
        )
    ),
    award_type text NOT NULL CHECK (award_type IN ('manual', 'automatic')),
    reason text,
    period_key text NOT NULL DEFAULT 'all_time',
    awarded_by uuid REFERENCES public.profiles(id) ON DELETE SET NULL,
    awarded_at timestamptz NOT NULL DEFAULT now(),
    revoked_at timestamptz,
    CONSTRAINT uq_player_badge_period UNIQUE (player_id, badge_code, period_key)
);

CREATE INDEX IF NOT EXISTS idx_player_badges_player_id
    ON public.player_badges (player_id);

CREATE INDEX IF NOT EXISTS idx_player_badges_active
    ON public.player_badges (player_id, revoked_at);

ALTER TABLE public.player_badges ENABLE ROW LEVEL SECURITY;

-- Public users can view only active (non-revoked) badges; verified admins can view both active and revoked records
DROP POLICY IF EXISTS "Public can view player badges" ON public.player_badges;
DROP POLICY IF EXISTS "Public can view active player badges" ON public.player_badges;
CREATE POLICY "Public can view active player badges"
    ON public.player_badges
    FOR SELECT
    USING (revoked_at IS NULL OR public.is_srm_admin());

-- Only verified admins (via public.is_srm_admin()) can insert, update/revoke, or delete badge records
DROP POLICY IF EXISTS "Admins can insert player badges" ON public.player_badges;
CREATE POLICY "Admins can insert player badges"
    ON public.player_badges
    FOR INSERT
    WITH CHECK (public.is_srm_admin());

DROP POLICY IF EXISTS "Admins can update player badges" ON public.player_badges;
CREATE POLICY "Admins can update player badges"
    ON public.player_badges
    FOR UPDATE
    USING (public.is_srm_admin())
    WITH CHECK (public.is_srm_admin());

DROP POLICY IF EXISTS "Admins can delete player badges" ON public.player_badges;
CREATE POLICY "Admins can delete player badges"
    ON public.player_badges
    FOR DELETE
    USING (public.is_srm_admin());

-- 3. Admin-configurable eligibility rules for automatic badge qualification
CREATE TABLE IF NOT EXISTS public.badge_rules (
    badge_code text PRIMARY KEY CHECK (
        badge_code IN (
            'PRO',
            'BEST_IGL',
            'BEST_RUSHER',
            'BEST_SNIPER',
            'TOP_FRAGGER',
            'MONTHLY_CHAMPION',
            'MVP',
            'BEST_SUPPORT'
        )
    ),
    enabled boolean NOT NULL DEFAULT true,
    min_matches integer NOT NULL DEFAULT 3,
    min_total_points integer NOT NULL DEFAULT 60,
    min_avg_points double precision NOT NULL DEFAULT 15.0,
    min_total_kills integer NOT NULL DEFAULT 15,
    min_wins integer NOT NULL DEFAULT 1,
    min_star_rating double precision NOT NULL DEFAULT 3.8,
    updated_by uuid REFERENCES public.profiles(id) ON DELETE SET NULL,
    updated_at timestamptz NOT NULL DEFAULT now()
);

ALTER TABLE public.badge_rules ENABLE ROW LEVEL SECURITY;

-- Publicly readable eligibility criteria
DROP POLICY IF EXISTS "Public can view badge rules" ON public.badge_rules;
CREATE POLICY "Public can view badge rules"
    ON public.badge_rules
    FOR SELECT
    USING (true);

-- Writable only by verified admins via public.is_srm_admin()
DROP POLICY IF EXISTS "Admins can manage badge rules" ON public.badge_rules;
DROP POLICY IF EXISTS "Admins can insert badge rules" ON public.badge_rules;
CREATE POLICY "Admins can insert badge rules"
    ON public.badge_rules
    FOR INSERT
    WITH CHECK (public.is_srm_admin());

DROP POLICY IF EXISTS "Admins can update badge rules" ON public.badge_rules;
CREATE POLICY "Admins can update badge rules"
    ON public.badge_rules
    FOR UPDATE
    USING (public.is_srm_admin())
    WITH CHECK (public.is_srm_admin());

DROP POLICY IF EXISTS "Admins can delete badge rules" ON public.badge_rules;
CREATE POLICY "Admins can delete badge rules"
    ON public.badge_rules
    FOR DELETE
    USING (public.is_srm_admin());

INSERT INTO public.badge_rules (badge_code, enabled, min_matches, min_total_points, min_avg_points, min_total_kills, min_wins, min_star_rating)
VALUES
    ('PRO', true, 3, 60, 15.0, 15, 1, 3.8),
    ('MONTHLY_CHAMPION', true, 1, 1, 0.0, 0, 0, 1.0),
    ('TOP_FRAGGER', true, 2, 0, 0.0, 20, 0, 1.0),
    ('MVP', true, 1, 18, 12.0, 6, 1, 3.5)
ON CONFLICT (badge_code) DO NOTHING;

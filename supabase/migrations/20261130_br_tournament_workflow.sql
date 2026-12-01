-- SRM ESPORTS: Phase 1 Production Free Fire BR Tournament Workflow Migration (Hardened)
-- Additive & idempotent migration. Does NOT drop existing tables, delete data, or modify public.is_srm_admin().
-- DO NOT run automatically without inspecting your live `leaderboard` object and existing data first.

-- ============================================================================
-- 0. Preflight Verification & Read-Only Diagnostics
-- ============================================================================
DO $$
DECLARE
    v_fn_oid oid;
    v_is_secdef boolean;
    v_fn_def text;
    v_has_profiles_pk boolean;
    v_leaderboard_relkind char;
    v_dup_active_player integer;
    v_dup_active_team integer;
    v_dup_results integer;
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
        RAISE EXCEPTION 'Preflight failed: function public.is_srm_admin() does not exist.';
    END IF;

    IF NOT v_is_secdef THEN
        RAISE EXCEPTION 'Preflight failed: public.is_srm_admin() must be SECURITY DEFINER.';
    END IF;

    IF v_fn_def NOT ILIKE '%srm_user_roles%' THEN
        RAISE EXCEPTION 'Preflight failed: public.is_srm_admin() must reference srm_user_roles.';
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
        RAISE EXCEPTION 'Preflight failed: public.profiles(id) requires a PRIMARY KEY or UNIQUE constraint.';
    END IF;

    SELECT c.relkind
    INTO v_leaderboard_relkind
    FROM pg_class c
    JOIN pg_namespace n ON n.oid = c.relnamespace
    WHERE n.nspname = 'public'
      AND c.relname = 'leaderboard'
    LIMIT 1;

    SELECT count(*) INTO v_dup_active_player
    FROM (
        SELECT tournament_id, player_id
        FROM public.registrations
        WHERE lower(coalesce(status, 'pending')) <> 'rejected'
          AND tournament_id IS NOT NULL
          AND player_id IS NOT NULL
        GROUP BY tournament_id, player_id
        HAVING count(*) > 1
    ) d1;

    SELECT count(*) INTO v_dup_active_team
    FROM (
        SELECT tournament_id, team_id
        FROM public.registrations
        WHERE lower(coalesce(status, 'pending')) <> 'rejected'
          AND tournament_id IS NOT NULL
          AND team_id IS NOT NULL
        GROUP BY tournament_id, team_id
        HAVING count(*) > 1
    ) d2;

    SELECT count(*) INTO v_dup_results
    FROM (
        SELECT match_id, player_id
        FROM public.results
        WHERE match_id IS NOT NULL
          AND player_id IS NOT NULL
        GROUP BY match_id, player_id
        HAVING count(*) > 1
    ) d3;

    RAISE NOTICE 'Preflight OK. leaderboard relkind=% | active reg dupes (player=%, team=%) | result dupes=%.',
        coalesce(v_leaderboard_relkind::text, 'none'), v_dup_active_player, v_dup_active_team, v_dup_results;
END
$$;

-- ============================================================================
-- 1. Tournament Registrations: Locking, Partial Unique Indexes & Role Rules
-- ============================================================================
ALTER TABLE public.registrations
    ALTER COLUMN status SET DEFAULT 'pending';

CREATE INDEX IF NOT EXISTS idx_registrations_tournament_status
    ON public.registrations (tournament_id, status);

CREATE INDEX IF NOT EXISTS idx_registrations_player_id
    ON public.registrations (player_id);

-- Safely replace non-partial unique constraints/indexes on (tournament_id, player_id) or (tournament_id, team_id)
-- with partial unique indexes excluding 'rejected' so rejected players/teams can re-apply without deleting history.
DO $$
DECLARE
    rec record;
    v_has_player_dupes boolean;
    v_has_team_dupes boolean;
BEGIN
    FOR rec IN
        SELECT
            con.conname,
            array_agg(att.attname::text ORDER BY u.ord) AS cols
        FROM pg_constraint con
        JOIN pg_class tbl ON tbl.oid = con.conrelid
        JOIN pg_namespace nsp ON nsp.oid = tbl.relnamespace
        JOIN unnest(con.conkey) WITH ORDINALITY AS u(attnum, ord) ON true
        JOIN pg_attribute att ON att.attrelid = tbl.oid AND att.attnum = u.attnum
        WHERE nsp.nspname = 'public'
          AND tbl.relname = 'registrations'
          AND con.contype = 'u'
        GROUP BY con.conname
    LOOP
        IF rec.cols = ARRAY['tournament_id', 'player_id']
           OR rec.cols = ARRAY['player_id', 'tournament_id']
           OR rec.cols = ARRAY['tournament_id', 'team_id']
           OR rec.cols = ARRAY['team_id', 'tournament_id'] THEN
            EXECUTE format('ALTER TABLE public.registrations DROP CONSTRAINT IF EXISTS %I', rec.conname);
            RAISE NOTICE 'Dropped full unique constraint % on public.registrations in favor of partial active-slot index.', rec.conname;
        END IF;
    END LOOP;

    FOR rec IN
        SELECT
            idx.relname AS index_name,
            array_agg(att.attname::text ORDER BY u.ord) AS cols
        FROM pg_index ix
        JOIN pg_class idx ON idx.oid = ix.indexrelid
        JOIN pg_class tbl ON tbl.oid = ix.indrelid
        JOIN pg_namespace nsp ON nsp.oid = tbl.relnamespace
        JOIN unnest(ix.indkey) WITH ORDINALITY AS u(attnum, ord) ON true
        JOIN pg_attribute att ON att.attrelid = tbl.oid AND att.attnum = u.attnum
        WHERE nsp.nspname = 'public'
          AND tbl.relname = 'registrations'
          AND ix.indisunique
          AND NOT ix.indisprimary
          AND ix.indpred IS NULL
          AND NOT EXISTS (
              SELECT 1 FROM pg_constraint con2 WHERE con2.conindid = ix.indexrelid
          )
        GROUP BY idx.relname
    LOOP
        IF rec.cols = ARRAY['tournament_id', 'player_id']
           OR rec.cols = ARRAY['player_id', 'tournament_id']
           OR rec.cols = ARRAY['tournament_id', 'team_id']
           OR rec.cols = ARRAY['team_id', 'tournament_id'] THEN
            EXECUTE format('DROP INDEX IF EXISTS public.%I', rec.index_name);
            RAISE NOTICE 'Dropped full unique index % on public.registrations in favor of partial active-slot index.', rec.index_name;
        END IF;
    END LOOP;

    SELECT EXISTS (
        SELECT 1
        FROM public.registrations
        WHERE lower(coalesce(status, 'pending')) <> 'rejected'
          AND tournament_id IS NOT NULL
          AND player_id IS NOT NULL
        GROUP BY tournament_id, player_id
        HAVING count(*) > 1
    ) INTO v_has_player_dupes;

    IF NOT v_has_player_dupes THEN
        CREATE UNIQUE INDEX IF NOT EXISTS uq_registrations_active_tournament_player
            ON public.registrations (tournament_id, player_id)
            WHERE lower(coalesce(status, 'pending')) <> 'rejected'
              AND tournament_id IS NOT NULL
              AND player_id IS NOT NULL;
    ELSE
        RAISE NOTICE 'Skipped uq_registrations_active_tournament_player because duplicate active (tournament_id, player_id) rows exist.';
    END IF;

    SELECT EXISTS (
        SELECT 1
        FROM public.registrations
        WHERE lower(coalesce(status, 'pending')) <> 'rejected'
          AND tournament_id IS NOT NULL
          AND team_id IS NOT NULL
        GROUP BY tournament_id, team_id
        HAVING count(*) > 1
    ) INTO v_has_team_dupes;

    IF NOT v_has_team_dupes THEN
        CREATE UNIQUE INDEX IF NOT EXISTS uq_registrations_active_tournament_team
            ON public.registrations (tournament_id, team_id)
            WHERE lower(coalesce(status, 'pending')) <> 'rejected'
              AND tournament_id IS NOT NULL
              AND team_id IS NOT NULL;
    ELSE
        RAISE NOTICE 'Skipped uq_registrations_active_tournament_team because duplicate active (tournament_id, team_id) rows exist.';
    END IF;
END
$$;

CREATE OR REPLACE FUNCTION public.enforce_br_registration_rules()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
    v_is_admin boolean := public.is_srm_admin();
    v_total_slots integer;
    v_mode text;
    v_norm_mode text;
    v_tournament_status text;
    v_active_count integer;
    v_team_size integer;
    v_is_captain boolean;
BEGIN
    -- Lock the parent tournament row to serialize concurrent registration slot checks.
    SELECT t.total_slots, t.mode, lower(coalesce(t.status, 'upcoming'))
    INTO v_total_slots, v_mode, v_tournament_status
    FROM public.tournaments t
    WHERE t.id = NEW.tournament_id
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Tournament % does not exist.', NEW.tournament_id;
    END IF;

    v_norm_mode := lower(trim(regexp_replace(coalesce(v_mode, ''), '[_\s-]+', ' ', 'g')));

    -- Never allow team_id on Solo / BR Solo registrations (prevents accidental/malicious squad room leakage).
    IF v_norm_mode IN ('solo', 'br solo') THEN
        NEW.team_id := NULL;
    END IF;

    IF TG_OP = 'INSERT' THEN
        IF v_tournament_status IN ('completed', 'finished', 'ended') AND NOT v_is_admin THEN
            RAISE EXCEPTION 'Registrations are closed for completed tournaments.';
        END IF;

        -- Players may never self-confirm or spoof player_id on insert.
        IF NOT v_is_admin THEN
            NEW.player_id := auth.uid();
            NEW.status := 'pending';
        ELSIF NEW.status IS NULL OR trim(NEW.status) = '' THEN
            NEW.status := 'pending';
        ELSE
            NEW.status := lower(trim(NEW.status));
        END IF;

        -- Enforce team membership & format squad sizes (Duo = 2, Squad = 4) for non-solo modes.
        IF v_norm_mode NOT IN ('solo', 'br solo') THEN
            IF NEW.team_id IS NULL THEN
                RAISE EXCEPTION 'A registered squad is required for % mode.', v_mode;
            END IF;

            IF NOT v_is_admin THEN
                SELECT (
                    EXISTS (
                        SELECT 1
                        FROM public.team_members tm
                        WHERE tm.team_id = NEW.team_id
                          AND tm.player_id = NEW.player_id
                          AND lower(coalesce(tm.member_role, '')) IN ('captain', 'leader')
                    )
                    OR EXISTS (
                        SELECT 1
                        FROM public.teams tm_owner
                        WHERE tm_owner.id = NEW.team_id
                          AND tm_owner.created_by = NEW.player_id
                    )
                ) INTO v_is_captain;

                IF NOT v_is_captain THEN
                    RAISE EXCEPTION 'Only the team captain can register the squad.';
                END IF;
            END IF;

            SELECT count(*) INTO v_team_size
            FROM public.team_members tm
            WHERE tm.team_id = NEW.team_id;

            IF v_norm_mode IN ('duo', 'br duo') AND v_team_size <> 2 THEN
                RAISE EXCEPTION 'Duo tournaments require exactly 2 squad members (found %).', v_team_size;
            END IF;

            IF v_norm_mode IN ('squad', 'br squad') AND v_team_size <> 4 THEN
                RAISE EXCEPTION 'Squad tournaments require exactly 4 squad members (found %).', v_team_size;
            END IF;
        END IF;

        -- Enforce slot limit excluding rejected registrations.
        IF coalesce(v_total_slots, 0) > 0 AND lower(coalesce(NEW.status, 'pending')) <> 'rejected' THEN
            SELECT count(*) INTO v_active_count
            FROM public.registrations r
            WHERE r.tournament_id = NEW.tournament_id
              AND lower(coalesce(r.status, 'pending')) <> 'rejected';

            IF v_active_count >= v_total_slots THEN
                RAISE EXCEPTION 'Tournament slots are full (% / %).', v_active_count, v_total_slots;
            END IF;
        END IF;
    ELSIF TG_OP = 'UPDATE' THEN
        IF NOT v_is_admin THEN
            IF NEW.status IS DISTINCT FROM OLD.status THEN
                RAISE EXCEPTION 'Only admins may change tournament registration status.';
            END IF;
            IF NEW.tournament_id IS DISTINCT FROM OLD.tournament_id
               OR NEW.player_id IS DISTINCT FROM OLD.player_id
               OR NEW.team_id IS DISTINCT FROM OLD.team_id THEN
                RAISE EXCEPTION 'Only admins may reassign registration links.';
            END IF;
        ELSE
            NEW.status := lower(coalesce(nullif(trim(NEW.status), ''), 'pending'));
        END IF;

        -- If re-activating a rejected registration, re-check slot limit excluding this row.
        IF lower(coalesce(OLD.status, '')) = 'rejected'
           AND lower(coalesce(NEW.status, 'pending')) <> 'rejected'
           AND coalesce(v_total_slots, 0) > 0 THEN
            SELECT count(*) INTO v_active_count
            FROM public.registrations r
            WHERE r.tournament_id = NEW.tournament_id
              AND r.id <> NEW.id
              AND lower(coalesce(r.status, 'pending')) <> 'rejected';

            IF v_active_count >= v_total_slots THEN
                RAISE EXCEPTION 'Cannot approve registration: tournament slots are full (% / %).', v_active_count, v_total_slots;
            END IF;
        END IF;
    END IF;

    RETURN NEW;
END
$$;

DROP TRIGGER IF EXISTS trg_enforce_br_registration_rules ON public.registrations;
CREATE TRIGGER trg_enforce_br_registration_rules
    BEFORE INSERT OR UPDATE ON public.registrations
    FOR EACH ROW
    EXECUTE FUNCTION public.enforce_br_registration_rules();

ALTER TABLE public.registrations ENABLE ROW LEVEL SECURITY;

-- Replace permissive INSERT/UPDATE/DELETE policies on registrations (preserving any RESTRICTIVE policies).
DO $$
DECLARE
    pol record;
BEGIN
    FOR pol IN
        SELECT policyname
        FROM pg_policies
        WHERE schemaname = 'public'
          AND tablename = 'registrations'
          AND permissive = 'PERMISSIVE'
          AND cmd IN ('INSERT', 'UPDATE', 'DELETE', 'ALL')
    LOOP
        EXECUTE format('DROP POLICY IF EXISTS %I ON public.registrations', pol.policyname);
    END LOOP;
END
$$;

DROP POLICY IF EXISTS "Public can view tournament registrations" ON public.registrations;
CREATE POLICY "Public can view tournament registrations"
    ON public.registrations
    FOR SELECT
    USING (true);

CREATE POLICY "Players can submit pending registrations"
    ON public.registrations
    FOR INSERT
    WITH CHECK (
        public.is_srm_admin()
        OR (
            auth.uid() IS NOT NULL
            AND player_id = auth.uid()
            AND lower(coalesce(status, 'pending')) = 'pending'
        )
    );

CREATE POLICY "Admins can update tournament registrations"
    ON public.registrations
    FOR UPDATE
    USING (public.is_srm_admin())
    WITH CHECK (public.is_srm_admin());

CREATE POLICY "Admins can delete tournament registrations"
    ON public.registrations
    FOR DELETE
    USING (public.is_srm_admin());

-- ============================================================================
-- 1B. Squad Roster Lock & Profile Role Privilege Protection
-- ============================================================================
-- Prevent post-registration / post-confirmation team joins or leaves from altering Duo/Squad rosters
-- or granting unauthorized match_rooms access to late joiners.
CREATE OR REPLACE FUNCTION public.enforce_team_member_tournament_lock()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
    v_is_admin boolean := public.is_srm_admin();
    v_team_id uuid;
    v_member_count integer;
    v_has_active_reg boolean;
BEGIN
    IF v_is_admin THEN
        RETURN coalesce(NEW, OLD);
    END IF;

    v_team_id := CASE WHEN TG_OP = 'DELETE' THEN OLD.team_id ELSE NEW.team_id END;

    -- Lock parent team row to serialize concurrent team_members mutations.
    PERFORM 1 FROM public.teams WHERE id = v_team_id FOR UPDATE;

    SELECT EXISTS (
        SELECT 1
        FROM public.registrations r
        JOIN public.tournaments t ON t.id = r.tournament_id
        WHERE r.team_id = v_team_id
          AND lower(coalesce(r.status, 'pending')) IN ('pending', 'confirmed')
          AND lower(coalesce(t.status, 'upcoming')) NOT IN ('completed', 'finished', 'ended')
    ) INTO v_has_active_reg;

    IF v_has_active_reg THEN
        RAISE EXCEPTION 'Squad roster is locked while the team has a pending or confirmed registration in an active tournament.';
    END IF;

    IF TG_OP = 'INSERT' THEN
        SELECT count(*) INTO v_member_count
        FROM public.team_members
        WHERE team_id = NEW.team_id;

        IF v_member_count >= 4 THEN
            RAISE EXCEPTION 'Team roster is full (max 4 members).';
        END IF;
    END IF;

    RETURN coalesce(NEW, OLD);
END
$$;

DROP TRIGGER IF EXISTS trg_enforce_team_member_tournament_lock ON public.team_members;
CREATE TRIGGER trg_enforce_team_member_tournament_lock
    BEFORE INSERT OR DELETE ON public.team_members
    FOR EACH ROW
    EXECUTE FUNCTION public.enforce_team_member_tournament_lock();

-- Prevent non-admin users from escalating their own profiles.role column.
CREATE OR REPLACE FUNCTION public.enforce_profile_role_protection()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
BEGIN
    IF NOT public.is_srm_admin() THEN
        IF TG_OP = 'INSERT' THEN
            NEW.role := 'player';
        ELSIF TG_OP = 'UPDATE' AND NEW.role IS DISTINCT FROM OLD.role THEN
            RAISE EXCEPTION 'Only verified admins may change profile roles.';
        END IF;
    END IF;
    RETURN NEW;
END
$$;

DROP TRIGGER IF EXISTS trg_enforce_profile_role_protection ON public.profiles;
CREATE TRIGGER trg_enforce_profile_role_protection
    BEFORE INSERT OR UPDATE ON public.profiles
    FOR EACH ROW
    EXECUTE FUNCTION public.enforce_profile_role_protection();

-- ============================================================================
-- 2. Match Rooms: Strictly Restricted to Confirmed Players & Admins
-- ============================================================================
ALTER TABLE public.match_rooms ENABLE ROW LEVEL SECURITY;

DO $$
DECLARE
    pol record;
BEGIN
    FOR pol IN
        SELECT policyname
        FROM pg_policies
        WHERE schemaname = 'public'
          AND tablename = 'match_rooms'
          AND permissive = 'PERMISSIVE'
    LOOP
        EXECUTE format('DROP POLICY IF EXISTS %I ON public.match_rooms', pol.policyname);
    END LOOP;
END
$$;

CREATE POLICY "Confirmed participants and admins can view match rooms"
    ON public.match_rooms
    FOR SELECT
    USING (
        public.is_srm_admin()
        OR EXISTS (
            SELECT 1
            FROM public.matches m
            JOIN public.registrations r ON r.tournament_id = m.tournament_id
            WHERE m.id = match_rooms.match_id
              AND lower(coalesce(r.status, '')) = 'confirmed'
              AND (
                  r.player_id = auth.uid()
                  OR (
                      r.team_id IS NOT NULL
                      AND EXISTS (
                          SELECT 1
                          FROM public.team_members tm
                          WHERE tm.team_id = r.team_id
                            AND tm.player_id = auth.uid()
                      )
                  )
              )
        )
    );

CREATE POLICY "Admins can insert match rooms"
    ON public.match_rooms
    FOR INSERT
    WITH CHECK (public.is_srm_admin());

CREATE POLICY "Admins can update match rooms"
    ON public.match_rooms
    FOR UPDATE
    USING (public.is_srm_admin())
    WITH CHECK (public.is_srm_admin());

CREATE POLICY "Admins can delete match rooms"
    ON public.match_rooms
    FOR DELETE
    USING (public.is_srm_admin());

-- ============================================================================
-- 3. Results: Proof Submission, Verification States & Anti-Tampering RLS
-- ============================================================================
-- Never silently mark NULL verification_status rows as 'verified' without explicit operator confirmation.
DO $$
DECLARE
    v_col_exists boolean;
    v_null_count integer;
BEGIN
    SELECT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND table_name = 'results'
          AND column_name = 'verification_status'
    ) INTO v_col_exists;

    IF NOT v_col_exists THEN
        ALTER TABLE public.results ADD COLUMN verification_status text;
    END IF;

    ALTER TABLE public.results ALTER COLUMN verification_status SET DEFAULT 'pending';

    SELECT count(*) INTO v_null_count
    FROM public.results
    WHERE verification_status IS NULL;

    IF v_null_count > 0 THEN
        RAISE NOTICE 'Found % row(s) in public.results with NULL verification_status. They were NOT auto-verified; inspect and update trusted legacy rows explicitly if desired.', v_null_count;
    END IF;
END
$$;

ALTER TABLE public.results
    ADD COLUMN IF NOT EXISTS submitted_by uuid REFERENCES public.profiles(id) ON DELETE SET NULL;

ALTER TABLE public.results
    ADD COLUMN IF NOT EXISTS verified_by uuid REFERENCES public.profiles(id) ON DELETE SET NULL;

ALTER TABLE public.results
    ADD COLUMN IF NOT EXISTS verified_at timestamptz;

ALTER TABLE public.results
    ADD COLUMN IF NOT EXISTS rejection_reason text;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint c
        JOIN pg_class t ON t.oid = c.conrelid
        JOIN pg_namespace n ON n.oid = t.relnamespace
        WHERE n.nspname = 'public'
          AND t.relname = 'results'
          AND c.conname = 'chk_results_verification_status'
    ) THEN
        ALTER TABLE public.results
            ADD CONSTRAINT chk_results_verification_status
            CHECK (verification_status IN ('pending', 'verified', 'rejected'));
    END IF;
END
$$;

CREATE INDEX IF NOT EXISTS idx_results_verification_match
    ON public.results (verification_status, match_id);

CREATE INDEX IF NOT EXISTS idx_results_player_verification
    ON public.results (player_id, verification_status);

DO $$
DECLARE
    v_has_result_dupes boolean;
BEGIN
    SELECT EXISTS (
        SELECT 1
        FROM public.results
        WHERE match_id IS NOT NULL
          AND player_id IS NOT NULL
        GROUP BY match_id, player_id
        HAVING count(*) > 1
    ) INTO v_has_result_dupes;

    IF NOT v_has_result_dupes THEN
        CREATE UNIQUE INDEX IF NOT EXISTS uq_results_match_player
            ON public.results (match_id, player_id)
            WHERE match_id IS NOT NULL AND player_id IS NOT NULL;
    ELSE
        RAISE NOTICE 'Skipped uq_results_match_player because duplicate (match_id, player_id) rows exist in public.results.';
    END IF;
END
$$;

CREATE OR REPLACE FUNCTION public.enforce_result_verification_integrity()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
    v_is_admin boolean := public.is_srm_admin();
    v_placement_pts integer;
    v_kills integer;
BEGIN
    v_kills := greatest(coalesce(NEW.kills, 0), 0);
    v_placement_pts := CASE coalesce(NEW.placement, 0)
        WHEN 1 THEN 12
        WHEN 2 THEN 9
        WHEN 3 THEN 8
        WHEN 4 THEN 7
        WHEN 5 THEN 6
        WHEN 6 THEN 5
        WHEN 7 THEN 4
        WHEN 8 THEN 3
        WHEN 9 THEN 2
        WHEN 10 THEN 1
        ELSE 0
    END;

    NEW.kills := v_kills;
    NEW.placement_points := v_placement_pts;
    NEW.total_points := v_placement_pts + v_kills;
    NEW.verification_status := lower(coalesce(nullif(trim(NEW.verification_status), ''), 'pending'));

    IF NOT v_is_admin THEN
        IF TG_OP = 'UPDATE' THEN
            IF OLD.verification_status <> 'rejected' THEN
                RAISE EXCEPTION 'Only admins can modify pending or verified match results.';
            END IF;
            IF NEW.match_id IS DISTINCT FROM OLD.match_id THEN
                RAISE EXCEPTION 'Cannot change match_id when resubmitting a rejected result.';
            END IF;
        END IF;

        IF nullif(trim(coalesce(NEW.proof_url, '')), '') IS NULL THEN
            RAISE EXCEPTION 'Match result proof screenshot is required.';
        END IF;

        NEW.player_id := auth.uid();
        NEW.submitted_by := auth.uid();
        NEW.verification_status := 'pending';
        NEW.verified_by := NULL;
        NEW.verified_at := NULL;
        NEW.rejection_reason := NULL;
    ELSE
        IF NEW.verification_status = 'rejected' THEN
            IF nullif(trim(coalesce(NEW.rejection_reason, '')), '') IS NULL THEN
                RAISE EXCEPTION 'A rejection reason is required when rejecting a result.';
            END IF;
            NEW.verified_by := coalesce(NEW.verified_by, auth.uid());
            NEW.verified_at := coalesce(NEW.verified_at, now());
        ELSIF NEW.verification_status = 'verified' THEN
            NEW.verified_by := coalesce(NEW.verified_by, auth.uid());
            NEW.verified_at := coalesce(NEW.verified_at, now());
            NEW.rejection_reason := NULL;
        ELSE
            NEW.verified_by := NULL;
            NEW.verified_at := NULL;
            NEW.rejection_reason := NULL;
        END IF;
    END IF;

    RETURN NEW;
END
$$;

DROP TRIGGER IF EXISTS trg_enforce_result_verification_integrity ON public.results;
CREATE TRIGGER trg_enforce_result_verification_integrity
    BEFORE INSERT OR UPDATE ON public.results
    FOR EACH ROW
    EXECUTE FUNCTION public.enforce_result_verification_integrity();

ALTER TABLE public.results ENABLE ROW LEVEL SECURITY;

DO $$
DECLARE
    pol record;
BEGIN
    FOR pol IN
        SELECT policyname
        FROM pg_policies
        WHERE schemaname = 'public'
          AND tablename = 'results'
          AND permissive = 'PERMISSIVE'
    LOOP
        EXECUTE format('DROP POLICY IF EXISTS %I ON public.results', pol.policyname);
    END LOOP;
END
$$;

CREATE POLICY "Verified results public; pending or rejected visible to owner and admins"
    ON public.results
    FOR SELECT
    USING (
        verification_status = 'verified'
        OR player_id = auth.uid()
        OR submitted_by = auth.uid()
        OR public.is_srm_admin()
    );

CREATE POLICY "Admins and confirmed players can insert results"
    ON public.results
    FOR INSERT
    WITH CHECK (
        public.is_srm_admin()
        OR (
            auth.uid() IS NOT NULL
            AND player_id = auth.uid()
            AND submitted_by = auth.uid()
            AND verification_status = 'pending'
            AND nullif(trim(coalesce(proof_url, '')), '') IS NOT NULL
            AND EXISTS (
                SELECT 1
                FROM public.matches m
                JOIN public.registrations r ON r.tournament_id = m.tournament_id
                WHERE m.id = results.match_id
                  AND lower(coalesce(r.status, '')) = 'confirmed'
                  AND (
                      r.player_id = auth.uid()
                      OR (
                          r.team_id IS NOT NULL
                          AND EXISTS (
                              SELECT 1
                              FROM public.team_members tm
                              WHERE tm.team_id = r.team_id
                                AND tm.player_id = auth.uid()
                          )
                      )
                  )
            )
        )
    );

CREATE POLICY "Admins can update any result; owners can resubmit rejected results"
    ON public.results
    FOR UPDATE
    USING (
        public.is_srm_admin()
        OR (
            auth.uid() IS NOT NULL
            AND player_id = auth.uid()
            AND submitted_by = auth.uid()
            AND verification_status = 'rejected'
        )
    )
    WITH CHECK (
        public.is_srm_admin()
        OR (
            auth.uid() IS NOT NULL
            AND player_id = auth.uid()
            AND submitted_by = auth.uid()
            AND verification_status = 'pending'
            AND nullif(trim(coalesce(proof_url, '')), '') IS NOT NULL
            AND EXISTS (
                SELECT 1
                FROM public.matches m
                JOIN public.registrations r ON r.tournament_id = m.tournament_id
                WHERE m.id = results.match_id
                  AND lower(coalesce(r.status, '')) = 'confirmed'
                  AND (
                      r.player_id = auth.uid()
                      OR (
                          r.team_id IS NOT NULL
                          AND EXISTS (
                              SELECT 1
                              FROM public.team_members tm
                              WHERE tm.team_id = r.team_id
                                AND tm.player_id = auth.uid()
                          )
                      )
                  )
            )
        )
    );

CREATE POLICY "Admins can delete results"
    ON public.results
    FOR DELETE
    USING (public.is_srm_admin());

-- ============================================================================
-- 4. Private Storage Bucket (`match-proofs`) & Authenticated Policies
-- ============================================================================
-- Match proofs are stored in a dedicated PRIVATE bucket: `match-proofs/<auth.uid()>/proof_<match_id>_<ts>.jpg`
-- Public avatars remain in `avatars/<auth.uid()>/avatar_<ts>.jpg`.
DO $$
BEGIN
    INSERT INTO storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
    VALUES (
        'match-proofs',
        'match-proofs',
        false,
        5242880,
        ARRAY['image/jpeg', 'image/png', 'image/webp']
    )
    ON CONFLICT (id) DO UPDATE
    SET public = false,
        file_size_limit = 5242880,
        allowed_mime_types = ARRAY['image/jpeg', 'image/png', 'image/webp'];
EXCEPTION
    WHEN insufficient_privilege THEN
        RAISE NOTICE 'Skipped private bucket creation for match-proofs due to privilege scope; create private bucket match-proofs manually in Supabase Dashboard.';
END
$$;

DO $$
BEGIN
    DROP POLICY IF EXISTS "SRM users can upload own avatars and proofs" ON storage.objects;

    IF NOT EXISTS (
        SELECT 1 FROM pg_policies
        WHERE schemaname = 'storage'
          AND tablename = 'objects'
          AND policyname = 'SRM users can upload own avatars'
    ) THEN
        CREATE POLICY "SRM users can upload own avatars"
            ON storage.objects
            FOR INSERT
            TO authenticated
            WITH CHECK (
                bucket_id = 'avatars'
                AND (storage.foldername(name))[1] = auth.uid()::text
            );
    END IF;

    DROP POLICY IF EXISTS "SRM proof read owner or admin" ON storage.objects;
    CREATE POLICY "SRM proof read owner or admin"
        ON storage.objects
        FOR SELECT
        TO authenticated
        USING (
            bucket_id = 'match-proofs'
            AND (
                public.is_srm_admin()
                OR (storage.foldername(name))[1] = auth.uid()::text
            )
        );

    DROP POLICY IF EXISTS "SRM proof upload own folder" ON storage.objects;
    CREATE POLICY "SRM proof upload own folder"
        ON storage.objects
        FOR INSERT
        TO authenticated
        WITH CHECK (
            bucket_id = 'match-proofs'
            AND (storage.foldername(name))[1] = auth.uid()::text
        );

    DROP POLICY IF EXISTS "SRM proof admin update" ON storage.objects;
    CREATE POLICY "SRM proof admin update"
        ON storage.objects
        FOR UPDATE
        TO authenticated
        USING (
            bucket_id = 'match-proofs'
            AND public.is_srm_admin()
        )
        WITH CHECK (
            bucket_id = 'match-proofs'
            AND public.is_srm_admin()
        );

    DROP POLICY IF EXISTS "SRM proof admin delete" ON storage.objects;
    CREATE POLICY "SRM proof admin delete"
        ON storage.objects
        FOR DELETE
        TO authenticated
        USING (
            bucket_id = 'match-proofs'
            AND public.is_srm_admin()
        );
EXCEPTION
    WHEN insufficient_privilege THEN
        RAISE NOTICE 'Skipped storage.objects policy updates due to privilege scope; configure avatars & private match-proofs policies in Supabase Dashboard.';
END
$$;

-- ============================================================================
-- 5. Leaderboard: Verified-Only Sync (Conditional on Base Table vs View)
-- ============================================================================
DO $$
DECLARE
    v_relkind char;
    v_has_unique_player_id boolean;
BEGIN
    SELECT c.relkind
    INTO v_relkind
    FROM pg_class c
    JOIN pg_namespace n ON n.oid = c.relnamespace
    WHERE n.nspname = 'public'
      AND c.relname = 'leaderboard'
    LIMIT 1;

    IF v_relkind IN ('r', 'p') THEN
        SELECT EXISTS (
            SELECT 1
            FROM pg_index ix
            JOIN pg_class t ON t.oid = ix.indrelid
            JOIN pg_namespace n ON n.oid = t.relnamespace
            JOIN pg_attribute a ON a.attrelid = t.oid AND a.attnum = ix.indkey[1]
            WHERE n.nspname = 'public'
              AND t.relname = 'leaderboard'
              AND ix.indisunique
              AND ix.indnatts = 1
              AND a.attname = 'player_id'
        ) INTO v_has_unique_player_id;

        IF v_has_unique_player_id THEN
            EXECUTE $fn$
                CREATE OR REPLACE FUNCTION public.recompute_leaderboard_for_player(p_player_id uuid)
                RETURNS void
                LANGUAGE plpgsql
                SECURITY DEFINER
                SET search_path = public
                AS $body$
                DECLARE
                    v_ign text;
                    v_username text;
                    v_total_kills bigint;
                    v_placement_pts bigint;
                    v_total_pts bigint;
                    v_has_verified boolean;
                BEGIN
                    IF p_player_id IS NULL THEN
                        RETURN;
                    END IF;

                    SELECT EXISTS (
                        SELECT 1
                        FROM public.results r
                        WHERE r.player_id = p_player_id
                          AND r.verification_status = 'verified'
                    ) INTO v_has_verified;

                    IF NOT v_has_verified THEN
                        DELETE FROM public.leaderboard WHERE player_id = p_player_id;
                        RETURN;
                    END IF;

                    SELECT p.ign, p.username
                    INTO v_ign, v_username
                    FROM public.profiles p
                    WHERE p.id = p_player_id;

                    SELECT
                        coalesce(sum(greatest(coalesce(r.kills, 0), 0)), 0),
                        coalesce(sum(coalesce(r.placement_points, 0)), 0),
                        coalesce(sum(coalesce(r.total_points, 0)), 0)
                    INTO v_total_kills, v_placement_pts, v_total_pts
                    FROM public.results r
                    WHERE r.player_id = p_player_id
                      AND r.verification_status = 'verified';

                    INSERT INTO public.leaderboard (player_id, ign, username, total_kills, placement_points, total_points)
                    VALUES (p_player_id, v_ign, v_username, v_total_kills, v_placement_pts, v_total_pts)
                    ON CONFLICT (player_id) DO UPDATE
                    SET ign = EXCLUDED.ign,
                        username = EXCLUDED.username,
                        total_kills = EXCLUDED.total_kills,
                        placement_points = EXCLUDED.placement_points,
                        total_points = EXCLUDED.total_points;
                END
                $body$;
            $fn$;

            EXECUTE $trgfn$
                CREATE OR REPLACE FUNCTION public.trg_sync_leaderboard_on_result()
                RETURNS trigger
                LANGUAGE plpgsql
                SECURITY DEFINER
                SET search_path = public
                AS $body$
                BEGIN
                    IF TG_OP IN ('UPDATE', 'DELETE') AND OLD.player_id IS NOT NULL THEN
                        PERFORM public.recompute_leaderboard_for_player(OLD.player_id);
                    END IF;
                    IF TG_OP IN ('INSERT', 'UPDATE') AND NEW.player_id IS NOT NULL THEN
                        IF TG_OP <> 'UPDATE' OR NEW.player_id IS DISTINCT FROM OLD.player_id THEN
                            PERFORM public.recompute_leaderboard_for_player(NEW.player_id);
                        END IF;
                    END IF;
                    RETURN coalesce(NEW, OLD);
                END
                $body$;
            $trgfn$;

            DROP TRIGGER IF EXISTS trg_results_sync_leaderboard ON public.results;
            CREATE TRIGGER trg_results_sync_leaderboard
                AFTER INSERT OR UPDATE OR DELETE ON public.results
                FOR EACH ROW
                EXECUTE FUNCTION public.trg_sync_leaderboard_on_result();

            DELETE FROM public.leaderboard l
            WHERE NOT EXISTS (
                SELECT 1 FROM public.results r
                WHERE r.player_id = l.player_id
                  AND r.verification_status = 'verified'
            );

            PERFORM public.recompute_leaderboard_for_player(r.player_id)
            FROM (
                SELECT DISTINCT player_id
                FROM public.results
                WHERE verification_status = 'verified'
                  AND player_id IS NOT NULL
            ) r;

            RAISE NOTICE 'Attached verified-only leaderboard sync trigger on public.leaderboard base table.';
        ELSE
            RAISE NOTICE 'public.leaderboard is a base table without a UNIQUE/PK constraint on player_id; trigger skipped so existing schema is not altered.';
        END IF;
    ELSIF v_relkind = 'v' THEN
        DROP TRIGGER IF EXISTS trg_results_sync_leaderboard ON public.results;
        DROP FUNCTION IF EXISTS public.trg_sync_leaderboard_on_result();
        DROP FUNCTION IF EXISTS public.recompute_leaderboard_for_player(uuid);
        RAISE NOTICE 'public.leaderboard is a VIEW. Inspect pg_get_viewdef(''public.leaderboard''::regclass, true) and add WHERE r.verification_status = ''verified'' in your view definition.';
    ELSE
        RAISE NOTICE 'public.leaderboard relkind=% — no automatic trigger attached; verify manually.', coalesce(v_relkind::text, 'missing');
    END IF;
END
$$;

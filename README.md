# SRM ESPORTS (Android)

Native Android application for **SRM ESPORTS**, built with **Kotlin**, **Jetpack Compose** (Material Design 3), and **Supabase** (`Auth`, `Postgrest`, `Storage`), preserving the red, black, and white esports aesthetic and full tournament workflow.

## Features

- **Home & Top 10 Players**: Featured tournament banners, Top 10 Players leaderboard (with rank, avatar, IGN, SRM Player ID, team, kills, points, star rating, and Bronze/Silver/Gold tier), and latest published announcements.
- **Player Registration & Mandatory Photo**: Full name, email, password, username, Free Fire IGN, Free Fire UID (8–12 digits), mobile number, optional bio, and compulsory profile photo via Camera or Gallery uploaded to Supabase Storage.
- **Professional Esports Player Card & Public Profiles**: Bronze, Silver, and Gold visual performance cards with SRM Player ID (`SRM-<UUID>`), team badge, total matches, kills, points, wins, 1–5★ rating, status label, and full match-by-match history.
- **Tournaments & Match Rooms**: Live/Upcoming/Completed tournament filtering, slot tracking, rules, team registration, and `match_rooms` Room ID & Password details.
- **Squads & Teams**: Team directory, squad creation, join/leave squad (`teams` + `team_members`), and player roster display.
- **Admin Dashboard**: Role-guarded control center (`profiles.role` / `srm_user_roles.role == "admin"`) with tabs for Players & Roles, Teams, Tournaments & Registrations, Tournament Banners (`banner_url`), Matches & Rooms, Results (create/edit/delete + transparent scoring formula), and Announcements.

## Configuration

Set your public Supabase credentials in AI Studio Secrets or a local `.env` file (see `.env.example`):

- `SUPABASE_URL`
- `SUPABASE_ANON_KEY` (public anon/publishable key only — never use `service_role`)
- `SUPABASE_STORAGE_BUCKET` (defaults to `avatars`)

## Build & Test

```sh
gradle assembleDebug
gradle :app:testDebugUnitTest
```

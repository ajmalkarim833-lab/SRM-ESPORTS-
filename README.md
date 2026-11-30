# SRM ESPORTS (Android)

Native Android application for **SRM ESPORTS**, built with **Kotlin** and **Jetpack Compose** (Material Design 3), preserving the red, black, and white esports aesthetic and full tournament workflow.

## Features

- **Home**: Editable hero banner carousel, tournaments showcase, Top Teams leaderboard preview, and latest announcements.
- **Tournaments & Match Rooms**: Filterable tournament list (`All`, `Live`, `Upcoming`, `Completed`), tournament detail view (prize pool, entry fee, slot progress, rules, registered teams, results), captain-only team registration, and gated Match Room ID/Password with copy-to-clipboard.
- **Squads & Teams**: Team directory, team creation with generated join code, and join-by-code workflow (max 4 members).
- **Leaderboard & News**: Season 1 standings powered by Free Fire placement points + 1 point per kill, and pinned-first announcements feed.
- **Player Accounts & Profile**: Login (`admin@srmesports.gg` or `arjun@mail.com` with any 6+ char password), player registration with 8–12 digit Free Fire UID validation, and editable profile/team management.
- **Admin Dashboard**: Role-guarded control centre with 6 management tabs (`Banners`, `Tournaments`, `Teams`, `Players`, `Results`, `News`).

## Architecture & Tech Stack

- **UI**: Jetpack Compose, Material 3, Navigation Compose (`@Serializable` routes), adaptive `NavigationBar` / `NavigationRail`, bundled `Orbitron` & `Rajdhani` fonts.
- **State**: Reactive in-memory `SrmStore` (`StateFlow`) + `SrmViewModel` seeded with Season 1 data.
- **Images**: Bundled drawables (`img_hero_battle`, `img_arena_stage`) and Coil for custom banner URLs.

## Build & Test

```sh
gradle assembleDebug
gradle :app:testDebugUnitTest
```

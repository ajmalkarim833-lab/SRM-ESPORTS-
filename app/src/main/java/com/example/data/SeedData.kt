package com.example.data

object SeedData {
    const val ASSET_HERO = "asset:hero_battle"
    const val ASSET_ARENA = "asset:arena_stage"

    val seedBanners = listOf(
        Banner(
            id = "b1",
            title = "SRM Free Fire Championship",
            subtitle = "₹50,000 prize pool. 48 squads. One crown.",
            image = ASSET_HERO,
            ctaLabel = "Register now",
            ctaTo = "tournaments"
        ),
        Banner(
            id = "b2",
            title = "Weekly Scrims Are Live",
            subtitle = "Sharpen your squad every Saturday night.",
            image = ASSET_ARENA,
            ctaLabel = "View schedule",
            ctaTo = "tournaments"
        )
    )

    val seedPlayers = listOf(
        Player(
            id = "p1",
            name = "Admin",
            email = "admin@srmesports.gg",
            ign = "SRM•ADMIN",
            uid = "100000001",
            role = PlayerRole.ADMIN
        ),
        Player(
            id = "p2",
            name = "Arjun",
            email = "arjun@mail.com",
            ign = "SRM•VIPER",
            uid = "512348761",
            teamId = "t1",
            role = PlayerRole.PLAYER
        ),
        Player(
            id = "p3",
            name = "Rahul",
            email = "rahul@mail.com",
            ign = "SRM•GHOST",
            uid = "612398712",
            teamId = "t1",
            role = PlayerRole.PLAYER
        ),
        Player(
            id = "p4",
            name = "Kiran",
            email = "kiran@mail.com",
            ign = "BLAZE•KR",
            uid = "712345678",
            teamId = "t2",
            role = PlayerRole.PLAYER
        ),
        Player(
            id = "p5",
            name = "Sneha",
            email = "sneha@mail.com",
            ign = "NOVA•SN",
            uid = "812345679",
            teamId = "t3",
            role = PlayerRole.PLAYER
        )
    )

    val seedTeams = listOf(
        Team(
            id = "t1",
            name = "Crimson Reapers",
            tag = "CRX",
            captainId = "p2",
            memberIds = listOf("p2", "p3"),
            joinCode = "CRX7Q2"
        ),
        Team(
            id = "t2",
            name = "Blaze Unit",
            tag = "BLZ",
            captainId = "p4",
            memberIds = listOf("p4"),
            joinCode = "BLZ4K9"
        ),
        Team(
            id = "t3",
            name = "Nova Squad",
            tag = "NOV",
            captainId = "p5",
            memberIds = listOf("p5"),
            joinCode = "NOV8M1"
        )
    )

    private val stdRules = listOf(
        "Mobile devices only — no emulators.",
        "Join the room 10 minutes before start.",
        "Teaming or hacks lead to a permanent ban.",
        "Points: placement + 1 per kill."
    )

    val seedTournaments = listOf(
        Tournament(
            id = "srm-championship",
            name = "SRM Free Fire Championship S1",
            mode = TournamentMode.SQUAD,
            map = "Bermuda",
            prizePool = 50000,
            entryFee = 200,
            date = "2026-12-12T18:00",
            slots = 48,
            teamIds = listOf("t1", "t2"),
            status = TournamentStatus.UPCOMING,
            rules = stdRules,
            room = Room(
                roomId = "8812345",
                password = "srm2026",
                map = "Bermuda",
                startTime = "2026-12-12T18:00"
            )
        ),
        Tournament(
            id = "weekly-scrims-14",
            name = "Weekly Scrims #14",
            mode = TournamentMode.SQUAD,
            map = "Purgatory",
            prizePool = 5000,
            entryFee = 0,
            date = "2026-12-05T21:00",
            slots = 12,
            teamIds = listOf("t1", "t2", "t3"),
            status = TournamentStatus.LIVE,
            rules = stdRules,
            room = Room(
                roomId = "7723410",
                password = "scrim14",
                map = "Purgatory",
                startTime = "2026-12-05T21:00"
            )
        ),
        Tournament(
            id = "duo-clash",
            name = "Duo Clash Cup",
            mode = TournamentMode.DUO,
            map = "Kalahari",
            prizePool = 10000,
            entryFee = 100,
            date = "2026-11-20T19:00",
            slots = 24,
            teamIds = listOf("t1", "t2", "t3"),
            status = TournamentStatus.COMPLETED,
            rules = stdRules
        )
    )

    val seedResults = listOf(
        MatchResult(id = "r1", tournamentId = "duo-clash", teamId = "t1", placement = 1, kills = 14),
        MatchResult(id = "r2", tournamentId = "duo-clash", teamId = "t3", placement = 2, kills = 9),
        MatchResult(id = "r3", tournamentId = "duo-clash", teamId = "t2", placement = 3, kills = 11)
    )

    val seedAnnouncements = listOf(
        Announcement(
            id = "a1",
            title = "Season 1 registrations open",
            body = "Squad registrations for the SRM Free Fire Championship are now open. Limited to 48 teams.",
            date = "2026-11-28",
            pinned = true
        ),
        Announcement(
            id = "a2",
            title = "Anti-cheat policy update",
            body = "All players must keep their Free Fire UID up to date on their profile before match day.",
            date = "2026-11-25",
            pinned = false
        )
    )
}

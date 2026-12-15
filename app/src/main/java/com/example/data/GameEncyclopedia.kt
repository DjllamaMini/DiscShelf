package com.example.data

import com.example.model.AchievementTier
import com.example.model.CatalogGame
import com.example.model.GameAchievement
import com.example.model.MediaType

object GameEncyclopedia {

    val games: List<CatalogGame> = listOf(
        // --- PLAYSTATION 1 (1995) ---
        CatalogGame(
            catalogId = "ps1_mgs",
            title = "Metal Gear Solid",
            consoleId = "ps1",
            consoleName = "PlayStation",
            mediaType = MediaType.DISC,
            releaseDate = "1998-09-03",
            description = "Solid Snake infiltrates a nuclear weapons disposal facility on Shadow Moses Island to neutralize the renegade FOXHOUND unit and stop Metal Gear REX.",
            spineColorHex = "#1E293B",
            coverPrimaryHex = "#E2E8F0",
            coverAccentHex = "#DC2626",
            steamRatingPercent = 91,
            metacriticScore = 94,
            openCriticScore = -1,
            steamAppId = 2131630,
            achievements = listOf(
                GameAchievement("mgs_chaff", "Infiltrator", "Reach the helipad without triggering an alert phase.", 30, AchievementTier.BRONZE),
                GameAchievement("mgs_ocelot", "Gunfighter's Duel", "Defeat Revolver Ocelot in the arms storage room.", 40, AchievementTier.SILVER),
                GameAchievement("mgs_mantis", "Mind Reader", "Defeat Psycho Mantis in the Commander's office.", 60, AchievementTier.GOLD),
                GameAchievement("mgs_wolf", "Sniper's Honor", "Defeat Sniper Wolf in the snowfield.", 50, AchievementTier.SILVER),
                GameAchievement("mgs_rex", "REX Slayer", "Destroy Metal Gear REX and escape Shadow Moses.", 100, AchievementTier.GOLD),
                GameAchievement("mgs_foxhound", "Big Boss Rank", "Complete the mission with zero alerts and zero continues.", 150, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "ps1_sotn",
            title = "Castlevania: Symphony of the Night",
            consoleId = "ps1",
            consoleName = "PlayStation",
            mediaType = MediaType.DISC,
            releaseDate = "1997-03-20",
            description = "Alucard awakens to explore Dracula's sprawling labyrinthine castle, uncovering relics, transformations, and an inverted mirror castle.",
            spineColorHex = "#31102F",
            coverPrimaryHex = "#1F102E",
            coverAccentHex = "#F43F5E",
            steamRatingPercent = -1,
            metacriticScore = 93,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("sotn_familiar", "Spirit Pact", "Summon your first magical familiar companion.", 20, AchievementTier.BRONZE),
                GameAchievement("sotn_inverted", "Upside Down", "Unlock and enter the Reverse Castle.", 75, AchievementTier.GOLD),
                GameAchievement("sotn_crissaegrim", "Blade of the Wind", "Obtain the legendary Crissaegrim sword.", 60, AchievementTier.SILVER),
                GameAchievement("sotn_200", "Master Cartographer", "Reach 200.6% total map completion across both castles.", 120, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "ps1_ff7",
            title = "Final Fantasy VII",
            consoleId = "ps1",
            consoleName = "PlayStation",
            mediaType = MediaType.DISC,
            releaseDate = "1997-01-31",
            description = "Former SOLDIER mercenary Cloud Strife joins Avalanche in Midgar before embarking on a planet-spanning pursuit of the enigmatic Sephiroth.",
            spineColorHex = "#0F172A",
            coverPrimaryHex = "#F8FAFC",
            coverAccentHex = "#10B981",
            steamRatingPercent = 92,
            metacriticScore = 92,
            openCriticScore = -1,
            steamAppId = 39140,
            achievements = listOf(
                GameAchievement("ff7_omnislash", "Omnislash", "Unlock Cloud's ultimate Level 4 Limit Break at the Battle Square.", 60, AchievementTier.GOLD),
                GameAchievement("ff7_kotr", "Knights of the Round", "Breed a Gold Chocobo and claim the ultimate Summon Materia.", 80, AchievementTier.GOLD),
                GameAchievement("ff7_ruby", "Desert Titan", "Defeat Ruby Weapon in the Corel Desert.", 100, AchievementTier.GOLD),
                GameAchievement("ff7_emerald", "Abyssal Guardian", "Defeat Emerald Weapon beneath the ocean.", 100, AchievementTier.PLATINUM)
            )
        ),

        // --- SEGA SATURN (1995) ---
        CatalogGame(
            catalogId = "saturn_panzer",
            title = "Panzer Dragoon Saga",
            consoleId = "saturn",
            consoleName = "Sega Saturn",
            mediaType = MediaType.DISC,
            releaseDate = "1998-01-29",
            description = "Edge bonds with a morphing dragon across a ruined imperial world in Sega's acclaimed tactical 360-degree rail-shooter RPG.",
            spineColorHex = "#1E293B",
            coverPrimaryHex = "#0F172A",
            coverAccentHex = "#38BDF8",
            steamRatingPercent = -1,
            metacriticScore = 92,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("pds_wing", "Dragon Bond", "Evolve your dragon to its Light Wing form.", 40, AchievementTier.SILVER),
                GameAchievement("pds_tower", "Sestren's Truth", "Complete the final confrontation inside the Tower.", 100, AchievementTier.GOLD)
            )
        ),
        CatalogGame(
            catalogId = "saturn_nights",
            title = "NiGHTS into Dreams...",
            consoleId = "saturn",
            consoleName = "Sega Saturn",
            mediaType = MediaType.DISC,
            releaseDate = "1996-07-05",
            description = "Soar through the dreamscape of Nightopia with the acrobatic jester NiGHTS to restore stolen Ideya crystals before Wizeman's nightmares take over.",
            spineColorHex = "#4C1D95",
            coverPrimaryHex = "#3B0764",
            coverAccentHex = "#FACC15",
            steamRatingPercent = 87,
            metacriticScore = 89,
            openCriticScore = -1,
            steamAppId = 219950,
            achievements = listOf(
                GameAchievement("nights_paraloop", "Paraloop Master", "Clear a full ring of Blue Chips in a single paraloop.", 30, AchievementTier.BRONZE),
                GameAchievement("nights_arank", "Dream Weaver", "Achieve Rank A across every dream stage.", 90, AchievementTier.GOLD)
            )
        ),

        // --- NINTENDO 64 (1996) ---
        CatalogGame(
            catalogId = "n64_oot",
            title = "The Legend of Zelda: Ocarina of Time",
            consoleId = "n64",
            consoleName = "Nintendo 64",
            mediaType = MediaType.CARTRIDGE,
            releaseDate = "1998-11-21",
            description = "Link travels across Hyrule and through seven years of time using the Ocarina of Time to awaken the Sages and seal Ganondorf away.",
            spineColorHex = "#92400E",
            coverPrimaryHex = "#111827",
            coverAccentHex = "#F59E0B",
            steamRatingPercent = -1,
            metacriticScore = 99,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("oot_master_sword", "Hero of Time", "Draw the Master Sword from the Temple of Time.", 50, AchievementTier.SILVER),
                GameAchievement("oot_epona", "Lon Lon Rider", "Win Epona from Ingo at Lon Lon Ranch.", 35, AchievementTier.BRONZE),
                GameAchievement("oot_biggoron", "Master Smith", "Forge the unbreakable Biggoron's Sword.", 60, AchievementTier.GOLD),
                GameAchievement("oot_skulltula", "Curse Breaker", "Collect all 100 Gold Skulltula tokens across Hyrule.", 100, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "n64_sm64",
            title = "Super Mario 64",
            consoleId = "n64",
            consoleName = "Nintendo 64",
            mediaType = MediaType.CARTRIDGE,
            releaseDate = "1996-06-23",
            description = "Leap into Peach's Castle paintings in full 3D to recover 120 Power Stars and rescue Princess Peach from Bowser.",
            spineColorHex = "#DC2626",
            coverPrimaryHex = "#1D4ED8",
            coverAccentHex = "#FACC15",
            steamRatingPercent = -1,
            metacriticScore = 94,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("sm64_wingcap", "Winged Plumber", "Unlock the Wing Cap switch in the Tower of the Wing Cap.", 30, AchievementTier.BRONZE),
                GameAchievement("sm64_70", "Castle Savior", "Collect 70 Power Stars and defeat Bowser in the Sky.", 75, AchievementTier.GOLD),
                GameAchievement("sm64_120", "120-Star Legend", "Collect all 120 Power Stars and meet Yoshi on the roof.", 150, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "n64_goldeneye",
            title = "GoldenEye 007",
            consoleId = "n64",
            consoleName = "Nintendo 64",
            mediaType = MediaType.CARTRIDGE,
            releaseDate = "1997-08-25",
            description = "Step into MI6 agent James Bond's boots in stealth-action missions and iconic 4-player split-screen multiplayer arenas.",
            spineColorHex = "#18181B",
            coverPrimaryHex = "#09090B",
            coverAccentHex = "#EAB308",
            steamRatingPercent = -1,
            metacriticScore = 96,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("ge_facility", "Speed Agent", "Clear Facility on 00 Agent under 2:05 to unlock Invincibility.", 90, AchievementTier.GOLD),
                GameAchievement("ge_aztec", "Moonraker Elite", "Complete Aztec and Egyptian bonus missions on 00 Agent.", 120, AchievementTier.PLATINUM)
            )
        ),

        // --- GAME BOY COLOR (1998) ---
        CatalogGame(
            catalogId = "gbc_crystal",
            title = "Pokémon Crystal",
            consoleId = "gbc",
            consoleName = "Game Boy Color",
            mediaType = MediaType.CARTRIDGE,
            releaseDate = "2000-12-14",
            description = "Journey through Johto and Kanto tracking the legendary Suicune, featuring animated Pokémon sprites and the Battle Tower.",
            spineColorHex = "#0284C7",
            coverPrimaryHex = "#38BDF8",
            coverAccentHex = "#FDE047",
            steamRatingPercent = -1,
            metacriticScore = 88,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("gbc_suicune", "Aurora Hunter", "Capture the legendary Suicune at the Tin Tower.", 60, AchievementTier.GOLD),
                GameAchievement("gbc_red", "Mount Silver Summit", "Defeat Trainer Red atop Mt. Silver.", 120, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "gbc_links_awakening_dx",
            title = "The Legend of Zelda: Link's Awakening DX",
            consoleId = "gbc",
            consoleName = "Game Boy Color",
            mediaType = MediaType.CARTRIDGE,
            releaseDate = "1998-12-12",
            description = "Shipwrecked on mysterious Koholint Island, Link must collect the eight Instruments of the Sirens to awaken the Wind Fish.",
            spineColorHex = "#CA8A04",
            coverPrimaryHex = "#1E293B",
            coverAccentHex = "#FACC15",
            steamRatingPercent = -1,
            metacriticScore = 91,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("ladx_color", "Tunic of Power", "Clear the Color Dungeon and claim the Red or Blue Mail.", 50, AchievementTier.SILVER),
                GameAchievement("ladx_windfish", "Ballad of the Wind Fish", "Awaken the Wind Fish with zero game overs.", 100, AchievementTier.PLATINUM)
            )
        ),

        // --- SEGA DREAMCAST (1999) ---
        CatalogGame(
            catalogId = "dc_sa1",
            title = "Sonic Adventure",
            consoleId = "dreamcast",
            consoleName = "Sega Dreamcast",
            mediaType = MediaType.DISC,
            releaseDate = "1998-12-23",
            description = "Experience six interwoven stories as Sonic, Tails, Knuckles, Amy, Big, and E-102 Gamma race to stop Dr. Eggman and Perfect Chaos.",
            spineColorHex = "#1D4ED8",
            coverPrimaryHex = "#0EA5E9",
            coverAccentHex = "#F97316",
            steamRatingPercent = 87,
            metacriticScore = 86,
            openCriticScore = -1,
            steamAppId = 71250,
            achievements = listOf(
                GameAchievement("sa1_supersonic", "Super Sonic", "Defeat Perfect Chaos and unlock the true ending.", 75, AchievementTier.GOLD),
                GameAchievement("sa1_emblems", "130 Emblems", "Earn every emblem across all six character campaigns and Chao races.", 120, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "dc_shenmue",
            title = "Shenmue",
            consoleId = "dreamcast",
            consoleName = "Sega Dreamcast",
            mediaType = MediaType.DISC,
            releaseDate = "1999-12-29",
            description = "Martial artist Ryo Hazuki investigates his father's murder across living 1986 Yokosuka neighborhoods, arcades, and harbor docks.",
            spineColorHex = "#7C2D12",
            coverPrimaryHex = "#1C1917",
            coverAccentHex = "#FB923C",
            steamRatingPercent = 85,
            metacriticScore = 88,
            openCriticScore = -1,
            steamAppId = 758330,
            achievements = listOf(
                GameAchievement("shenmue_forklift", "Harbor Operator", "Win the morning forklift race at Yokosuka Harbor.", 40, AchievementTier.SILVER),
                GameAchievement("shenmue_70", "70-Man Battle", "Survive the warehouse showdown against the Mad Angels.", 90, AchievementTier.GOLD)
            )
        ),

        // --- PLAYSTATION 2 (2000) ---
        CatalogGame(
            catalogId = "ps2_sotc",
            title = "Shadow of the Colossus",
            consoleId = "ps2",
            consoleName = "PlayStation 2",
            mediaType = MediaType.DISC,
            releaseDate = "2005-10-18",
            description = "Ride across the Forbidden Lands with Agro to locate and topple sixteen towering colossi in a bid to restore Mono's soul.",
            spineColorHex = "#1E3A8A",
            coverPrimaryHex = "#1C1917",
            coverAccentHex = "#93C5FD",
            steamRatingPercent = -1,
            metacriticScore = 91,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("sotc_gaius", "Earth Shaker", "Defeat the third colossus, Gaius, atop the lake platform.", 40, AchievementTier.SILVER),
                GameAchievement("sotc_phalanx", "Sky Sovereign", "Topple the thirteenth colossus, Phalanx, mid-flight.", 60, AchievementTier.GOLD),
                GameAchievement("sotc_garden", "Secret Garden", "Climb the Shrine of Worship to reach the Secret Garden.", 90, AchievementTier.GOLD),
                GameAchievement("sotc_time_attack", "Dormin's Vessel", "Complete all Hard Time Attacks to unlock Queen's Sword.", 120, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "ps2_kh2",
            title = "Kingdom Hearts II",
            consoleId = "ps2",
            consoleName = "PlayStation 2",
            mediaType = MediaType.DISC,
            releaseDate = "2005-12-22",
            description = "Sora, Donald, and Goofy reunite to battle Organization XIII and the Nobodies across beloved Disney worlds.",
            spineColorHex = "#0F172A",
            coverPrimaryHex = "#F8FAFC",
            coverAccentHex = "#38BDF8",
            steamRatingPercent = 94,
            metacriticScore = 87,
            openCriticScore = -1,
            steamAppId = 2552430,
            achievements = listOf(
                GameAchievement("kh2_sephiroth", "One-Winged Angel", "Defeat Sephiroth at Radiant Garden.", 80, AchievementTier.GOLD),
                GameAchievement("kh2_ultima", "Ultima Weapon", "Synthesize the Ultima Weapon Keyblade.", 75, AchievementTier.GOLD),
                GameAchievement("kh2_lingering", "Lingering Will", "Defeat the Lingering Will on Critical Mode.", 150, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "ps2_mgs3",
            title = "Metal Gear Solid 3: Snake Eater",
            consoleId = "ps2",
            consoleName = "PlayStation 2",
            mediaType = MediaType.DISC,
            releaseDate = "2004-11-17",
            description = "In 1964 Soviet jungles, Naked Snake must survive wildlife, master camouflage, and confront his mentor The Boss.",
            spineColorHex = "#14532D",
            coverPrimaryHex = "#166534",
            coverAccentHex = "#FDE047",
            steamRatingPercent = 82,
            metacriticScore = 91,
            openCriticScore = -1,
            steamAppId = 2131650,
            achievements = listOf(
                GameAchievement("mgs3_end", "Patience of the Forest", "Defeat The End in Sokrovenno.", 50, AchievementTier.SILVER),
                GameAchievement("mgs3_kerotan", "It Ain't Easy Being Green", "Shoot all 64 Kerotan frogs across Tselinoyarsk.", 90, AchievementTier.GOLD),
                GameAchievement("mgs3_foxhound", "FOXHOUND", "Earn the FOXHOUND rank without kills or alerts.", 150, AchievementTier.PLATINUM)
            )
        ),

        // --- GAME BOY ADVANCE (2001) ---
        CatalogGame(
            catalogId = "gba_emerald",
            title = "Pokémon Emerald",
            consoleId = "gba",
            consoleName = "Game Boy Advance",
            mediaType = MediaType.CARTRIDGE,
            releaseDate = "2004-09-16",
            description = "Uncover the clash between Groudon and Kyogre in Hoenn, awaken Rayquaza atop Sky Pillar, and conquer the Battle Frontier.",
            spineColorHex = "#047857",
            coverPrimaryHex = "#065F46",
            coverAccentHex = "#34D399",
            steamRatingPercent = -1,
            metacriticScore = 76,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("gba_rayquaza", "Sky Pillar", "Catch Rayquaza at the summit of Sky Pillar.", 60, AchievementTier.GOLD),
                GameAchievement("gba_frontier", "Frontier Brain", "Earn all seven Gold Symbols at the Battle Frontier.", 150, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "gba_minish",
            title = "The Legend of Zelda: The Minish Cap",
            consoleId = "gba",
            consoleName = "Game Boy Advance",
            mediaType = MediaType.CARTRIDGE,
            releaseDate = "2004-11-04",
            description = "Link teams up with the talking cap Ezlo to shrink to Minish size, fuse Kinstones, and reforge the Picori Blade.",
            spineColorHex = "#15803D",
            coverPrimaryHex = "#16A34A",
            coverAccentHex = "#FACC15",
            steamRatingPercent = -1,
            metacriticScore = 89,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("mc_four_sword", "Four Sword", "Infuse all four elements into the Picori Blade.", 60, AchievementTier.GOLD),
                GameAchievement("mc_figurines", "Carlov's Gallery", "Collect all 136 figurines in Hyrule Town.", 100, AchievementTier.PLATINUM)
            )
        ),

        // --- GAMECUBE (2001) ---
        CatalogGame(
            catalogId = "gcn_prime",
            title = "Metroid Prime",
            consoleId = "gamecube",
            consoleName = "Nintendo GameCube",
            mediaType = MediaType.DISC,
            releaseDate = "2002-11-18",
            description = "Bounty hunter Samus Aran explores the atmospheric ruins and Space Pirate labs of Tallon IV in a seamless first-person adventure.",
            spineColorHex = "#7C2D12",
            coverPrimaryHex = "#1E1B4B",
            coverAccentHex = "#F97316",
            steamRatingPercent = -1,
            metacriticScore = 97,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("mp_phazon", "Phazon Suit", "Defeat the Omega Pirate in the Phazon Mines.", 60, AchievementTier.GOLD),
                GameAchievement("mp_100", "Master Scan", "Achieve 100% Logbook scans and 100% item collection.", 120, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "gcn_melee",
            title = "Super Smash Bros. Melee",
            consoleId = "gamecube",
            consoleName = "Nintendo GameCube",
            mediaType = MediaType.DISC,
            releaseDate = "2001-11-21",
            description = "Nintendo's all-star cast collides in ultra-fast platform fighting across Adventure, Classic, Event Matches, and 4-player Brawl.",
            spineColorHex = "#312E81",
            coverPrimaryHex = "#1E1B4B",
            coverAccentHex = "#F43F5E",
            steamRatingPercent = -1,
            metacriticScore = 92,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("melee_event51", "The Showdown", "Clear Event Match #51 against Giga Bowser, Mewtwo, and Ganondorf.", 90, AchievementTier.GOLD),
                GameAchievement("melee_trophies", "Trophy Collector", "Collect 290 trophies across all modes.", 120, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "gcn_windwaker",
            title = "The Legend of Zelda: The Wind Waker",
            consoleId = "gamecube",
            consoleName = "Nintendo GameCube",
            mediaType = MediaType.DISC,
            releaseDate = "2002-12-13",
            description = "Set sail across the Great Sea aboard the King of Red Lions to rescue Aryll and uncover the sunken kingdom of Hyrule.",
            spineColorHex = "#0284C7",
            coverPrimaryHex = "#0EA5E9",
            coverAccentHex = "#FDE047",
            steamRatingPercent = -1,
            metacriticScore = 96,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("ww_triforce", "Chart Master", "Decipher and recover all eight Triforce Shards.", 70, AchievementTier.GOLD),
                GameAchievement("ww_gallery", "Nintendo Gallery", "Complete every figurine in the Forest Haven gallery.", 110, AchievementTier.PLATINUM)
            )
        ),

        // --- XBOX ORIGINAL (2001) ---
        CatalogGame(
            catalogId = "xbox_halo_ce",
            title = "Halo: Combat Evolved",
            consoleId = "xbox",
            consoleName = "Xbox",
            mediaType = MediaType.DISC,
            releaseDate = "2001-11-15",
            description = "Master Chief crash-lands on the mysterious ringworld Halo, battling Covenant forces and an ancient parasitic threat.",
            spineColorHex = "#15803D",
            coverPrimaryHex = "#064E3B",
            coverAccentHex = "#4ADE80",
            steamRatingPercent = 94,
            metacriticScore = 97,
            openCriticScore = -1,
            steamAppId = 976730,
            achievements = listOf(
                GameAchievement("halo1_library", "Librarian", "Survive The Library on Heroic or Legendary difficulty.", 60, AchievementTier.GOLD),
                GameAchievement("halo1_warthog", "Maw Escape", "Complete the Pillar of Autumn Warthog run on Legendary.", 100, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "xbox_kotor",
            title = "Star Wars: Knights of the Old Republic",
            consoleId = "xbox",
            consoleName = "Xbox",
            mediaType = MediaType.DISC,
            releaseDate = "2003-07-15",
            description = "Set 4,000 years before the Galactic Empire, forge your lightsaber and choose the Light or Dark Side to stop Darth Malak.",
            spineColorHex = "#14532D",
            coverPrimaryHex = "#0F172A",
            coverAccentHex = "#38BDF8",
            steamRatingPercent = 90,
            metacriticScore = 94,
            openCriticScore = -1,
            steamAppId = 32370,
            achievements = listOf(
                GameAchievement("kotor_dantooine", "Jedi Knight", "Complete your Jedi trials on Dantooine and build a lightsaber.", 40, AchievementTier.SILVER),
                GameAchievement("kotor_starforge", "Star Forge", "Confront Darth Malak aboard the Star Forge.", 100, AchievementTier.PLATINUM)
            )
        ),

        // --- NINTENDO DS (2004) ---
        CatalogGame(
            catalogId = "ds_platinum",
            title = "Pokémon Platinum",
            consoleId = "ds",
            consoleName = "Nintendo DS",
            mediaType = MediaType.CARTRIDGE,
            releaseDate = "2008-09-13",
            description = "Explore a snow-dusted Sinnoh region, step into the surreal Distortion World, and confront Giratina and Team Galactic.",
            spineColorHex = "#334155",
            coverPrimaryHex = "#1E293B",
            coverAccentHex = "#F43F5E",
            steamRatingPercent = -1,
            metacriticScore = 83,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("pt_giratina", "Distortion World", "Calm and capture Origin Forme Giratina.", 65, AchievementTier.GOLD),
                GameAchievement("pt_cynthia", "Sinnoh Champion", "Defeat Champion Cynthia at the Pokémon League.", 100, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "ds_tweak",
            title = "The World Ends with You",
            consoleId = "ds",
            consoleName = "Nintendo DS",
            mediaType = MediaType.CARTRIDGE,
            releaseDate = "2007-07-27",
            description = "Trapped in a seven-day Reapers' Game in Shibuya, Neku Sakuraba fights Noise across dual screens using collectible Psych Pins.",
            spineColorHex = "#18181B",
            coverPrimaryHex = "#09090B",
            coverAccentHex = "#38BDF8",
            steamRatingPercent = -1,
            metacriticScore = 88,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("twewy_noise", "Pin Master", "Collect all 304 battle pins across Shibuya.", 100, AchievementTier.PLATINUM),
                GameAchievement("twewy_secret", "Another Day", "Defeat the hidden boss in Pork City.", 80, AchievementTier.GOLD)
            )
        ),

        // --- PLAYSTATION PORTABLE (2004) ---
        CatalogGame(
            catalogId = "psp_crisis_core",
            title = "Crisis Core: Final Fantasy VII",
            consoleId = "psp",
            consoleName = "PlayStation Portable",
            mediaType = MediaType.UMD,
            releaseDate = "2007-09-13",
            description = "Follow SOLDIER 1st Class Zack Fair through the events leading up to Final Fantasy VII as he uncovers Project G and protects Cloud.",
            spineColorHex = "#0F172A",
            coverPrimaryHex = "#E2E8F0",
            coverAccentHex = "#0284C7",
            steamRatingPercent = 87,
            metacriticScore = 83,
            openCriticScore = 81,
            steamAppId = 1608070,
            achievements = listOf(
                GameAchievement("cc_buster", "Embrace Your Dreams", "Inherit the Buster Sword from Angeal.", 45, AchievementTier.SILVER),
                GameAchievement("cc_minerva", "Goddess Defeated", "Complete Mission 9-6-6 and defeat Minerva.", 120, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "psp_god_of_war_coo",
            title = "God of War: Chains of Olympus",
            consoleId = "psp",
            consoleName = "PlayStation Portable",
            mediaType = MediaType.UMD,
            releaseDate = "2008-03-04",
            description = "Kratos serves the gods of Olympus in a prequel journey into the Underworld to rescue Helios and shatter Persephone's plan.",
            spineColorHex = "#7F1D1D",
            coverPrimaryHex = "#1C1917",
            coverAccentHex = "#EF4444",
            steamRatingPercent = -1,
            metacriticScore = 91,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("coo_gauntlet", "Gauntlet of Zeus", "Acquire the Gauntlet of Zeus in Tartarus.", 40, AchievementTier.SILVER),
                GameAchievement("coo_god", "Spartan Legend", "Complete the campaign on God Mode.", 100, AchievementTier.PLATINUM)
            )
        ),

        // --- XBOX 360 (2005) ---
        CatalogGame(
            catalogId = "x360_halo3",
            title = "Halo 3",
            consoleId = "xbox360",
            consoleName = "Xbox 360",
            mediaType = MediaType.DISC,
            releaseDate = "2007-09-25",
            description = "Finish the fight as Master Chief, the Arbiter, and humanity defend Earth and journey through the Ark to end the Covenant War.",
            spineColorHex = "#65A30D",
            coverPrimaryHex = "#1E293B",
            coverAccentHex = "#F97316",
            steamRatingPercent = 93,
            metacriticScore = 94,
            openCriticScore = -1,
            steamAppId = 1064271,
            achievements = listOf(
                GameAchievement("h3_vidmaster", "Vidmaster Challenge: Annual", "Finish Halo on 4-player Legendary with Iron in Ghosts.", 100, AchievementTier.PLATINUM),
                GameAchievement("h3_skulls", "All Skulls Collected", "Find all 13 hidden Gold and Silver Skulls.", 75, AchievementTier.GOLD),
                GameAchievement("h3_legendary", "Finish the Fight", "Complete the campaign on Legendary difficulty.", 125, AchievementTier.ACHIEVEMENT)
            )
        ),
        CatalogGame(
            catalogId = "x360_rdr",
            title = "Red Dead Redemption",
            consoleId = "xbox360",
            consoleName = "Xbox 360",
            mediaType = MediaType.DISC,
            releaseDate = "2010-05-18",
            description = "Former outlaw John Marston rides across the dying American frontier and Mexico to hunt down his old gang and save his family.",
            spineColorHex = "#991B1B",
            coverPrimaryHex = "#DC2626",
            coverAccentHex = "#FACC15",
            steamRatingPercent = 93,
            metacriticScore = 95,
            openCriticScore = 82,
            steamAppId = 2668510,
            achievements = listOf(
                GameAchievement("rdr_frontier", "Redeemed", "Achieve 100% completion across New Austin, Nuevo Paraíso, and West Elizabeth.", 100, AchievementTier.PLATINUM),
                GameAchievement("rdr_spurs", "Spurred to Victory", "Complete 20 story missions without switching to a new horse.", 40, AchievementTier.SILVER)
            )
        ),
        CatalogGame(
            catalogId = "x360_mass_effect2",
            title = "Mass Effect 2",
            consoleId = "xbox360",
            consoleName = "Xbox 360",
            mediaType = MediaType.DISC,
            releaseDate = "2010-01-26",
            description = "Commander Shepard assembles the galaxy's deadliest specialists for a one-way suicide mission beyond the Omega-4 Relay.",
            spineColorHex = "#3F6212",
            coverPrimaryHex = "#0F172A",
            coverAccentHex = "#FB923C",
            steamRatingPercent = 94,
            metacriticScore = 96,
            openCriticScore = -1,
            steamAppId = 1328670,
            achievements = listOf(
                GameAchievement("me2_nobody", "No One Left Behind", "Keep every squad member alive through the Suicide Mission.", 75, AchievementTier.GOLD),
                GameAchievement("me2_insanity", "Insanity", "Complete Mass Effect 2 on Insanity difficulty.", 100, AchievementTier.PLATINUM)
            )
        ),

        // --- PLAYSTATION 3 (2006) ---
        CatalogGame(
            catalogId = "ps3_tlou",
            title = "The Last of Us",
            consoleId = "ps3",
            consoleName = "PlayStation 3",
            mediaType = MediaType.DISC,
            releaseDate = "2013-06-14",
            description = "Joel smuggles fourteen-year-old Ellie across a quarantined, Cordyceps-ravaged United States in an unforgettable survival drama.",
            spineColorHex = "#18181B",
            coverPrimaryHex = "#292524",
            coverAccentHex = "#EAB308",
            steamRatingPercent = 79,
            metacriticScore = 95,
            openCriticScore = 95,
            steamAppId = 1888930,
            achievements = listOf(
                GameAchievement("tlou_fireflies", "Look for the Light", "Find all 30 Firefly pendants.", 50, AchievementTier.SILVER),
                GameAchievement("tlou_grounded", "No Matter What", "Complete the story on Survivor or Grounded.", 90, AchievementTier.GOLD),
                GameAchievement("tlou_plat", "It Can't Be For Nothing", "Collect all trophies in The Last of Us.", 150, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "ps3_uncharted2",
            title = "Uncharted 2: Among Thieves",
            consoleId = "ps3",
            consoleName = "PlayStation 3",
            mediaType = MediaType.DISC,
            releaseDate = "2009-10-13",
            description = "Fortune hunter Nathan Drake chases Marco Polo's lost fleet from Istanbul museums to Himalayan peaks in search of Shambhala.",
            spineColorHex = "#27272A",
            coverPrimaryHex = "#F1F5F9",
            coverAccentHex = "#DC2626",
            steamRatingPercent = -1,
            metacriticScore = 96,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("u2_treasures", "Master Thief", "Find all 100 treasures and the Strange Relic.", 75, AchievementTier.GOLD),
                GameAchievement("u2_crushing", "Charted! - Crushing", "Finish the game on Crushing difficulty.", 120, AchievementTier.PLATINUM)
            )
        ),

        // --- NINTENDO WII (2006) ---
        CatalogGame(
            catalogId = "wii_mario_kart_wii",
            title = "Mario Kart Wii",
            consoleId = "wii",
            consoleName = "Nintendo Wii",
            mediaType = MediaType.DISC,
            releaseDate = "2008-04-27",
            description = "Race on 32 tracks with karts and motorbikes, pull mid-air tricks, and compete with 12 racers using the Wii Wheel.",
            spineColorHex = "#F8FAFC",
            coverPrimaryHex = "#F8FAFC",
            coverAccentHex = "#EF4444",
            steamRatingPercent = -1,
            metacriticScore = 82,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("mkw_150", "150cc Champion", "Win Gold Trophies in all eight 150cc Grand Prix cups.", 50, AchievementTier.SILVER),
                GameAchievement("mkw_mirror", "Mirror Master", "Unlock Mirror Mode and win every cup.", 75, AchievementTier.GOLD),
                GameAchievement("mkw_3star", "Three-Star License", "Achieve a 3-Star Rank on every cup across all engine classes.", 120, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "wii_smg",
            title = "Super Mario Galaxy",
            consoleId = "wii",
            consoleName = "Nintendo Wii",
            mediaType = MediaType.DISC,
            releaseDate = "2007-11-01",
            description = "Join Rosalina aboard the Comet Observatory and leap across gravity-defying planetoids to recover Power Stars.",
            spineColorHex = "#F1F5F9",
            coverPrimaryHex = "#0F172A",
            coverAccentHex = "#38BDF8",
            steamRatingPercent = -1,
            metacriticScore = 97,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("smg_60", "Grand Finale", "Defeat Bowser at the Center of the Universe.", 60, AchievementTier.GOLD),
                GameAchievement("smg_121", "Super Luigi Galaxy", "Collect all 120 Stars as both Mario and Luigi.", 150, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "wii_xenoblade",
            title = "Xenoblade Chronicles",
            consoleId = "wii",
            consoleName = "Nintendo Wii",
            mediaType = MediaType.DISC,
            releaseDate = "2010-06-10",
            description = "Wielding the prophetic Monado blade, Shulk journeys across the frozen titans Bionis and Mechonis to avenge Colony 9.",
            spineColorHex = "#E2E8F0",
            coverPrimaryHex = "#F8FAFC",
            coverAccentHex = "#10B981",
            steamRatingPercent = -1,
            metacriticScore = 92,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("xc_monado", "Monado Awakened", "Unlock every Monado Art.", 60, AchievementTier.GOLD),
                GameAchievement("xc_abaasy", "Avalanche Abaasy", "Defeat the level 120 superboss on Valak Mountain.", 130, AchievementTier.PLATINUM)
            )
        ),

        // --- NINTENDO 3DS (2011) ---
        CatalogGame(
            catalogId = "3ds_albw",
            title = "The Legend of Zelda: A Link Between Worlds",
            consoleId = "3ds",
            consoleName = "Nintendo 3DS",
            mediaType = MediaType.CARTRIDGE,
            releaseDate = "2013-11-22",
            description = "Merge into walls as a living painting to traverse between Hyrule and Lorule in a non-linear 3D top-down Zelda classic.",
            spineColorHex = "#F8FAFC",
            coverPrimaryHex = "#CA8A04",
            coverAccentHex = "#1E293B",
            steamRatingPercent = -1,
            metacriticScore = 91,
            openCriticScore = 90,
            achievements = listOf(
                GameAchievement("albw_maiamai", "Mother Maiamai", "Rescue all 100 Lost Maiamais across Hyrule and Lorule.", 70, AchievementTier.GOLD),
                GameAchievement("albw_hero", "Lorule's Savior", "Complete the adventure in Hero Mode.", 100, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "3ds_fe_awakening",
            title = "Fire Emblem Awakening",
            consoleId = "3ds",
            consoleName = "Nintendo 3DS",
            mediaType = MediaType.CARTRIDGE,
            releaseDate = "2012-04-19",
            description = "Command Chrom and the Shepherds in tactical grid combat, forging bonds across generations to avert a grim future.",
            spineColorHex = "#F8FAFC",
            coverPrimaryHex = "#1E3A8A",
            coverAccentHex = "#38BDF8",
            steamRatingPercent = -1,
            metacriticScore = 92,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("fea_lunatic", "Tactician Supreme", "Clear the campaign on Lunatic Classic mode.", 120, AchievementTier.PLATINUM)
            )
        ),

        // --- PLAYSTATION VITA (2011) ---
        CatalogGame(
            catalogId = "vita_p4g",
            title = "Persona 4 Golden",
            consoleId = "vita",
            consoleName = "PlayStation Vita",
            mediaType = MediaType.CARTRIDGE,
            releaseDate = "2012-06-14",
            description = "Spend a year in rural Inaba solving a mysterious string of Midnight Channel murders while forging unbreakable Social Links.",
            spineColorHex = "#1D4ED8",
            coverPrimaryHex = "#FACC15",
            coverAccentHex = "#18181B",
            steamRatingPercent = 96,
            metacriticScore = 93,
            openCriticScore = 90,
            steamAppId = 1113000,
            achievements = listOf(
                GameAchievement("p4g_risette", "Hardcore Risette Fan", "Hear 250 unique Rise navigation lines in battle.", 60, AchievementTier.SILVER),
                GameAchievement("p4g_izanagi", "True Bonds", "Fuse Izanagi-no-Okami and reach the true Golden ending.", 100, AchievementTier.GOLD),
                GameAchievement("p4g_plat", "Golden Completed", "Unlock all Persona 4 Golden trophies.", 150, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "vita_gravity_rush",
            title = "Gravity Rush",
            consoleId = "vita",
            consoleName = "PlayStation Vita",
            mediaType = MediaType.CARTRIDGE,
            releaseDate = "2012-02-09",
            description = "Shifter Kat bends gravity in every direction to soar around the floating city of Hekseville and battle Nevi shadows.",
            spineColorHex = "#0369A1",
            coverPrimaryHex = "#0F172A",
            coverAccentHex = "#FB7185",
            steamRatingPercent = -1,
            metacriticScore = 83,
            openCriticScore = -1,
            achievements = listOf(
                GameAchievement("gr_gold", "All That Glitters", "Earn Gold Medals in every challenge mission.", 85, AchievementTier.GOLD),
                GameAchievement("gr_plat", "It's All Relative", "Collect every Gravity Rush trophy.", 120, AchievementTier.PLATINUM)
            )
        ),

        // --- NINTENDO WII U (2012) ---
        CatalogGame(
            catalogId = "wiiu_mk8",
            title = "Mario Kart 8",
            consoleId = "wiiu",
            consoleName = "Nintendo Wii U",
            mediaType = MediaType.DISC,
            releaseDate = "2014-05-29",
            description = "Defy gravity racing upside-down and up waterfalls across dazzling anti-gravity circuits with local and online multiplayer.",
            spineColorHex = "#06B6D4",
            coverPrimaryHex = "#0284C7",
            coverAccentHex = "#EF4444",
            steamRatingPercent = -1,
            metacriticScore = 88,
            openCriticScore = 89,
            achievements = listOf(
                GameAchievement("mk8_gold", "Gold Kart Unlock", "Earn 1-Star Rank or higher in all 150cc and Mirror cups.", 80, AchievementTier.GOLD)
            )
        ),
        CatalogGame(
            catalogId = "wiiu_sm3dw",
            title = "Super Mario 3D World",
            consoleId = "wiiu",
            consoleName = "Nintendo Wii U",
            mediaType = MediaType.DISC,
            releaseDate = "2013-11-21",
            description = "Pounce up walls with the Super Bell in the Sprixie Kingdom across dozens of imaginative 4-player co-op stages.",
            spineColorHex = "#06B6D4",
            coverPrimaryHex = "#FACC15",
            coverAccentHex = "#DC2626",
            steamRatingPercent = -1,
            metacriticScore = 93,
            openCriticScore = 93,
            achievements = listOf(
                GameAchievement("sm3dw_crown", "Champion's Road", "Clear Crown-Crown Champion's Road with all characters.", 120, AchievementTier.PLATINUM)
            )
        ),

        // --- PLAYSTATION 4 (2013) ---
        CatalogGame(
            catalogId = "ps4_bloodborne",
            title = "Bloodborne",
            consoleId = "ps4",
            consoleName = "PlayStation 4",
            mediaType = MediaType.DISC,
            releaseDate = "2015-03-24",
            description = "Venture into the gothic plague-ridden streets of Yharnam armed with trick weapons and firearms to uncover cosmic Eldritch nightmares.",
            spineColorHex = "#1D4ED8",
            coverPrimaryHex = "#0F172A",
            coverAccentHex = "#94A3B8",
            steamRatingPercent = -1,
            metacriticScore = 92,
            openCriticScore = 92,
            achievements = listOf(
                GameAchievement("bb_gascoigne", "Father Gascoigne", "Defeat Father Gascoigne in Oedon Tomb.", 30, AchievementTier.BRONZE),
                GameAchievement("bb_queen", "Yharnam, Pthumerian Queen", "Conquer the Defiled and Great Pthumeru Ihyll Chalices.", 90, AchievementTier.GOLD),
                GameAchievement("bb_plat", "Bloodborne", "Acquire all trophies across every ending.", 150, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "ps4_gow2018",
            title = "God of War",
            consoleId = "ps4",
            consoleName = "PlayStation 4",
            mediaType = MediaType.DISC,
            releaseDate = "2018-04-20",
            description = "Living as a man in the Norse wilds, Kratos and his son Atreus journey across the Nine Realms to fulfill Faye's final wish.",
            spineColorHex = "#1E40AF",
            coverPrimaryHex = "#1E293B",
            coverAccentHex = "#38BDF8",
            steamRatingPercent = 96,
            metacriticScore = 94,
            openCriticScore = 94,
            steamAppId = 1593500,
            achievements = listOf(
                GameAchievement("gow_sigrun", "Chooser of the Slain", "Defeat Valkyrie Queen Sigrun.", 100, AchievementTier.GOLD),
                GameAchievement("gow_plat", "Father and Son", "Obtain all trophies in God of War.", 150, AchievementTier.PLATINUM)
            )
        ),

        // --- XBOX ONE (2013) ---
        CatalogGame(
            catalogId = "xone_fh4",
            title = "Forza Horizon 4",
            consoleId = "xboxone",
            consoleName = "Xbox One",
            mediaType = MediaType.DISC,
            releaseDate = "2018-10-02",
            description = "Dynamic seasons transform historic Britain as you collect over 450 cars and compete across an open shared Horizon Festival.",
            spineColorHex = "#15803D",
            coverPrimaryHex = "#166534",
            coverAccentHex = "#FACC15",
            steamRatingPercent = 90,
            metacriticScore = 92,
            openCriticScore = 92,
            steamAppId = 1293830,
            achievements = listOf(
                GameAchievement("fh4_seasons", "All-Season Racer", "Complete a Horizon Season event in Spring, Summer, Autumn, and Winter.", 50, AchievementTier.SILVER),
                GameAchievement("fh4_boards", "No Stone Unturned", "Smash all 250 Bonus Boards across Britain.", 80, AchievementTier.GOLD)
            )
        ),
        CatalogGame(
            catalogId = "xone_ori2",
            title = "Ori and the Will of the Wisps",
            consoleId = "xboxone",
            consoleName = "Xbox One",
            mediaType = MediaType.DISC,
            releaseDate = "2020-03-11",
            description = "Guide Ori through the vast, painterly lands of Niwen to rescue Ku and uncover the destiny behind the Silent Teeth.",
            spineColorHex = "#16A34A",
            coverPrimaryHex = "#0F172A",
            coverAccentHex = "#38BDF8",
            steamRatingPercent = 96,
            metacriticScore = 90,
            openCriticScore = 92,
            steamAppId = 1057090,
            achievements = listOf(
                GameAchievement("ori2_immortal", "Immortal", "Complete the entire game without dying.", 100, AchievementTier.GOLD),
                GameAchievement("ori2_speed", "Supersonic", "Beat the game in under 4 hours.", 80, AchievementTier.GOLD)
            )
        ),

        // --- NINTENDO SWITCH (2017) ---
        CatalogGame(
            catalogId = "switch_botw",
            title = "The Legend of Zelda: Breath of the Wild",
            consoleId = "switch",
            consoleName = "Nintendo Switch",
            mediaType = MediaType.CARTRIDGE,
            releaseDate = "2017-03-03",
            description = "Awaken from a century-long slumber to explore an open-air Hyrule where every cliff, ruin, and weather system invites discovery.",
            spineColorHex = "#E60012",
            coverPrimaryHex = "#0EA5E9",
            coverAccentHex = "#FACC15",
            steamRatingPercent = -1,
            metacriticScore = 97,
            openCriticScore = 96,
            achievements = listOf(
                GameAchievement("botw_shrines", "All 120 Shrines", "Conquer all 120 Ancient Shrines to earn the Tunic of the Wild.", 80, AchievementTier.GOLD),
                GameAchievement("botw_beasts", "Champions' Ballad", "Free all four Divine Beasts across Hyrule.", 60, AchievementTier.SILVER),
                GameAchievement("botw_korok", "Hestu's Gift", "Locate all 900 hidden Korok Seeds.", 150, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "switch_odyssey",
            title = "Super Mario Odyssey",
            consoleId = "switch",
            consoleName = "Nintendo Switch",
            mediaType = MediaType.CARTRIDGE,
            releaseDate = "2017-10-27",
            description = "Team up with Cappy aboard the Odyssey airship to capture creatures, collect Power Moons, and tour globe-trotting kingdoms.",
            spineColorHex = "#E60012",
            coverPrimaryHex = "#DC2626",
            coverAccentHex = "#FACC15",
            steamRatingPercent = -1,
            metacriticScore = 97,
            openCriticScore = 97,
            achievements = listOf(
                GameAchievement("smo_darker", "Darker Side", "Clear the gauntlet atop the Darker Side of the Moon.", 90, AchievementTier.GOLD),
                GameAchievement("smo_999", "999 Power Moons", "Collect 880 unique Power Moons and top off the Odyssey.", 150, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "switch_totk",
            title = "The Legend of Zelda: Tears of the Kingdom",
            consoleId = "switch",
            consoleName = "Nintendo Switch",
            mediaType = MediaType.CARTRIDGE,
            releaseDate = "2023-05-12",
            description = "Soar above Hyrule's Sky Islands and descend into the shadowy Depths while fusing Zonai devices and Ultrahand contraptions.",
            spineColorHex = "#E60012",
            coverPrimaryHex = "#064E3B",
            coverAccentHex = "#34D399",
            steamRatingPercent = -1,
            metacriticScore = 96,
            openCriticScore = 96,
            achievements = listOf(
                GameAchievement("totk_lightroots", "Illuminator", "Activate all 120 Lightroots beneath Hyrule's Depths.", 80, AchievementTier.GOLD),
                GameAchievement("totk_demon", "Demon King Vanquished", "Defeat Ganondorf beneath Hyrule Castle.", 120, AchievementTier.PLATINUM)
            )
        ),

        // --- PLAYSTATION 5 (2020) ---
        CatalogGame(
            catalogId = "ps5_elden_ring",
            title = "Elden Ring",
            consoleId = "ps5",
            consoleName = "PlayStation 5",
            mediaType = MediaType.DISC,
            releaseDate = "2022-02-25",
            description = "Rise, Tarnished, and be guided by grace to brandish the power of the Elden Ring and become an Elden Lord in the Lands Between.",
            spineColorHex = "#1E3A8A",
            coverPrimaryHex = "#1C1917",
            coverAccentHex = "#EAB308",
            steamRatingPercent = 92,
            metacriticScore = 96,
            openCriticScore = 95,
            steamAppId = 1245620,
            achievements = listOf(
                GameAchievement("er_malenia", "Malenia, Blade of Miquella", "Defeat Shardbearer Malenia at the Haligtree.", 90, AchievementTier.GOLD),
                GameAchievement("er_radahn", "Starscourge Radahn", "Defeat General Radahn at the Caelid Festival.", 50, AchievementTier.SILVER),
                GameAchievement("er_plat", "Elden Ring", "Earn all trophies across the Lands Between.", 150, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "ps5_astro_bot",
            title = "Astro Bot",
            consoleId = "ps5",
            consoleName = "PlayStation 5",
            mediaType = MediaType.DISC,
            releaseDate = "2024-09-06",
            description = "Blast off across over 50 vibrant planets in a joyful 3D platformer packed with DualSense physics and PlayStation VIP Bots.",
            spineColorHex = "#2563EB",
            coverPrimaryHex = "#F8FAFC",
            coverAccentHex = "#38BDF8",
            steamRatingPercent = -1,
            metacriticScore = 94,
            openCriticScore = 95,
            achievements = listOf(
                GameAchievement("astro_300", "Full Crew", "Rescue all 300+ Bots across the galaxies.", 80, AchievementTier.GOLD),
                GameAchievement("astro_plat", "Star of the Show", "Complete the Grand Master Challenge and earn all trophies.", 150, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "ps5_spiderman2",
            title = "Marvel's Spider-Man 2",
            consoleId = "ps5",
            consoleName = "PlayStation 5",
            mediaType = MediaType.DISC,
            releaseDate = "2023-10-20",
            description = "Peter Parker and Miles Morales swing across an expanded New York with Web Wings to face Kraven the Hunter and Venom.",
            spineColorHex = "#1D4ED8",
            coverPrimaryHex = "#DC2626",
            coverAccentHex = "#18181B",
            steamRatingPercent = 80,
            metacriticScore = 90,
            openCriticScore = 90,
            steamAppId = 2651280,
            achievements = listOf(
                GameAchievement("sm2_heal", "Heal the World", "Finish the main story against Venom.", 70, AchievementTier.GOLD),
                GameAchievement("sm2_dedicated", "Dedicated", "Unlock every trophy in Marvel's Spider-Man 2.", 140, AchievementTier.PLATINUM)
            )
        ),

        // --- XBOX SERIES X|S (2020) ---
        CatalogGame(
            catalogId = "xsx_fh5",
            title = "Forza Horizon 5",
            consoleId = "xboxseries",
            consoleName = "Xbox Series X|S",
            mediaType = MediaType.DISC,
            releaseDate = "2021-11-09",
            description = "Lead breathtaking expeditions across vibrant, ever-evolving open-world landscapes of Mexico in hundreds of the world's greatest cars.",
            spineColorHex = "#14532D",
            coverPrimaryHex = "#EA580C",
            coverAccentHex = "#FACC15",
            steamRatingPercent = 88,
            metacriticScore = 92,
            openCriticScore = 92,
            steamAppId = 1551360,
            achievements = listOf(
                GameAchievement("fh5_hof", "Hall of Fame", "Reach the Horizon Hall of Fame.", 60, AchievementTier.GOLD),
                GameAchievement("fh5_roads", "I Have the High Ground", "Discover all 578 roads across Mexico.", 80, AchievementTier.ACHIEVEMENT)
            )
        ),
        CatalogGame(
            catalogId = "xsx_hifi_rush",
            title = "Hi-Fi RUSH",
            consoleId = "xboxseries",
            consoleName = "Xbox Series X|S",
            mediaType = MediaType.DISC,
            releaseDate = "2023-01-25",
            description = "Wannabe rockstar Chai and his ragtag crew rebel against an evil robotics megacorp in a world where every attack locks to the beat.",
            spineColorHex = "#15803D",
            coverPrimaryHex = "#F97316",
            coverAccentHex = "#38BDF8",
            steamRatingPercent = 97,
            metacriticScore = 89,
            openCriticScore = 90,
            steamAppId = 1817230,
            achievements = listOf(
                GameAchievement("hifi_rhythm", "Rhythm Master", "Clear every stage on Rhythm Master with an S rank.", 120, AchievementTier.PLATINUM)
            )
        ),

        // --- STEAM / STEAM DECK (2022) ---
        CatalogGame(
            catalogId = "steam_hades",
            title = "Hades",
            consoleId = "steamdeck",
            consoleName = "Steam / Steam Deck",
            mediaType = MediaType.DIGITAL,
            releaseDate = "2020-09-17",
            description = "Defy the god of the dead as Zagreus, wielding Olympian boons and mythic weapons to hack and slash out of the Underworld.",
            spineColorHex = "#1B2838",
            coverPrimaryHex = "#7F1D1D",
            coverAccentHex = "#F97316",
            steamRatingPercent = 98,
            metacriticScore = 93,
            openCriticScore = 94,
            steamAppId = 1145360,
            achievements = listOf(
                GameAchievement("hades_escape", "Is There No Escape?", "Clear your first successful Underworld escape.", 40, AchievementTier.SILVER),
                GameAchievement("hades_epilogue", "Family Reunion", "Complete the Olympian epilogue quest.", 90, AchievementTier.GOLD),
                GameAchievement("hades_skelly", "Skelly's Last Lamentations", "Clear a 32-Heat run and unveil all three prizes.", 120, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "steam_balatro",
            title = "Balatro",
            consoleId = "steamdeck",
            consoleName = "Steam / Steam Deck",
            mediaType = MediaType.DIGITAL,
            releaseDate = "2024-02-20",
            description = "Combine illegal poker hands with game-changing Jokers to trigger outrageous synergies and defeat escalating Boss Blinds.",
            spineColorHex = "#0F172A",
            coverPrimaryHex = "#DC2626",
            coverAccentHex = "#38BDF8",
            steamRatingPercent = 98,
            metacriticScore = 90,
            openCriticScore = 92,
            steamAppId = 2379780,
            achievements = listOf(
                GameAchievement("balatro_ante8", "Ante Up", "Win a run on Gold Stake.", 80, AchievementTier.GOLD),
                GameAchievement("balatro_cplus", "Completionist++", "Earn a Gold Sticker on all 150 Jokers.", 150, AchievementTier.PLATINUM)
            )
        ),
        CatalogGame(
            catalogId = "steam_hollow_knight",
            title = "Hollow Knight",
            consoleId = "steamdeck",
            consoleName = "Steam / Steam Deck",
            mediaType = MediaType.DIGITAL,
            releaseDate = "2017-02-24",
            description = "Forge your own path through the ruined insect kingdom of Hallownest, battling tainted beasts and ancient gods.",
            spineColorHex = "#0F172A",
            coverPrimaryHex = "#1E293B",
            coverAccentHex = "#E2E8F0",
            steamRatingPercent = 97,
            metacriticScore = 90,
            openCriticScore = 90,
            steamAppId = 367520,
            achievements = listOf(
                GameAchievement("hk_112", "Pure Completion", "Achieve 112% completion and finish the game.", 100, AchievementTier.GOLD),
                GameAchievement("hk_p5", "Embrace the Void", "Ascend the Pantheon of Hallownest.", 150, AchievementTier.PLATINUM)
            )
        )
    )

    fun gamesForConsole(consoleId: String): List<CatalogGame> =
        games.filter { it.consoleId == consoleId }

    fun findByCatalogId(catalogId: String): CatalogGame? =
        games.firstOrNull { it.catalogId == catalogId }

    fun searchLocal(query: String, consoleFilter: String? = null): List<CatalogGame> {
        val q = query.trim().lowercase()
        return games.filter { game ->
            val matchesConsole = consoleFilter == null || game.consoleId == consoleFilter
            val matchesQuery = q.isEmpty() ||
                game.title.lowercase().contains(q) ||
                game.consoleName.lowercase().contains(q) ||
                game.description.lowercase().contains(q)
            matchesConsole && matchesQuery
        }
    }
}

package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.ViewWeek
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.auth.signOut
import com.example.data.ConsoleCatalog
import com.example.data.GameEncyclopedia
import com.example.model.CatalogGame
import com.example.model.ConsolePlatform
import com.example.model.UserGameEntry
import com.example.ui.CollectionViewModel
import com.example.ui.MainBrowseMode
import com.example.ui.ShelfDisplayStyle
import com.example.ui.ShelfSortOption
import com.example.ui.UiState
import com.example.ui.components.ConsoleLogoCard
import com.example.ui.components.GameCaseThumbnail3D
import com.example.ui.components.GameSpine3D
import com.example.ui.components.parseHexColor
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LiquidGlassButton
import com.example.ui.theme.LiquidGlassChip
import com.example.ui.theme.LiquidGlassContainer
import com.example.ui.theme.LiquidGlassIconButton
import com.example.ui.theme.LocalLiquidGlassPalette
import com.example.ui.theme.MetacriticGreen
import com.example.ui.theme.OpenCriticOrange
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SteamBlue
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@Composable
fun CollectionHomeScreen(
    viewModel: CollectionViewModel,
    userDisplayName: String,
    themeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit
) {
    val gamesState by viewModel.userGamesState.collectAsStateWithLifecycle()
    val browseMode by viewModel.browseMode.collectAsStateWithLifecycle()
    val shelfStyle by viewModel.shelfStyle.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val selectedConsoleIndex by viewModel.selectedConsoleIndex.collectAsStateWithLifecycle()
    val selectedOwnedGameId by viewModel.selectedOwnedGameId.collectAsStateWithLifecycle()
    val previewCatalogGame by viewModel.previewCatalogGame.collectAsStateWithLifecycle()
    val customAchievements by viewModel.selectedGameCustomAchievements.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val onlineSearchResults by viewModel.onlineSearchResults.collectAsStateWithLifecycle()
    val isSearchingOnline by viewModel.isSearchingOnline.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()

    var showAddSheet by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionMessage()
        }
    }

    val ownedGames = (gamesState as? UiState.Success)?.data ?: emptyList()

    // Full-screen 3D Case Studio if a game is selected
    val selectedOwnedEntry = ownedGames.firstOrNull { it.id == selectedOwnedGameId }
    if (selectedOwnedEntry != null || previewCatalogGame != null) {
        GameDetailStudioScreen(
            ownedEntry = selectedOwnedEntry,
            previewCatalogGame = previewCatalogGame,
            customAchievements = customAchievements,
            onBack = { viewModel.closeGameDetail() },
            onAddCatalogPreviewToShelf = { catGame ->
                viewModel.addGameToShelf(catGame, openAfterAdd = true)
            },
            onToggleCatalogAchievement = { entry, achId, total ->
                viewModel.toggleCatalogAchievement(entry, achId, total)
            },
            onToggleCustomAchievement = { gameId, ach ->
                viewModel.toggleCustomAchievement(gameId, ach)
            },
            onAddCustomAchievement = { gameId, t, d, p, tier ->
                viewModel.addCustomAchievement(gameId, t, d, p, tier)
            },
            onUpdateCopyDetails = { gameId, status, cond, notes ->
                viewModel.updateCopyDetails(gameId, status, cond, notes)
            },
            onRemoveFromShelf = { gameId ->
                viewModel.removeGameFromShelf(gameId)
            }
        )
        return
    }

    val glass = LocalLiquidGlassPalette.current
    val activeConsole = ConsoleCatalog.consoles[selectedConsoleIndex]
    val activeConsoleAccent = parseHexColor(activeConsole.accentColorHex)

    val bgBrush = if (glass.isOled) {
        Brush.verticalGradient(listOf(Color.Black, Color.Black))
    } else {
        Brush.radialGradient(
            colors = listOf(
                activeConsoleAccent.copy(alpha = if (glass.isDark) 0.16f else 0.1f),
                MaterialTheme.colorScheme.background
            )
        )
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .background(bgBrush)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
        ) {
            // Top Liquid Glass Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Collection",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    val totalUnlocked = ownedGames.sumOf { it.unlockedAchievementIds.size }
                    Text(
                        text = "${ownedGames.size} games • $totalUnlocked trophies • $userDisplayName",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LiquidGlassIconButton(
                        onClick = { showThemeDialog = true },
                        size = 44.dp,
                        modifier = Modifier.testTag("theme_mode_button")
                    ) {
                        val icon = when (themeMode) {
                            AppThemeMode.LIGHT -> Icons.Rounded.LightMode
                            AppThemeMode.DARK -> Icons.Rounded.DarkMode
                            AppThemeMode.OLED_BLACK -> Icons.Rounded.Contrast
                        }
                        Icon(icon, contentDescription = "Theme mode: ${themeMode.label}", modifier = Modifier.size(20.dp))
                    }

                    LiquidGlassIconButton(
                        onClick = { showSignOutDialog = true },
                        size = 44.dp,
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Sign out",
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    LiquidGlassIconButton(
                        onClick = { showAddSheet = true },
                        tintColor = ElectricCobalt,
                        contentColor = Color.White,
                        size = 44.dp,
                        modifier = Modifier.testTag("add_game_fab")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add game", modifier = Modifier.size(22.dp))
                    }
                }
            }

            // Main Content Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (gamesState) {
                    is UiState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = ElectricCyan)
                        }
                    }

                    is UiState.Error -> {
                        val err = (gamesState as UiState.Error).message
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            LiquidGlassContainer(shape = RoundedCornerShape(24.dp)) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("Cloud Sync Issue", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = err,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    is UiState.Success -> {
                        AnimatedContent(
                            targetState = browseMode,
                            label = "browse_mode_transition"
                        ) { mode ->
                            when (mode) {
                                MainBrowseMode.CONSOLES -> ConsolesCarouselScreen(
                                    ownedGames = ownedGames,
                                    selectedConsoleIndex = selectedConsoleIndex,
                                    onConsoleSelected = viewModel::setSelectedConsoleIndex,
                                    onOpenOwnedGame = viewModel::openOwnedGameDetail,
                                    onOpenCatalogGame = viewModel::openCatalogGamePreview,
                                    onQuickAddCatalogGame = { cat -> viewModel.addGameToShelf(cat) }
                                )

                                MainBrowseMode.SHELF -> BigShelfScreen(
                                    ownedGames = ownedGames,
                                    shelfStyle = shelfStyle,
                                    sortOption = sortOption,
                                    onToggleShelfStyle = viewModel::toggleShelfStyle,
                                    onSortChange = viewModel::setSortOption,
                                    onOpenOwnedGame = viewModel::openOwnedGameDetail,
                                    onLoadStarterPack = viewModel::addStarterShelfPack,
                                    onOpenAddSheet = { showAddSheet = true }
                                )
                            }
                        }
                    }
                }

                // Floating Liquid Glass Bottom Mode Switcher (Consoles | 3D Shelf)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 14.dp)
                ) {
                    LiquidGlassContainer(
                        shape = RoundedCornerShape(50),
                        elevation = 14.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LiquidGlassChip(
                                selected = browseMode == MainBrowseMode.CONSOLES,
                                onClick = { viewModel.setBrowseMode(MainBrowseMode.CONSOLES) },
                                accentColor = ElectricCobalt,
                                modifier = Modifier.testTag("nav_consoles_tab")
                            ) {
                                Icon(Icons.Rounded.SportsEsports, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("Consoles")
                            }
                            LiquidGlassChip(
                                selected = browseMode == MainBrowseMode.SHELF,
                                onClick = { viewModel.setBrowseMode(MainBrowseMode.SHELF) },
                                accentColor = ElectricCyan,
                                modifier = Modifier.testTag("nav_shelf_tab")
                            ) {
                                Icon(Icons.Rounded.ViewWeek, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("3D Shelf (${ownedGames.size})")
                            }
                        }
                    }
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 82.dp, start = 16.dp, end = 16.dp)
                )
            }
        }
    }

    if (showAddSheet) {
        AddGameSheet(
            initialConsoleId = activeConsole.id,
            searchQuery = searchQuery,
            onlineResults = onlineSearchResults,
            isSearchingOnline = isSearchingOnline,
            ownedCatalogIds = ownedGames.map { it.catalogId }.toSet(),
            onSearchQueryChange = viewModel::updateSearchQuery,
            onAddGame = { game, status, cond ->
                viewModel.addGameToShelf(game, status, cond)
            },
            onDismiss = { showAddSheet = false }
        )
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            icon = { Icon(Icons.Rounded.Palette, contentDescription = null) },
            title = { Text("Appearance Mode") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Choose Light, Dark, or pure #000000 OLED Black.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AppThemeMode.entries.forEach { mode ->
                        val icon = when (mode) {
                            AppThemeMode.LIGHT -> Icons.Rounded.LightMode
                            AppThemeMode.DARK -> Icons.Rounded.DarkMode
                            AppThemeMode.OLED_BLACK -> Icons.Rounded.Contrast
                        }
                        LiquidGlassButton(
                            onClick = {
                                onThemeModeChange(mode)
                                showThemeDialog = false
                            },
                            tintColor = if (themeMode == mode) ElectricCobalt else null,
                            contentColor = if (themeMode == mode) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("theme_option_${mode.name.lowercase()}")
                        ) {
                            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(
                                when (mode) {
                                    AppThemeMode.LIGHT -> "Light Mode"
                                    AppThemeMode.DARK -> "Dark Mode"
                                    AppThemeMode.OLED_BLACK -> "OLED Black Mode"
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) { Text("Done") }
            }
        )
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("Sign Out") },
            text = { Text("Signed in as $userDisplayName. Your shelf and achievements remain safely synced in the cloud.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        signOut(credentialManager, scope)
                    }
                ) {
                    Text("Sign Out")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ConsolesCarouselScreen(
    ownedGames: List<UserGameEntry>,
    selectedConsoleIndex: Int,
    onConsoleSelected: (Int) -> Unit,
    onOpenOwnedGame: (String) -> Unit,
    onOpenCatalogGame: (CatalogGame) -> Unit,
    onQuickAddCatalogGame: (CatalogGame) -> Unit
) {
    val consoles = ConsoleCatalog.consoles
    val pagerState = rememberPagerState(
        initialPage = selectedConsoleIndex,
        pageCount = { consoles.size }
    )
    val stripState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(pagerState.currentPage) {
        onConsoleSelected(pagerState.currentPage)
        stripState.animateScrollToItem((pagerState.currentPage - 1).coerceAtLeast(0))
    }

    val activeConsole = consoles[pagerState.currentPage]
    val ownedForConsole = remember(ownedGames, activeConsole.id) {
        ownedGames.filter { it.consoleId == activeConsole.id }
    }
    val catalogForConsole = remember(activeConsole.id) {
        GameEncyclopedia.gamesForConsole(activeConsole.id)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Quick Console Logo Jump Strip
        item {
            LazyRow(
                state = stripState,
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(consoles, key = { _, c -> c.id }) { index, console ->
                    val isSelected = index == pagerState.currentPage
                    val count = ownedGames.count { it.consoleId == console.id }
                    LiquidGlassChip(
                        selected = isSelected,
                        onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                        accentColor = parseHexColor(console.accentColorHex),
                        modifier = Modifier.testTag("console_chip_${console.id}")
                    ) {
                        Text(
                            text = if (count > 0) "${console.shortName} ($count)" else console.shortName,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }

        // Swipeable Console Logo Pager
        item {
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 24.dp),
                pageSpacing = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .testTag("console_logo_pager")
            ) { page ->
                val console = consoles[page]
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                val scale = (1f - pageOffset * 0.08f).coerceIn(0.9f, 1f)
                val count = ownedGames.count { it.consoleId == console.id }

                ConsoleLogoCard(
                    console = console,
                    gameCount = count,
                    isActive = page == pagerState.currentPage,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                )
            }
        }

        // Owned Games under this Console
        if (ownedForConsole.isNotEmpty()) {
            item {
                Text(
                    text = "On Your ${activeConsole.shortName} Shelf (${ownedForConsole.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                ShelfPlankRow(
                    games = ownedForConsole,
                    console = activeConsole,
                    onOpenOwnedGame = onOpenOwnedGame
                )
            }
        }

        // Discoverable Catalog Games under this Console
        item {
            Text(
                text = "${activeConsole.name} Library & Ratings",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        itemsIndexed(catalogForConsole, key = { _, g -> g.catalogId }) { _, catGame ->
            val ownedMatch = ownedForConsole.firstOrNull { it.catalogId == catGame.catalogId }
            ConsoleGameInfoRow(
                game = catGame,
                console = activeConsole,
                ownedEntry = ownedMatch,
                onInspect3D = {
                    if (ownedMatch != null) onOpenOwnedGame(ownedMatch.id)
                    else onOpenCatalogGame(catGame)
                },
                onAddToShelf = { onQuickAddCatalogGame(catGame) }
            )
        }
    }
}

@Composable
private fun ShelfPlankRow(
    games: List<UserGameEntry>,
    console: ConsolePlatform,
    onOpenOwnedGame: (String) -> Unit
) {
    val glass = LocalLiquidGlassPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            games.forEach { entry ->
                val cat = GameEncyclopedia.findByCatalogId(entry.catalogId)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GameCaseThumbnail3D(
                        title = entry.title,
                        console = console,
                        coverArtUrl = entry.coverArtUrl,
                        spineColorHex = entry.spineColorHex,
                        coverPrimaryHex = cat?.coverPrimaryHex ?: console.brandColorHex,
                        coverAccentHex = cat?.coverAccentHex ?: console.accentColorHex,
                        metacriticScore = entry.metacriticScore.toInt(),
                        onClick = { onOpenOwnedGame(entry.id) },
                        caseWidth = 106.dp
                    )
                    val totalAch = entry.totalAchievementsCount.coerceAtLeast(cat?.achievements?.size?.toLong() ?: 0L)
                    if (totalAch > 0) {
                        Text(
                            text = "${entry.unlockedAchievementIds.size}/$totalAch",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberGold
                        )
                    }
                }
            }
        }
        ShelfPlankBar(glass.shelfWoodTop, glass.shelfWoodFace, glass.shelfWoodEdge)
    }
}

@Composable
private fun ConsoleGameInfoRow(
    game: CatalogGame,
    console: ConsolePlatform,
    ownedEntry: UserGameEntry?,
    onInspect3D: () -> Unit,
    onAddToShelf: () -> Unit
) {
    LiquidGlassContainer(
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(onClick = onInspect3D)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GameCaseThumbnail3D(
                title = game.title,
                console = console,
                coverArtUrl = ownedEntry?.coverArtUrl?.ifBlank { game.coverArtUrl } ?: game.coverArtUrl,
                spineColorHex = game.spineColorHex,
                coverPrimaryHex = game.coverPrimaryHex,
                coverAccentHex = game.coverAccentHex,
                metacriticScore = game.metacriticScore,
                onClick = onInspect3D,
                caseWidth = 74.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Released ${game.releaseDate} • ${game.achievements.size} Achievements",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = game.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (game.steamRatingPercent >= 0) {
                        RatingPill("STM ${game.steamRatingPercent}%", SteamBlue)
                    }
                    if (game.metacriticScore >= 0) {
                        RatingPill("MC ${game.metacriticScore}", MetacriticGreen)
                    }
                    if (game.openCriticScore >= 0) {
                        RatingPill("OC ${game.openCriticScore}", OpenCriticOrange)
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    LiquidGlassButton(
                        onClick = onInspect3D,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(Icons.Rounded.ViewInAr, contentDescription = null, modifier = Modifier.size(15.dp))
                        Text("3D Case", style = MaterialTheme.typography.labelSmall)
                    }
                    if (ownedEntry == null) {
                        LiquidGlassButton(
                            onClick = onAddToShelf,
                            tintColor = ElectricCobalt,
                            contentColor = Color.White,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                            Text("Collect", style = MaterialTheme.typography.labelSmall)
                        }
                    } else {
                        LiquidGlassButton(
                            onClick = onInspect3D,
                            tintColor = AmberGold,
                            contentColor = Color(0xFF1F1600),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(15.dp))
                            Text(
                                "${ownedEntry.unlockedAchievementIds.size}/${game.achievements.size}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RatingPill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.2f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = color)
    }
}

@Composable
private fun BigShelfScreen(
    ownedGames: List<UserGameEntry>,
    shelfStyle: ShelfDisplayStyle,
    sortOption: ShelfSortOption,
    onToggleShelfStyle: () -> Unit,
    onSortChange: (ShelfSortOption) -> Unit,
    onOpenOwnedGame: (String) -> Unit,
    onLoadStarterPack: () -> Unit,
    onOpenAddSheet: () -> Unit
) {
    var showSortMenu by remember { mutableStateOf(false) }
    var filterConsoleId by remember { mutableStateOf<String?>(null) }
    val glass = LocalLiquidGlassPalette.current

    val filteredSorted = remember(ownedGames, filterConsoleId, sortOption) {
        val filtered = if (filterConsoleId == null) ownedGames else ownedGames.filter { it.consoleId == filterConsoleId }
        when (sortOption) {
            ShelfSortOption.RECENT -> filtered
            ShelfSortOption.TITLE -> filtered.sortedBy { it.title.lowercase() }
            ShelfSortOption.CONSOLE -> filtered.sortedWith(compareBy({ it.consoleId }, { it.title.lowercase() }))
            ShelfSortOption.METACRITIC -> filtered.sortedByDescending { it.metacriticScore }
            ShelfSortOption.RELEASE_DATE -> filtered.sortedBy { it.releaseDate }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Disc Collection-style Shelf Toolbar (3D / Spines Toggle | Sort | Console Filter)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlassButton(
                onClick = onToggleShelfStyle,
                tintColor = ElectricCobalt,
                contentColor = Color.White,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.testTag("toggle_shelf_style_button")
            ) {
                Icon(
                    imageVector = if (shelfStyle == ShelfDisplayStyle.SPINES) Icons.Rounded.ViewInAr else Icons.Rounded.ViewWeek,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (shelfStyle == ShelfDisplayStyle.SPINES) "3D Cases" else "Spines",
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Box {
                LiquidGlassButton(
                    onClick = { showSortMenu = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("sort_shelf_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(sortOption.label, style = MaterialTheme.typography.labelMedium)
                }
                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = { showSortMenu = false }
                ) {
                    ShelfSortOption.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.label) },
                            onClick = {
                                onSortChange(option)
                                showSortMenu = false
                            }
                        )
                    }
                }
            }

            // Active console chips on shelf
            val ownedConsoleIds = remember(ownedGames) { ownedGames.map { it.consoleId }.distinct() }
            if (ownedConsoleIds.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LiquidGlassChip(
                        selected = filterConsoleId == null,
                        onClick = { filterConsoleId = null }
                    ) {
                        Text("All", style = MaterialTheme.typography.labelSmall)
                    }
                    ownedConsoleIds.forEach { cid ->
                        val c = ConsoleCatalog.getById(cid)
                        LiquidGlassChip(
                            selected = filterConsoleId == cid,
                            onClick = { filterConsoleId = if (filterConsoleId == cid) null else cid },
                            accentColor = parseHexColor(c.accentColorHex)
                        ) {
                            Text(c.shortName, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        if (filteredSorted.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassContainer(
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            Icons.Rounded.ViewWeek,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "Your 3D Shelf Is Ready",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "Every case sits in its own authentic plastic shell—open them in 3D and take the discs or cartridges out.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LiquidGlassButton(
                            onClick = onLoadStarterPack,
                            tintColor = ElectricCobalt,
                            contentColor = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("load_starter_shelf_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                            Text("Load 9 Classic Games Across Consoles")
                        }
                        LiquidGlassButton(
                            onClick = onOpenAddSheet,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Text("Search & Add Your Own Games")
                        }
                    }
                }
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val perRow = if (shelfStyle == ShelfDisplayStyle.SPINES) {
                    (maxWidth / 34.dp).toInt().coerceIn(6, 16)
                } else {
                    (maxWidth / 120.dp).toInt().coerceIn(2, 6)
                }
                val rows = remember(filteredSorted, perRow) { filteredSorted.chunked(perRow) }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    itemsIndexed(rows) { _, rowGames ->
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(
                                    if (shelfStyle == ShelfDisplayStyle.SPINES) 5.dp else 14.dp
                                ),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                rowGames.forEach { entry ->
                                    val console = ConsoleCatalog.getById(entry.consoleId)
                                    val cat = GameEncyclopedia.findByCatalogId(entry.catalogId)
                                    if (shelfStyle == ShelfDisplayStyle.SPINES) {
                                        GameSpine3D(
                                            title = entry.title,
                                            console = console,
                                            spineColorHex = entry.spineColorHex,
                                            onClick = { onOpenOwnedGame(entry.id) }
                                        )
                                    } else {
                                        GameCaseThumbnail3D(
                                            title = entry.title,
                                            console = console,
                                            coverArtUrl = entry.coverArtUrl,
                                            spineColorHex = entry.spineColorHex,
                                            coverPrimaryHex = cat?.coverPrimaryHex ?: console.brandColorHex,
                                            coverAccentHex = cat?.coverAccentHex ?: console.accentColorHex,
                                            metacriticScore = entry.metacriticScore.toInt(),
                                            onClick = { onOpenOwnedGame(entry.id) },
                                            caseWidth = 96.dp
                                        )
                                    }
                                }
                            }
                            ShelfPlankBar(glass.shelfWoodTop, glass.shelfWoodFace, glass.shelfWoodEdge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShelfPlankBar(
    topColor: Color,
    faceColor: Color,
    edgeColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .shadow(8.dp, RoundedCornerShape(4.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(
                    Brush.verticalGradient(listOf(topColor, faceColor)),
                    RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .background(
                    Brush.verticalGradient(listOf(faceColor, edgeColor)),
                    RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp)
                )
        )
    }
}

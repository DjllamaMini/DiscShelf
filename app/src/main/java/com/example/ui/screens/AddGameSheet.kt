package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ConsoleCatalog
import com.example.data.GameEncyclopedia
import com.example.model.CatalogGame
import com.example.model.CopyCondition
import com.example.model.OwnershipStatus
import com.example.ui.components.GameCaseThumbnail3D
import com.example.ui.components.parseHexColor
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.LiquidGlassButton
import com.example.ui.theme.LiquidGlassChip
import com.example.ui.theme.LiquidGlassContainer
import com.example.ui.theme.LiquidGlassIconButton
import com.example.ui.theme.MetacriticGreen
import com.example.ui.theme.OpenCriticOrange
import com.example.ui.theme.SteamBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddGameSheet(
    initialConsoleId: String,
    searchQuery: String,
    onlineResults: List<CatalogGame>,
    isSearchingOnline: Boolean,
    ownedCatalogIds: Set<String>,
    onSearchQueryChange: (String, String) -> Unit,
    onAddGame: (CatalogGame, OwnershipStatus, CopyCondition) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedConsoleId by remember { mutableStateOf(initialConsoleId) }
    var showCustomForm by remember { mutableStateOf(false) }

    // Custom Game Form State
    var customTitle by remember { mutableStateOf("") }
    var customReleaseDate by remember { mutableStateOf("2024-01-01") }
    var customDescription by remember { mutableStateOf("") }
    var customSteamScore by remember { mutableStateOf("") }
    var customMetaScore by remember { mutableStateOf("") }
    var customOpenCriticScore by remember { mutableStateOf("") }

    val selectedConsole = ConsoleCatalog.getById(selectedConsoleId)
    val localMatches = remember(searchQuery, selectedConsoleId) {
        if (searchQuery.isBlank()) {
            GameEncyclopedia.gamesForConsole(selectedConsoleId)
        } else {
            GameEncyclopedia.searchLocal(searchQuery, consoleFilter = null)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (showCustomForm) "Add Custom Game" else "Search & Add Games",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Curated catalog + live Steam & Wikipedia search",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LiquidGlassIconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_add_sheet_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            // Mode Toggle: Search Catalog vs Custom Game
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidGlassChip(
                    selected = !showCustomForm,
                    onClick = { showCustomForm = false },
                    modifier = Modifier.testTag("tab_search_catalog")
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("Catalog & Online")
                }
                LiquidGlassChip(
                    selected = showCustomForm,
                    onClick = { showCustomForm = true },
                    modifier = Modifier.testTag("tab_custom_game")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("Custom Entry")
                }
            }

            // Console Platform Picker (all 23 post-1995 consoles)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(ConsoleCatalog.consoles, key = { it.id }) { console ->
                    LiquidGlassChip(
                        selected = selectedConsoleId == console.id,
                        onClick = {
                            selectedConsoleId = console.id
                            if (searchQuery.isNotBlank()) {
                                onSearchQueryChange(searchQuery, console.id)
                            }
                        },
                        accentColor = parseHexColor(console.accentColorHex)
                    ) {
                        Text(console.shortName, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            if (showCustomForm) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Adding for ${selectedConsole.name} (${selectedConsole.defaultMediaType.label})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = customTitle,
                        onValueChange = { customTitle = it },
                        label = { Text("Game Title *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_title_input")
                    )
                    OutlinedTextField(
                        value = customReleaseDate,
                        onValueChange = { customReleaseDate = it },
                        label = { Text("Release Date (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = customSteamScore,
                            onValueChange = { customSteamScore = it.filter(Char::isDigit).take(3) },
                            label = { Text("Steam %") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = customMetaScore,
                            onValueChange = { customMetaScore = it.filter(Char::isDigit).take(3) },
                            label = { Text("Metacritic") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = customOpenCriticScore,
                            onValueChange = { customOpenCriticScore = it.filter(Char::isDigit).take(3) },
                            label = { Text("OpenCritic") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = customDescription,
                        onValueChange = { customDescription = it },
                        label = { Text("Official Description") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LiquidGlassButton(
                        onClick = {
                            val titleTrim = customTitle.trim()
                            if (titleTrim.isNotEmpty()) {
                                val slug = titleTrim.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
                                val game = CatalogGame(
                                    catalogId = "custom_${selectedConsole.id}_${slug}_${System.currentTimeMillis()}".take(90),
                                    title = titleTrim,
                                    consoleId = selectedConsole.id,
                                    consoleName = selectedConsole.name,
                                    mediaType = selectedConsole.defaultMediaType,
                                    releaseDate = customReleaseDate.ifBlank { "Unknown" },
                                    description = customDescription.ifBlank {
                                        "${selectedConsole.name} physical/digital edition in collection."
                                    },
                                    spineColorHex = selectedConsole.brandColorHex,
                                    coverPrimaryHex = selectedConsole.brandColorHex,
                                    coverAccentHex = selectedConsole.accentColorHex,
                                    steamRatingPercent = customSteamScore.toIntOrNull()?.coerceIn(0, 100) ?: -1,
                                    metacriticScore = customMetaScore.toIntOrNull()?.coerceIn(0, 100) ?: -1,
                                    openCriticScore = customOpenCriticScore.toIntOrNull()?.coerceIn(0, 100) ?: -1
                                )
                                onAddGame(game, OwnershipStatus.OWNED, CopyCondition.CIB)
                                onDismiss()
                            }
                        },
                        enabled = customTitle.isNotBlank(),
                        tintColor = ElectricCobalt,
                        contentColor = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_custom_game_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Text("Create 3D Case & Add to Shelf")
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            } else {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { onSearchQueryChange(it, selectedConsoleId) },
                    placeholder = { Text("Search any game (e.g. Halo, Zelda, Silent Hill)...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (isSearchingOnline) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else if (searchQuery.isNotEmpty()) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                modifier = Modifier.clickable { onSearchQueryChange("", selectedConsoleId) }
                            )
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_games_input")
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    if (localMatches.isNotEmpty()) {
                        item {
                            Text(
                                text = if (searchQuery.isBlank()) "${selectedConsole.name} Highlights" else "Curated Matches",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        items(localMatches, key = { it.catalogId }) { game ->
                            SearchResultRow(
                                game = game,
                                alreadyOwned = game.catalogId in ownedCatalogIds,
                                onAdd = { onAddGame(game, OwnershipStatus.OWNED, CopyCondition.CIB) }
                            )
                        }
                    }

                    if (onlineResults.isNotEmpty()) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(top = 6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Public,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Live Steam & Wikipedia Discoveries (for ${selectedConsole.shortName})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        items(onlineResults, key = { it.catalogId }) { game ->
                            SearchResultRow(
                                game = game,
                                alreadyOwned = game.catalogId in ownedCatalogIds,
                                onAdd = { onAddGame(game, OwnershipStatus.OWNED, CopyCondition.CIB) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(
    game: CatalogGame,
    alreadyOwned: Boolean,
    onAdd: () -> Unit
) {
    val console = ConsoleCatalog.getById(game.consoleId)
    LiquidGlassContainer(
        shape = RoundedCornerShape(18.dp),
        elevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GameCaseThumbnail3D(
                title = game.title,
                console = console,
                coverArtUrl = game.coverArtUrl,
                spineColorHex = game.spineColorHex,
                coverPrimaryHex = game.coverPrimaryHex,
                coverAccentHex = game.coverAccentHex,
                metacriticScore = game.metacriticScore,
                onClick = onAdd,
                caseWidth = 54.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${console.name} • ${game.releaseDate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (game.steamRatingPercent >= 0) {
                        MiniScoreTag("STM ${game.steamRatingPercent}%", SteamBlue)
                    }
                    if (game.metacriticScore >= 0) {
                        MiniScoreTag("MC ${game.metacriticScore}", MetacriticGreen)
                    }
                    if (game.openCriticScore >= 0) {
                        MiniScoreTag("OC ${game.openCriticScore}", OpenCriticOrange)
                    }
                }
            }
            LiquidGlassButton(
                onClick = onAdd,
                tintColor = if (alreadyOwned) null else ElectricCobalt,
                contentColor = if (alreadyOwned) MaterialTheme.colorScheme.onSurface else Color.White,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.width(86.dp)
            ) {
                Text(
                    text = if (alreadyOwned) "+ Copy" else "Add",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun MiniScoreTag(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.2f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = color)
    }
}

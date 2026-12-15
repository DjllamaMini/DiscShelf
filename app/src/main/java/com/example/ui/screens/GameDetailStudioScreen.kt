package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ConsoleCatalog
import com.example.data.GameEncyclopedia
import com.example.model.AchievementTier
import com.example.model.CatalogGame
import com.example.model.CopyCondition
import com.example.model.CustomAchievement
import com.example.model.GameAchievement
import com.example.model.MediaType
import com.example.model.OwnershipStatus
import com.example.model.UserGameEntry
import com.example.ui.components.InteractiveCase3DViewer
import com.example.ui.components.parseHexColor
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonRose
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LiquidGlassButton
import com.example.ui.theme.LiquidGlassChip
import com.example.ui.theme.LiquidGlassContainer
import com.example.ui.theme.LiquidGlassIconButton
import com.example.ui.theme.LocalLiquidGlassPalette
import com.example.ui.theme.MetacriticGreen
import com.example.ui.theme.MetacriticRed
import com.example.ui.theme.MetacriticYellow
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.OpenCriticOrange
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SteamBlue

@Composable
fun GameDetailStudioScreen(
    ownedEntry: UserGameEntry?,
    previewCatalogGame: CatalogGame?,
    customAchievements: List<CustomAchievement>,
    onBack: () -> Unit,
    onAddCatalogPreviewToShelf: (CatalogGame) -> Unit,
    onToggleCatalogAchievement: (UserGameEntry, String, Long) -> Unit,
    onToggleCustomAchievement: (String, CustomAchievement) -> Unit,
    onAddCustomAchievement: (String, String, String, Int, AchievementTier) -> Unit,
    onUpdateCopyDetails: (String, OwnershipStatus, CopyCondition, String) -> Unit,
    onRemoveFromShelf: (String) -> Unit
) {
    BackHandler { onBack() }

    val catalogMatch = remember(ownedEntry, previewCatalogGame) {
        previewCatalogGame ?: ownedEntry?.catalogId?.let { GameEncyclopedia.findByCatalogId(it) }
    }

    val title = ownedEntry?.title ?: previewCatalogGame?.title ?: "Game Case"
    val consoleId = ownedEntry?.consoleId ?: previewCatalogGame?.consoleId ?: "ps5"
    val console = ConsoleCatalog.getById(consoleId)
    val mediaType = ownedEntry?.mediaTypeEnum() ?: previewCatalogGame?.mediaType ?: console.defaultMediaType
    val releaseDate = ownedEntry?.releaseDate ?: previewCatalogGame?.releaseDate ?: ""
    val description = ownedEntry?.description ?: previewCatalogGame?.description ?: ""
    val coverArtUrl = ownedEntry?.coverArtUrl ?: previewCatalogGame?.coverArtUrl ?: ""
    val spineColorHex = ownedEntry?.spineColorHex ?: previewCatalogGame?.spineColorHex ?: console.brandColorHex
    val steamScore = ownedEntry?.steamRatingPercent?.toInt() ?: previewCatalogGame?.steamRatingPercent ?: -1
    val metacriticScore = ownedEntry?.metacriticScore?.toInt() ?: previewCatalogGame?.metacriticScore ?: -1
    val openCriticScore = ownedEntry?.openCriticScore?.toInt() ?: previewCatalogGame?.openCriticScore ?: -1

    val catalogAchievements: List<GameAchievement> = catalogMatch?.achievements ?: emptyList()

    var isCaseOpen by remember { mutableStateOf(false) }
    var isMediaExtracted by remember { mutableStateOf(false) }
    var caseRotX by remember { mutableFloatStateOf(4f) }
    var caseRotY by remember { mutableFloatStateOf(-16f) }
    var mediaRotX by remember { mutableFloatStateOf(10f) }
    var mediaRotY by remember { mutableFloatStateOf(-12f) }

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Overview, 1 = Achievements, 2 = Copy
    var showAddAchievementDialog by remember { mutableStateOf(false) }

    val glass = LocalLiquidGlassPalette.current
    val accentColor = parseHexColor(console.accentColorHex)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .background(
                if (glass.isOled) {
                    Brush.verticalGradient(listOf(Color.Black, Color.Black))
                } else {
                    Brush.verticalGradient(
                        listOf(
                            parseHexColor(console.brandColorHex).copy(alpha = if (glass.isDark) 0.24f else 0.12f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                }
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Studio Action Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassIconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("detail_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to shelf")
                }

                LiquidGlassContainer(shape = RoundedCornerShape(50), elevation = 3.dp) {
                    Text(
                        text = "${console.name} • ${mediaType.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }

                LiquidGlassIconButton(
                    onClick = {
                        isCaseOpen = false
                        isMediaExtracted = false
                        caseRotX = 4f
                        caseRotY = -16f
                        mediaRotX = 10f
                        mediaRotY = -12f
                    },
                    modifier = Modifier.testTag("reset_3d_pose_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset 3D view")
                }
            }

            // 3D Interactive Case / Open Case / Disc & Cartridge Stage
            LiquidGlassContainer(
                shape = RoundedCornerShape(28.dp),
                tintColor = parseHexColor(console.brandColorHex),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InteractiveCase3DViewer(
                        title = title,
                        console = console,
                        mediaType = mediaType,
                        releaseDate = releaseDate,
                        description = description,
                        coverArtUrl = coverArtUrl,
                        spineColorHex = spineColorHex,
                        steamScore = steamScore,
                        metacriticScore = metacriticScore,
                        openCriticScore = openCriticScore,
                        isOpen = isCaseOpen,
                        isMediaExtracted = isMediaExtracted,
                        caseRotationX = caseRotX,
                        caseRotationY = caseRotY,
                        mediaRotationX = mediaRotX,
                        mediaRotationY = mediaRotY,
                        onCaseDrag = { dx, dy ->
                            caseRotY = (caseRotY + dx * 0.45f) % 360f
                            caseRotX = (caseRotX - dy * 0.3f).coerceIn(-35f, 35f)
                        },
                        onMediaDrag = { dx, dy ->
                            mediaRotY = (mediaRotY + dx * 0.55f) % 360f
                            mediaRotX = (mediaRotX - dy * 0.4f).coerceIn(-65f, 65f)
                        },
                        onToggleOpen = {
                            if (isCaseOpen) {
                                isMediaExtracted = false
                                isCaseOpen = false
                            } else {
                                caseRotX = 4f
                                caseRotY = -10f
                                isCaseOpen = true
                            }
                        },
                        onToggleExtractMedia = {
                            isMediaExtracted = !isMediaExtracted
                        }
                    )

                    Text(
                        text = when {
                            isMediaExtracted -> "Drag to spin ${mediaType.label.lowercase()} 360° • Flip to inspect underside/pins"
                            isCaseOpen -> "Case open • Tap the ${if (mediaType == MediaType.CARTRIDGE) "cartridge" else "disc"} or button below to take it out"
                            else -> "Drag to rotate 3D case (back cover too!) • Tap Open Case"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Liquid Glass 3D Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LiquidGlassButton(
                            onClick = {
                                if (isCaseOpen) {
                                    isMediaExtracted = false
                                    isCaseOpen = false
                                } else {
                                    caseRotX = 4f
                                    caseRotY = -10f
                                    isCaseOpen = true
                                }
                            },
                            tintColor = if (isCaseOpen) null else ElectricCobalt,
                            contentColor = if (isCaseOpen) MaterialTheme.colorScheme.onSurface else Color.White,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_close_case_button")
                        ) {
                            Icon(Icons.Rounded.DoorFront, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(if (isCaseOpen) "Close Case" else "Open Case")
                        }

                        LiquidGlassButton(
                            onClick = {
                                if (!isCaseOpen) isCaseOpen = true
                                isMediaExtracted = !isMediaExtracted
                            },
                            tintColor = if (isMediaExtracted) accentColor else ElectricCyan,
                            contentColor = Color(0xFF061326),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("take_media_out_button")
                        ) {
                            Icon(Icons.Rounded.Album, contentDescription = null, modifier = Modifier.size(18.dp))
                            val mediaNoun = if (mediaType == MediaType.CARTRIDGE) "Cartridge" else "Disc"
                            Text(if (isMediaExtracted) "Put $mediaNoun Back" else "Take $mediaNoun Out")
                        }
                    }
                }
            }

            // Title & Add-to-Shelf CTA if previewing from catalog
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Released $releaseDate",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (ownedEntry == null && previewCatalogGame != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    LiquidGlassButton(
                        onClick = { onAddCatalogPreviewToShelf(previewCatalogGame) },
                        tintColor = ElectricCobalt,
                        contentColor = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_preview_to_shelf_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Text("Add to My 3D Shelf")
                    }
                }
            }

            // Section Tabs: Overview | Achievements | Copy
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LiquidGlassChip(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    modifier = Modifier.weight(1f).testTag("detail_tab_overview")
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, modifier = Modifier.size(15.dp))
                    Text("Overview")
                }
                LiquidGlassChip(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    modifier = Modifier.weight(1f).testTag("detail_tab_achievements")
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(15.dp))
                    Text("Trophies")
                }
                if (ownedEntry != null) {
                    LiquidGlassChip(
                        selected = activeTab == 2,
                        onClick = { activeTab = 2 },
                        modifier = Modifier.weight(1f).testTag("detail_tab_copy")
                    ) {
                        Icon(Icons.Rounded.Inventory2, contentDescription = null, modifier = Modifier.size(15.dp))
                        Text("Copy")
                    }
                }
            }

            when (activeTab) {
                0 -> OverviewSection(
                    description = description,
                    steamScore = steamScore,
                    metacriticScore = metacriticScore,
                    openCriticScore = openCriticScore
                )

                1 -> AchievementsSection(
                    ownedEntry = ownedEntry,
                    catalogAchievements = catalogAchievements,
                    customAchievements = customAchievements,
                    onToggleCatalogAchievement = onToggleCatalogAchievement,
                    onToggleCustomAchievement = onToggleCustomAchievement,
                    onOpenAddAchievement = { showAddAchievementDialog = true }
                )

                2 -> if (ownedEntry != null) {
                    CopyManagementSection(
                        entry = ownedEntry,
                        onUpdateCopyDetails = onUpdateCopyDetails,
                        onRemoveFromShelf = onRemoveFromShelf
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showAddAchievementDialog && ownedEntry != null) {
        AddAchievementDialog(
            onDismiss = { showAddAchievementDialog = false },
            onSave = { achTitle, achDesc, points, tier ->
                onAddCustomAchievement(ownedEntry.id, achTitle, achDesc, points, tier)
                showAddAchievementDialog = false
            }
        )
    }
}

@Composable
private fun OverviewSection(
    description: String,
    steamScore: Int,
    metacriticScore: Int,
    openCriticScore: Int
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 3 Review Site Ratings Row: Steam, Metacritic, OpenCritic
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RatingGlassCard(
                site = "Steam",
                scoreText = if (steamScore >= 0) "$steamScore%" else "N/A",
                subtitle = if (steamScore >= 0) "Positive" else "Console Only",
                accent = SteamBlue,
                modifier = Modifier.weight(1f)
            )
            val metaColor = when {
                metacriticScore >= 75 -> MetacriticGreen
                metacriticScore >= 50 -> MetacriticYellow
                metacriticScore >= 0 -> MetacriticRed
                else -> Color.Gray
            }
            RatingGlassCard(
                site = "Metacritic",
                scoreText = if (metacriticScore >= 0) "$metacriticScore" else "N/A",
                subtitle = if (metacriticScore >= 0) "Metascore /100" else "Unrated",
                accent = metaColor,
                modifier = Modifier.weight(1f)
            )
            RatingGlassCard(
                site = "OpenCritic",
                scoreText = if (openCriticScore >= 0) "$openCriticScore" else "N/A",
                subtitle = if (openCriticScore >= 0) "Top Critic" else "Classic Era",
                accent = OpenCriticOrange,
                modifier = Modifier.weight(1f)
            )
        }

        LiquidGlassContainer(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Official Description",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = description.ifBlank { "No official synopsis provided." },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun RatingGlassCard(
    site: String,
    scoreText: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    LiquidGlassContainer(
        shape = RoundedCornerShape(20.dp),
        tintColor = accent,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = site.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = scoreText,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accent
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AchievementsSection(
    ownedEntry: UserGameEntry?,
    catalogAchievements: List<GameAchievement>,
    customAchievements: List<CustomAchievement>,
    onToggleCatalogAchievement: (UserGameEntry, String, Long) -> Unit,
    onToggleCustomAchievement: (String, CustomAchievement) -> Unit,
    onOpenAddAchievement: () -> Unit
) {
    val unlockedCatalogCount = ownedEntry?.let { entry ->
        catalogAchievements.count { it.id in entry.unlockedAchievementIds }
    } ?: 0
    val unlockedCustomCount = customAchievements.count { it.unlocked }
    val totalCount = catalogAchievements.size + customAchievements.size
    val totalUnlocked = unlockedCatalogCount + unlockedCustomCount
    val progress = if (totalCount > 0) totalUnlocked.toFloat() / totalCount.toFloat() else 0f

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LiquidGlassContainer(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Collectible Achievements",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "$totalUnlocked / $totalCount",
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberGold
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    color = AmberGold,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                )
                if (ownedEntry == null) {
                    Text(
                        text = "Add this game to your shelf to track and save unlocked achievements.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (ownedEntry != null) {
            LiquidGlassButton(
                onClick = onOpenAddAchievement,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_custom_achievement_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Text("Add Achievement / Trophy")
            }
        }

        catalogAchievements.forEach { ach ->
            val unlocked = ownedEntry != null && ach.id in ownedEntry.unlockedAchievementIds
            AchievementItemRow(
                title = ach.title,
                description = ach.description,
                points = ach.points,
                tier = ach.tier,
                unlocked = unlocked,
                enabled = ownedEntry != null,
                onClick = {
                    if (ownedEntry != null) {
                        onToggleCatalogAchievement(ownedEntry, ach.id, totalCount.toLong())
                    }
                }
            )
        }

        customAchievements.forEach { ach ->
            AchievementItemRow(
                title = ach.title,
                description = ach.description,
                points = ach.points.toInt(),
                tier = ach.tierEnum(),
                unlocked = ach.unlocked,
                enabled = ownedEntry != null,
                onClick = {
                    if (ownedEntry != null) {
                        onToggleCustomAchievement(ownedEntry.id, ach)
                    }
                }
            )
        }

        if (totalCount == 0) {
            LiquidGlassContainer(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "No preloaded achievements for this entry yet. Add achievements above to track your 100% run!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun AchievementItemRow(
    title: String,
    description: String,
    points: Int,
    tier: AchievementTier,
    unlocked: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val tierColor = when (tier) {
        AchievementTier.PLATINUM -> ElectricCyan
        AchievementTier.GOLD -> AmberGold
        AchievementTier.SILVER -> Color(0xFFCBD5E1)
        AchievementTier.BRONZE -> Color(0xFFD97706)
        AchievementTier.ACHIEVEMENT -> MintEmerald
    }

    LiquidGlassContainer(
        shape = RoundedCornerShape(18.dp),
        tintColor = if (unlocked) MintEmerald else null,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = if (unlocked) "Collected" else "Locked",
                tint = if (unlocked) MintEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(26.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = tier.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = tierColor
                )
                Text(
                    text = "${points}pts",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CopyManagementSection(
    entry: UserGameEntry,
    onUpdateCopyDetails: (String, OwnershipStatus, CopyCondition, String) -> Unit,
    onRemoveFromShelf: (String) -> Unit
) {
    var status by remember(entry.id, entry.ownershipStatus) { mutableStateOf(entry.ownershipEnum()) }
    var condition by remember(entry.id, entry.condition) { mutableStateOf(entry.conditionEnum()) }
    var notes by remember(entry.id, entry.personalNotes) { mutableStateOf(entry.personalNotes) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Ownership Status", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OwnershipStatus.entries.forEach { opt ->
                LiquidGlassChip(
                    selected = status == opt,
                    onClick = { status = opt },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(opt.label, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        Text("Physical Condition", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CopyCondition.entries.forEach { cond ->
                LiquidGlassChip(
                    selected = condition == cond,
                    onClick = { condition = cond }
                ) {
                    Text(cond.name, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it.take(500) },
            label = { Text("Personal Shelf Notes") },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LiquidGlassButton(
                onClick = { onUpdateCopyDetails(entry.id, status, condition, notes) },
                tintColor = ElectricCobalt,
                contentColor = Color.White,
                modifier = Modifier.weight(1f).testTag("save_copy_details_button")
            ) {
                Text("Save Copy Details")
            }

            LiquidGlassButton(
                onClick = { onRemoveFromShelf(entry.id) },
                tintColor = CrimsonRose,
                contentColor = Color.White,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                modifier = Modifier.testTag("remove_game_button")
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove from shelf")
            }
        }
    }
}

@Composable
private fun AddAchievementDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Int, AchievementTier) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var points by remember { mutableStateOf("25") }
    var selectedTier by remember { mutableStateOf(AchievementTier.GOLD) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Achievement") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(100) },
                    label = { Text("Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(300) },
                    label = { Text("Unlock Requirement") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = points,
                    onValueChange = { points = it.filter(Char::isDigit).take(4) },
                    label = { Text("Points / Gamerscore") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        AchievementTier.BRONZE,
                        AchievementTier.SILVER,
                        AchievementTier.GOLD,
                        AchievementTier.PLATINUM
                    ).forEach { tier ->
                        LiquidGlassChip(
                            selected = selectedTier == tier,
                            onClick = { selectedTier = tier }
                        ) {
                            Text(tier.label.take(4), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            title.trim(),
                            description.ifBlank { "Custom tracked achievement." },
                            points.toIntOrNull()?.coerceIn(0, 1000) ?: 25,
                            selectedTier
                        )
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

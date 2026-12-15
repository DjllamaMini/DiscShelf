package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.CaseStyle
import com.example.model.ConsolePlatform
import com.example.model.MediaType
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

/**
 * Returns authentic case dimensions (width, height, spineWidth) scaled for display.
 */
fun caseAspectForConsole(style: CaseStyle): Triple<Float, Float, Float> = when (style) {
    CaseStyle.JEWEL_CD -> Triple(1.0f, 1.0f, 0.11f)
    CaseStyle.SATURN_LONGBOX -> Triple(0.62f, 1.0f, 0.14f)
    CaseStyle.N64_BOX -> Triple(1.22f, 0.86f, 0.18f)
    CaseStyle.GBC_BOX, CaseStyle.GBA_BOX -> Triple(1.0f, 0.98f, 0.15f)
    CaseStyle.DS_CASE, CaseStyle.THREE_DS_CASE -> Triple(0.88f, 0.8f, 0.13f)
    CaseStyle.VITA_BLUE_CASE -> Triple(0.76f, 0.94f, 0.1f)
    CaseStyle.SWITCH_SLIM_CASE -> Triple(0.62f, 1.0f, 0.09f)
    CaseStyle.PSP_CASE -> Triple(0.62f, 1.0f, 0.11f)
    CaseStyle.PS3_BLURAY, CaseStyle.PS4_BLUE_CASE, CaseStyle.PS5_WHITE_HEADER,
    CaseStyle.XBOX_ONE_CASE, CaseStyle.XBOX_SERIES_CASE -> Triple(0.77f, 0.96f, 0.11f)
    else -> Triple(0.72f, 1.0f, 0.12f)
}

/**
 * Vertical spine representation used in the "One Big 3D Shelf" mode (inspired by Disc Collection).
 */
@Composable
fun GameSpine3D(
    title: String,
    console: ConsolePlatform,
    spineColorHex: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spineColor = parseHexColor(spineColorHex, parseHexColor(console.brandColorHex))
    val plasticColor = parseHexColor(console.casePlasticHex)
    val accent = parseHexColor(console.accentColorHex)

    val heightDp: Dp = when (console.caseStyle) {
        CaseStyle.JEWEL_CD -> 124.dp
        CaseStyle.DS_CASE, CaseStyle.THREE_DS_CASE -> 132.dp
        CaseStyle.VITA_BLUE_CASE -> 142.dp
        CaseStyle.N64_BOX -> 138.dp
        CaseStyle.GBC_BOX, CaseStyle.GBA_BOX -> 136.dp
        CaseStyle.PS3_BLURAY, CaseStyle.PS4_BLUE_CASE, CaseStyle.PS5_WHITE_HEADER,
        CaseStyle.XBOX_ONE_CASE, CaseStyle.XBOX_SERIES_CASE -> 162.dp
        CaseStyle.SWITCH_SLIM_CASE -> 166.dp
        else -> 178.dp
    }

    val widthDp: Dp = when (console.caseStyle) {
        CaseStyle.SWITCH_SLIM_CASE -> 23.dp
        CaseStyle.VITA_BLUE_CASE -> 25.dp
        CaseStyle.N64_BOX -> 34.dp
        CaseStyle.SATURN_LONGBOX -> 32.dp
        else -> 28.dp
    }

    val isLightSpine = (spineColor.red * 0.299f + spineColor.green * 0.587f + spineColor.blue * 0.114f) > 0.65f
    val textColor = if (isLightSpine) Color(0xFF0F172A) else Color.White

    Box(
        modifier = modifier
            .width(widthDp)
            .height(heightDp)
            .shadow(6.dp, RoundedCornerShape(3.dp))
            .clip(RoundedCornerShape(3.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        plasticColor.copy(alpha = 0.9f),
                        spineColor,
                        spineColor.copy(alpha = 0.88f),
                        Color.Black.copy(alpha = 0.35f)
                    )
                )
            )
            .border(0.7.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(3.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = accent),
                onClick = onClick
            )
    ) {
        // Vertical plastic gloss reflection
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(5.dp)
                .offset(x = 3.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.32f), Color.Transparent, Color.White.copy(alpha = 0.18f))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top console micro badge on spine
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accent.copy(alpha = 0.22f))
                    .padding(vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = console.shortName.take(4),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 6.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = textColor,
                    maxLines = 1
                )
            }

            // Rotated spine title
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    modifier = Modifier
                        .rotate(-90f)
                        .width(heightDp - 44.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = SpaceGroteskFontFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }

            // Bottom plastic notch accent
            Box(
                modifier = Modifier
                    .width(widthDp * 0.55f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(accent.copy(alpha = 0.75f))
            )
        }
    }
}

/**
 * 3D angled thumbnail case shown in Console Carousel and 3D Cover Shelf mode.
 */
@Composable
fun GameCaseThumbnail3D(
    title: String,
    console: ConsolePlatform,
    coverArtUrl: String,
    spineColorHex: String,
    coverPrimaryHex: String,
    coverAccentHex: String,
    metacriticScore: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    caseWidth: Dp = 132.dp
) {
    val (wRatio, hRatio, _) = caseAspectForConsole(console.caseStyle)
    val caseHeight = caseWidth * (hRatio / wRatio)
    val plasticColor = parseHexColor(console.casePlasticHex)
    val primaryColor = parseHexColor(coverPrimaryHex, parseHexColor(console.brandColorHex))
    val accentColor = parseHexColor(coverAccentHex, parseHexColor(console.accentColorHex))

    Box(
        modifier = modifier
            .width(caseWidth + 10.dp)
            .height(caseHeight)
            .graphicsLayer {
                rotationY = -14f
                rotationX = 4f
                cameraDistance = 14f * density
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = accentColor),
                onClick = onClick
            )
    ) {
        // Left 3D plastic spine edge
        Box(
            modifier = Modifier
                .width(12.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            parseHexColor(spineColorHex, primaryColor),
                            plasticColor
                        )
                    )
                )
                .border(0.8.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp))
        )

        // Front plastic cover face
        CaseFrontCoverFace(
            title = title,
            console = console,
            coverArtUrl = coverArtUrl,
            primaryColor = primaryColor,
            accentColor = accentColor,
            metacriticScore = metacriticScore,
            modifier = Modifier
                .padding(start = 10.dp)
                .fillMaxSize()
        )
    }
}

/**
 * Interactive 3D Case Studio:
 * - Drag to rotate in 3D (front, spine, back)
 * - Open Case (spring-hinged cover opens to reveal interior plastic shell, manual clip, & media tray)
 * - Take Disc / Cartridge Out (media pops out into 3D free-spin inspection!)
 */
@Composable
fun InteractiveCase3DViewer(
    title: String,
    console: ConsolePlatform,
    mediaType: MediaType,
    releaseDate: String,
    description: String,
    coverArtUrl: String,
    spineColorHex: String,
    steamScore: Int,
    metacriticScore: Int,
    openCriticScore: Int,
    isOpen: Boolean,
    isMediaExtracted: Boolean,
    caseRotationX: Float,
    caseRotationY: Float,
    mediaRotationX: Float,
    mediaRotationY: Float,
    onCaseDrag: (dx: Float, dy: Float) -> Unit,
    onMediaDrag: (dx: Float, dy: Float) -> Unit,
    onToggleOpen: () -> Unit,
    onToggleExtractMedia: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (wRatio, hRatio, _) = caseAspectForConsole(console.caseStyle)
    val baseW = 196.dp
    val baseH = (baseW * (hRatio / wRatio)).coerceIn(170.dp, 265.dp)

    val plasticColor = parseHexColor(console.casePlasticHex)
    val primaryColor = parseHexColor(spineColorHex, parseHexColor(console.brandColorHex))
    val accentColor = parseHexColor(console.accentColorHex)

    val doorAngle by animateFloatAsState(
        targetValue = if (isOpen) -148f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
        label = "case_hinge_angle"
    )
    val mediaLiftScale by animateFloatAsState(
        targetValue = if (isMediaExtracted) 1.28f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "media_lift_scale"
    )
    val mediaLiftOffsetX by animateDpAsState(
        targetValue = if (isMediaExtracted) 0.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "media_lift_x"
    )
    val caseSlideRight by animateDpAsState(
        targetValue = if (isOpen && !isMediaExtracted) 68.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessLow),
        label = "case_center_slide"
    )

    val normCaseY = ((caseRotationY % 360f) + 360f) % 360f
    val showingBackCover = !isOpen && normCaseY in 90f..270f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(300.dp),
        contentAlignment = Alignment.Center
    ) {
        // Subtle studio floor shadow
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
                .width(if (isOpen) 260.dp else 170.dp)
                .height(22.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color.Black.copy(alpha = 0.36f), Color.Transparent)
                    )
                )
        )

        // When media is taken out: show dimmed open case in background or focused 3D media front-and-center!
        Box(
            modifier = Modifier
                .offset(x = caseSlideRight)
                .graphicsLayer {
                    alpha = if (isMediaExtracted) 0.24f else 1f
                    scaleX = if (isMediaExtracted) 0.82f else 1f
                    scaleY = if (isMediaExtracted) 0.82f else 1f
                    if (!isOpen) {
                        rotationX = caseRotationX
                        rotationY = caseRotationY
                    } else {
                        rotationX = 6f
                        rotationY = -6f
                    }
                    cameraDistance = 16f * density
                }
                .pointerInput(isOpen, isMediaExtracted) {
                    if (!isOpen && !isMediaExtracted) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onCaseDrag(dragAmount.x, dragAmount.y)
                        }
                    }
                }
        ) {
            // RIGHT WING / BACK TRAY (always at center of box)
            Box(
                modifier = Modifier
                    .width(baseW)
                    .height(baseH)
                    .clip(RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp, topStart = 3.dp, bottomStart = 3.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                plasticColor.copy(alpha = 0.94f),
                                plasticColor.copy(alpha = 0.78f)
                            )
                        )
                    )
                    .border(
                        1.5.dp,
                        Color.White.copy(alpha = 0.35f),
                        RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp, topStart = 3.dp, bottomStart = 3.dp)
                    )
            ) {
                if (showingBackCover) {
                    // Flipped 180 deg: show authentic back cover!
                    CaseBackCoverFace(
                        title = title,
                        console = console,
                        releaseDate = releaseDate,
                        description = description,
                        steamScore = steamScore,
                        metacriticScore = metacriticScore,
                        openCriticScore = openCriticScore,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { rotationY = 180f }
                    )
                } else {
                    // Molded interior plastic disc/cartridge bay!
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Recessed circular tray or cartridge socket
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            if (mediaType == MediaType.CARTRIDGE || mediaType == MediaType.DIGITAL) {
                                drawRoundRect(
                                    color = Color.Black.copy(alpha = 0.25f),
                                    topLeft = Offset(size.width * 0.16f, size.height * 0.2f),
                                    size = androidx.compose.ui.geometry.Size(size.width * 0.68f, size.height * 0.6f),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx(), 12.dp.toPx())
                                )
                            } else {
                                drawCircle(
                                    color = Color.Black.copy(alpha = 0.22f),
                                    radius = size.minDimension * 0.43f
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.25f),
                                    radius = size.minDimension * 0.09f
                                )
                            }
                        }

                        if (!isMediaExtracted) {
                            PhysicalMedia3D(
                                title = title,
                                console = console,
                                mediaType = mediaType,
                                accentHex = console.accentColorHex,
                                rotationX = 0f,
                                rotationY = 0f,
                                size = (baseW * 0.8f).coerceAtMost(160.dp),
                                interactive = false,
                                modifier = Modifier.clickable(enabled = isOpen) { onToggleExtractMedia() }
                            )
                        }
                    }
                }
            }

            // LEFT HINGED FRONT COVER DOOR (opens around left spine!)
            val doorShowingInside = doorAngle < -90f
            Box(
                modifier = Modifier
                    .width(baseW)
                    .height(baseH)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        rotationY = doorAngle
                        cameraDistance = 16f * density
                    }
                    .clickable(enabled = !isMediaExtracted) { onToggleOpen() }
            ) {
                if (doorShowingInside) {
                    // Inside of front cover: translucent plastic manual clips + mini booklet!
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { rotationY = 180f }
                            .clip(RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp))
                            .background(plasticColor.copy(alpha = 0.9f))
                            .border(1.2.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp))
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Printed Manual Booklet tucked under plastic clips
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(primaryColor.copy(alpha = 0.9f), Color(0xFF0F172A))
                                    )
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                .padding(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "INSTRUCTION BOOKLET",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 8.sp
                                    ),
                                    color = accentColor
                                )
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${console.name}\n$releaseDate",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                            }
                        }
                    }
                } else if (!showingBackCover) {
                    CaseFrontCoverFace(
                        title = title,
                        console = console,
                        coverArtUrl = coverArtUrl,
                        primaryColor = primaryColor,
                        accentColor = accentColor,
                        metacriticScore = metacriticScore,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // 3D Plastic Spine Cap on the hinge edge
            if (!showingBackCover) {
                Box(
                    modifier = Modifier
                        .width(12.dp)
                        .height(baseH)
                        .offset(x = (-6).dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(plasticColor, primaryColor, plasticColor)
                            )
                        )
                )
            }
        }

        // Extracted 3D Disc / Cartridge floating in foreground!
        AnimatedVisibility(
            visible = isMediaExtracted,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            PhysicalMedia3D(
                title = title,
                console = console,
                mediaType = mediaType,
                accentHex = console.accentColorHex,
                rotationX = mediaRotationX,
                rotationY = mediaRotationY,
                size = 205.dp,
                interactive = true,
                onDragRotate = onMediaDrag,
                modifier = Modifier
                    .offset(x = mediaLiftOffsetX)
                    .graphicsLayer {
                        scaleX = mediaLiftScale
                        scaleY = mediaLiftScale
                    }
            )
        }
    }
}

@Composable
private fun CaseFrontCoverFace(
    title: String,
    console: ConsolePlatform,
    coverArtUrl: String,
    primaryColor: Color,
    accentColor: Color,
    metacriticScore: Int,
    modifier: Modifier = Modifier
) {
    val isLightCase = console.caseStyle == CaseStyle.WII_WHITE_CASE ||
        console.caseStyle == CaseStyle.THREE_DS_CASE
    val headerBg = when (console.caseStyle) {
        CaseStyle.PS5_WHITE_HEADER -> Color.White
        CaseStyle.WII_WHITE_CASE -> Color(0xFFF8FAFC)
        CaseStyle.SWITCH_SLIM_CASE -> Color(0xFFE60012)
        CaseStyle.XBOX360_CASE, CaseStyle.XBOX_GREEN_CASE -> Color(0xFF65A30D)
        CaseStyle.XBOX_ONE_CASE, CaseStyle.XBOX_SERIES_CASE -> Color(0xFF107C10)
        else -> parseHexColor(console.brandColorHex)
    }
    val headerTextColor = if (headerBg == Color.White || headerBg == Color(0xFFF8FAFC)) {
        Color(0xFF0F172A)
    } else {
        Color.White
    }

    Box(
        modifier = modifier
            .shadow(10.dp, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(
                Brush.linearGradient(
                    listOf(primaryColor, Color(0xFF0B1120))
                )
            )
            .border(1.3.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Authentic Console Header Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBg)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = console.bannerLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    ),
                    color = headerTextColor,
                    maxLines = 1
                )
                Text(
                    text = console.defaultMediaType.name,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp),
                    color = headerTextColor.copy(alpha = 0.75f)
                )
            }

            // Cover Art Body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (coverArtUrl.isNotBlank()) {
                    AsyncImage(
                        model = coverArtUrl,
                        contentDescription = "$title cover art",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Legibility gradient scrim
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                                )
                            )
                    )
                } else {
                    // Bespoke geometric cover art canvas
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    accentColor.copy(alpha = 0.5f),
                                    primaryColor.copy(alpha = 0.85f),
                                    if (isLightCase) Color(0xFF1E293B) else Color(0xFF070B14)
                                ),
                                center = Offset(size.width * 0.65f, size.height * 0.35f)
                            )
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.1f),
                            radius = size.minDimension * 0.42f,
                            center = Offset(size.width * 0.75f, size.height * 0.3f)
                        )
                    }
                }

                // Title & bottom badge
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 16.sp
                            ),
                            color = Color.White,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (metacriticScore > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.Black.copy(alpha = 0.55f))
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "MC $metacriticScore",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                    color = accentColor
                                )
                            }
                        }
                    }
                }
            }
        }

        // Plastic sleeve gloss reflection overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.24f),
                            Color.Transparent,
                            Color.Transparent,
                            Color.White.copy(alpha = 0.12f)
                        )
                    )
                )
        )
    }
}

@Composable
private fun CaseBackCoverFace(
    title: String,
    console: ConsolePlatform,
    releaseDate: String,
    description: String,
    steamScore: Int,
    metacriticScore: Int,
    openCriticScore: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF0E1422))
            .border(1.2.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = parseHexColor(console.accentColorHex),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, lineHeight = 14.sp),
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 6,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "MC: ${if (metacriticScore >= 0) metacriticScore else "--"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF4ADE80)
                    )
                    Text(
                        text = "STM: ${if (steamScore >= 0) "$steamScore%" else "--"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF38BDF8)
                    )
                    Text(
                        text = "OC: ${if (openCriticScore >= 0) openCriticScore else "--"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFB923C)
                    )
                }
                Text(
                    text = "${console.name} • $releaseDate",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                    color = Color.White.copy(alpha = 0.55f)
                )
            }
        }
    }
}

package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ConsolePlatform
import com.example.model.MediaType
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlin.math.abs

@Composable
fun PhysicalMedia3D(
    title: String,
    console: ConsolePlatform,
    mediaType: MediaType,
    accentHex: String,
    rotationX: Float,
    rotationY: Float,
    size: Dp = 180.dp,
    interactive: Boolean = false,
    onDragRotate: (dx: Float, dy: Float) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val accent = parseHexColor(accentHex, parseHexColor(console.accentColorHex))
    val brand = parseHexColor(console.brandColorHex)

    val normY = ((rotationY % 360f) + 360f) % 360f
    val showingBack = normY in 90f..270f

    val dragModifier = if (interactive) {
        Modifier.pointerInput(Unit) {
            detectDragGestures { change, dragAmount ->
                change.consume()
                onDragRotate(dragAmount.x, dragAmount.y)
            }
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(size)
            .then(dragModifier)
            .graphicsLayer {
                this.rotationX = rotationX
                this.rotationY = rotationY
                cameraDistance = 14f * density
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            when (mediaType) {
                MediaType.DISC -> drawOpticalDisc(
                    title = title,
                    console = console,
                    brand = brand,
                    accent = accent,
                    showingBack = showingBack,
                    tiltAngle = rotationY,
                    textMeasurer = textMeasurer
                )
                MediaType.UMD -> drawUmdDisc(
                    title = title,
                    console = console,
                    brand = brand,
                    accent = accent,
                    showingBack = showingBack,
                    textMeasurer = textMeasurer
                )
                MediaType.CARTRIDGE, MediaType.DIGITAL -> drawCartridge(
                    title = title,
                    console = console,
                    brand = brand,
                    accent = accent,
                    showingBack = showingBack,
                    textMeasurer = textMeasurer
                )
            }
        }
    }
}

private fun DrawScope.drawOpticalDisc(
    title: String,
    console: ConsolePlatform,
    brand: Color,
    accent: Color,
    showingBack: Boolean,
    tiltAngle: Float,
    textMeasurer: TextMeasurer
) {
    val radius = if (console.id == "gamecube") size.minDimension * 0.36f else size.minDimension * 0.47f
    val center = Offset(size.width / 2f, size.height / 2f)

    // Cast shadow
    drawCircle(
        color = Color.Black.copy(alpha = 0.28f),
        radius = radius * 1.02f,
        center = center + Offset(4.dp.toPx(), 6.dp.toPx())
    )

    if (showingBack) {
        // Data side of disc: PS1 iconic black polycarbonate vs silver holographic Blu-ray/DVD
        val isPs1Black = console.id == "ps1"
        val baseColors = if (isPs1Black) {
            listOf(Color(0xFF0A0A0D), Color(0xFF1F2430), Color(0xFF050507))
        } else {
            listOf(Color(0xFFCBD5E1), Color(0xFFF8FAFC), Color(0xFF94A3B8))
        }
        drawCircle(
            brush = Brush.sweepGradient(baseColors, center),
            radius = radius,
            center = center
        )
        // Rainbow diffraction wedge
        val sheenPhase = abs(tiltAngle % 90f)
        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0x5538BDF8),
                    Color(0x55A855F7),
                    Color(0x4434D399),
                    Color.Transparent,
                    Color(0x55F43F5E),
                    Color.Transparent
                ),
                center = center
            ),
            radius = radius * 0.96f,
            center = center,
            alpha = 0.7f + (sheenPhase / 300f)
        )
    } else {
        // Printed label top side
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(brand, brand.copy(alpha = 0.8f), accent.copy(alpha = 0.9f)),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            ),
            radius = radius,
            center = center
        )
        // Metallic silver outer ring
        drawCircle(
            color = Color.White.copy(alpha = 0.82f),
            radius = radius * 0.95f,
            center = center,
            style = Stroke(width = 2.dp.toPx())
        )
        // Specular diagonal gloss across label
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = 0.35f), Color.Transparent, Color.White.copy(alpha = 0.14f))
            ),
            radius = radius,
            center = center
        )

        // Disc Title Label
        val labelWidth = (radius * 1.45f).toInt().coerceAtLeast(40)
        val measuredTitle = textMeasurer.measure(
            text = title,
            style = TextStyle(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (radius * 0.14f).coerceIn(10f, 20f).sp,
                color = Color.White,
                textAlign = TextAlign.Center
            ),
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
            constraints = Constraints(maxWidth = labelWidth)
        )
        drawText(
            textLayoutResult = measuredTitle,
            topLeft = Offset(
                center.x - measuredTitle.size.width / 2f,
                center.y - radius * 0.62f
            )
        )

        val measuredConsole = textMeasurer.measure(
            text = console.bannerLabel,
            style = TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (radius * 0.1f).coerceIn(8f, 13f).sp,
                color = Color.White.copy(alpha = 0.88f)
            )
        )
        drawText(
            textLayoutResult = measuredConsole,
            topLeft = Offset(
                center.x - measuredConsole.size.width / 2f,
                center.y + radius * 0.42f
            )
        )
    }

    // Clear polycarbonate clamping ring + center spindle hole
    drawCircle(
        color = Color(0xFFE2E8F0).copy(alpha = 0.85f),
        radius = radius * 0.31f,
        center = center
    )
    drawCircle(
        color = Color(0xFF94A3B8),
        radius = radius * 0.25f,
        center = center,
        style = Stroke(width = 1.5.dp.toPx())
    )
    drawCircle(
        color = Color(0xFF0B101B),
        radius = radius * 0.14f,
        center = center
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.55f),
        radius = radius * 0.14f,
        center = center,
        style = Stroke(width = 1.5.dp.toPx())
    )
}

private fun DrawScope.drawUmdDisc(
    title: String,
    console: ConsolePlatform,
    brand: Color,
    accent: Color,
    showingBack: Boolean,
    textMeasurer: TextMeasurer
) {
    val w = size.width * 0.84f
    val h = size.height * 0.82f
    val left = (size.width - w) / 2f
    val top = (size.height - h) / 2f

    // UMD outer white/clear protective shell
    drawRoundRect(
        color = Color(0xFFF8FAFC),
        topLeft = Offset(left, top),
        size = Size(w, h),
        cornerRadius = CornerRadius(w * 0.45f, w * 0.45f)
    )
    drawRoundRect(
        color = Color(0xFF94A3B8),
        topLeft = Offset(left, top),
        size = Size(w, h),
        cornerRadius = CornerRadius(w * 0.45f, w * 0.45f),
        style = Stroke(width = 2.dp.toPx())
    )

    val center = Offset(size.width / 2f, size.height / 2f)
    if (showingBack) {
        // UMD open optical reading window
        drawCircle(color = Color(0xFFCBD5E1), radius = w * 0.38f, center = center)
        drawRoundRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(center.x - w * 0.12f, top + h * 0.08f),
            size = Size(w * 0.24f, h * 0.36f),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
        )
        drawCircle(color = Color(0xFF64748B), radius = w * 0.11f, center = center)
    } else {
        drawCircle(
            brush = Brush.linearGradient(listOf(brand, accent)),
            radius = w * 0.37f,
            center = center
        )
        val measured = textMeasurer.measure(
            text = title,
            style = TextStyle(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            constraints = Constraints(maxWidth = (w * 0.6f).toInt())
        )
        drawText(
            textLayoutResult = measured,
            topLeft = Offset(center.x - measured.size.width / 2f, center.y - measured.size.height / 2f)
        )
        drawCircle(color = Color(0xFFE2E8F0), radius = w * 0.09f, center = center)
    }
}

private fun DrawScope.drawCartridge(
    title: String,
    console: ConsolePlatform,
    brand: Color,
    accent: Color,
    showingBack: Boolean,
    textMeasurer: TextMeasurer
) {
    val shellColor = when (console.id) {
        "n64" -> Color(0xFF64748B)
        "gbc" -> Color(0xFF6D28D9)
        "gba" -> Color(0xFF334155)
        "ds", "switch", "vita" -> Color(0xFF1E293B)
        "3ds" -> Color(0xFFF1F5F9)
        else -> Color(0xFF0F172A)
    }

    val isLandscape = console.id == "gba" || console.id == "n64"
    val w = if (isLandscape) size.width * 0.84f else size.width * 0.64f
    val h = if (isLandscape) size.height * 0.68f else size.height * 0.84f
    val left = (size.width - w) / 2f
    val top = (size.height - h) / 2f

    // Shadow
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.28f),
        topLeft = Offset(left + 4.dp.toPx(), top + 6.dp.toPx()),
        size = Size(w, h),
        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
    )

    // Cartridge plastic body
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(shellColor.copy(alpha = 0.95f), shellColor.copy(alpha = 0.78f))
        ),
        topLeft = Offset(left, top),
        size = Size(w, h),
        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.28f),
        topLeft = Offset(left, top),
        size = Size(w, h),
        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
        style = Stroke(width = 1.8.dp.toPx())
    )

    if (showingBack) {
        // Back side: gold contact pins at bottom + recessed molded serial plate
        val pinCount = 9
        val pinsAreaW = w * 0.7f
        val pinStartX = left + (w - pinsAreaW) / 2f
        val pinY = top + h * 0.76f
        val pinH = h * 0.16f
        val pinW = (pinsAreaW / pinCount) * 0.62f

        drawRoundRect(
            color = Color(0xFF090D16),
            topLeft = Offset(pinStartX - 4.dp.toPx(), pinY - 2.dp.toPx()),
            size = Size(pinsAreaW + 8.dp.toPx(), pinH + 6.dp.toPx()),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )
        for (i in 0 until pinCount) {
            val x = pinStartX + i * (pinsAreaW / pinCount)
            drawRoundRect(
                color = Color(0xFFFACC15),
                topLeft = Offset(x, pinY),
                size = Size(pinW, pinH),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
        }
        val stamp = textMeasurer.measure(
            text = "${console.shortName}-CART\nPAT. PEND.",
            style = TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.55f),
                textAlign = TextAlign.Center
            )
        )
        drawText(
            textLayoutResult = stamp,
            topLeft = Offset(left + (w - stamp.size.width) / 2f, top + h * 0.3f)
        )
    } else {
        // Top grip ridges
        for (i in 0..2) {
            val ry = top + 8.dp.toPx() + i * 5.dp.toPx()
            drawLine(
                color = Color.Black.copy(alpha = 0.32f),
                start = Offset(left + w * 0.16f, ry),
                end = Offset(left + w * 0.84f, ry),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Front Sticker Label
        val labelTop = top + h * 0.22f
        val labelH = h * 0.62f
        val labelLeft = left + w * 0.1f
        val labelW = w * 0.8f

        drawRoundRect(
            brush = Brush.linearGradient(listOf(brand, accent)),
            topLeft = Offset(labelLeft, labelTop),
            size = Size(labelW, labelH),
            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.5f),
            topLeft = Offset(labelLeft, labelTop),
            size = Size(labelW, labelH),
            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
            style = Stroke(width = 1.2.dp.toPx())
        )

        val labelTitle = textMeasurer.measure(
            text = title,
            style = TextStyle(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            ),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            constraints = Constraints(maxWidth = (labelW - 12.dp.toPx()).toInt().coerceAtLeast(24))
        )
        drawText(
            textLayoutResult = labelTitle,
            topLeft = Offset(
                labelLeft + (labelW - labelTitle.size.width) / 2f,
                labelTop + (labelH - labelTitle.size.height) / 2f - 6.dp.toPx()
            )
        )

        val badge = textMeasurer.measure(
            text = console.shortName,
            style = TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                color = Color.White.copy(alpha = 0.9f)
            )
        )
        drawText(
            textLayoutResult = badge,
            topLeft = Offset(
                labelLeft + (labelW - badge.size.width) / 2f,
                labelTop + labelH - badge.size.height - 5.dp.toPx()
            )
        )

        // Small directional arrow notch at bottom
        val arrow = Path().apply {
            val ax = left + w / 2f
            val ay = top + h * 0.93f
            moveTo(ax - 6.dp.toPx(), ay - 5.dp.toPx())
            lineTo(ax + 6.dp.toPx(), ay - 5.dp.toPx())
            lineTo(ax, ay + 1.dp.toPx())
            close()
        }
        drawPath(arrow, color = Color.White.copy(alpha = 0.35f))
    }
}

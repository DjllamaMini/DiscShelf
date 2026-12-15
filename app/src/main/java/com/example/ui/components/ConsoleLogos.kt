package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ConsolePlatform
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalLiquidGlassPalette
import com.example.ui.theme.SpaceGroteskFontFamily

fun parseHexColor(hex: String, fallback: Color = Color(0xFF2563EB)): Color {
    return try {
        val cleaned = hex.removePrefix("#")
        val value = cleaned.toLong(16)
        when (cleaned.length) {
            6 -> Color(0xFF000000L or value)
            8 -> Color(value)
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}

@Composable
fun ConsoleLogoCard(
    console: ConsolePlatform,
    gameCount: Int,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val brand = parseHexColor(console.brandColorHex)
    val accent = parseHexColor(console.accentColorHex)
    val glass = LocalLiquidGlassPalette.current

    val bgBrush = Brush.linearGradient(
        colors = listOf(
            brand.copy(alpha = if (isActive) 0.85f else 0.48f),
            accent.copy(alpha = if (isActive) 0.35f else 0.16f)
        )
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .background(bgBrush)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ConsoleEmblemCanvas(
                console = console,
                emblemSize = 58.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = console.name,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${console.manufacturer} • ${console.releaseYear} • ${console.generation}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp
                    ),
                    color = Color.White.copy(alpha = 0.84f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.Black.copy(alpha = if (glass.isOled) 0.55f else 0.32f))
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = console.defaultMediaType.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                    Text(
                        text = "$gameCount ${if (gameCount == 1) "game" else "games"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}

@Composable
fun ConsoleEmblemCanvas(
    console: ConsolePlatform,
    emblemSize: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val accent = parseHexColor(console.accentColorHex)
    val brand = parseHexColor(console.brandColorHex)

    Box(
        modifier = modifier
            .size(emblemSize)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.Black.copy(alpha = 0.34f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            when (console.id) {
                "ps1", "ps2", "ps3", "ps4", "ps5", "psp", "vita" -> {
                    // Geometric PlayStation-inspired P + angled wave + 4 symbols hint
                    drawRoundRect(
                        color = accent.copy(alpha = 0.25f),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    // PlayStation-style vertical stem & loop
                    drawLine(
                        color = Color.White,
                        start = Offset(cx - w * 0.14f, h * 0.2f),
                        end = Offset(cx - w * 0.14f, h * 0.8f),
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawArc(
                        color = accent,
                        startAngle = -90f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(cx - w * 0.14f, h * 0.2f),
                        size = Size(w * 0.38f, h * 0.34f),
                        style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                    )
                    // Floor wave
                    drawLine(
                        color = Color.White.copy(alpha = 0.85f),
                        start = Offset(w * 0.18f, h * 0.72f),
                        end = Offset(w * 0.82f, h * 0.62f),
                        strokeWidth = 2.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                "xbox", "xbox360", "xboxone", "xboxseries" -> {
                    // Iconic glowing sphere with bold X
                    drawCircle(
                        color = accent.copy(alpha = 0.22f),
                        radius = w * 0.44f
                    )
                    drawCircle(
                        color = accent,
                        radius = w * 0.44f,
                        style = Stroke(width = 2.4.dp.toPx())
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.24f, h * 0.24f),
                        end = Offset(w * 0.76f, h * 0.76f),
                        strokeWidth = 3.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.76f, h * 0.24f),
                        end = Offset(w * 0.24f, h * 0.76f),
                        strokeWidth = 3.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                "dreamcast" -> {
                    // Iconic Dreamcast spiral swirl
                    drawArc(
                        color = accent,
                        startAngle = 0f,
                        sweepAngle = 290f,
                        useCenter = false,
                        topLeft = Offset(w * 0.14f, h * 0.14f),
                        size = Size(w * 0.72f, h * 0.72f),
                        style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color.White,
                        startAngle = 40f,
                        sweepAngle = 240f,
                        useCenter = false,
                        topLeft = Offset(w * 0.3f, h * 0.3f),
                        size = Size(w * 0.4f, h * 0.4f),
                        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                "gamecube" -> {
                    // Isometric Cube emblem
                    val p = Path().apply {
                        moveTo(cx, h * 0.12f)
                        lineTo(w * 0.85f, h * 0.32f)
                        lineTo(w * 0.85f, h * 0.72f)
                        lineTo(cx, h * 0.9f)
                        lineTo(w * 0.15f, h * 0.72f)
                        lineTo(w * 0.15f, h * 0.32f)
                        close()
                    }
                    drawPath(p, color = accent.copy(alpha = 0.28f))
                    drawPath(p, color = Color.White, style = Stroke(width = 2.4.dp.toPx()))
                    drawLine(Color.White, Offset(cx, cy), Offset(cx, h * 0.9f), strokeWidth = 2.dp.toPx())
                    drawLine(Color.White, Offset(cx, cy), Offset(w * 0.85f, h * 0.32f), strokeWidth = 2.dp.toPx())
                    drawLine(Color.White, Offset(cx, cy), Offset(w * 0.15f, h * 0.32f), strokeWidth = 2.dp.toPx())
                }

                "switch" -> {
                    // Iconic Joy-Con pair silhouette
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.14f, h * 0.16f),
                        size = Size(w * 0.3f, h * 0.68f),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                    drawCircle(
                        color = brand,
                        radius = w * 0.07f,
                        center = Offset(w * 0.29f, h * 0.36f)
                    )
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.56f, h * 0.16f),
                        size = Size(w * 0.3f, h * 0.68f),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                        style = Stroke(width = 2.8.dp.toPx())
                    )
                    drawCircle(
                        color = accent,
                        radius = w * 0.075f,
                        center = Offset(w * 0.71f, h * 0.58f)
                    )
                }

                "steamdeck" -> {
                    // Steam piston / Deck circle emblem
                    drawCircle(color = accent, radius = w * 0.38f, style = Stroke(width = 3.dp.toPx()))
                    drawCircle(color = Color.White, radius = w * 0.16f, center = Offset(cx + w * 0.1f, cy - h * 0.08f))
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.16f, h * 0.68f),
                        end = Offset(cx + w * 0.1f, cy - h * 0.08f),
                        strokeWidth = 3.4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                else -> {
                    // Crisp Nintendo / Retro Cartridge / Wii pill emblem
                    drawRoundRect(
                        color = accent.copy(alpha = 0.24f),
                        topLeft = Offset(w * 0.1f, h * 0.24f),
                        size = Size(w * 0.8f, h * 0.52f),
                        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.1f, h * 0.24f),
                        size = Size(w * 0.8f, h * 0.52f),
                        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                        style = Stroke(width = 2.2.dp.toPx())
                    )
                }
            }
        }

        // Crisp console short badge overlay for instant readability
        if (console.id !in setOf("xbox", "xbox360", "xboxone", "xboxseries", "switch", "dreamcast", "gamecube", "steamdeck")) {
            Text(
                text = console.shortName,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                color = Color.White
            )
        }
    }
}

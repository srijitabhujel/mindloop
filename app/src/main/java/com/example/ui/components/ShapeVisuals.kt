package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ShapeKind
import com.example.data.TileTone
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MindLoopColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun tileToneColor(tone: TileTone): Color {
    val c = MindLoopColors
    return when (tone) {
        TileTone.CYAN -> c.slate
        TileTone.PURPLE -> c.accent
        TileTone.AMBER -> c.sand
        TileTone.EMERALD -> c.correct
        TileTone.CORAL -> c.wrong
        TileTone.NEUTRAL -> c.textPrimary
    }
}

@Composable
fun tileToneContainer(tone: TileTone): Color {
    val c = MindLoopColors
    return when (tone) {
        TileTone.CYAN -> c.slateContainer
        TileTone.PURPLE -> c.accentContainer
        TileTone.AMBER -> c.sandContainer
        TileTone.EMERALD -> c.correctContainer
        TileTone.CORAL -> c.wrongContainer
        TileTone.NEUTRAL -> c.surfaceElevated
    }
}

/**
 * Minimal architectural MINDLOOP emblem: crisp monochrome infinity line
 * with a single muted terracotta dot inside the right loop.
 */
@Composable
fun MindLoopLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp
) {
    val c = MindLoopColors
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cy = h / 2f
        val strokeWidth = h * 0.115f

        val infinity = Path().apply {
            val steps = 90
            for (i in 0..steps) {
                val t = (i.toFloat() / steps) * (2f * PI.toFloat())
                val denom = 1f + sin(t) * sin(t)
                val x = w * 0.5f + (w * 0.42f * cos(t)) / denom
                val y = cy + (h * 0.36f * sin(t) * cos(t)) / denom
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }

        drawPath(
            path = infinity,
            color = c.textPrimary,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Single signature terracotta anchor dot
        drawCircle(
            color = c.accent,
            radius = h * 0.085f,
            center = Offset(w * 0.72f, cy)
        )
    }
}

/**
 * Quiet editorial backdrop: matte paper/obsidian ground with a delicate dot matrix
 * and one barely-there architectural hairline circle that drifts gently.
 */
@Composable
fun AnimatedLoopBackground(
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    intensity: Float = 1f
) {
    val c = MindLoopColors
    val transition = rememberInfiniteTransition(label = "bg_minimal")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 60000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bg_drift"
    )
    val angle = if (reducedMotion) 25f else drift

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(c.background)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Subtle architectural dot grid
            val spacing = 36.dp.toPx()
            val dotAlpha = (if (c.isDark) 0.075f else 0.11f) * intensity.coerceAtMost(1f)
            val dotColor = c.textSecondary.copy(alpha = dotAlpha)
            var y = spacing * 0.5f
            while (y < h) {
                var x = spacing * 0.5f
                while (x < w) {
                    drawCircle(color = dotColor, radius = 1.dp.toPx(), center = Offset(x, y))
                    x += spacing
                }
                y += spacing
            }

            // One faint sweeping hairline circle for calm spatial rhythm
            val lineAlpha = (if (c.isDark) 0.08f else 0.10f) * intensity.coerceAtMost(1f)
            val radius = w * 0.62f
            val center = Offset(w * 0.82f, h * 0.16f)
            drawCircle(
                color = c.textSecondary.copy(alpha = lineAlpha),
                radius = radius,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )

            // Tiny terracotta point tracing slowly along the hairline
            val rad = Math.toRadians(angle.toDouble())
            drawCircle(
                color = c.accent.copy(alpha = (0.55f * intensity).coerceAtMost(0.6f)),
                radius = 2.8.dp.toPx(),
                center = Offset(
                    center.x + (radius * cos(rad)).toFloat(),
                    center.y + (radius * sin(rad)).toFloat()
                )
            )
        }
    }
}

/**
 * Crisp flat geometric shape renderer for Pattern Hunter, Rule Breaker, and Memory Loop.
 */
@Composable
fun GeometricShapeIcon(
    shape: ShapeKind,
    tone: TileTone,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    badgeText: String? = null,
    filled: Boolean = true,
    overrideColor: Color? = null
) {
    val color = overrideColor ?: tileToneColor(tone)
    val c = MindLoopColors
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val pad = w * 0.12f
            val innerW = w - pad * 2f
            val innerH = h - pad * 2f
            val cx = w / 2f
            val cy = h / 2f
            val r = minOf(innerW, innerH) / 2f

            val style = if (filled) null else Stroke(width = 2.5.dp.toPx(), join = StrokeJoin.Round)

            when (shape) {
                ShapeKind.CIRCLE -> {
                    if (style == null) {
                        drawCircle(color = color, radius = r, center = Offset(cx, cy))
                    } else {
                        drawCircle(color = color, radius = r, center = Offset(cx, cy), style = style)
                    }
                }
                ShapeKind.SQUARE -> {
                    val s = r * 1.6f
                    if (style == null) {
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(cx - s / 2f, cy - s / 2f),
                            size = Size(s, s),
                            cornerRadius = CornerRadius(s * 0.18f)
                        )
                    } else {
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(cx - s / 2f, cy - s / 2f),
                            size = Size(s, s),
                            cornerRadius = CornerRadius(s * 0.18f),
                            style = style
                        )
                    }
                }
                ShapeKind.TRIANGLE -> {
                    val path = Path().apply {
                        moveTo(cx, cy - r * 0.94f)
                        lineTo(cx + r * 0.94f, cy + r * 0.78f)
                        lineTo(cx - r * 0.94f, cy + r * 0.78f)
                        close()
                    }
                    if (style == null) drawPath(path, color = color)
                    else drawPath(path, color = color, style = style)
                }
                ShapeKind.DIAMOND -> {
                    val path = Path().apply {
                        moveTo(cx, cy - r * 0.98f)
                        lineTo(cx + r * 0.86f, cy)
                        lineTo(cx, cy + r * 0.98f)
                        lineTo(cx - r * 0.86f, cy)
                        close()
                    }
                    if (style == null) drawPath(path, color = color)
                    else drawPath(path, color = color, style = style)
                }
                ShapeKind.HEXAGON -> {
                    val path = Path().apply {
                        for (i in 0 until 6) {
                            val a = Math.toRadians((60.0 * i) - 30.0)
                            val x = cx + (r * 0.94f * cos(a)).toFloat()
                            val y = cy + (r * 0.94f * sin(a)).toFloat()
                            if (i == 0) moveTo(x, y) else lineTo(x, y)
                        }
                        close()
                    }
                    if (style == null) drawPath(path, color = color)
                    else drawPath(path, color = color, style = style)
                }
                ShapeKind.STAR -> {
                    val path = Path().apply {
                        val innerR = r * 0.46f
                        for (i in 0 until 10) {
                            val rad = if (i % 2 == 0) r * 0.98f else innerR
                            val a = Math.toRadians((36.0 * i) - 90.0)
                            val x = cx + (rad * cos(a)).toFloat()
                            val y = cy + (rad * sin(a)).toFloat()
                            if (i == 0) moveTo(x, y) else lineTo(x, y)
                        }
                        close()
                    }
                    if (style == null) drawPath(path, color = color)
                    else drawPath(path, color = color, style = style)
                }
            }
        }
        if (badgeText != null) {
            Text(
                text = badgeText,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.34f).sp,
                color = if (c.isDark) Color(0xFF111113) else Color.White
            )
        }
    }
}

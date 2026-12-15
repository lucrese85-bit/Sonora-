package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.Track
import com.example.ui.theme.GlassHighlightSoft
import com.example.ui.theme.GlassHighlightStrong
import com.example.ui.theme.ObsidianBlack
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    tintColor: Color = Color.White,
    glassAlpha: Float = 0.12f,
    borderAlpha: Float = 0.28f,
    shadowElevation: Dp = 14.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            tintColor.copy(alpha = (glassAlpha * 1.25f).coerceAtMost(0.32f)),
            Color(0xFF14141D).copy(alpha = 0.80f),
            Color(0xFF0A0A0F).copy(alpha = 0.88f)
        )
    )
    val specularBorder = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = borderAlpha),
            GlassHighlightSoft,
            Color.White.copy(alpha = 0.05f),
            tintColor.copy(alpha = 0.24f)
        )
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = shadowElevation,
                shape = shape,
                ambientColor = tintColor.copy(alpha = 0.35f),
                spotColor = Color.Black.copy(alpha = 0.85f)
            )
            .clip(shape)
            .background(backgroundBrush)
            .border(width = 0.85.dp, brush = specularBorder, shape = shape),
        content = content
    )
}

@Composable
fun SpringGlassIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    containerColor: Color = Color.White.copy(alpha = 0.11f),
    borderColor: Color = GlassHighlightStrong,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.86f else 1f,
        animationSpec = spring(
            dampingRatio = 0.55f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "springButtonScale"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(containerColor)
            .border(0.75.dp, borderColor, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = Color.White),
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
fun AmbientMeshBackdrop(
    primaryColor: Color,
    secondaryColor: Color,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val animatedPrimary by animateColorAsState(
        targetValue = primaryColor,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "ambientPrimary"
    )
    val animatedSecondary by animateColorAsState(
        targetValue = secondaryColor,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "ambientSecondary"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "meshMotion")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isPlaying) 12_000 else 22_000),
            repeatMode = RepeatMode.Restart
        ),
        label = "meshPhase"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val w = size.width
        val h = size.height

        val orb1Center = Offset(
            x = w * (0.24f + 0.14f * cos(phase)),
            y = h * (0.20f + 0.08f * sin(phase * 0.8f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    animatedPrimary.copy(alpha = if (isPlaying) 0.38f else 0.24f),
                    animatedPrimary.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = orb1Center,
                radius = w * 0.85f
            ),
            radius = w * 0.85f,
            center = orb1Center
        )

        val orb2Center = Offset(
            x = w * (0.78f - 0.16f * sin(phase)),
            y = h * (0.52f + 0.12f * cos(phase * 0.7f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    animatedSecondary.copy(alpha = if (isPlaying) 0.34f else 0.20f),
                    animatedSecondary.copy(alpha = 0.06f),
                    Color.Transparent
                ),
                center = orb2Center,
                radius = w * 0.9f
            ),
            radius = w * 0.9f,
            center = orb2Center
        )

        val orb3Center = Offset(
            x = w * (0.48f + 0.10f * cos(phase * 1.3f)),
            y = h * (0.86f - 0.06f * sin(phase))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    animatedPrimary.copy(alpha = 0.18f),
                    Color.Transparent
                ),
                center = orb3Center,
                radius = w * 0.75f
            ),
            radius = w * 0.75f,
            center = orb3Center
        )
    }
}

@Composable
fun TrackArtwork(
    track: Track?,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        (track?.accentColor ?: Color(0xFFFA233B)).copy(alpha = 0.5f),
                        (track?.secondaryColor ?: Color(0xFF1B57FF)).copy(alpha = 0.5f)
                    )
                )
            )
            .border(0.6.dp, Color.White.copy(alpha = 0.18f), shape),
        contentAlignment = Alignment.Center
    ) {
        when {
            track?.artworkBitmap != null -> {
                Image(
                    bitmap = track.artworkBitmap.asImageBitmap(),
                    contentDescription = "${track.title} album art",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            track?.artworkResId != null -> {
                Image(
                    painter = painterResource(id = track.artworkResId),
                    contentDescription = "${track.title} album art",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = "Default track artwork",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun MiniSpectrumVisualizer(
    isPlaying: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    barCount: Int = 5,
    barWidth: Dp = 3.dp,
    maxHeight: Dp = 18.dp
) {
    val transition = rememberInfiniteTransition(label = "miniSpectrum")
    val animValues = List(barCount) { idx ->
        val speed = 340 + idx * 95
        transition.animateFloat(
            initialValue = 0.22f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = speed, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar_$idx"
        )
    }

    val animatedBarColor by animateColorAsState(
        targetValue = accentColor,
        animationSpec = tween(450),
        label = "barColor"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val barPx = barWidth.toPx()
        val gap = ((w - barPx * barCount) / (barCount - 1).coerceAtLeast(1)).coerceAtLeast(1.5f)
        val maxPx = maxHeight.toPx().coerceAtMost(h)

        for (i in 0 until barCount) {
            val fraction = if (isPlaying) animValues[i].value else 0.20f + (i % 2) * 0.08f
            val barHeight = (maxPx * fraction).coerceAtLeast(barPx)
            val x = i * (barPx + gap)
            val topY = (h - barHeight) / 2f
            drawRoundRect(
                color = if (i % 2 == 0) animatedBarColor else Color.White.copy(alpha = 0.92f),
                topLeft = Offset(x, topY),
                size = androidx.compose.ui.geometry.Size(barPx, barHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(barPx / 2f, barPx / 2f)
            )
        }
    }
}

fun formatTimeMs(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}

fun formatRemainingMs(positionMs: Long, durationMs: Long): String {
    val remaining = (durationMs - positionMs).coerceAtLeast(0L)
    return "-${formatTimeMs(remaining)}"
}

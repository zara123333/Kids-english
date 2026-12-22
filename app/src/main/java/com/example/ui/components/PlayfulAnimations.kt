package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ConfettiColors
import com.example.ui.theme.CoralPink
import com.example.ui.theme.GrapeJelly
import com.example.ui.theme.MintLeaf
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyYellow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Ambient pastel bubbles and sparkles drifting gently behind the sunlit storybook UI.
 */
@Composable
fun FloatingBubblesBackground(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "ambient_bubbles")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bubble_phase"
    )
    val bubbles = remember {
        listOf(
            BubbleSpec(0.12f, 0.10f, 36f, SkyBlue.copy(alpha = 0.09f), 1.0f, 0f),
            BubbleSpec(0.88f, 0.14f, 44f, SunnyYellow.copy(alpha = 0.14f), 0.8f, 1.5f),
            BubbleSpec(0.80f, 0.42f, 26f, CoralPink.copy(alpha = 0.08f), 1.2f, 2.3f),
            BubbleSpec(0.08f, 0.52f, 30f, MintLeaf.copy(alpha = 0.09f), 0.9f, 3.8f),
            BubbleSpec(0.24f, 0.82f, 40f, GrapeJelly.copy(alpha = 0.07f), 0.7f, 4.7f),
            BubbleSpec(0.92f, 0.78f, 34f, SkyBlue.copy(alpha = 0.08f), 1.1f, 5.2f)
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val density = size.minDimension / 420f
        bubbles.forEach { b ->
            val dx = sin(phase * b.speed + b.offset) * 14f * density
            val dy = cos(phase * b.speed + b.offset) * 20f * density
            drawCircle(
                color = b.color,
                radius = b.radius * density,
                center = Offset(size.width * b.xFrac + dx, size.height * b.yFrac + dy)
            )
        }
    }
}

private data class BubbleSpec(
    val xFrac: Float,
    val yFrac: Float,
    val radius: Float,
    val color: Color,
    val speed: Float,
    val offset: Float
)

/**
 * Tactile toy-block card with a crisp border, thicker bottom lip, and bouncy spring press!
 */
@Composable
fun ToyBlockCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    lipColor: Color = MaterialTheme.colorScheme.outline,
    borderColor: Color = lipColor.copy(alpha = 0.55f),
    cornerRadius: Dp = 24.dp,
    lipHeight: Dp = 5.dp,
    testTag: String? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "toy_scale"
    )
    val topOffset by animateDpAsState(
        targetValue = if (isPressed) lipHeight - 1.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "toy_press_offset"
    )
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .scale(scale)
            .let { if (testTag != null) it.testTag(testTag) else it }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .padding(bottom = lipHeight)
    ) {
        // Thick tactile bottom lip
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = lipHeight)
                .background(lipColor, shape)
        )
        // Main top face
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = topOffset)
                .background(containerColor, shape)
                .border(2.dp, borderColor, shape)
                .clip(shape),
            content = content
        )
    }
}

/**
 * Playful rainbow confetti burst overlay drawn on Canvas whenever burstKey increments > 0.
 */
@Composable
fun ConfettiBurstOverlay(
    burstKey: Int,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(1f) }
    val particles = remember(burstKey) {
        if (burstKey <= 0) emptyList()
        else {
            val rng = Random(burstKey * 9973 + 17)
            List(38) { i ->
                val angle = rng.nextFloat() * 2f * PI.toFloat()
                val speed = 180f + rng.nextFloat() * 440f
                ConfettiParticle(
                    color = ConfettiColors[i % ConfettiColors.size],
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 360f,
                    size = 9f + rng.nextFloat() * 10f,
                    rotationSpeed = (rng.nextFloat() - 0.5f) * 520f,
                    shapeType = i % 3
                )
            }
        }
    }

    LaunchedEffect(burstKey) {
        if (burstKey > 0) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing)
            )
        }
    }

    if (particles.isNotEmpty() && progress.value < 0.99f) {
        val t = progress.value
        val alpha = (1f - t).coerceIn(0f, 1f)
        Canvas(modifier = modifier.fillMaxSize()) {
            val origin = Offset(size.width * 0.5f, size.height * 0.38f)
            val gravity = 980f
            particles.forEach { p ->
                val x = origin.x + p.vx * t
                val y = origin.y + p.vy * t + 0.5f * gravity * t * t
                val angle = p.rotationSpeed * t
                val color = p.color.copy(alpha = alpha)
                rotate(degrees = angle, pivot = Offset(x, y)) {
                    when (p.shapeType) {
                        0 -> drawCircle(color = color, radius = p.size * 0.55f, center = Offset(x, y))
                        1 -> drawRect(
                            color = color,
                            topLeft = Offset(x - p.size * 0.5f, y - p.size * 0.35f),
                            size = Size(p.size, p.size * 0.7f)
                        )
                        else -> drawPath(
                            path = starPath(Offset(x, y), p.size * 0.65f),
                            color = color
                        )
                    }
                }
            }
        }
    }
}

private data class ConfettiParticle(
    val color: Color,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val rotationSpeed: Float,
    val shapeType: Int
)

private fun starPath(center: Offset, outerRadius: Float): Path {
    val path = Path()
    val innerRadius = outerRadius * 0.45f
    for (i in 0 until 10) {
        val radius = if (i % 2 == 0) outerRadius else innerRadius
        val angle = (i * 36.0 - 90.0) * PI / 180.0
        val px = center.x + (cos(angle) * radius).toFloat()
        val py = center.y + (sin(angle) * radius).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    return path
}

/**
 * Speaker button with animated pulsing soundwave ring while TTS is speaking this word.
 * Always keeps at least a 48.dp touch target for little fingers and accessibility.
 */
@Composable
fun AnimatedSpeakerButton(
    isSpeaking: Boolean,
    tint: Color,
    backgroundColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "listen_button",
    visualSize: Dp = 40.dp
) {
    val pulseTransition = rememberInfiniteTransition(label = "speaker_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.38f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .testTag(testTag)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isSpeaking) {
            Box(
                modifier = Modifier
                    .size(visualSize)
                    .scale(pulseScale)
                    .background(tint.copy(alpha = pulseAlpha), CircleShape)
            )
        }
        Box(
            modifier = Modifier
                .size(visualSize)
                .background(backgroundColor, CircleShape)
                .border(1.5.dp, tint.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.VolumeUp,
                contentDescription = stringResource(R.string.cd_listen_word),
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Gentle floating bob animation for hero/mascot emojis so the UI feels alive.
 */
@Composable
fun rememberFloatingOffset(amplitudeDp: Float = 5f, durationMs: Int = 2200): Float {
    val transition = rememberInfiniteTransition(label = "floating_bob")
    val offset by transition.animateFloat(
        initialValue = -amplitudeDp,
        targetValue = amplitudeDp,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob_offset"
    )
    return offset
}

/**
 * Gentle shake modifier triggered when wobbleKey changes (for friendly quiz retry).
 */
@Composable
fun Modifier.wobbleOnTrigger(wobbleKey: Int): Modifier {
    val offsetX = remember { Animatable(0f) }
    LaunchedEffect(wobbleKey) {
        if (wobbleKey > 0) {
            listOf(-18f, 16f, -12f, 9f, -4f, 0f).forEach { target ->
                offsetX.animateTo(target, animationSpec = tween(55))
            }
        }
    }
    return this.graphicsLayer { translationX = offsetX.value }
}

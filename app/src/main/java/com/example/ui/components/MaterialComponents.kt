package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.M3Error
import com.example.ui.theme.M3OnPrimary
import com.example.ui.theme.M3OnPrimaryContainer
import com.example.ui.theme.M3OnSurface
import com.example.ui.theme.M3OnSurfaceVariant
import com.example.ui.theme.M3OutlineVariant
import com.example.ui.theme.M3Primary
import com.example.ui.theme.M3PrimaryContainer
import com.example.ui.theme.M3PrimaryTint
import com.example.ui.theme.M3Surface
import com.example.ui.theme.M3SurfaceContainer
import com.example.ui.theme.M3SurfaceContainerHigh
import com.example.ui.theme.M3SurfaceContainerHighest
import com.example.ui.theme.M3SurfaceContainerLow
import com.example.ui.theme.activeThemeModeState
import com.example.ui.theme.isBlackThemeState
import com.example.util.AppLanguage
import com.example.util.AppThemeMode
import com.example.util.BengaliUtils
import com.example.util.LocalAppLanguage
import com.example.util.SoundAndHaptics
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.sin

/**
 * Centralized Google Material 3 Expressive Physics Spring Tokens.
 * Separates spatial motion (expressive, fluid underdamped rebound) from effects motion
 * (critically damped color & opacity transitions with zero flicker or overshoot).
 */
object M3ExpressiveMotion {
    val PressCompressionSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 1200f
    )
    val BouncyReboundSpring = spring<Float>(
        dampingRatio = 0.44f,
        stiffness = 360f
    )
    val CornerMorphSpring = spring<Float>(
        dampingRatio = 0.48f,
        stiffness = 400f
    )
    val FastSpatialSpring = spring<Float>(
        dampingRatio = 0.54f,
        stiffness = 700f
    )
    val DefaultSpatialSpring = spring<Float>(
        dampingRatio = 0.62f,
        stiffness = 420f
    )
    val ExpandSpatialSpring = spring<IntSize>(
        dampingRatio = 0.72f,
        stiffness = 400f
    )
    val DigitSlideSpring = spring<IntOffset>(
        dampingRatio = 0.78f,
        stiffness = 520f
    )
    val EffectsSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 700f
    )
    val ColorEffectsSpring = spring<Color>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 620f
    )
}

/**
 * Stable, zero-reallocation Google Material 3 Expressive Press & Shape-Morphing Physics State.
 * Reads scale and corner radius directly from Animatables without reallocating per frame,
 * keeping 60-120fps physics silky and completely free of recomposition jitter.
 */
@Stable
class M3ExpressivePressState(
    val interactionSource: MutableInteractionSource,
    private val scaleAnim: Animatable<Float, AnimationVector1D>,
    private val cornerAnim: Animatable<Float, AnimationVector1D>,
    private val pressedState: MutableState<Boolean>
) {
    val scale: Float
        get() = scaleAnim.value

    val cornerRadius: Dp
        get() = cornerAnim.value.coerceAtLeast(0f).dp

    val isPressedOrDipping: Boolean
        get() = pressedState.value
}

@Composable
fun rememberM3ExpressivePress(
    enabled: Boolean = true,
    pressedScale: Float = 0.90f,
    restingCorner: Dp = 26.dp,
    pressedCorner: Dp = 12.dp,
    enableTouchDownHaptic: Boolean = true
): M3ExpressivePressState {
    val context = LocalContext.current
    // Clamp resting corner to realistic pill radius (<= 26dp) so pill -> squircle morphing
    // begins visibly on the very first millisecond of touch rather than wasting travel in a clamped dead-zone.
    val effectiveRestingCorner = restingCorner.value.coerceAtMost(26f)
    val effectivePressedCorner = pressedCorner.value.coerceAtMost(effectiveRestingCorner)

    val interactionSource = remember { MutableInteractionSource() }
    val scaleAnim = remember { Animatable(1f) }
    val cornerAnim = remember { Animatable(effectiveRestingCorner) }
    val pressedState = remember { mutableStateOf(false) }

    val latestPressedScale by rememberUpdatedState(pressedScale)
    val latestRestingCorner by rememberUpdatedState(effectiveRestingCorner)
    val latestPressedCorner by rememberUpdatedState(effectivePressedCorner)
    val latestEnableHaptic by rememberUpdatedState(enableTouchDownHaptic)

    // Smoothly morph resting corner when dynamic state changes (e.g., Timer Start/Pause pill <-> squircle)
    LaunchedEffect(effectiveRestingCorner, enabled) {
        if (!pressedState.value) {
            if (!enabled) {
                cornerAnim.snapTo(effectiveRestingCorner)
            } else if (kotlin.math.abs(cornerAnim.value - effectiveRestingCorner) > 0.25f) {
                cornerAnim.animateTo(
                    targetValue = effectiveRestingCorner,
                    animationSpec = M3ExpressiveMotion.CornerMorphSpring
                )
            }
        }
    }

    LaunchedEffect(interactionSource, enabled) {
        if (!enabled) {
            pressedState.value = false
            scaleAnim.snapTo(1f)
            cornerAnim.snapTo(latestRestingCorner)
            return@LaunchedEffect
        }
        var activeAnimJob: Job? = null
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    if (latestEnableHaptic) {
                        SoundAndHaptics.performLightTouchDownHaptic(context)
                    }
                    pressedState.value = true
                    activeAnimJob?.cancel()
                    activeAnimJob = launch {
                        coroutineScope {
                            launch {
                                scaleAnim.animateTo(
                                    targetValue = latestPressedScale,
                                    animationSpec = M3ExpressiveMotion.PressCompressionSpring
                                )
                            }
                            launch {
                                cornerAnim.animateTo(
                                    targetValue = latestPressedCorner,
                                    animationSpec = M3ExpressiveMotion.PressCompressionSpring
                                )
                            }
                        }
                    }
                }
                is PressInteraction.Release -> {
                    activeAnimJob?.cancel()
                    activeAnimJob = launch {
                        // Guarantee a clear, tactile dip + corner morph even on ultra-quick taps
                        if (scaleAnim.value > latestPressedScale + 0.02f) {
                            coroutineScope {
                                launch {
                                    scaleAnim.animateTo(
                                        targetValue = latestPressedScale,
                                        animationSpec = tween(durationMillis = 46)
                                    )
                                }
                                launch {
                                    cornerAnim.animateTo(
                                        targetValue = latestPressedCorner,
                                        animationSpec = tween(durationMillis = 46)
                                    )
                                }
                            }
                        }
                        pressedState.value = false
                        // Silky Google Material 3 Expressive underdamped spring rebound in lockstep
                        coroutineScope {
                            launch {
                                scaleAnim.animateTo(
                                    targetValue = 1f,
                                    animationSpec = M3ExpressiveMotion.BouncyReboundSpring
                                )
                            }
                            launch {
                                cornerAnim.animateTo(
                                    targetValue = latestRestingCorner,
                                    animationSpec = M3ExpressiveMotion.CornerMorphSpring
                                )
                            }
                        }
                    }
                }
                is PressInteraction.Cancel -> {
                    pressedState.value = false
                    activeAnimJob?.cancel()
                    activeAnimJob = launch {
                        coroutineScope {
                            launch {
                                scaleAnim.animateTo(
                                    targetValue = 1f,
                                    animationSpec = M3ExpressiveMotion.DefaultSpatialSpring
                                )
                            }
                            launch {
                                cornerAnim.animateTo(
                                    targetValue = latestRestingCorner,
                                    animationSpec = M3ExpressiveMotion.DefaultSpatialSpring
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    return remember(interactionSource) {
        M3ExpressivePressState(
            interactionSource = interactionSource,
            scaleAnim = scaleAnim,
            cornerAnim = cornerAnim,
            pressedState = pressedState
        )
    }
}

/**
 * Reusable Material 3 Expressive Surface Button with spring physics, corner morphing,
 * optional pressed container tint, and two-stage hardware haptics + mechanical click sound.
 */
@Composable
fun M3ExpressiveSurfaceButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    restingCorner: Dp = 26.dp,
    pressedCorner: Dp = 12.dp,
    pressedScale: Float = 0.90f,
    containerColor: Color = M3SurfaceContainerLow,
    pressedContainerColor: Color = containerColor,
    contentColor: Color = M3OnSurface,
    border: BorderStroke? = null,
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val pressState = rememberM3ExpressivePress(
        enabled = enabled,
        pressedScale = pressedScale,
        restingCorner = restingCorner,
        pressedCorner = pressedCorner
    )
    val animatedBg by animateColorAsState(
        targetValue = if (pressState.isPressedOrDipping && enabled) pressedContainerColor else containerColor,
        animationSpec = M3ExpressiveMotion.ColorEffectsSpring,
        label = "m3ExpressiveSurfaceBg"
    )

    Surface(
        onClick = {
            SoundAndHaptics.performMechanicalClick(context)
            onClick()
        },
        enabled = enabled,
        interactionSource = pressState.interactionSource,
        shape = RoundedCornerShape(pressState.cornerRadius),
        color = animatedBg,
        contentColor = contentColor,
        border = border,
        tonalElevation = tonalElevation,
        shadowElevation = shadowElevation,
        modifier = modifier.graphicsLayer {
            scaleX = pressState.scale
            scaleY = pressState.scale
        },
        content = content
    )
}

/**
 * Reusable Material 3 Expressive IconButton with spring bounce and mechanical haptics.
 */
@Composable
fun M3ExpressiveIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    pressedScale: Float = 0.86f,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val pressState = rememberM3ExpressivePress(
        enabled = enabled,
        pressedScale = pressedScale,
        restingCorner = 50.dp,
        pressedCorner = 16.dp
    )
    IconButton(
        onClick = {
            SoundAndHaptics.performMechanicalClick(context)
            onClick()
        },
        enabled = enabled,
        interactionSource = pressState.interactionSource,
        modifier = modifier.graphicsLayer {
            scaleX = pressState.scale
            scaleY = pressState.scale
        },
        content = content
    )
}

/**
 * Authentic Google Clock Material 3 Live Vector Emblem.
 * Draws the signature Google Blue bezel, soft Sky Blue dial face, 12 hour markers,
 * deep navy hour hand, royal blue minute hand, and coral-red second hand.
 */
@Composable
fun GoogleClockBrandIcon(
    modifier: Modifier = Modifier.size(38.dp),
    liveTimeMillis: Long? = null
) {
    val cal = remember(liveTimeMillis) {
        if (liveTimeMillis != null) {
            Calendar.getInstance().apply { timeInMillis = liveTimeMillis }
        } else null
    }

    val hourAngleDeg = if (cal != null) {
        val h = cal.get(Calendar.HOUR)
        val m = cal.get(Calendar.MINUTE)
        (h * 30f) + (m * 0.5f) - 90f
    } else {
        -145f // Iconic 10:10 Google Clock angle
    }

    val minuteAngleDeg = if (cal != null) {
        val m = cal.get(Calendar.MINUTE)
        val s = cal.get(Calendar.SECOND)
        (m * 6f) + (s * 0.1f) - 90f
    } else {
        -32f // Iconic 10:10 Google Clock angle
    }

    val secondAngleDeg = if (cal != null) {
        val s = cal.get(Calendar.SECOND)
        (s * 6f) - 90f
    } else {
        110f
    }

    val isMono = activeThemeModeState == AppThemeMode.MONOCHROME
    val bezelColor = if (isMono) Color(0xFF141416) else Color(0xFF1A73E8)
    val faceColor = if (isMono) Color(0xFFF4F5F7) else Color(0xFFE8F0FE)
    val cardinalDotColor = if (isMono) Color(0xFF141416) else Color(0xFF1A73E8)
    val minorDotColor = if (isMono) Color(0xFF9AA0A6) else Color(0xFF8AB4F8)
    val hourHandColor = if (isMono) Color(0xFF111113) else Color(0xFF041E49)
    val minuteHandColor = if (isMono) Color(0xFF3C4043) else Color(0xFF1A73E8)
    val secondHandColor = if (isMono) Color(0xFF5F6368) else Color(0xFFEA4335)
    val pivotCapColor = if (isMono) Color(0xFF141416) else Color(0xFFEA4335)

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outerR = size.minDimension / 2f

        // 1. Outer Bezel
        drawCircle(
            color = bezelColor,
            radius = outerR,
            center = Offset(cx, cy)
        )

        // 2. Dial Face
        val innerR = outerR * 0.78f
        drawCircle(
            color = faceColor,
            radius = innerR,
            center = Offset(cx, cy)
        )

        // 3. Subtle 12 Hour Dots
        val dotOrbit = innerR * 0.82f
        for (i in 0 until 12) {
            val rad = Math.toRadians((i * 30.0) - 90.0)
            val dx = cx + (dotOrbit * cos(rad)).toFloat()
            val dy = cy + (dotOrbit * sin(rad)).toFloat()
            val isCardinal = i % 3 == 0
            drawCircle(
                color = if (isCardinal) cardinalDotColor else minorDotColor,
                radius = if (isCardinal) outerR * 0.045f else outerR * 0.028f,
                center = Offset(dx, dy)
            )
        }

        // 4. Hour Hand
        val hourRad = Math.toRadians(hourAngleDeg.toDouble())
        val hourLen = innerR * 0.50f
        drawLine(
            color = hourHandColor,
            start = Offset(cx, cy),
            end = Offset(
                cx + (hourLen * cos(hourRad)).toFloat(),
                cy + (hourLen * sin(hourRad)).toFloat()
            ),
            strokeWidth = outerR * 0.13f,
            cap = StrokeCap.Round
        )

        // 5. Minute Hand
        val minRad = Math.toRadians(minuteAngleDeg.toDouble())
        val minLen = innerR * 0.70f
        drawLine(
            color = minuteHandColor,
            start = Offset(cx, cy),
            end = Offset(
                cx + (minLen * cos(minRad)).toFloat(),
                cy + (minLen * sin(minRad)).toFloat()
            ),
            strokeWidth = outerR * 0.11f,
            cap = StrokeCap.Round
        )

        // 6. Second Hand
        val secRad = Math.toRadians(secondAngleDeg.toDouble())
        val secLen = innerR * 0.76f
        drawLine(
            color = secondHandColor,
            start = Offset(
                cx - (innerR * 0.18f * cos(secRad)).toFloat(),
                cy - (innerR * 0.18f * sin(secRad)).toFloat()
            ),
            end = Offset(
                cx + (secLen * cos(secRad)).toFloat(),
                cy + (secLen * sin(secRad)).toFloat()
            ),
            strokeWidth = outerR * 0.055f,
            cap = StrokeCap.Round
        )

        // 7. Center Pivot Cap
        drawCircle(
            color = pivotCapColor,
            radius = outerR * 0.11f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = Color.White,
            radius = outerR * 0.045f,
            center = Offset(cx, cy)
        )
    }
}

/**
 * Official Android 15/16 Google Material 3 Expressive Switch with Checkmark / Close thumb icon,
 * directional rise/fall hardware haptics, and spring bounce feedback.
 */
@Composable
fun GoogleMaterialSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val context = LocalContext.current
    val pressState = rememberM3ExpressivePress(
        enabled = enabled,
        pressedScale = 0.90f,
        restingCorner = 50.dp,
        pressedCorner = 50.dp
    )
    val thumbBounce = remember { Animatable(1f) }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(checked) {
        if (!initialized) {
            initialized = true
            return@LaunchedEffect
        }
        thumbBounce.snapTo(0.80f)
        thumbBounce.animateTo(
            targetValue = 1f,
            animationSpec = M3ExpressiveMotion.BouncyReboundSpring
        )
    }

    Switch(
        checked = checked,
        onCheckedChange = { next ->
            SoundAndHaptics.performSwitchToggleHaptic(context, next)
            onCheckedChange(next)
        },
        interactionSource = pressState.interactionSource,
        enabled = enabled,
        thumbContent = {
            Icon(
                imageVector = if (checked) Icons.Rounded.Check else Icons.Rounded.Close,
                contentDescription = null,
                modifier = Modifier
                    .size(SwitchDefaults.IconSize)
                    .graphicsLayer {
                        scaleX = thumbBounce.value
                        scaleY = thumbBounce.value
                    }
            )
        },
        colors = SwitchDefaults.colors(
            checkedThumbColor = M3OnPrimary,
            checkedTrackColor = M3Primary,
            checkedIconColor = M3Primary,
            uncheckedThumbColor = M3Surface,
            uncheckedTrackColor = M3SurfaceContainerHighest,
            uncheckedBorderColor = Color.Transparent,
            uncheckedIconColor = M3OnSurfaceVariant
        ),
        modifier = modifier.graphicsLayer {
            scaleX = pressState.scale * (0.94f + 0.06f * thumbBounce.value)
            scaleY = pressState.scale * (0.94f + 0.06f * thumbBounce.value)
        }
    )
}

@Composable
fun M3ElevatedSurfaceCard(
    modifier: Modifier = Modifier,
    containerColor: Color = M3SurfaceContainerLow,
    cornerRadius: Dp = 28.dp,
    borderColor: Color = Color.Transparent,
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val context = LocalContext.current
    val animatedContainerColor by animateColorAsState(
        targetValue = containerColor,
        animationSpec = M3ExpressiveMotion.ColorEffectsSpring,
        label = "m3CardColor"
    )
    val border = when {
        borderColor != Color.Transparent && borderColor != M3OutlineVariant -> BorderStroke(1.dp, borderColor)
        activeThemeModeState == AppThemeMode.MONOCHROME -> BorderStroke(0.9.dp, M3OutlineVariant.copy(alpha = 0.85f))
        isBlackThemeState -> BorderStroke(0.8.dp, M3OutlineVariant.copy(alpha = 0.55f))
        else -> null
    }

    if (onClick != null) {
        val pressState = rememberM3ExpressivePress(
            pressedScale = 0.965f,
            restingCorner = cornerRadius,
            pressedCorner = (cornerRadius - 8.dp).coerceAtLeast(14.dp)
        )
        Surface(
            onClick = {
                SoundAndHaptics.performMechanicalClick(context)
                onClick()
            },
            interactionSource = pressState.interactionSource,
            modifier = modifier.graphicsLayer {
                scaleX = pressState.scale
                scaleY = pressState.scale
            },
            shape = RoundedCornerShape(pressState.cornerRadius),
            color = animatedContainerColor,
            tonalElevation = tonalElevation,
            shadowElevation = shadowElevation,
            border = border
        ) {
            Box(modifier = Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(cornerRadius),
            color = animatedContainerColor,
            tonalElevation = tonalElevation,
            shadowElevation = shadowElevation,
            border = border
        ) {
            Box(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun M3TonalCard(
    modifier: Modifier = Modifier,
    containerColor: Color = M3SurfaceContainerLow,
    cornerRadius: Dp = 24.dp,
    borderColor: Color? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val context = LocalContext.current
    val animatedContainerColor by animateColorAsState(
        targetValue = containerColor,
        animationSpec = M3ExpressiveMotion.ColorEffectsSpring,
        label = "m3TonalCardColor"
    )
    val border = when {
        borderColor != null && borderColor != M3OutlineVariant -> BorderStroke(1.dp, borderColor)
        activeThemeModeState == AppThemeMode.MONOCHROME -> BorderStroke(0.9.dp, M3OutlineVariant.copy(alpha = 0.8f))
        isBlackThemeState -> BorderStroke(0.8.dp, M3OutlineVariant.copy(alpha = 0.5f))
        else -> null
    }

    if (onClick != null) {
        val pressState = rememberM3ExpressivePress(
            pressedScale = 0.96f,
            restingCorner = cornerRadius,
            pressedCorner = (cornerRadius - 6.dp).coerceAtLeast(14.dp)
        )
        Surface(
            onClick = {
                SoundAndHaptics.performMechanicalClick(context)
                onClick()
            },
            interactionSource = pressState.interactionSource,
            modifier = modifier.graphicsLayer {
                scaleX = pressState.scale
                scaleY = pressState.scale
            },
            shape = RoundedCornerShape(pressState.cornerRadius),
            color = animatedContainerColor,
            border = border
        ) {
            Box(modifier = Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(cornerRadius),
            color = animatedContainerColor,
            border = border
        ) {
            Box(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun M3PillBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = M3PrimaryTint,
    contentColor: Color = M3Primary
) {
    val animatedBg by animateColorAsState(targetValue = containerColor, animationSpec = tween(200), label = "pillBg")
    val animatedFg by animateColorAsState(targetValue = contentColor, animationSpec = tween(200), label = "pillFg")
    Surface(
        modifier = modifier.semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(50),
        color = animatedBg
    ) {
        Text(
            text = text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelMedium.copy(
                color = animatedFg,
                fontWeight = FontWeight.SemiBold
            ),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun M3StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    containerColor: Color = M3SurfaceContainerLow,
    valueColor: Color = M3OnSurface
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = M3OnSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            )
            Text(
                text = value,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = valueColor,
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                )
            )
        }
    }
}

@Composable
fun M3PrimaryPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = M3Primary,
    contentColor: Color = M3OnPrimary,
    enabled: Boolean = true,
    cornerRadius: Dp = 50.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
    content: @Composable RowScope.() -> Unit
) {
    val context = LocalContext.current
    val pressState = rememberM3ExpressivePress(
        enabled = enabled,
        pressedScale = 0.90f,
        restingCorner = cornerRadius,
        pressedCorner = 12.dp
    )
    val animatedContainer by animateColorAsState(
        targetValue = containerColor,
        animationSpec = M3ExpressiveMotion.ColorEffectsSpring,
        label = "primaryBtnBg"
    )
    val animatedContent by animateColorAsState(
        targetValue = contentColor,
        animationSpec = M3ExpressiveMotion.ColorEffectsSpring,
        label = "primaryBtnFg"
    )

    Button(
        onClick = {
            SoundAndHaptics.performMechanicalClick(context)
            onClick()
        },
        interactionSource = pressState.interactionSource,
        enabled = enabled,
        shape = RoundedCornerShape(pressState.cornerRadius),
        colors = ButtonDefaults.buttonColors(
            containerColor = animatedContainer,
            contentColor = animatedContent,
            disabledContainerColor = M3SurfaceContainer,
            disabledContentColor = M3OnSurfaceVariant
        ),
        contentPadding = contentPadding,
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp)
            .graphicsLayer {
                scaleX = pressState.scale
                scaleY = pressState.scale
            },
        content = content
    )
}

@Composable
fun M3TonalPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = M3PrimaryContainer,
    contentColor: Color = M3OnPrimaryContainer,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
    content: @Composable RowScope.() -> Unit
) {
    val context = LocalContext.current
    val pressState = rememberM3ExpressivePress(
        enabled = enabled,
        pressedScale = 0.90f,
        restingCorner = 26.dp,
        pressedCorner = 12.dp
    )
    val animatedContainer by animateColorAsState(
        targetValue = containerColor,
        animationSpec = M3ExpressiveMotion.ColorEffectsSpring,
        label = "tonalBtnBg"
    )
    val animatedContent by animateColorAsState(
        targetValue = contentColor,
        animationSpec = M3ExpressiveMotion.ColorEffectsSpring,
        label = "tonalBtnFg"
    )

    FilledTonalButton(
        onClick = {
            SoundAndHaptics.performMechanicalClick(context)
            onClick()
        },
        interactionSource = pressState.interactionSource,
        enabled = enabled,
        shape = RoundedCornerShape(pressState.cornerRadius),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = animatedContainer,
            contentColor = animatedContent
        ),
        contentPadding = contentPadding,
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp)
            .graphicsLayer {
                scaleX = pressState.scale
                scaleY = pressState.scale
            },
        content = content
    )
}

@Composable
fun M3OutlinedPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = M3Primary,
    borderColor: Color = M3OutlineVariant,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val context = LocalContext.current
    val pressState = rememberM3ExpressivePress(
        enabled = enabled,
        pressedScale = 0.90f,
        restingCorner = 26.dp,
        pressedCorner = 12.dp
    )
    OutlinedButton(
        onClick = {
            SoundAndHaptics.performMechanicalClick(context)
            onClick()
        },
        interactionSource = pressState.interactionSource,
        enabled = enabled,
        shape = RoundedCornerShape(pressState.cornerRadius),
        border = BorderStroke(1.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor),
        contentPadding = contentPadding,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .graphicsLayer {
                scaleX = pressState.scale
                scaleY = pressState.scale
            },
        content = content
    )
}

/**
 * Google Clock Material 3 Expressive Multi-Tone Circular Gauge with 60 precision dial ticks,
 * active lit-up progress ticks, multi-color gradient arc, and an orbiting glowing thumb dot.
 */
@Composable
fun M3CircularProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    trackColor: Color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
    indicatorColor: Color = MaterialTheme.colorScheme.primary,
    secondaryIndicatorColor: Color = MaterialTheme.colorScheme.secondary,
    isRunning: Boolean = false,
    strokeWidth: Dp = 11.dp,
    showDialTicks: Boolean = true
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "m3RingProgress"
    )
    val haloScale by animateFloatAsState(
        targetValue = if (isRunning) 1.32f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "m3RingHaloScale"
    )

    Canvas(modifier = modifier) {
        val strokePx = strokeWidth.toPx()
        val cx = size.width / 2f
        val cy = size.height / 2f
        val arcRadius = (size.minDimension - strokePx * 1.6f) / 2f

        // 0. Soft Inner Tonal Dial Face
        drawCircle(
            color = M3Surface.copy(alpha = 0.72f),
            radius = arcRadius - strokePx * 0.75f,
            center = Offset(cx, cy)
        )

        // 1. 60 Precision Material 3 Dial Ticks
        if (showDialTicks) {
            val tickOuterR = arcRadius - strokePx * 1.05f
            for (i in 0 until 60) {
                val isMajor = i % 5 == 0
                val tickFraction = i / 60f
                val isPassed = animatedProgress > 0.002f && tickFraction <= animatedProgress
                val tickLen = when {
                    isMajor && isPassed -> 8.5.dp.toPx()
                    isMajor -> 6.5.dp.toPx()
                    isPassed -> 4.5.dp.toPx()
                    else -> 3.dp.toPx()
                }
                val rad = Math.toRadians((i * 6.0) - 90.0)
                val cosA = cos(rad).toFloat()
                val sinA = sin(rad).toFloat()
                val tickColor = when {
                    isPassed && isMajor -> indicatorColor
                    isPassed -> indicatorColor.copy(alpha = 0.65f)
                    isMajor -> indicatorColor.copy(alpha = 0.34f)
                    else -> M3OutlineVariant
                }
                drawLine(
                    color = tickColor,
                    start = Offset(cx + (tickOuterR - tickLen) * cosA, cy + (tickOuterR - tickLen) * sinA),
                    end = Offset(cx + tickOuterR * cosA, cy + tickOuterR * sinA),
                    strokeWidth = if (isMajor) 2.dp.toPx() else 1.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        // 2. Smooth Material 3 Circular Track
        val arcTopLeft = Offset(cx - arcRadius, cy - arcRadius)
        val arcSize = androidx.compose.ui.geometry.Size(arcRadius * 2f, arcRadius * 2f)
        drawArc(
            color = trackColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round)
        )

        // 3. Active Material 3 Tonal Arc + Crisp Orbiting Indicator
        val sweepDeg = 360f * animatedProgress
        if (animatedProgress > 0.001f) {
            val gradientBrush = androidx.compose.ui.graphics.Brush.linearGradient(
                colors = listOf(indicatorColor, secondaryIndicatorColor, indicatorColor),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            )
            // Subtle tonal halo under active arc
            drawArc(
                color = indicatorColor.copy(alpha = 0.14f),
                startAngle = -90f,
                sweepAngle = sweepDeg,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokePx * 1.45f, cap = StrokeCap.Round)
            )
            // Primary Material 3 sweep arc
            drawArc(
                brush = gradientBrush,
                startAngle = -90f,
                sweepAngle = sweepDeg,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }

        // Orbiting Material 3 Indicator Dot (visible at 12-o'clock when ready, orbits smoothly when active)
        val tipRad = Math.toRadians((-90f + sweepDeg).toDouble())
        val tipX = cx + (arcRadius * cos(tipRad)).toFloat()
        val tipY = cy + (arcRadius * sin(tipRad)).toFloat()
        val activeDotColor = if (animatedProgress > 0.5f) secondaryIndicatorColor else indicatorColor

        drawCircle(
            color = activeDotColor.copy(alpha = if (isRunning) 0.24f else 0.14f),
            radius = strokePx * 1.12f * haloScale,
            center = Offset(tipX, tipY)
        )
        drawCircle(
            color = activeDotColor,
            radius = strokePx * 0.72f,
            center = Offset(tipX, tipY)
        )
        drawCircle(
            color = M3Surface,
            radius = strokePx * 0.30f,
            center = Offset(tipX, tipY)
        )
    }
}

@Composable
fun TabularDigitsText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    digitCellWidth: Dp = 32.dp,
    colonCellWidth: Dp = 14.dp,
    animateDigits: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        text.forEach { ch ->
            val isPunctuation = ch == ':' || ch == '.'
            Box(
                modifier = Modifier
                    .width(if (isPunctuation) colonCellWidth else digitCellWidth)
                    .clipToBounds(),
                contentAlignment = Alignment.Center
            ) {
                if (animateDigits && !isPunctuation) {
                    AnimatedContent(
                        targetState = ch,
                        transitionSpec = {
                            (slideInVertically(
                                animationSpec = M3ExpressiveMotion.DigitSlideSpring
                            ) { height -> -height / 2 } + fadeIn(tween(140)))
                                .togetherWith(
                                    slideOutVertically(
                                        animationSpec = M3ExpressiveMotion.DigitSlideSpring
                                    ) { height -> height / 2 } + fadeOut(tween(110))
                                )
                        },
                        label = "m3RollingDigit"
                    ) { digitChar ->
                        Text(
                            text = digitChar.toString(),
                            style = style,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Visible
                        )
                    }
                } else {
                    Text(
                        text = ch.toString(),
                        style = style,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Visible
                    )
                }
            }
        }
    }
}

@Composable
fun MaterialCollapsibleNumericKeypad(
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    onDigitClick: (String) -> Unit,
    onBackspaceClick: () -> Unit,
    onClearClick: () -> Unit,
    collapsedPromptText: String,
    modifier: Modifier = Modifier,
    onDoneClick: (() -> Unit)? = null
) {
    val lang = LocalAppLanguage.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        M3ExpressiveSurfaceButton(
            onClick = onToggleExpanded,
            restingCorner = 50.dp,
            pressedCorner = 16.dp,
            pressedScale = 0.94f,
            containerColor = if (isExpanded) M3PrimaryContainer else M3Surface,
            pressedContainerColor = M3PrimaryContainer,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 50.dp)
                .testTag("toggle_custom_keypad_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 13.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Dialpad,
                        contentDescription = null,
                        tint = M3Primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isExpanded) {
                            if (lang == AppLanguage.ENGLISH) "Hide keypad" else "কিবোর্ড ছোট করুন"
                        } else {
                            collapsedPromptText
                        },
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (isExpanded) M3OnPrimaryContainer else M3OnSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = if (isExpanded) M3OnPrimaryContainer else M3OnSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow)) +
                fadeIn(tween(180)) +
                scaleIn(initialScale = 0.94f, animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow)),
            exit = shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow)) +
                fadeOut(tween(150)) +
                scaleOut(targetScale = 0.95f)
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = M3Surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_numeric_keypad")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val rows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9")
                    )

                    rows.forEach { rowDigits ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowDigits.forEach { digit ->
                                val displayDigit = BengaliUtils.formatDigits(digit, lang)
                                M3KeypadDigitKey(
                                    label = displayDigit,
                                    onClick = { onDigitClick(displayDigit) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("keypad_digit_$digit")
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val clearLabel = if (lang == AppLanguage.ENGLISH) "Clear" else "মুছুন"
                        M3ExpressiveSurfaceButton(
                            onClick = onClearClick,
                            restingCorner = 50.dp,
                            pressedCorner = 16.dp,
                            pressedScale = 0.88f,
                            containerColor = M3SurfaceContainerHigh,
                            pressedContainerColor = M3PrimaryContainer,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("keypad_clear")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = clearLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = M3OnSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }

                        val zeroDigit = BengaliUtils.formatDigits("0", lang)
                        M3KeypadDigitKey(
                            label = zeroDigit,
                            onClick = { onDigitClick(zeroDigit) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("keypad_digit_0")
                        )

                        M3ExpressiveSurfaceButton(
                            onClick = onBackspaceClick,
                            restingCorner = 50.dp,
                            pressedCorner = 16.dp,
                            pressedScale = 0.88f,
                            containerColor = M3PrimaryContainer,
                            pressedContainerColor = M3Primary.copy(alpha = 0.25f),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("keypad_backspace")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                    contentDescription = if (lang == AppLanguage.ENGLISH) "Backspace" else "এক ঘর মুছুন",
                                    tint = M3OnPrimaryContainer,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }

                    if (onDoneClick != null) {
                        M3PrimaryPillButton(
                            onClick = onDoneClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp)
                                .testTag("keypad_done_button")
                        ) {
                            Text(
                                text = if (lang == AppLanguage.ENGLISH) "Done" else "সম্পন্ন",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = M3OnPrimary
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun M3KeypadDigitKey(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    M3ExpressiveSurfaceButton(
        onClick = onClick,
        restingCorner = 50.dp,
        pressedCorner = 16.dp,
        pressedScale = 0.88f,
        containerColor = M3SurfaceContainerLow,
        pressedContainerColor = M3PrimaryContainer,
        modifier = modifier.height(54.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium,
                    color = M3OnSurface
                )
            )
        }
    }
}

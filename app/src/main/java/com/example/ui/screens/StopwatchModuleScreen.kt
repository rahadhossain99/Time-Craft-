package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AvTimer
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.M3ElevatedSurfaceCard
import com.example.ui.components.M3ExpressiveMotion
import com.example.ui.components.M3PillBadge
import com.example.ui.components.M3PrimaryPillButton
import com.example.ui.components.M3StatTile
import com.example.ui.components.M3TonalPillButton
import com.example.ui.components.TabularDigitsText
import com.example.ui.theme.M3Error
import com.example.ui.theme.M3ErrorContainer
import com.example.ui.theme.M3OnPrimary
import com.example.ui.theme.M3OnPrimaryContainer
import com.example.ui.theme.M3OnSurface
import com.example.ui.theme.M3OnSurfaceVariant
import com.example.ui.theme.M3OutlineVariant
import com.example.ui.theme.M3Primary
import com.example.ui.theme.M3PrimaryContainer
import com.example.ui.theme.M3Surface
import com.example.ui.theme.M3SurfaceContainerHigh
import com.example.ui.theme.M3SurfaceContainerLow
import com.example.ui.theme.M3Tertiary
import com.example.ui.theme.M3TertiaryContainer
import com.example.util.AppLanguage
import com.example.util.BengaliUtils
import com.example.util.LocalAppLanguage
import com.example.viewmodel.StopwatchUiState

@Composable
fun StopwatchModuleScreen(
    state: StopwatchUiState,
    onToggleStartStop: () -> Unit,
    onLapOrReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val isEn = lang == AppLanguage.ENGLISH

    val mainDigits = BengaliUtils.formatStopwatchMain(state.elapsedMillis, lang)
    val centiDigits = BengaliUtils.formatStopwatchCentiseconds(state.elapsedMillis, lang)

    val totalLapsStr = BengaliUtils.formatNumber(state.totalLapsCount, lang)
    val bestLapStr = state.bestLapMillis?.let { BengaliUtils.formatLapDuration(it, lang) } ?: "—"
    val latestLapStr = state.latestLapMillis?.let { BengaliUtils.formatLapDuration(it, lang) } ?: "—"

    val secondSweepProgress = ((state.elapsedMillis % 60_000L).toFloat() / 60_000f).coerceIn(0f, 1f)
    val currentLapElapsedMillis = if (state.laps.isNotEmpty()) {
        (state.elapsedMillis - state.laps.first().totalElapsedMillis).coerceAtLeast(0L)
    } else 0L

    val animatedLinearProgress by animateFloatAsState(
        targetValue = if (state.elapsedMillis == 0L) 0f else secondSweepProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "stopwatchLinearProgress"
    )
    val accentColor by animateColorAsState(
        targetValue = if (state.isRunning) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
        animationSpec = M3ExpressiveMotion.ColorEffectsSpring,
        label = "stopwatchAccentColor"
    )
    val secondaryAccentColor by animateColorAsState(
        targetValue = if (state.isRunning) {
            MaterialTheme.colorScheme.onTertiaryContainer
        } else {
            MaterialTheme.colorScheme.secondary
        },
        animationSpec = M3ExpressiveMotion.ColorEffectsSpring,
        label = "stopwatchSecondaryAccent"
    )
    val trackBgColor = if (state.isRunning) {
        MaterialTheme.colorScheme.tertiaryContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("stopwatch_screen_list"),
        contentPadding = PaddingValues(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Authentic Google Material 3 Digital Kinetic Chronometer Card (No Circular Ring)
        item {
            M3ElevatedSurfaceCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("stopwatch_focal_card"),
                containerColor = M3SurfaceContainerLow,
                cornerRadius = 32.dp,
                contentPadding = PaddingValues(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AvTimer,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (isEn) "Chronometer" else "ডিজিটাল স্টপওয়াচ",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = M3OnSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                        M3PillBadge(
                            text = if (state.isRunning) {
                                if (isEn) "Running" else "গণনা চলছে"
                            } else {
                                if (isEn) "Ready" else "প্রস্তুত"
                            },
                            containerColor = if (state.isRunning) M3TertiaryContainer else M3PrimaryContainer,
                            contentColor = if (state.isRunning) M3Tertiary else M3OnPrimaryContainer
                        )
                    }

                    // Clean Digital Chronometer Deck: Oversized Horizontal Readout + 60s Segmented Ruler
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = M3Surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("stopwatch_digits_display")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Oversized High-Contrast Horizontal Tabular Chronometer Readout
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                TabularDigitsText(
                                    text = mainDigits,
                                    digitCellWidth = 34.dp,
                                    colonCellWidth = 14.dp,
                                    animateDigits = true,
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontSize = 54.sp,
                                        lineHeight = 58.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = M3OnSurface
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .padding(bottom = 8.dp)
                                        .testTag("stopwatch_centiseconds_badge")
                                ) {
                                    TabularDigitsText(
                                        text = centiDigits,
                                        digitCellWidth = 14.dp,
                                        colonCellWidth = 6.dp,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = accentColor
                                        )
                                    )
                                }
                            }

                            // 60-Tick Precision Linear Chronometer Ruler & Smooth Progress Pill
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp)
                            ) {
                                val padH = 6.dp.toPx()
                                val barWidth = (size.width - padH * 2f).coerceAtLeast(1f)
                                val tickCount = 60
                                val tickTopY = 2.dp.toPx()

                                // Precision 60-second scale ticks
                                for (i in 0..tickCount) {
                                    val frac = i / tickCount.toFloat()
                                    val x = padH + barWidth * frac
                                    val isMajor = i % 5 == 0
                                    val isPassed = animatedLinearProgress > 0.002f && frac <= animatedLinearProgress
                                    val tickHeight = if (isMajor) 10.dp.toPx() else 5.5.dp.toPx()
                                    val tickColor = when {
                                        isPassed && isMajor -> accentColor
                                        isPassed -> accentColor.copy(alpha = 0.65f)
                                        isMajor -> accentColor.copy(alpha = 0.32f)
                                        else -> M3OutlineVariant
                                    }
                                    drawLine(
                                        color = tickColor,
                                        start = Offset(x, tickTopY + (10.dp.toPx() - tickHeight)),
                                        end = Offset(x, tickTopY + 10.dp.toPx()),
                                        strokeWidth = if (isMajor) 2.dp.toPx() else 1.2.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }

                                // Sleek Linear Track & Gradient Fill
                                val trackY = 22.dp.toPx()
                                val trackH = 8.dp.toPx()
                                drawRoundRect(
                                    color = trackBgColor,
                                    topLeft = Offset(padH, trackY),
                                    size = Size(barWidth, trackH),
                                    cornerRadius = CornerRadius(trackH / 2f, trackH / 2f)
                                )

                                val activeW = (barWidth * animatedLinearProgress).coerceIn(0f, barWidth)
                                if (activeW > 1f) {
                                    drawRoundRect(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(accentColor, secondaryAccentColor),
                                            startX = padH,
                                            endX = padH + barWidth
                                        ),
                                        topLeft = Offset(padH, trackY),
                                        size = Size(activeW, trackH),
                                        cornerRadius = CornerRadius(trackH / 2f, trackH / 2f)
                                    )
                                }

                                // Active Marker Head
                                val headX = padH + activeW
                                val headY = trackY + trackH / 2f
                                drawCircle(
                                    color = accentColor.copy(alpha = if (state.isRunning) 0.25f else 0.14f),
                                    radius = 8.dp.toPx(),
                                    center = Offset(headX, headY)
                                )
                                drawCircle(
                                    color = accentColor,
                                    radius = 5.dp.toPx(),
                                    center = Offset(headX, headY)
                                )
                                drawCircle(
                                    color = M3Surface,
                                    radius = 2.dp.toPx(),
                                    center = Offset(headX, headY)
                                )
                            }

                            AnimatedVisibility(
                                visible = state.laps.isNotEmpty(),
                                enter = expandVertically(
                                    animationSpec = spring(
                                        dampingRatio = 0.72f,
                                        stiffness = 460f
                                    )
                                ) + fadeIn(tween(180)),
                                exit = shrinkVertically(tween(160)) + fadeOut(tween(140))
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = M3SurfaceContainerLow
                                ) {
                                    Text(
                                        text = if (isEn) {
                                            "Current split • ${BengaliUtils.formatLapDuration(currentLapElapsedMillis, lang)}"
                                        } else {
                                            "চলতি ল্যাপ • ${BengaliUtils.formatLapDuration(currentLapElapsedMillis, lang)}"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = M3OnSurfaceVariant,
                                            fontWeight = FontWeight.Medium,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Google Clock Expressive Morphing Start/Pause & Lap/Reset Controls
                    val stopwatchStartWeight by animateFloatAsState(
                        targetValue = if (state.isRunning) 1.65f else 1.35f,
                        animationSpec = spring(
                            dampingRatio = 0.56f,
                            stiffness = 380f
                        ),
                        label = "stopwatchStartWeight"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        M3PrimaryPillButton(
                            onClick = onToggleStartStop,
                            containerColor = if (state.isRunning) M3PrimaryContainer else M3Primary,
                            contentColor = if (state.isRunning) M3OnPrimaryContainer else M3OnPrimary,
                            cornerRadius = if (state.isRunning) 16.dp else 26.dp,
                            modifier = Modifier
                                .weight(stopwatchStartWeight)
                                .testTag("stopwatch_start_stop_button")
                        ) {
                            Icon(
                                imageVector = if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (state.isRunning) {
                                    if (isEn) "Pause" else "থামুন"
                                } else {
                                    if (isEn) "Start" else "শুরু"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }

                        M3TonalPillButton(
                            onClick = onLapOrReset,
                            enabled = state.isRunning || state.elapsedMillis > 0L || state.laps.isNotEmpty(),
                            containerColor = M3SurfaceContainerHigh,
                            contentColor = M3OnSurface,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stopwatch_lap_reset_button")
                        ) {
                            Icon(
                                imageVector = if (state.isRunning) Icons.Outlined.Flag else Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (state.isRunning) {
                                    if (isEn) "Lap" else "ল্যাপ"
                                } else {
                                    if (isEn) "Reset" else "রিসেট"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }
                }
            }
        }

        // 2. Three Live Tonal Metric Tiles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                M3StatTile(
                    label = if (isEn) "Total Laps" else "মোট ল্যাপ",
                    value = totalLapsStr,
                    modifier = Modifier.weight(1f)
                )
                M3StatTile(
                    label = if (isEn) "Best Lap" else "সেরা ল্যাপ",
                    value = bestLapStr,
                    containerColor = M3TertiaryContainer.copy(alpha = 0.7f),
                    valueColor = M3Tertiary,
                    modifier = Modifier.weight(1f)
                )
                M3StatTile(
                    label = if (isEn) "Latest Lap" else "সর্বশেষ ল্যাপ",
                    value = latestLapStr,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Lap History Card
        if (state.laps.isNotEmpty()) {
            item {
                M3ElevatedSurfaceCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stopwatch_laps_card"),
                    containerColor = M3SurfaceContainerLow,
                    cornerRadius = 28.dp,
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isEn) "Lap history" else "ল্যাপের তালিকা",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = M3OnSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        )

                        state.laps.forEachIndexed { index, lap ->
                            val isBest = state.laps.size > 1 && state.bestLapMillis == lap.lapDurationMillis
                            val isWorst = state.laps.size > 1 && state.worstLapMillis == lap.lapDurationMillis

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = M3Surface
                                    ) {
                                        Text(
                                            text = if (isEn) {
                                                "#${lap.lapNumber}"
                                            } else {
                                                "#${BengaliUtils.toBengaliDigits(lap.lapNumber)}"
                                            },
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = M3OnSurfaceVariant,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }

                                    if (isBest) {
                                        M3PillBadge(
                                            text = if (isEn) "Fastest" else "সেরা",
                                            containerColor = M3TertiaryContainer,
                                            contentColor = M3Tertiary
                                        )
                                    } else if (isWorst) {
                                        M3PillBadge(
                                            text = if (isEn) "Slowest" else "ধীর",
                                            containerColor = M3ErrorContainer,
                                            contentColor = M3Error
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = BengaliUtils.formatLapDuration(lap.lapDurationMillis, lang),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = M3OnSurface,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum"
                                        )
                                    )
                                    Text(
                                        text = if (isEn) {
                                            "Total ${BengaliUtils.formatLapDuration(lap.totalElapsedMillis, lang)}"
                                        } else {
                                            "মোট ${BengaliUtils.formatLapDuration(lap.totalElapsedMillis, lang)}"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = M3OnSurfaceVariant,
                                            fontFeatureSettings = "tnum"
                                        )
                                    )
                                }
                            }

                            if (index < state.laps.lastIndex) {
                                HorizontalDivider(thickness = 1.dp, color = M3OutlineVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

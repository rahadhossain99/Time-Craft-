package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.M3CircularProgressRing
import com.example.ui.components.M3ElevatedSurfaceCard
import com.example.ui.components.M3PillBadge
import com.example.ui.components.M3PrimaryPillButton
import com.example.ui.components.M3TonalCard
import com.example.ui.components.M3TonalPillButton
import com.example.ui.components.MaterialCollapsibleNumericKeypad
import com.example.ui.components.TabularDigitsText
import com.example.ui.components.rememberM3ExpressivePress
import com.example.ui.theme.M3Error
import com.example.ui.theme.M3ErrorContainer
import com.example.ui.theme.M3OnPrimary
import com.example.ui.theme.M3OnPrimaryContainer
import com.example.ui.theme.M3OnSurface
import com.example.ui.theme.M3OnSurfaceVariant
import com.example.ui.theme.M3OutlineVariant
import com.example.ui.theme.M3Primary
import com.example.ui.theme.M3PrimaryContainer
import com.example.ui.theme.M3PrimaryTint
import com.example.ui.theme.M3Surface
import com.example.ui.theme.M3SurfaceContainerHigh
import com.example.ui.theme.M3SurfaceContainerLow
import com.example.ui.theme.M3Tertiary
import com.example.ui.theme.M3TertiaryContainer
import com.example.util.AppLanguage
import com.example.util.BengaliUtils
import com.example.util.LocalAppLanguage
import com.example.util.SoundAndHaptics
import com.example.viewmodel.TimerUiState

private enum class TimerKeypadTarget {
    MINUTES, SECONDS
}

@Composable
fun TimerModuleScreen(
    state: TimerUiState,
    onToggleStartPause: () -> Unit,
    onReset: () -> Unit,
    onAddMinutes: (Int) -> Unit,
    onSetCustomDuration: (hours: Int, minutes: Int, seconds: Int, label: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isEn = lang == AppLanguage.ENGLISH
    val formattedDigits = BengaliUtils.formatCountdownHMS(state.remainingMillis, lang)

    // Store raw ASCII digits internally so switching language renders seamlessly
    var customMinutesRaw by remember { mutableStateOf("") }
    var customSecondsRaw by remember { mutableStateOf("") }
    var activeTarget by remember { mutableStateOf(TimerKeypadTarget.MINUTES) }
    var isKeypadExpanded by remember { mutableStateOf(false) }

    fun applyInputsToTimer(minStr: String, secStr: String) {
        val mins = (BengaliUtils.toEnglishInt(minStr) ?: 0).coerceIn(0, 999)
        val secs = (BengaliUtils.toEnglishInt(secStr) ?: 0).coerceIn(0, 59)
        val hrs = mins / 60
        val remMins = mins % 60
        onSetCustomDuration(hrs, remMins, secs, if (isEn) "Focus Timer" else "ফোকাস টাইমার")
    }

    fun handleKeypadDigit(digitInput: String) {
        val asciiDigit = BengaliUtils.toEnglishDigits(digitInput).filter { it in '0'..'9' }
        if (asciiDigit.isEmpty()) return
        when (activeTarget) {
            TimerKeypadTarget.MINUTES -> {
                val next = (customMinutesRaw + asciiDigit).trimStart('0')
                if (next.length <= 3) {
                    customMinutesRaw = next
                    if (!state.isRunning) {
                        applyInputsToTimer(customMinutesRaw, customSecondsRaw)
                    }
                }
            }
            TimerKeypadTarget.SECONDS -> {
                val candidate = (customSecondsRaw + asciiDigit).takeLast(2)
                val valInt = (candidate.toIntOrNull() ?: 0).coerceIn(0, 59)
                customSecondsRaw = if (valInt == 0) "" else valInt.toString()
                if (!state.isRunning) {
                    applyInputsToTimer(customMinutesRaw, customSecondsRaw)
                }
            }
        }
    }

    fun handleKeypadBackspace() {
        when (activeTarget) {
            TimerKeypadTarget.MINUTES -> {
                if (customMinutesRaw.isNotEmpty()) {
                    customMinutesRaw = customMinutesRaw.dropLast(1)
                    if (!state.isRunning) {
                        applyInputsToTimer(customMinutesRaw, customSecondsRaw)
                    }
                }
            }
            TimerKeypadTarget.SECONDS -> {
                if (customSecondsRaw.isNotEmpty()) {
                    customSecondsRaw = customSecondsRaw.dropLast(1)
                    if (!state.isRunning) {
                        applyInputsToTimer(customMinutesRaw, customSecondsRaw)
                    }
                }
            }
        }
    }

    fun handleKeypadClear() {
        customMinutesRaw = ""
        customSecondsRaw = ""
        if (!state.isRunning) {
            onReset()
        }
    }

    val statusText = when {
        state.isCompleted -> if (isEn) "Time's up" else "সময় শেষ"
        state.isRunning -> if (isEn) "Counting down" else "চলছে"
        state.remainingMillis > 0L -> if (isEn) "Paused" else "বিরতি"
        else -> if (isEn) "Ready" else "প্রস্তুত"
    }
    val statusBg = when {
        state.isCompleted -> M3ErrorContainer
        state.isRunning -> M3TertiaryContainer
        else -> M3PrimaryContainer
    }
    val statusFg = when {
        state.isCompleted -> M3Error
        state.isRunning -> M3Tertiary
        else -> M3OnPrimaryContainer
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Authentic Google Clock Material 3 Circular Timer Card
        M3ElevatedSurfaceCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("timer_focal_card"),
            containerColor = M3SurfaceContainerLow,
            cornerRadius = 32.dp,
            contentPadding = PaddingValues(22.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = BengaliUtils.localizeTimerLabel(state.focusTaskLabel, lang),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = M3OnSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    M3PillBadge(
                        text = statusText,
                        containerColor = statusBg,
                        contentColor = statusFg,
                        modifier = Modifier.testTag("timer_status_badge")
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(236.dp)
                        .testTag("timer_digits_display")
                ) {
                    M3CircularProgressRing(
                        progress = if (state.isCompleted) 1f else (1f - state.progress).takeIf { state.totalDurationMillis > 0L } ?: 0f,
                        trackColor = if (state.isCompleted) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                        },
                        indicatorColor = if (state.isCompleted) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        secondaryIndicatorColor = if (state.isCompleted) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.secondary
                        },
                        isRunning = state.isRunning || state.isCompleted,
                        strokeWidth = 11.dp,
                        showDialTicks = true,
                        modifier = Modifier.fillMaxSize()
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TabularDigitsText(
                            text = formattedDigits,
                            digitCellWidth = 24.dp,
                            colonCellWidth = 10.dp,
                            animateDigits = true,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (state.isCompleted) M3Error else M3OnSurface
                            )
                        )
                        Text(
                            text = if (state.isCompleted) {
                                if (isEn) "Time's up • Sound ringing" else "সময় শেষ • সাউন্ড বাজছে"
                            } else {
                                if (isEn) "HH : MM : SS" else "ঘণ্টা : মিনিট : সেকেন্ড"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (state.isCompleted) M3Error else M3OnSurfaceVariant,
                                fontWeight = if (state.isCompleted) FontWeight.SemiBold else FontWeight.Medium
                            )
                        )
                    }
                }

                // Quick Preset Chips (+1m, +5m, +10m)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1, 5, 10).forEach { mins ->
                        val chipLabel = if (isEn) "+${mins}:00" else "+${BengaliUtils.toBengaliDigits(mins)} মিঃ"
                        val chipPress = rememberM3ExpressivePress(
                            pressedScale = 0.89f,
                            restingCorner = 50.dp,
                            pressedCorner = 14.dp
                        )
                        FilledTonalButton(
                            onClick = {
                                SoundAndHaptics.performMechanicalClick(context)
                                onAddMinutes(mins)
                            },
                            interactionSource = chipPress.interactionSource,
                            shape = RoundedCornerShape(chipPress.cornerRadius),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = if (chipPress.isPressedOrDipping) M3PrimaryContainer else M3Surface,
                                contentColor = M3Primary
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .graphicsLayer {
                                    scaleX = chipPress.scale
                                    scaleY = chipPress.scale
                                }
                                .testTag("timer_preset_$mins")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = chipLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }
                }

                // Google Clock Expressive Morphing Start/Pause & Reset Controls
                val startButtonWeight by animateFloatAsState(
                    targetValue = if (state.isRunning) 1.65f else 1.35f,
                    animationSpec = spring(
                        dampingRatio = 0.58f,
                        stiffness = 420f
                    ),
                    label = "timerStartWeight"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    M3PrimaryPillButton(
                        onClick = onToggleStartPause,
                        containerColor = when {
                            state.isCompleted -> M3Error
                            state.isRunning -> M3PrimaryContainer
                            else -> M3Primary
                        },
                        contentColor = when {
                            state.isCompleted -> M3OnPrimary
                            state.isRunning -> M3OnPrimaryContainer
                            else -> M3OnPrimary
                        },
                        cornerRadius = if (state.isRunning) 20.dp else 50.dp,
                        modifier = Modifier
                            .weight(startButtonWeight)
                            .testTag("timer_start_pause_button")
                    ) {
                        Icon(
                            imageVector = if (state.isRunning || state.isCompleted) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                state.isCompleted -> if (isEn) "Stop alarm" else "সাউন্ড বন্ধ করুন"
                                state.isRunning -> if (isEn) "Pause" else "বিরতি"
                                else -> if (isEn) "Start" else "শুরু"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }

                    M3TonalPillButton(
                        onClick = {
                            customMinutesRaw = ""
                            customSecondsRaw = ""
                            onReset()
                        },
                        containerColor = M3SurfaceContainerHigh,
                        contentColor = M3OnSurface,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("timer_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "Reset" else "রিসেট",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        }

        // 2. Custom Duration Input Card (Collapsible Google Material 3 Keypad)
        M3TonalCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("timer_custom_duration_card"),
            containerColor = M3SurfaceContainerLow,
            cornerRadius = 28.dp,
            contentPadding = PaddingValues(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (isEn) "Set custom duration" else "কাস্টম সময় সেট করুন",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = M3OnSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val isMinActive = isKeypadExpanded && activeTarget == TimerKeypadTarget.MINUTES
                    val minBoxPress = rememberM3ExpressivePress(
                        pressedScale = 0.94f,
                        restingCorner = 20.dp,
                        pressedCorner = 14.dp
                    )
                    Surface(
                        onClick = {
                            SoundAndHaptics.performMechanicalClick(context)
                            activeTarget = TimerKeypadTarget.MINUTES
                            isKeypadExpanded = true
                        },
                        interactionSource = minBoxPress.interactionSource,
                        shape = RoundedCornerShape(minBoxPress.cornerRadius),
                        color = if (isMinActive || minBoxPress.isPressedOrDipping) M3PrimaryContainer else M3Surface,
                        border = if (isMinActive) BorderStroke(1.5.dp, M3Primary) else null,
                        modifier = Modifier
                            .weight(1f)
                            .height(66.dp)
                            .graphicsLayer {
                                scaleX = minBoxPress.scale
                                scaleY = minBoxPress.scale
                            }
                            .testTag("timer_custom_min_box")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (isEn) "Minutes" else "মিনিট",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isMinActive) M3Primary else M3OnSurfaceVariant
                                )
                            )
                            Text(
                                text = if (customMinutesRaw.isEmpty()) {
                                    if (isEn) "00" else "০০"
                                } else {
                                    BengaliUtils.formatDigits(customMinutesRaw, lang)
                                },
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = if (customMinutesRaw.isEmpty()) M3OnSurfaceVariant.copy(alpha = 0.5f) else M3OnSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }

                    val isSecActive = isKeypadExpanded && activeTarget == TimerKeypadTarget.SECONDS
                    val secBoxPress = rememberM3ExpressivePress(
                        pressedScale = 0.94f,
                        restingCorner = 20.dp,
                        pressedCorner = 14.dp
                    )
                    Surface(
                        onClick = {
                            SoundAndHaptics.performMechanicalClick(context)
                            activeTarget = TimerKeypadTarget.SECONDS
                            isKeypadExpanded = true
                        },
                        interactionSource = secBoxPress.interactionSource,
                        shape = RoundedCornerShape(secBoxPress.cornerRadius),
                        color = if (isSecActive || secBoxPress.isPressedOrDipping) M3PrimaryContainer else M3Surface,
                        border = if (isSecActive) BorderStroke(1.5.dp, M3Primary) else null,
                        modifier = Modifier
                            .weight(1f)
                            .height(66.dp)
                            .graphicsLayer {
                                scaleX = secBoxPress.scale
                                scaleY = secBoxPress.scale
                            }
                            .testTag("timer_custom_sec_box")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (isEn) "Seconds" else "সেকেন্ড",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isSecActive) M3Primary else M3OnSurfaceVariant
                                )
                            )
                            Text(
                                text = if (customSecondsRaw.isEmpty()) {
                                    if (isEn) "00" else "০০"
                                } else {
                                    BengaliUtils.formatDigits(customSecondsRaw, lang)
                                },
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = if (customSecondsRaw.isEmpty()) M3OnSurfaceVariant.copy(alpha = 0.5f) else M3OnSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }

                MaterialCollapsibleNumericKeypad(
                    isExpanded = isKeypadExpanded,
                    onToggleExpanded = { isKeypadExpanded = !isKeypadExpanded },
                    onDigitClick = { handleKeypadDigit(it) },
                    onBackspaceClick = { handleKeypadBackspace() },
                    onClearClick = { handleKeypadClear() },
                    collapsedPromptText = if (isEn) "Open numeric keypad" else "সময় টাইপ করতে কিবোর্ড খুলুন",
                    onDoneClick = { isKeypadExpanded = false }
                )
            }
        }
    }
}

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Snooze
import androidx.compose.material.icons.rounded.AlarmOff
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.M3ElevatedSurfaceCard
import com.example.ui.components.M3ExpressiveIconButton
import com.example.ui.components.M3ExpressiveMotion
import com.example.ui.components.M3PillBadge
import com.example.ui.components.M3PrimaryPillButton
import com.example.ui.components.M3TonalCard
import com.example.ui.components.M3TonalPillButton
import com.example.ui.components.rememberM3ExpressivePress
import com.example.ui.theme.M3Background
import com.example.ui.theme.M3Error
import com.example.ui.theme.M3ErrorContainer
import com.example.ui.theme.M3OnError
import com.example.ui.theme.M3OnErrorContainer
import com.example.ui.theme.M3OnPrimary
import com.example.ui.theme.M3OnPrimaryContainer
import com.example.ui.theme.M3OnSurface
import com.example.ui.theme.M3OnSurfaceVariant
import com.example.ui.theme.M3OutlineVariant
import com.example.ui.theme.M3Primary
import com.example.ui.theme.M3PrimaryContainer
import com.example.ui.theme.M3PrimaryTint
import com.example.ui.theme.M3Surface
import com.example.ui.theme.M3SurfaceContainerLow
import com.example.util.AppLanguage
import com.example.util.BengaliUtils
import com.example.util.LocalAppLanguage
import com.example.util.SoundAndHaptics
import com.example.viewmodel.ActiveRingingAlarmState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmRingingOverlay(
    state: ActiveRingingAlarmState,
    onChangeRingDurationMinutes: (Int) -> Unit,
    onSnoozeByMinutesOnce: (Int) -> Unit,
    onDismissAlarm: () -> Unit
) {
    BackHandler(onBack = onDismissAlarm)
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isEn = lang == AppLanguage.ENGLISH

    val infiniteTransition = rememberInfiniteTransition(label = "alarmRingPulse")
    val pulsingHaloColor by infiniteTransition.animateColor(
        initialValue = M3ErrorContainer,
        targetValue = M3PrimaryTint,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ringPulseHalo"
    )
    val haloBreathScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ringHaloBreathScale"
    )
    val bellTiltDeg by infiniteTransition.animateFloat(
        initialValue = -9f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 340, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ringBellTilt"
    )

    val activeSoundName = SoundAndHaptics.getSoundDisplayName(state.soundType, state.customSoundName, lang)
    val localizedAlarmLabel = BengaliUtils.localizeAlarmLabel(state.label, lang)
    val remMins = state.remainingRingSeconds / 60
    val remSecs = state.remainingRingSeconds % 60
    val countdownLabel = "${BengaliUtils.formatTwoDigits(remMins, lang)}:${BengaliUtils.formatTwoDigits(remSecs, lang)}"

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("alarm_ringing_overlay"),
        containerColor = M3Background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = M3Background),
                navigationIcon = {
                    M3ExpressiveIconButton(
                        onClick = onDismissAlarm,
                        modifier = Modifier.testTag("ring_page_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (isEn) "Back" else "ফিরে যান",
                            tint = M3OnSurface
                        )
                    }
                },
                title = {
                    Text(
                        text = if (state.isPreviewTest) {
                            if (isEn) "Alarm Ring Preview" else "অ্যালার্ম রিং প্রিভিউ"
                        } else {
                            if (isEn) "Alarm Ringing" else "অ্যালার্ম বাজছে"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = M3OnSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Central Pulsing Alarm Hero Card
            M3ElevatedSurfaceCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = M3SurfaceContainerLow,
                cornerRadius = 32.dp,
                contentPadding = PaddingValues(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = pulsingHaloColor,
                        modifier = Modifier
                            .size(72.dp)
                            .graphicsLayer {
                                scaleX = haloBreathScale
                                scaleY = haloBreathScale
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsActive,
                                contentDescription = null,
                                tint = M3Error,
                                modifier = Modifier
                                    .size(34.dp)
                                    .graphicsLayer {
                                        rotationZ = bellTiltDeg
                                    }
                            )
                        }
                    }

                    M3PillBadge(
                        text = if (isEn) "Auto-stop in $countdownLabel" else "$countdownLabel পর স্বয়ংক্রিয়ভাবে থামবে",
                        containerColor = M3ErrorContainer,
                        contentColor = M3OnErrorContainer
                    )

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = state.timeDisplay,
                            maxLines = 1,
                            softWrap = false,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 46.sp,
                                lineHeight = 50.sp,
                                fontWeight = FontWeight.Bold,
                                color = M3OnSurface
                            )
                        )
                        Text(
                            text = state.amPm,
                            maxLines = 1,
                            softWrap = false,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = M3Primary,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }

                    Text(
                        text = localizedAlarmLabel,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = M3OnSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    )

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = M3Surface
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MusicNote,
                                contentDescription = null,
                                tint = M3Primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = activeSoundName,
                                maxLines = 1,
                                style = MaterialTheme.typography.labelMedium.copy(color = M3OnSurfaceVariant)
                            )
                        }
                    }
                }
            }

            // 2. Ring Duration Chips (1m, 2m, 3m, 5m — Borderless Google M3 Pills)
            M3TonalCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = M3SurfaceContainerLow,
                cornerRadius = 28.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isEn) "Ring duration" else "রিং চলার সময়সীমা",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = M3OnSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(1, 2, 3, 5).forEach { mins ->
                            val isSelected = state.selectedRingMinutes == mins
                            val chipText = if (isEn) "${mins}m" else "${BengaliUtils.toBengaliDigits(mins)} মিঃ"
                            val chipPress = rememberM3ExpressivePress(
                                pressedScale = 0.90f,
                                restingCorner = 22.dp,
                                pressedCorner = 11.dp
                            )
                            val chipBg by animateColorAsState(
                                targetValue = if (isSelected || chipPress.isPressedOrDipping) M3PrimaryContainer else M3Surface,
                                animationSpec = M3ExpressiveMotion.ColorEffectsSpring,
                                label = "ringDurBg_$mins"
                            )
                            Surface(
                                onClick = {
                                    SoundAndHaptics.performMechanicalClick(context)
                                    onChangeRingDurationMinutes(mins)
                                },
                                interactionSource = chipPress.interactionSource,
                                shape = RoundedCornerShape(chipPress.cornerRadius),
                                color = chipBg,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .graphicsLayer {
                                        scaleX = chipPress.scale
                                        scaleY = chipPress.scale
                                    }
                                    .testTag("ring_duration_btn_$mins")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = chipText,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = if (isSelected) M3OnPrimaryContainer else M3OnSurface,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Snooze & Dismiss Action Buttons (Custom Snooze + 30 Min Default Snooze + Dismiss)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.customSnoozeEnabled && state.customSnoozeMinutes != 30) {
                    val customDurationText = BengaliUtils.formatSnoozeDurationLabel(state.customSnoozeMinutes, lang)
                    M3TonalPillButton(
                        onClick = { onSnoozeByMinutesOnce(state.customSnoozeMinutes) },
                        containerColor = M3PrimaryContainer,
                        contentColor = M3OnPrimaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("ring_custom_snooze_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Snooze,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEn) {
                                "Snooze for $customDurationText (once)"
                            } else {
                                "$customDurationText পর আবার বাজবে (১ বার)"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }

                M3TonalPillButton(
                    onClick = { onSnoozeByMinutesOnce(30) },
                    containerColor = M3PrimaryTint,
                    contentColor = M3Primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("ring_snooze_30_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Snooze,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEn) "Snooze 30 min (once)" else "৩০ মিনিট পর আবার বাজবে (১ বার)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }

                M3PrimaryPillButton(
                    onClick = onDismissAlarm,
                    containerColor = M3Error,
                    contentColor = M3OnError,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("dismiss_alarm_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AlarmOff,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEn) "Dismiss alarm" else "অ্যালার্ম সম্পূর্ণ বন্ধ করুন",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = M3OnError,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }
}

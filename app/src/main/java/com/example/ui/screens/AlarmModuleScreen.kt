package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.AlarmOff
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Snooze
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AlarmEntity
import com.example.ui.components.GoogleClockBrandIcon
import com.example.ui.components.GoogleMaterialSwitch
import com.example.ui.components.M3ElevatedSurfaceCard
import com.example.ui.components.M3ExpressiveIconButton
import com.example.ui.components.M3ExpressiveMotion
import com.example.ui.components.M3PillBadge
import com.example.ui.components.M3TonalCard
import com.example.ui.components.rememberM3ExpressivePress
import com.example.ui.theme.M3Error
import com.example.ui.theme.M3ErrorContainer
import com.example.ui.theme.M3OnError
import com.example.ui.theme.M3OnErrorContainer
import com.example.ui.theme.M3OnPrimary
import com.example.ui.theme.M3OnPrimaryContainer
import com.example.ui.theme.M3OnSurface
import com.example.ui.theme.M3OnSurfaceVariant
import com.example.ui.theme.M3Primary
import com.example.ui.theme.M3PrimaryContainer
import com.example.ui.theme.M3PrimaryTint
import com.example.ui.theme.M3Surface
import com.example.ui.theme.M3SurfaceContainerHigh
import com.example.ui.theme.M3SurfaceContainerLow
import com.example.ui.theme.M3Warning
import com.example.ui.theme.M3WarningContainer
import com.example.util.AppLanguage
import com.example.util.BengaliUtils
import com.example.util.LocalAppLanguage
import com.example.util.SoundAndHaptics
import com.example.viewmodel.OneTimeScheduledSnooze
import java.util.Calendar

@Composable
fun AlarmModuleScreen(
    alarms: List<AlarmEntity>,
    currentTimeMillis: Long,
    oneTimeSnooze: OneTimeScheduledSnooze? = null,
    onCancelOneTimeSnooze: () -> Unit = {},
    onAddAlarmClick: () -> Unit,
    onEditAlarmClick: (AlarmEntity) -> Unit,
    onToggleAlarm: (AlarmEntity, Boolean) -> Unit,
    onDeleteAlarm: (Int) -> Unit,
    onTestAlarmClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isEn = lang == AppLanguage.ENGLISH

    val enabledAlarms = alarms.filter { it.isEnabled }
    val nextSoonestRemainingMs = enabledAlarms.minOfOrNull { alarm ->
        BengaliUtils.computeAlarmRemainingMillis(
            hour24 = alarm.hour24,
            minute = alarm.minute,
            daysSet = alarm.getDaysSet(),
            nowMillis = currentTimeMillis
        )
    }

    val nextAlarmCountdownValue = nextSoonestRemainingMs?.let {
        BengaliUtils.formatAlarmHeroCountdown(it, lang = lang)
    }

    val cal = Calendar.getInstance().apply { timeInMillis = currentTimeMillis }
    val (liveClockDigits, liveAmPm) = BengaliUtils.formatAlarmTime12Hr(
        cal.get(Calendar.HOUR_OF_DAY),
        cal.get(Calendar.MINUTE),
        lang
    )

    var alarmPendingDelete by remember { mutableStateOf<AlarmEntity?>(null) }

    val pendingDelete = alarmPendingDelete
    if (pendingDelete != null) {
        val (delDigits, delAmPm) = BengaliUtils.formatAlarmTime12Hr(pendingDelete.hour24, pendingDelete.minute, lang)
        val localizedDelLabel = BengaliUtils.localizeAlarmLabel(pendingDelete.label, lang)
        AlertDialog(
            onDismissRequest = { alarmPendingDelete = null },
            containerColor = M3Surface,
            shape = RoundedCornerShape(28.dp),
            icon = {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = null,
                    tint = M3Error
                )
            },
            title = {
                Text(
                    text = if (isEn) "Delete alarm?" else "অ্যালার্ম মুছে ফেলবেন?",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = M3OnSurface
                    )
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    M3TonalCard(
                        containerColor = M3ErrorContainer,
                        cornerRadius = 16.dp,
                        contentPadding = PaddingValues(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "$delDigits $delAmPm • $localizedDelLabel",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = M3OnErrorContainer,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                    Text(
                        text = if (isEn) {
                            "This alarm will be permanently removed from your schedule."
                        } else {
                            "কনফার্ম করলে এই অ্যালার্মটি তালিকা থেকে স্থায়ীভাবে ডিলিট হয়ে যাবে।"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(color = M3OnSurfaceVariant)
                    )
                }
            },
            confirmButton = {
                val confirmPress = rememberM3ExpressivePress(
                    pressedScale = 0.90f,
                    restingCorner = 50.dp,
                    pressedCorner = 16.dp
                )
                FilledTonalButton(
                    onClick = {
                        SoundAndHaptics.performMechanicalClick(context)
                        onDeleteAlarm(pendingDelete.id)
                        alarmPendingDelete = null
                    },
                    interactionSource = confirmPress.interactionSource,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = M3Error,
                        contentColor = M3OnError
                    ),
                    shape = RoundedCornerShape(confirmPress.cornerRadius),
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = confirmPress.scale
                            scaleY = confirmPress.scale
                        }
                        .testTag("confirm_delete_alarm_button")
                ) {
                    Text(if (isEn) "Delete" else "ডিলিট করুন")
                }
            },
            dismissButton = {
                val dismissPress = rememberM3ExpressivePress(
                    pressedScale = 0.90f,
                    restingCorner = 50.dp,
                    pressedCorner = 16.dp
                )
                TextButton(
                    onClick = {
                        SoundAndHaptics.performMechanicalClick(context)
                        alarmPendingDelete = null
                    },
                    interactionSource = dismissPress.interactionSource,
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = dismissPress.scale
                            scaleY = dismissPress.scale
                        }
                        .testTag("cancel_delete_alarm_button")
                ) {
                    Text(
                        text = if (isEn) "Cancel" else "বাতিল",
                        color = M3OnSurfaceVariant
                    )
                }
            },
            modifier = Modifier.testTag("delete_confirm_dialog")
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .testTag("alarm_list"),
            contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Authentic Google Clock Material 3 Live Hero Card
            item {
                M3TonalCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("alarm_hero_card"),
                    containerColor = M3PrimaryTint,
                    cornerRadius = 28.dp,
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            M3PillBadge(
                                text = if (isEn) {
                                    "${enabledAlarms.size} active"
                                } else {
                                    "${BengaliUtils.toBengaliDigits(enabledAlarms.size)} টি চালু"
                                },
                                containerColor = M3PrimaryContainer,
                                contentColor = M3OnPrimaryContainer
                            )

                            val previewPress = rememberM3ExpressivePress(
                                pressedScale = 0.90f,
                                restingCorner = 22.dp,
                                pressedCorner = 11.dp
                            )
                            FilledTonalButton(
                                onClick = {
                                    SoundAndHaptics.performMechanicalClick(context)
                                    onTestAlarmClick()
                                },
                                interactionSource = previewPress.interactionSource,
                                shape = RoundedCornerShape(previewPress.cornerRadius),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = M3Surface,
                                    contentColor = M3Primary
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .graphicsLayer {
                                        scaleX = previewPress.scale
                                        scaleY = previewPress.scale
                                    }
                                    .testTag("test_alarm_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.NotificationsActive,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isEn) "Ring preview" else "রিং প্রিভিউ",
                                    maxLines = 1,
                                    softWrap = false,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = liveClockDigits,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Visible,
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontSize = 40.sp,
                                        lineHeight = 46.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum",
                                        color = M3OnSurface
                                    ),
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                                Text(
                                    text = liveAmPm,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Visible,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 19.sp,
                                        color = M3Primary,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    modifier = Modifier.padding(bottom = 5.dp)
                                )
                            }

                            GoogleClockBrandIcon(
                                modifier = Modifier.size(52.dp),
                                liveTimeMillis = currentTimeMillis
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = M3Surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Alarm,
                                    contentDescription = null,
                                    tint = M3Primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                if (nextAlarmCountdownValue != null) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("next_alarm_countdown_banner"),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = if (isEn) "Next alarm in" else "পরবর্তী অ্যালার্ম বাকি",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = M3OnSurfaceVariant,
                                                fontWeight = FontWeight.Medium
                                            ),
                                            maxLines = 1
                                        )
                                        Text(
                                            text = nextAlarmCountdownValue,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = M3Primary,
                                                fontWeight = FontWeight.SemiBold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            maxLines = 2
                                        )
                                    }
                                } else {
                                    Text(
                                        text = if (isEn) "No active alarms scheduled" else "কোনো সক্রিয় অ্যালার্ম নেই",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = M3OnSurfaceVariant,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        maxLines = 1,
                                        modifier = Modifier.testTag("next_alarm_countdown_banner")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Optional Active Snooze Banner
            if (oneTimeSnooze != null) {
                item {
                    val snoozeRemaining = (oneTimeSnooze.triggerAtMillis - currentTimeMillis).coerceAtLeast(0L)
                    val snoozeCountdown = BengaliUtils.formatAlarmLiveCountdown(snoozeRemaining, compact = true, lang = lang)
                    val durLabel = BengaliUtils.formatSnoozeDurationLabel(oneTimeSnooze.snoozeMinutes, lang)
                    M3TonalCard(
                        containerColor = M3WarningContainer,
                        cornerRadius = 24.dp,
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("active_snooze_banner")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Snooze,
                                    contentDescription = null,
                                    tint = M3Warning
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = if (isEn) {
                                            "Snoozed ($durLabel) • ${oneTimeSnooze.targetTimeFormatted}"
                                        } else {
                                            "স্নুজ সেট ($durLabel পর) • ${oneTimeSnooze.targetTimeFormatted}"
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = M3OnSurface,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                    Text(
                                        text = snoozeCountdown,
                                        style = MaterialTheme.typography.bodySmall.copy(color = M3OnSurfaceVariant)
                                    )
                                }
                            }
                            M3ExpressiveIconButton(
                                onClick = onCancelOneTimeSnooze,
                                modifier = Modifier.testTag("cancel_snooze_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = if (isEn) "Cancel snooze" else "স্নুজ বাতিল করুন",
                                    tint = M3OnSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 3. Empty State
            if (alarms.isEmpty()) {
                item {
                    M3ElevatedSurfaceCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("empty_alarms_card"),
                        containerColor = M3SurfaceContainerLow,
                        contentPadding = PaddingValues(28.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AlarmOff,
                                contentDescription = null,
                                tint = M3OnSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = if (isEn) "No alarms yet" else "কোনো অ্যালার্ম নেই",
                                style = MaterialTheme.typography.titleMedium.copy(color = M3OnSurface)
                            )
                            Text(
                                text = if (isEn) {
                                    "Tap \"New alarm\" below to create your first schedule."
                                } else {
                                    "নিচের \"নতুন অ্যালার্ম\" বাটনে ট্যাপ করে প্রথম অ্যালার্ম সেট করুন।"
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(color = M3OnSurfaceVariant)
                            )
                        }
                    }
                }
            }

            // 4. Authentic Google Clock Material 3 Alarm Cards List
            itemsIndexed(alarms, key = { _, alarm -> alarm.id }) { index, alarm ->
                val (digits, amPm) = BengaliUtils.formatAlarmTime12Hr(alarm.hour24, alarm.minute, lang)
                val daysSet = alarm.getDaysSet()
                val daysSummary = BengaliUtils.formatDaysSummary(daysSet, lang)
                val soundLabel = SoundAndHaptics.getSoundDisplayName(alarm.soundType, alarm.customSoundName, lang)
                val isDefaultBellSound = alarm.customSoundUri.isNullOrBlank() &&
                    (alarm.soundType == "DEFAULT_BELL" || SoundAndHaptics.defaultSoundOptions.none { it.id == alarm.soundType })
                val alarmNumberText = BengaliUtils.formatNumber(index + 1, lang)
                val localizedLabel = BengaliUtils.localizeAlarmLabel(alarm.label, lang)
                val snoozeSummaryBadge = if (alarm.customSnoozeEnabled && alarm.customSnoozeMinutes != 30) {
                    val customShort = BengaliUtils.formatSnoozeDurationShort(alarm.customSnoozeMinutes, lang)
                    if (isEn) "30m + $customShort" else "৩০ মিঃ + $customShort"
                } else {
                    if (isEn) "30m snooze" else "৩০ মিঃ স্নুজ"
                }

                val remainingMs = if (alarm.isEnabled) {
                    BengaliUtils.computeAlarmRemainingMillis(
                        hour24 = alarm.hour24,
                        minute = alarm.minute,
                        daysSet = daysSet,
                        nowMillis = currentTimeMillis
                    )
                } else null

                val cardContainerColor by animateColorAsState(
                    targetValue = if (alarm.isEnabled) M3PrimaryTint else M3SurfaceContainerLow,
                    animationSpec = M3ExpressiveMotion.ColorEffectsSpring,
                    label = "alarmCardBg"
                )

                M3ElevatedSurfaceCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem()
                        .testTag("alarm_card_${alarm.id}"),
                    containerColor = cardContainerColor,
                    cornerRadius = 28.dp,
                    onClick = { onEditAlarmClick(alarm) },
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (alarm.isEnabled) M3PrimaryContainer else M3SurfaceContainerHigh
                                        )
                                        .testTag("alarm_number_badge_${index + 1}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = alarmNumberText,
                                        maxLines = 1,
                                        softWrap = false,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (alarm.isEnabled) M3OnPrimaryContainer else M3OnSurfaceVariant
                                        )
                                    )
                                }

                                Text(
                                    text = "$localizedLabel • $daysSummary",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (alarm.isEnabled) M3Primary else M3OnSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }

                            M3ExpressiveIconButton(
                                onClick = { alarmPendingDelete = alarm },
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("delete_alarm_${alarm.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = if (isEn) "Delete alarm" else "অ্যালার্ম ডিলিট করুন",
                                    tint = M3OnSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = digits,
                                    maxLines = 1,
                                    softWrap = false,
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontSize = 38.sp,
                                        lineHeight = 42.sp,
                                        fontWeight = if (alarm.isEnabled) FontWeight.SemiBold else FontWeight.Normal,
                                        fontFeatureSettings = "tnum",
                                        color = if (alarm.isEnabled) M3OnSurface else M3OnSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("alarm_time_${alarm.id}")
                                )
                                Text(
                                    text = amPm,
                                    maxLines = 1,
                                    softWrap = false,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = if (alarm.isEnabled) M3Primary else M3OnSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    modifier = Modifier.padding(bottom = 5.dp)
                                )
                            }

                            GoogleMaterialSwitch(
                                checked = alarm.isEnabled,
                                onCheckedChange = { checked ->
                                    onToggleAlarm(alarm, checked)
                                },
                                modifier = Modifier.testTag("alarm_toggle_${alarm.id}")
                            )
                        }

                        // Google Clock Day-of-Week Mini Circular Indicators + Countdown Pill
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val singleDays = if (isEn) BengaliUtils.daySingleCharEn else BengaliUtils.dayShortLabels
                                singleDays.forEachIndexed { idx, dChar ->
                                    val isDayOn = daysSet.contains(idx)
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isDayOn && alarm.isEnabled -> M3Primary
                                                    isDayOn -> M3SurfaceContainerHigh
                                                    else -> M3Surface.copy(alpha = 0.75f)
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = dChar,
                                            maxLines = 1,
                                            softWrap = false,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = when {
                                                    isDayOn && alarm.isEnabled -> M3OnPrimary
                                                    else -> M3OnSurfaceVariant
                                                }
                                            )
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(
                                visible = remainingMs != null,
                                enter = fadeIn() + expandVertically(spring(stiffness = Spring.StiffnessMediumLow)),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                if (remainingMs != null) {
                                    M3PillBadge(
                                        text = BengaliUtils.formatAlarmLiveCountdown(
                                            remainingMs,
                                            compact = true,
                                            lang = lang
                                        ),
                                        containerColor = M3Surface,
                                        contentColor = M3Primary
                                    )
                                }
                            }
                        }

                        // Snooze Summary Pill (Left-aligned, no sound name pill on home cards)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (alarm.customSnoozeEnabled) M3PrimaryContainer else M3Surface.copy(alpha = 0.85f),
                                modifier = Modifier.testTag("alarm_snooze_badge_${alarm.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Snooze,
                                        contentDescription = null,
                                        tint = if (alarm.customSnoozeEnabled) M3Primary else M3OnSurfaceVariant,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = snoozeSummaryBadge,
                                        maxLines = 1,
                                        softWrap = false,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (alarm.customSnoozeEnabled) M3OnPrimaryContainer else M3OnSurfaceVariant,
                                            fontWeight = if (alarm.customSnoozeEnabled) FontWeight.SemiBold else FontWeight.Medium
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Google Clock Material 3 Expressive Morphing Extended FAB
        val fabPressState = rememberM3ExpressivePress(
            pressedScale = 0.89f,
            restingCorner = 24.dp,
            pressedCorner = 12.dp
        )
        ExtendedFloatingActionButton(
            onClick = {
                SoundAndHaptics.performMechanicalClick(context)
                onAddAlarmClick()
            },
            interactionSource = fabPressState.interactionSource,
            shape = RoundedCornerShape(fabPressState.cornerRadius),
            containerColor = M3Primary,
            contentColor = M3OnPrimary,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null
                )
            },
            text = {
                Text(
                    text = if (isEn) "New alarm" else "নতুন অ্যালার্ম",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = M3OnPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp)
                .graphicsLayer {
                    scaleX = fabPressState.scale
                    scaleY = fabPressState.scale
                }
                .testTag("add_alarm_button")
        )
    }
}

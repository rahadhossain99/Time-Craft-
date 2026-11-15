package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Snooze
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AlarmEntity
import com.example.ui.components.GoogleMaterialSwitch
import com.example.ui.components.M3ExpressiveIconButton
import com.example.ui.components.M3PillBadge
import com.example.ui.components.M3PrimaryPillButton
import com.example.ui.components.M3TonalCard
import com.example.ui.components.M3TonalPillButton
import com.example.ui.components.rememberM3ExpressivePress
import com.example.ui.theme.M3Background
import com.example.ui.theme.M3ErrorContainer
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
import com.example.ui.theme.M3SurfaceContainer
import com.example.ui.theme.M3SurfaceContainerHigh
import com.example.ui.theme.M3SurfaceContainerLow
import com.example.util.AppLanguage
import com.example.util.BengaliUtils
import com.example.util.LocalAppLanguage
import com.example.util.SoundAndHaptics
import com.example.util.UploadedCustomSound
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AddEditAlarmSheet(
    existingAlarm: AlarmEntity?,
    onDismiss: () -> Unit,
    onSave: (
        id: Int,
        hour24: Int,
        minute: Int,
        label: String,
        daysSet: Set<Int>,
        soundType: String,
        customSoundUri: String,
        customSoundName: String,
        ringDurationMinutes: Int,
        customSnoozeEnabled: Boolean,
        customSnoozeMinutes: Int
    ) -> Unit
) {
    BackHandler(onBack = onDismiss)
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isEn = lang == AppLanguage.ENGLISH

    DisposableEffect(Unit) {
        onDispose {
            SoundAndHaptics.stopAllPlayback(forceStopAlarm = false)
        }
    }

    val initialHour24 = existingAlarm?.hour24 ?: 7
    val initialIsPm = initialHour24 >= 12
    val initialHour12 = when {
        initialHour24 == 0 -> 12
        initialHour24 > 12 -> initialHour24 - 12
        else -> initialHour24
    }

    val initialMinuteVal = existingAlarm?.minute ?: 0
    val initialLabelVal = remember(existingAlarm, lang) {
        val raw = existingAlarm?.label ?: if (isEn) "Morning Start" else "ভোরের শুরু"
        BengaliUtils.localizeAlarmLabel(raw, lang)
    }
    val initialDaysVal = remember(existingAlarm) {
        existingAlarm?.getDaysSet() ?: setOf(0, 1, 2, 3, 4, 5)
    }
    val initialSoundTypeVal = remember(existingAlarm) {
        val raw = existingAlarm?.soundType ?: "DEFAULT_BELL"
        if (raw == "CUSTOM" || SoundAndHaptics.defaultSoundOptions.any { it.id == raw }) raw else "DEFAULT_BELL"
    }
    val initialCustomUriVal = existingAlarm?.customSoundUri ?: ""
    val initialRingDurationVal = existingAlarm?.ringDurationMinutes ?: 1
    val initialCustomSnoozeEnabledVal = existingAlarm?.customSnoozeEnabled ?: false
    val presetSnoozeOptions = listOf(10, 20, 40, 50, 60, 120)
    val initialSnoozeTotalMins = (existingAlarm?.customSnoozeMinutes ?: 20).let {
        if (presetSnoozeOptions.contains(it)) it else 20
    }

    var hour12 by remember(existingAlarm) { mutableIntStateOf(initialHour12) }
    var minute by remember(existingAlarm) { mutableIntStateOf(initialMinuteVal) }
    var isPm by remember(existingAlarm) { mutableStateOf(initialIsPm) }
    var isSelectingHourOnDial by remember { mutableStateOf(true) }
    var isDialTouchActive by remember { mutableStateOf(false) }

    var label by remember(existingAlarm) { mutableStateOf(initialLabelVal) }
    var selectedDays by remember(existingAlarm) { mutableStateOf(initialDaysVal) }
    var soundType by remember(existingAlarm) { mutableStateOf(initialSoundTypeVal) }
    var customSoundUri by remember(existingAlarm) { mutableStateOf(initialCustomUriVal) }
    var customSoundName by remember(existingAlarm) {
        mutableStateOf(existingAlarm?.customSoundName ?: "")
    }
    var ringDurationMinutes by remember(existingAlarm) { mutableIntStateOf(initialRingDurationVal) }

    var uploadedSoundsList by remember(existingAlarm) {
        mutableStateOf(
            SoundAndHaptics.getUploadedCustomSounds(
                context = context,
                currentCustomUri = existingAlarm?.customSoundUri ?: "",
                currentCustomName = existingAlarm?.customSoundName ?: ""
            )
        )
    }

    var isSoundListExpanded by remember { mutableStateOf(false) }
    var previewingKey by remember { mutableStateOf<String?>(null) }

    var customSnoozeEnabled by remember(existingAlarm) {
        mutableStateOf(initialCustomSnoozeEnabledVal)
    }
    var selectedSnoozeMinutes by remember(existingAlarm) {
        mutableIntStateOf(initialSnoozeTotalMins)
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Throwable) {
            }
            val imported = SoundAndHaptics.importCustomAudioFromUri(context, uri)
            if (imported != null) {
                customSoundUri = imported.first
                customSoundName = imported.second
                soundType = "CUSTOM"
                uploadedSoundsList = SoundAndHaptics.getUploadedCustomSounds(
                    context = context,
                    currentCustomUri = imported.first,
                    currentCustomName = imported.second
                )
                previewingKey = "CUSTOM_${imported.first}"
                SoundAndHaptics.startSoundPlayback(
                    context = context,
                    soundType = "CUSTOM",
                    customSoundUriOrPath = imported.first,
                    loop = false
                ) {
                    previewingKey = null
                }
            }
        }
    }

    val computedHour24 = when {
        !isPm && hour12 == 12 -> 0
        !isPm -> hour12
        isPm && hour12 == 12 -> 12
        else -> hour12 + 12
    }

    val hasAnyModification =
        computedHour24 != initialHour24 ||
            minute != initialMinuteVal ||
            label.trim() != initialLabelVal.trim() ||
            selectedDays != initialDaysVal ||
            soundType != initialSoundTypeVal ||
            customSoundUri != initialCustomUriVal ||
            ringDurationMinutes != initialRingDurationVal ||
            customSnoozeEnabled != initialCustomSnoozeEnabledVal ||
            selectedSnoozeMinutes != initialSnoozeTotalMins

    val saveBtnContainerColor = if (hasAnyModification) M3Primary else M3SurfaceContainerHigh
    val saveBtnContentColor = if (hasAnyModification) M3OnPrimary else M3OnSurfaceVariant

    fun saveAndExit() {
        SoundAndHaptics.stopAllPlayback(forceStopAlarm = false)
        val safeCustomMins = selectedSnoozeMinutes.coerceIn(1, 1440)
        val defaultLabel = if (isEn) "Alarm" else "অ্যালার্ম"
        onSave(
            existingAlarm?.id ?: 0,
            computedHour24,
            minute,
            label.ifBlank { defaultLabel },
            selectedDays,
            soundType,
            customSoundUri,
            customSoundName,
            ringDurationMinutes.coerceIn(1, 5),
            customSnoozeEnabled,
            safeCustomMins
        )
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("add_edit_alarm_page"),
        containerColor = M3Background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = M3Background),
                navigationIcon = {
                    M3ExpressiveIconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("back_alarm_sheet_button")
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
                        text = if (existingAlarm == null) {
                            if (isEn) "New alarm" else "নতুন অ্যালার্ম"
                        } else {
                            if (isEn) "Edit alarm" else "অ্যালার্ম এডিট"
                        },
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = M3OnSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                },
                actions = {
                    M3PrimaryPillButton(
                        onClick = { saveAndExit() },
                        containerColor = saveBtnContainerColor,
                        contentColor = saveBtnContentColor,
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .testTag("top_save_alarm_button")
                    ) {
                        Text(
                            text = if (isEn) "Save" else "সেভ",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = saveBtnContentColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                // Disable parent vertical scroll while rotating the clock dial so it never scrolls down!
                .verticalScroll(rememberScrollState(), enabled = !isDialTouchActive)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Official Google Material 3 TimePicker Card
            M3TonalCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = M3SurfaceContainerLow,
                cornerRadius = 28.dp,
                contentPadding = PaddingValues(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Digital Readout + AM/PM Pill Switcher
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val hourBoxBg by animateColorAsState(
                            targetValue = if (isSelectingHourOnDial) M3PrimaryContainer else M3Surface,
                            animationSpec = tween(180),
                            label = "hourBoxBg"
                        )
                        val hourBoxPress = rememberM3ExpressivePress(
                            pressedScale = 0.93f,
                            restingCorner = 18.dp,
                            pressedCorner = 12.dp
                        )
                        Surface(
                            onClick = {
                                SoundAndHaptics.performMechanicalClick(context)
                                isSelectingHourOnDial = true
                            },
                            interactionSource = hourBoxPress.interactionSource,
                            shape = RoundedCornerShape(hourBoxPress.cornerRadius),
                            color = hourBoxBg,
                            border = if (isSelectingHourOnDial) BorderStroke(2.dp, M3Primary) else null,
                            modifier = Modifier
                                .size(width = 88.dp, height = 68.dp)
                                .graphicsLayer {
                                    scaleX = hourBoxPress.scale
                                    scaleY = hourBoxPress.scale
                                }
                                .testTag("dial_mode_hour")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = BengaliUtils.formatTwoDigits(hour12, lang),
                                    maxLines = 1,
                                    softWrap = false,
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontSize = 38.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelectingHourOnDial) M3OnPrimaryContainer else M3OnSurface
                                    )
                                )
                            }
                        }

                        Text(
                            text = ":",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = M3OnSurface
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        val minBoxBg by animateColorAsState(
                            targetValue = if (!isSelectingHourOnDial) M3PrimaryContainer else M3Surface,
                            animationSpec = tween(180),
                            label = "minBoxBg"
                        )
                        val minBoxPress = rememberM3ExpressivePress(
                            pressedScale = 0.93f,
                            restingCorner = 18.dp,
                            pressedCorner = 12.dp
                        )
                        Surface(
                            onClick = {
                                SoundAndHaptics.performMechanicalClick(context)
                                isSelectingHourOnDial = false
                            },
                            interactionSource = minBoxPress.interactionSource,
                            shape = RoundedCornerShape(minBoxPress.cornerRadius),
                            color = minBoxBg,
                            border = if (!isSelectingHourOnDial) BorderStroke(2.dp, M3Primary) else null,
                            modifier = Modifier
                                .size(width = 88.dp, height = 68.dp)
                                .graphicsLayer {
                                    scaleX = minBoxPress.scale
                                    scaleY = minBoxPress.scale
                                }
                                .testTag("dial_mode_minute")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = BengaliUtils.formatTwoDigits(minute, lang),
                                    maxLines = 1,
                                    softWrap = false,
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontSize = 38.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (!isSelectingHourOnDial) M3OnPrimaryContainer else M3OnSurface
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Vertical AM / PM Pill Toggle (Google Material 3 style)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = M3Surface
                        ) {
                            Column(
                                modifier = Modifier.padding(3.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                listOf(false to "AM", true to "PM").forEach { (pmFlag, labelText) ->
                                    val selected = isPm == pmFlag
                                    val amPmPress = rememberM3ExpressivePress(
                                        pressedScale = 0.91f,
                                        restingCorner = 11.dp,
                                        pressedCorner = 8.dp
                                    )
                                    val amPmBg by animateColorAsState(
                                        targetValue = if (selected) M3PrimaryContainer else Color.Transparent,
                                        animationSpec = tween(160),
                                        label = "amPmBg_$labelText"
                                    )
                                    Surface(
                                        onClick = {
                                            SoundAndHaptics.performMechanicalClick(context)
                                            isPm = pmFlag
                                        },
                                        interactionSource = amPmPress.interactionSource,
                                        shape = RoundedCornerShape(amPmPress.cornerRadius),
                                        color = amPmBg,
                                        modifier = Modifier
                                            .width(52.dp)
                                            .graphicsLayer {
                                                scaleX = amPmPress.scale
                                                scaleY = amPmPress.scale
                                            }
                                            .testTag("toggle_$labelText")
                                    ) {
                                        Text(
                                            text = labelText,
                                            textAlign = TextAlign.Center,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                color = if (selected) M3OnPrimaryContainer else M3OnSurfaceVariant,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            modifier = Modifier.padding(vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Circular Google Material 3 Analog Clock Dial (360° Smooth Rotation — Manual Hour/Minute Switch Only)
                    MaterialInteractiveClockDial(
                        isSelectingHour = isSelectingHourOnDial,
                        hour12 = hour12,
                        minute = minute,
                        lang = lang,
                        onTouchActiveChanged = { active ->
                            isDialTouchActive = active
                        },
                        onHourSelected = { h, _ ->
                            if (hour12 != h) {
                                SoundAndHaptics.performMechanicalClick(context)
                            }
                            hour12 = h
                            // Intentionally stay on the 12-hour dial until the user taps the Minute box above
                        },
                        onMinuteSelected = { m, _ ->
                            if (minute != m) {
                                SoundAndHaptics.performMechanicalClick(context)
                            }
                            minute = m
                        }
                    )
                }
            }

            // 2. Alarm Name Input + 7 Quick-Select Preset Chips Card
            M3TonalCard(
                containerColor = M3SurfaceContainerLow,
                cornerRadius = 28.dp,
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it },
                        singleLine = true,
                        label = { Text(if (isEn) "Alarm label" else "অ্যালার্মের নাম") },
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = M3Primary,
                            unfocusedBorderColor = M3OutlineVariant,
                            focusedContainerColor = M3Surface,
                            unfocusedContainerColor = M3Surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("alarm_label_input")
                    )

                    Text(
                        text = if (isEn) "Quick select label" else "এক ট্যাপে নাম সিলেক্ট করুন",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = M3OnSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val presetNames = BengaliUtils.presetAlarmLabels(lang)
                        presetNames.forEachIndexed { idx, presetName ->
                            val isSelected = label.trim().equals(presetName, ignoreCase = true)
                            val labelChipPress = rememberM3ExpressivePress(
                                pressedScale = 0.90f,
                                restingCorner = 50.dp,
                                pressedCorner = 14.dp
                            )
                            Surface(
                                onClick = {
                                    SoundAndHaptics.performMechanicalClick(context)
                                    label = presetName
                                },
                                interactionSource = labelChipPress.interactionSource,
                                shape = RoundedCornerShape(labelChipPress.cornerRadius),
                                color = if (isSelected || labelChipPress.isPressedOrDipping) M3PrimaryContainer else M3Surface,
                                border = if (isSelected) BorderStroke(1.2.dp, M3Primary) else null,
                                modifier = Modifier
                                    .height(38.dp)
                                    .graphicsLayer {
                                        scaleX = labelChipPress.scale
                                        scaleY = labelChipPress.scale
                                    }
                                    .testTag("preset_alarm_label_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = M3Primary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Text(
                                        text = presetName,
                                        maxLines = 1,
                                        softWrap = false,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = if (isSelected) M3OnPrimaryContainer else M3OnSurface,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Repeat Days Selection Card (Borderless Google M3 Tonal Card)
            M3TonalCard(
                containerColor = M3SurfaceContainerLow,
                cornerRadius = 28.dp,
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isEn) "Repeat" else "সপ্তাহের দিন",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = M3OnSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Text(
                            text = BengaliUtils.formatDaysSummary(selectedDays, lang),
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = M3Primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val dayLabels = BengaliUtils.dayChipLabels(lang)
                        dayLabels.forEachIndexed { idx, dayText ->
                            val isSelected = selectedDays.contains(idx)
                            val dayChipPress = rememberM3ExpressivePress(
                                pressedScale = 0.86f,
                                restingCorner = 24.dp,
                                pressedCorner = 12.dp
                            )
                            val dayChipBg by animateColorAsState(
                                targetValue = when {
                                    isSelected -> M3Primary
                                    dayChipPress.isPressedOrDipping -> M3PrimaryContainer
                                    else -> M3Surface
                                },
                                animationSpec = tween(150),
                                label = "dayChipBg_$idx"
                            )
                            Surface(
                                onClick = {
                                    SoundAndHaptics.performMechanicalClick(context)
                                    selectedDays = if (isSelected) selectedDays - idx else selectedDays + idx
                                },
                                interactionSource = dayChipPress.interactionSource,
                                shape = RoundedCornerShape(dayChipPress.cornerRadius),
                                color = dayChipBg,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .graphicsLayer {
                                        scaleX = dayChipPress.scale
                                        scaleY = dayChipPress.scale
                                    }
                                    .testTag("day_chip_$idx")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = dayText,
                                        maxLines = 1,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (isSelected) M3OnPrimary else M3OnSurface,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val presets = listOf(
                            (if (isEn) "Every day" else "প্রতিদিন") to setOf(0, 1, 2, 3, 4, 5, 6),
                            (if (isEn) "Sun – Thu" else "রবি - বৃহঃ") to setOf(1, 2, 3, 4, 5),
                            (if (isEn) "Once" else "একবার") to emptySet()
                        )
                        presets.forEach { (presetLabel, presetSet) ->
                            val isPresetSelected = selectedDays == presetSet
                            val repeatPresetPress = rememberM3ExpressivePress(
                                pressedScale = 0.91f,
                                restingCorner = 50.dp,
                                pressedCorner = 14.dp
                            )
                            Surface(
                                onClick = {
                                    SoundAndHaptics.performMechanicalClick(context)
                                    selectedDays = presetSet
                                },
                                interactionSource = repeatPresetPress.interactionSource,
                                shape = RoundedCornerShape(repeatPresetPress.cornerRadius),
                                color = if (isPresetSelected || repeatPresetPress.isPressedOrDipping) M3PrimaryContainer else M3Surface,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .graphicsLayer {
                                        scaleX = repeatPresetPress.scale
                                        scaleY = repeatPresetPress.scale
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = presetLabel,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = if (isPresetSelected) M3OnPrimaryContainer else M3OnSurfaceVariant,
                                            fontWeight = if (isPresetSelected) FontWeight.SemiBold else FontWeight.Medium
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Sound Picker & Ring Duration Card
            M3TonalCard(
                containerColor = M3SurfaceContainerLow,
                cornerRadius = 28.dp,
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    val soundSelectorPress = rememberM3ExpressivePress(
                        pressedScale = 0.96f,
                        restingCorner = 20.dp,
                        pressedCorner = 14.dp
                    )
                    Surface(
                        onClick = {
                            SoundAndHaptics.performMechanicalClick(context)
                            isSoundListExpanded = !isSoundListExpanded
                            if (!isSoundListExpanded && previewingKey != null) {
                                SoundAndHaptics.stopAllPlayback(forceStopAlarm = false)
                                previewingKey = null
                            }
                        },
                        interactionSource = soundSelectorPress.interactionSource,
                        shape = RoundedCornerShape(soundSelectorPress.cornerRadius),
                        color = if (soundSelectorPress.isPressedOrDipping) M3SurfaceContainerHigh else M3Surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = soundSelectorPress.scale
                                scaleY = soundSelectorPress.scale
                            }
                            .testTag("toggle_sound_selector")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MusicNote,
                                    contentDescription = null,
                                    tint = M3Primary
                                )
                                Column {
                                    Text(
                                        text = if (isEn) "Alarm sound" else "অ্যালার্মের সাউন্ড",
                                        style = MaterialTheme.typography.labelSmall.copy(color = M3OnSurfaceVariant)
                                    )
                                    Text(
                                        text = SoundAndHaptics.getSoundDisplayName(soundType, customSoundName, lang),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = M3OnSurface,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (isSoundListExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null,
                                tint = M3OnSurfaceVariant
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = isSoundListExpanded,
                        enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                        exit = shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            M3TonalPillButton(
                                onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                                containerColor = M3PrimaryContainer,
                                contentColor = M3OnPrimaryContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("upload_custom_sound_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.UploadFile,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isEn) "Choose audio from device" else "ফোন থেকে নিজের সাউন্ড বেছে নিন",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }

                            if (uploadedSoundsList.isNotEmpty()) {
                                uploadedSoundsList.forEach { uploaded ->
                                    val isChosen = soundType == "CUSTOM" && customSoundUri == uploaded.filePath
                                    val key = "CUSTOM_${uploaded.filePath}"
                                    val isPlaying = previewingKey == key
                                    SwipeLeftToDeleteUploadedSoundCard(
                                        uploadedSound = uploaded,
                                        isSelected = isChosen,
                                        isPlaying = isPlaying,
                                        isEn = isEn,
                                        onTogglePlayAndSelect = {
                                            if (isPlaying) {
                                                SoundAndHaptics.stopAllPlayback(forceStopAlarm = false)
                                                previewingKey = null
                                            } else {
                                                soundType = "CUSTOM"
                                                customSoundUri = uploaded.filePath
                                                customSoundName = uploaded.displayName
                                                previewingKey = key
                                                SoundAndHaptics.startSoundPlayback(
                                                    context = context,
                                                    soundType = "CUSTOM",
                                                    customSoundUriOrPath = uploaded.filePath,
                                                    loop = false
                                                ) { previewingKey = null }
                                            }
                                        },
                                        onDelete = {
                                            val updated = SoundAndHaptics.deleteUploadedCustomSound(
                                                context,
                                                uploaded.filePath
                                            )
                                            uploadedSoundsList = updated
                                            if (isChosen) {
                                                soundType = "DEFAULT_BELL"
                                                customSoundUri = ""
                                                customSoundName = ""
                                            }
                                            if (previewingKey == key) previewingKey = null
                                        }
                                    )
                                }
                            }

                            SoundAndHaptics.defaultSoundOptions.forEach { option ->
                                val isSelected = soundType == option.id
                                val isPlaying = previewingKey == option.id
                                val soundOptionPress = rememberM3ExpressivePress(
                                    pressedScale = 0.96f,
                                    restingCorner = 18.dp,
                                    pressedCorner = 12.dp
                                )
                                Surface(
                                    onClick = {
                                        if (isPlaying) {
                                            SoundAndHaptics.stopAllPlayback(forceStopAlarm = false)
                                            previewingKey = null
                                        } else {
                                            soundType = option.id
                                            previewingKey = option.id
                                            SoundAndHaptics.startSoundPlayback(
                                                context = context,
                                                soundType = option.id,
                                                loop = false
                                            ) { previewingKey = null }
                                        }
                                    },
                                    interactionSource = soundOptionPress.interactionSource,
                                    shape = RoundedCornerShape(soundOptionPress.cornerRadius),
                                    color = if (isSelected || soundOptionPress.isPressedOrDipping) M3PrimaryContainer else M3Surface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .graphicsLayer {
                                            scaleX = soundOptionPress.scale
                                            scaleY = soundOptionPress.scale
                                        }
                                        .testTag("sound_option_${option.id}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 13.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = M3Primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Text(
                                                text = SoundAndHaptics.getLocalizedTitle(option, lang),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    color = if (isSelected) M3OnPrimaryContainer else M3OnSurface,
                                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                                )
                                            )
                                        }

                                        if (isPlaying) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                    contentDescription = if (isEn) "Playing, tap to stop" else "বাজছে, বন্ধ করতে ট্যাপ করুন",
                                                    tint = M3Primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = if (isEn) "Playing" else "বাজছে",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = M3Primary,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Ring Duration Selector (Borderless Google M3 Pills)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (isEn) "Ring duration" else "কতক্ষণ বাজবে",
                            style = MaterialTheme.typography.labelMedium.copy(color = M3OnSurfaceVariant)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(1, 2, 3, 5).forEach { mins ->
                                val selected = ringDurationMinutes == mins
                                val chipLabel = if (isEn) "${mins}m" else "${BengaliUtils.toBengaliDigits(mins)} মিঃ"
                                val durationChipPress = rememberM3ExpressivePress(
                                    pressedScale = 0.90f,
                                    restingCorner = 50.dp,
                                    pressedCorner = 14.dp
                                )
                                Surface(
                                    onClick = {
                                        SoundAndHaptics.performMechanicalClick(context)
                                        ringDurationMinutes = mins
                                    },
                                    interactionSource = durationChipPress.interactionSource,
                                    shape = RoundedCornerShape(durationChipPress.cornerRadius),
                                    color = if (selected || durationChipPress.isPressedOrDipping) M3PrimaryContainer else M3Surface,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .graphicsLayer {
                                            scaleX = durationChipPress.scale
                                            scaleY = durationChipPress.scale
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = chipLabel,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                color = if (selected) M3OnPrimaryContainer else M3OnSurface,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Clean Google Material 3 Snooze Duration Card (Preset Chips + Live 30m & Custom Snooze Preview)
            M3TonalCard(
                containerColor = M3SurfaceContainerLow,
                cornerRadius = 28.dp,
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Snooze,
                                contentDescription = null,
                                tint = M3Primary
                            )
                            Column {
                                Text(
                                    text = if (isEn) "Custom snooze time" else "কাস্টম স্নুজ সময়",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = M3OnSurface,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Text(
                                    text = if (customSnoozeEnabled) {
                                        val selectedText = BengaliUtils.formatSnoozeDurationLabel(selectedSnoozeMinutes, lang)
                                        if (isEn) {
                                            "30 min + $selectedText on screen & notification"
                                        } else {
                                            "৩০ মিনিটের পাশাপাশি $selectedText স্নুজ শো করবে"
                                        }
                                    } else {
                                        if (isEn) "Default (30 min only)" else "ডিফল্ট (শুধু ৩০ মিনিট শো করবে)"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(color = M3OnSurfaceVariant)
                                )
                            }
                        }
                        GoogleMaterialSwitch(
                            checked = customSnoozeEnabled,
                            onCheckedChange = { checked ->
                                customSnoozeEnabled = checked
                            },
                            modifier = Modifier.testTag("custom_snooze_switch")
                        )
                    }

                    AnimatedVisibility(
                        visible = customSnoozeEnabled,
                        enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                        exit = shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                presetSnoozeOptions.forEach { mins ->
                                    val selected = selectedSnoozeMinutes == mins
                                    val snoozeChipPress = rememberM3ExpressivePress(
                                        pressedScale = 0.90f,
                                        restingCorner = 50.dp,
                                        pressedCorner = 14.dp
                                    )
                                    Surface(
                                        onClick = {
                                            SoundAndHaptics.performMechanicalClick(context)
                                            selectedSnoozeMinutes = mins
                                        },
                                        interactionSource = snoozeChipPress.interactionSource,
                                        shape = RoundedCornerShape(snoozeChipPress.cornerRadius),
                                        color = if (selected || snoozeChipPress.isPressedOrDipping) M3PrimaryContainer else M3Surface,
                                        border = if (selected) BorderStroke(1.2.dp, M3Primary) else null,
                                        modifier = Modifier
                                            .height(38.dp)
                                            .graphicsLayer {
                                                scaleX = snoozeChipPress.scale
                                                scaleY = snoozeChipPress.scale
                                            }
                                            .testTag("snooze_preset_chip_$mins")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(horizontal = 14.dp)
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = M3Primary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                            Text(
                                                text = BengaliUtils.formatSnoozeDurationShort(mins, lang),
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    color = if (selected) M3OnPrimaryContainer else M3OnSurface,
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            // Live Preview of Screen & Notification Snooze Buttons (30m + Selected Custom Minute)
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = M3Surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("snooze_live_preview_box")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (isEn) {
                                            "Active on Ring Screen & Notification:"
                                        } else {
                                            "রিং স্ক্রিন ও নোটিফিকেশনে শো করবে:"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = M3OnSurfaceVariant,
                                            fontWeight = FontWeight.Medium
                                        )
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val selectedFullLabel = BengaliUtils.formatSnoozeDurationLabel(selectedSnoozeMinutes, lang)
                                        M3PillBadge(
                                            text = if (isEn) "1. Snooze $selectedFullLabel" else "১. $selectedFullLabel স্নুজ",
                                            containerColor = M3PrimaryContainer,
                                            contentColor = M3OnPrimaryContainer
                                        )
                                        M3PillBadge(
                                            text = if (isEn) "2. Snooze 30 min" else "২. ৩০ মিনিট স্নুজ",
                                            containerColor = M3PrimaryTint,
                                            contentColor = M3Primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Save Pill Button (Lights up Google Blue once edited/modified)
            M3PrimaryPillButton(
                onClick = { saveAndExit() },
                containerColor = saveBtnContainerColor,
                contentColor = saveBtnContentColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("bottom_save_alarm_button")
            ) {
                Icon(imageVector = Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isEn) "Save alarm" else "অ্যালার্ম সেভ করুন",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = saveBtnContentColor,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * Official Google Material 3 Analog Clock Dial.
 * Immediately consumes all pointer events via `awaitEachGesture` and disables parent scroll
 * so the user can rotate 360° smoothly around all 12 hours or 60 minutes without scrolling the screen.
 */
@Composable
private fun MaterialInteractiveClockDial(
    isSelectingHour: Boolean,
    hour12: Int,
    minute: Int,
    lang: AppLanguage,
    onTouchActiveChanged: (Boolean) -> Unit,
    onHourSelected: (Int, Boolean) -> Unit,
    onMinuteSelected: (Int, Boolean) -> Unit
) {
    val dialSize = 248.dp
    val density = LocalDensity.current

    val currentSelectingHour by rememberUpdatedState(isSelectingHour)
    val currentOnHourSelected by rememberUpdatedState(onHourSelected)
    val currentOnMinuteSelected by rememberUpdatedState(onMinuteSelected)
    val currentOnTouchActiveChanged by rememberUpdatedState(onTouchActiveChanged)

    fun resolveTouch(offset: Offset, width: Float, height: Float, finished: Boolean) {
        val cx = width / 2f
        val cy = height / 2f
        val dx = offset.x - cx
        val dy = offset.y - cy
        var angleDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 90.0
        if (angleDeg < 0) angleDeg += 360.0

        if (currentSelectingHour) {
            val step = ((angleDeg + 15.0) / 30.0).toInt() % 12
            val h = if (step == 0) 12 else step
            currentOnHourSelected(h, finished)
        } else {
            val m = ((angleDeg + 3.0) / 6.0).toInt() % 60
            currentOnMinuteSelected(m, finished)
        }
    }

    val selectedAngleDeg = if (isSelectingHour) {
        (hour12 % 12) * 30f - 90f
    } else {
        minute * 6f - 90f
    }
    val animatedDialAngle = remember { Animatable(selectedAngleDeg) }
    LaunchedEffect(selectedAngleDeg) {
        val current = animatedDialAngle.value
        var diff = (selectedAngleDeg - current) % 360f
        if (diff > 180f) diff -= 360f
        if (diff < -180f) diff += 360f
        animatedDialAngle.animateTo(
            targetValue = current + diff,
            animationSpec = spring(
                dampingRatio = 0.74f,
                stiffness = 860f
            )
        )
    }

    val dialRadiusDp = (dialSize / 2) - 4.dp
    val numberOrbitRadiusDp = dialRadiusDp - 30.dp

    Box(
        modifier = Modifier
            .size(dialSize)
            .testTag("circular_clock_dial")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    currentOnTouchActiveChanged(true)
                    try {
                        resolveTouch(down.position, size.width.toFloat(), size.height.toFloat(), false)
                        var lastPos = down.position
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
                            if (change == null || !change.pressed) {
                                resolveTouch(lastPos, size.width.toFloat(), size.height.toFloat(), true)
                                break
                            }
                            lastPos = change.position
                            event.changes.forEach { it.consume() }
                            resolveTouch(lastPos, size.width.toFloat(), size.height.toFloat(), false)
                        }
                    } finally {
                        currentOnTouchActiveChanged(false)
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // 1. Background Circle + Selector Arm + Selector Circle
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val radius = dialRadiusDp.toPx()
            val numberRadius = numberOrbitRadiusDp.toPx()
            val thumbRadius = 21.dp.toPx()

            drawCircle(
                color = M3PrimaryTint,
                radius = radius,
                center = Offset(cx, cy)
            )

            val rad = Math.toRadians(animatedDialAngle.value.toDouble())
            val cosA = cos(rad).toFloat()
            val sinA = sin(rad).toFloat()

            val armEndR = (numberRadius - thumbRadius).coerceAtLeast(0f)
            val armEndX = cx + armEndR * cosA
            val armEndY = cy + armEndR * sinA

            val thumbCenterX = cx + numberRadius * cosA
            val thumbCenterY = cy + numberRadius * sinA

            // Selector Arm (stops cleanly at the edge of the selector circle)
            drawLine(
                color = M3Primary,
                start = Offset(cx, cy),
                end = Offset(armEndX, armEndY),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Center Pivot Dot
            drawCircle(
                color = M3Primary,
                radius = 4.dp.toPx(),
                center = Offset(cx, cy)
            )

            // Selected Hour/Minute Circle
            drawCircle(
                color = M3Primary,
                radius = thumbRadius,
                center = Offset(thumbCenterX, thumbCenterY)
            )

            // If a non-multiple-of-5 minute is selected, show a small contrasting inner dot
            if (!isSelectingHour && minute % 5 != 0) {
                drawCircle(
                    color = M3OnPrimary,
                    radius = 4.dp.toPx(),
                    center = Offset(thumbCenterX, thumbCenterY)
                )
            }
        }

        // 2. Crisp Compose Text Labels Around the 12 Dial Positions
        val orbitPx = with(density) { numberOrbitRadiusDp.toPx() }
        for (index in 0 until 12) {
            val value = if (isSelectingHour) {
                if (index == 0) 12 else index
            } else {
                index * 5
            }
            val deg = index * 30.0 - 90.0
            val rad = Math.toRadians(deg)
            val offsetX = (orbitPx * cos(rad)).roundToInt()
            val offsetY = (orbitPx * sin(rad)).roundToInt()

            val isSelected = if (isSelectingHour) {
                hour12 == value
            } else {
                minute == value
            }

            val labelText = if (isSelectingHour) {
                BengaliUtils.formatNumber(value, lang)
            } else {
                BengaliUtils.formatTwoDigits(value, lang)
            }

            Box(
                modifier = Modifier
                    .offset { IntOffset(offsetX, offsetY) }
                    .size(42.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = labelText,
                    maxLines = 1,
                    softWrap = false,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) M3OnPrimary else M3OnSurface
                    )
                )
            }
        }
    }
}

@Composable
private fun SwipeLeftToDeleteUploadedSoundCard(
    uploadedSound: UploadedCustomSound,
    isSelected: Boolean,
    isPlaying: Boolean,
    isEn: Boolean,
    onTogglePlayAndSelect: () -> Unit,
    onDelete: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val offsetX = remember(uploadedSound.id) { Animatable(0f) }
    val deleteThresholdPx = -160f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(M3ErrorContainer, RoundedCornerShape(18.dp))
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = null,
                tint = M3OnErrorContainer,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = if (isEn) "Delete" else "মুছুন",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = M3OnErrorContainer,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }

        Surface(
            onClick = onTogglePlayAndSelect,
            shape = RoundedCornerShape(18.dp),
            color = if (isSelected) M3PrimaryContainer else M3Surface,
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(uploadedSound.id) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            scope.launch {
                                if (offsetX.value < deleteThresholdPx) {
                                    onDelete()
                                } else {
                                    offsetX.animateTo(0f, tween(200))
                                }
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                val next = (offsetX.value + dragAmount).coerceIn(-220f, 0f)
                                offsetX.snapTo(next)
                            }
                        }
                    )
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AudioFile,
                        contentDescription = null,
                        tint = M3Primary
                    )
                    Column {
                        Text(
                            text = uploadedSound.displayName,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = M3OnSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Text(
                            text = if (isEn) "Swipe left to delete" else "মুছে ফেলতে বামে স্লাইড করুন",
                            style = MaterialTheme.typography.labelSmall.copy(color = M3OnSurfaceVariant)
                        )
                    }
                }
                if (isPlaying) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = if (isEn) "Playing, tap to stop" else "বাজছে, বন্ধ করতে ট্যাপ করুন",
                        tint = M3Primary,
                        modifier = Modifier.size(18.dp)
                    )
                } else if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = M3Primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.AvTimer
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AvTimer
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.GoogleClockBrandIcon
import com.example.ui.components.M3ExpressiveSurfaceButton
import com.example.ui.components.rememberM3ExpressivePress
import com.example.ui.screens.AddEditAlarmSheet
import com.example.ui.screens.AlarmModuleScreen
import com.example.ui.screens.AlarmRingingOverlay
import com.example.ui.screens.AppLockScreenOverlay
import com.example.ui.screens.SecuritySettingsScreen
import com.example.ui.screens.StopwatchModuleScreen
import com.example.ui.screens.TimerModuleScreen
import com.example.ui.screens.WidgetCenterPage
import com.example.ui.theme.M3Background
import com.example.ui.theme.M3OnPrimaryContainer
import com.example.ui.theme.M3OnSurface
import com.example.ui.theme.M3OnSurfaceVariant
import com.example.ui.theme.M3OutlineVariant
import com.example.ui.theme.M3Primary
import com.example.ui.theme.M3PrimaryContainer
import com.example.ui.theme.M3Surface
import com.example.ui.theme.M3SurfaceContainerLow
import com.example.ui.theme.M3Tertiary
import com.example.ui.theme.TimeCraftTheme
import com.example.ui.theme.isBlackThemeState
import com.example.util.AppLanguage
import com.example.util.AppThemeManager
import com.example.util.AppThemeMode
import com.example.util.LocalAppLanguage
import com.example.util.LocalAppThemeMode
import com.example.util.SoundAndHaptics
import com.example.viewmodel.ClockTab
import com.example.viewmodel.ClockViewModel

private enum class RootDestination {
    RINGING,
    LOCKED,
    SECURITY_SETTINGS,
    ADD_EDIT_ALARM,
    WIDGET_CENTER,
    MAIN_TABS
}

class MainActivity : ComponentActivity() {
    private var requestedTabFromIntent by mutableStateOf<String?>(null)
    private var externalIntentTriggerId by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isBlackThemeState = AppThemeManager.readThemeMode(this) == AppThemeMode.BLACK
        requestedTabFromIntent = intent?.getStringExtra("EXTRA_OPEN_TAB")
        externalIntentTriggerId++
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            )
        )
        setContent {
            TimeCraftApp(
                externalRequestedTab = requestedTabFromIntent,
                externalIntentTriggerId = externalIntentTriggerId,
                onExternalTabConsumed = { requestedTabFromIntent = null }
            )
        }
    }

    public override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        requestedTabFromIntent = intent.getStringExtra("EXTRA_OPEN_TAB")
        externalIntentTriggerId++
    }
}

@Composable
fun TimeCraftApp(
    externalRequestedTab: String? = null,
    externalIntentTriggerId: Int = 0,
    onExternalTabConsumed: () -> Unit = {},
    clockViewModel: ClockViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, clockViewModel) {
        clockViewModel.onAppForegroundStateChanged(true)
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START,
                Lifecycle.Event.ON_RESUME -> {
                    clockViewModel.onAppForegroundStateChanged(true)
                }
                Lifecycle.Event.ON_STOP -> {
                    clockViewModel.onAppForegroundStateChanged(false)
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val alarms by clockViewModel.alarms.collectAsStateWithLifecycle()
    val selectedTab by clockViewModel.selectedTab.collectAsStateWithLifecycle()
    val isWidgetCenterOpen by clockViewModel.isWidgetCenterOpen.collectAsStateWithLifecycle()
    val isSecuritySettingsOpen by clockViewModel.isSecuritySettingsOpen.collectAsStateWithLifecycle()
    val appLockSnapshot by clockViewModel.appLockSnapshot.collectAsStateWithLifecycle()
    val isAppLocked by clockViewModel.isAppLocked.collectAsStateWithLifecycle()
    val isAddEditSheetOpen by clockViewModel.isAddEditSheetOpen.collectAsStateWithLifecycle()
    val editingAlarm by clockViewModel.editingAlarm.collectAsStateWithLifecycle()
    val ringingAlarmState by clockViewModel.ringingAlarmState.collectAsStateWithLifecycle()
    val oneTimeSnoozeState by clockViewModel.oneTimeSnoozeState.collectAsStateWithLifecycle()
    val isButtonClickSoundEnabled by clockViewModel.isButtonClickSoundEnabled.collectAsStateWithLifecycle()
    val isClockTickSoundEnabled by clockViewModel.isClockTickSoundEnabled.collectAsStateWithLifecycle()
    val timerSoundPreference by clockViewModel.timerSoundPreference.collectAsStateWithLifecycle()
    val timerSoundDurationSeconds by clockViewModel.timerSoundDurationSeconds.collectAsStateWithLifecycle()
    val appLanguage by clockViewModel.appLanguage.collectAsStateWithLifecycle()
    val appThemeMode by clockViewModel.appThemeMode.collectAsStateWithLifecycle()
    val timerState by clockViewModel.timerState.collectAsStateWithLifecycle()
    val stopwatchState by clockViewModel.stopwatchState.collectAsStateWithLifecycle()
    val currentTimeMillis by clockViewModel.currentTimeMillis.collectAsStateWithLifecycle()

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? ComponentActivity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            val useLightBars = appThemeMode != AppThemeMode.BLACK
            controller.isAppearanceLightStatusBars = useLightBars
            controller.isAppearanceLightNavigationBars = useLightBars
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                try {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } catch (_: Throwable) {
                }
            }
        }
    }

    LaunchedEffect(externalRequestedTab, externalIntentTriggerId) {
        clockViewModel.syncWithPersistedWidgetState()
        when (externalRequestedTab) {
            "ALARM" -> {
                clockViewModel.setWidgetCenterOpen(false)
                clockViewModel.setSecuritySettingsOpen(false)
                clockViewModel.selectTab(ClockTab.ALARM)
                onExternalTabConsumed()
            }
            "TIMER" -> {
                clockViewModel.setWidgetCenterOpen(false)
                clockViewModel.setSecuritySettingsOpen(false)
                clockViewModel.selectTab(ClockTab.TIMER)
                onExternalTabConsumed()
            }
            "STOPWATCH" -> {
                clockViewModel.setWidgetCenterOpen(false)
                clockViewModel.setSecuritySettingsOpen(false)
                clockViewModel.selectTab(ClockTab.STOPWATCH)
                onExternalTabConsumed()
            }
        }
    }

    BackHandler(
        enabled = ringingAlarmState != null ||
            isAddEditSheetOpen ||
            isSecuritySettingsOpen ||
            isWidgetCenterOpen ||
            selectedTab != ClockTab.ALARM
    ) {
        clockViewModel.handleNavigateBack()
    }

    val destination = when {
        ringingAlarmState != null -> RootDestination.RINGING
        isAppLocked && appLockSnapshot.isPinSet && appLockSnapshot.isLockEnabled -> RootDestination.LOCKED
        isSecuritySettingsOpen -> RootDestination.SECURITY_SETTINGS
        isAddEditSheetOpen -> RootDestination.ADD_EDIT_ALARM
        isWidgetCenterOpen -> RootDestination.WIDGET_CENTER
        else -> RootDestination.MAIN_TABS
    }

    TimeCraftTheme(themeMode = appThemeMode) {
        CompositionLocalProvider(
            LocalAppLanguage provides appLanguage,
            LocalAppThemeMode provides appThemeMode
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(M3Background)
            ) {
            AnimatedContent(
                targetState = destination,
                transitionSpec = {
                    val isEnteringOverlay = targetState == RootDestination.LOCKED ||
                        targetState == RootDestination.RINGING
                    val isExitingOverlay = initialState == RootDestination.LOCKED ||
                        initialState == RootDestination.RINGING
                    val isEnteringSubpage = targetState == RootDestination.SECURITY_SETTINGS ||
                        targetState == RootDestination.WIDGET_CENTER ||
                        targetState == RootDestination.ADD_EDIT_ALARM
                    val isReturningToMain = targetState == RootDestination.MAIN_TABS &&
                        (initialState == RootDestination.SECURITY_SETTINGS ||
                            initialState == RootDestination.WIDGET_CENTER ||
                            initialState == RootDestination.ADD_EDIT_ALARM)

                    val transform = when {
                        isEnteringOverlay -> {
                            (scaleIn(
                                initialScale = 1.04f,
                                animationSpec = tween(240, easing = FastOutSlowInEasing)
                            ) + fadeIn(tween(200)))
                                .togetherWith(fadeOut(tween(170)))
                        }
                        isExitingOverlay -> {
                            (scaleIn(
                                initialScale = 0.96f,
                                animationSpec = tween(250, easing = FastOutSlowInEasing)
                            ) + fadeIn(tween(220)))
                                .togetherWith(
                                    scaleOut(
                                        targetScale = 1.03f,
                                        animationSpec = tween(190, easing = FastOutSlowInEasing)
                                    ) + fadeOut(tween(170))
                                )
                        }
                        isEnteringSubpage -> {
                            (slideInHorizontally(
                                animationSpec = tween(260, easing = FastOutSlowInEasing)
                            ) { fullWidth -> fullWidth / 6 } +
                                scaleIn(
                                    initialScale = 0.96f,
                                    animationSpec = tween(260, easing = FastOutSlowInEasing)
                                ) +
                                fadeIn(tween(220)))
                                .togetherWith(
                                    slideOutHorizontally(
                                        animationSpec = tween(190, easing = FastOutSlowInEasing)
                                    ) { fullWidth -> -fullWidth / 10 } +
                                        fadeOut(tween(160))
                                )
                        }
                        isReturningToMain -> {
                            (slideInHorizontally(
                                animationSpec = tween(240, easing = FastOutSlowInEasing)
                            ) { fullWidth -> -fullWidth / 10 } +
                                scaleIn(
                                    initialScale = 0.97f,
                                    animationSpec = tween(240, easing = FastOutSlowInEasing)
                                ) +
                                fadeIn(tween(220)))
                                .togetherWith(
                                    slideOutHorizontally(
                                        animationSpec = tween(200, easing = FastOutSlowInEasing)
                                    ) { fullWidth -> fullWidth / 7 } +
                                        fadeOut(tween(170))
                                )
                        }
                        else -> {
                            (fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                                scaleIn(initialScale = 0.97f, animationSpec = tween(220, easing = FastOutSlowInEasing)))
                                .togetherWith(
                                    fadeOut(tween(160)) +
                                        scaleOut(targetScale = 0.98f, animationSpec = tween(160))
                                )
                        }
                    }
                    transform.apply {
                        targetContentZIndex = if (isEnteringOverlay) 2f else 0f
                    }
                },
                label = "rootDestinationTransition"
            ) { currentDest ->
                when (currentDest) {
                    RootDestination.RINGING -> {
                        val activeRinging = ringingAlarmState
                        if (activeRinging != null) {
                            AlarmRingingOverlay(
                                state = activeRinging,
                                onChangeRingDurationMinutes = { mins ->
                                    clockViewModel.updateRingingDurationMinutes(mins)
                                },
                                onSnoozeByMinutesOnce = { snoozeMins ->
                                    clockViewModel.snoozeRingingAlarmByMinutesOnce(snoozeMins)
                                },
                                onDismissAlarm = {
                                    clockViewModel.dismissRingingAlarm()
                                }
                            )
                        }
                    }
                    RootDestination.LOCKED -> {
                        AppLockScreenOverlay(
                            snapshot = appLockSnapshot,
                            currentTimeMillis = currentTimeMillis,
                            onVerifyPin = { pin -> clockViewModel.verifyPinToUnlockApp(pin) },
                            onBiometricUnlockSuccess = { clockViewModel.onBiometricUnlockSucceeded() },
                            onResetPinLock = { resetCode -> clockViewModel.resetAppLockFromLockScreen(resetCode) }
                        )
                    }
                    RootDestination.SECURITY_SETTINGS -> {
                        SecuritySettingsScreen(
                            snapshot = appLockSnapshot,
                            selectedLanguage = appLanguage,
                            onSelectLanguage = { lang -> clockViewModel.setAppLanguage(lang) },
                            selectedThemeMode = appThemeMode,
                            onSelectThemeMode = { mode -> clockViewModel.setAppThemeMode(mode) },
                            isButtonClickSoundEnabled = isButtonClickSoundEnabled,
                            onToggleButtonClickSound = { clockViewModel.toggleButtonClickSound() },
                            isClockTickSoundEnabled = isClockTickSoundEnabled,
                            onToggleClockTickSound = { clockViewModel.toggleClockTickSound() },
                            selectedTimerSoundId = timerSoundPreference,
                            onSelectTimerSound = { soundId -> clockViewModel.setTimerSoundPreference(soundId) },
                            timerSoundDurationSeconds = timerSoundDurationSeconds,
                            onUpdateTimerSoundDuration = { sec -> clockViewModel.setTimerSoundDurationSeconds(sec) },
                            onSetupNewPin = { newPin -> clockViewModel.setupNewPinPassword(newPin) },
                            onChangePin = { oldPin, newPin -> clockViewModel.changePinPassword(oldPin, newPin) },
                            onDisablePinLock = { currentPin -> clockViewModel.disablePinPassword(currentPin) },
                            onSetScreenLockEnabled = { enabled -> clockViewModel.setScreenLockEnabled(enabled) },
                            onSetBiometricEnabled = { enabled -> clockViewModel.setBiometricUnlockEnabled(enabled) },
                            onConfirmFingerprintSlot = { slot -> clockViewModel.confirmFingerprintSlot(slot) },
                            onRemoveFingerprintSlot = { slot, pin ->
                                clockViewModel.verifyPinAndRemoveFingerprintSlot(slot, pin)
                            },
                            onLockAppNow = { clockViewModel.lockAppNow() },
                            onBack = { clockViewModel.setSecuritySettingsOpen(false) }
                        )
                    }
                    RootDestination.ADD_EDIT_ALARM -> {
                        AddEditAlarmSheet(
                            existingAlarm = editingAlarm,
                            onDismiss = { clockViewModel.closeAddEditAlarmModal() },
                            onSave = { id, h24, min, lbl, days, soundType, customUri, customName, ringMins, customSnoozeOn, customSnoozeMins ->
                                clockViewModel.saveAlarm(
                                    id = id,
                                    hour24 = h24,
                                    minute = min,
                                    label = lbl,
                                    daysSet = days,
                                    soundType = soundType,
                                    customSoundUri = customUri,
                                    customSoundName = customName,
                                    ringDurationMinutes = ringMins,
                                    customSnoozeEnabled = customSnoozeOn,
                                    customSnoozeMinutes = customSnoozeMins
                                )
                            }
                        )
                    }
                    RootDestination.WIDGET_CENTER -> {
                        WidgetCenterPage(
                            alarms = alarms,
                            timerState = timerState,
                            stopwatchState = stopwatchState,
                            onToggleAlarm = { alarm, enabled -> clockViewModel.toggleAlarm(alarm, enabled) },
                            onTimerAddMinutes = { mins -> clockViewModel.addTimerSecondsOrMinutes(minutes = mins) },
                            onTimerToggle = { clockViewModel.toggleTimerStartPause() },
                            onTimerReset = { clockViewModel.stopAndResetTimer() },
                            onStopwatchToggle = { clockViewModel.toggleStopwatchStartStop() },
                            onStopwatchLapOrReset = { clockViewModel.recordStopwatchLapOnly() },
                            onStopwatchReset = { clockViewModel.stopAndResetStopwatch() },
                            onBack = { clockViewModel.setWidgetCenterOpen(false) }
                        )
                    }
                    RootDestination.MAIN_TABS -> {
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            containerColor = M3Background,
                            contentWindowInsets = WindowInsets.safeDrawing,
                            topBar = {
                                MaterialTopHeader(
                                    liveTimeMillis = currentTimeMillis,
                                    onOpenSecuritySettingsClick = {
                                        clockViewModel.setSecuritySettingsOpen(true)
                                    },
                                    onOpenWidgetCenterClick = {
                                        clockViewModel.setWidgetCenterOpen(true)
                                    }
                                )
                            },
                            bottomBar = {
                                MaterialBottomNavBar(
                                    selectedTab = selectedTab,
                                    isTimerRunning = timerState.isRunning,
                                    isStopwatchRunning = stopwatchState.isRunning,
                                    onTabSelected = { clockViewModel.selectTab(it) }
                                )
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                AnimatedContent(
                                    targetState = selectedTab,
                                    transitionSpec = {
                                        val forward = targetState.ordinal >= initialState.ordinal
                                        val slideIn = slideInHorizontally(
                                            animationSpec = tween(240, easing = FastOutSlowInEasing)
                                        ) { fullWidth -> if (forward) fullWidth / 7 else -fullWidth / 7 }
                                        val slideOut = slideOutHorizontally(
                                            animationSpec = tween(180, easing = FastOutSlowInEasing)
                                        ) { fullWidth -> if (forward) -fullWidth / 9 else fullWidth / 9 }
                                        (slideIn + scaleIn(
                                            initialScale = 0.98f,
                                            animationSpec = tween(230, easing = FastOutSlowInEasing)
                                        ) + fadeIn(tween(220))).togetherWith(
                                            slideOut + fadeOut(tween(150))
                                        )
                                    },
                                    label = "clockTabTransition"
                                ) { tab ->
                                    when (tab) {
                                        ClockTab.ALARM -> {
                                            AlarmModuleScreen(
                                                alarms = alarms,
                                                currentTimeMillis = currentTimeMillis,
                                                oneTimeSnooze = oneTimeSnoozeState,
                                                onCancelOneTimeSnooze = { clockViewModel.cancelOneTimeSnooze() },
                                                onAddAlarmClick = { clockViewModel.openAddAlarmModal() },
                                                onEditAlarmClick = { clockViewModel.openEditAlarmModal(it) },
                                                onToggleAlarm = { alarm, enabled -> clockViewModel.toggleAlarm(alarm, enabled) },
                                                onDeleteAlarm = { id -> clockViewModel.deleteAlarm(id) },
                                                onTestAlarmClick = { clockViewModel.triggerTestAlarmPreview() }
                                            )
                                        }
                                        ClockTab.TIMER -> {
                                            TimerModuleScreen(
                                                state = timerState,
                                                onToggleStartPause = { clockViewModel.toggleTimerStartPause() },
                                                onReset = { clockViewModel.stopAndResetTimer() },
                                                onAddMinutes = { mins -> clockViewModel.addTimerSecondsOrMinutes(minutes = mins) },
                                                onSetCustomDuration = { h, m, s, label ->
                                                    clockViewModel.setCustomTimerDuration(h, m, s, label)
                                                }
                                            )
                                        }
                                        ClockTab.STOPWATCH -> {
                                            StopwatchModuleScreen(
                                                state = stopwatchState,
                                                onToggleStartStop = { clockViewModel.toggleStopwatchStartStop() },
                                                onLapOrReset = { clockViewModel.recordLapOrResetStopwatch() }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun MaterialTopHeader(
    liveTimeMillis: Long,
    onOpenSecuritySettingsClick: () -> Unit,
    onOpenWidgetCenterClick: () -> Unit
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isEn = lang == AppLanguage.ENGLISH

    Surface(
        color = M3Surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Authentic Google Clock Live Vector Brand Icon
                    GoogleClockBrandIcon(
                        modifier = Modifier.size(36.dp),
                        liveTimeMillis = liveTimeMillis
                    )

                    Text(
                        text = if (isEn) {
                            buildAnnotatedString {
                                append("Time Craft")
                            }
                        } else {
                            buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = M3OnSurface
                                    )
                                ) {
                                    append("সময় কারিগর")
                                }
                                withStyle(
                                    SpanStyle(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = M3OnSurfaceVariant
                                    )
                                ) {
                                    append(" • ")
                                }
                                withStyle(
                                    SpanStyle(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = M3Primary
                                    )
                                ) {
                                    append("Time Craft")
                                }
                            }
                        },
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 21.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = M3OnSurface
                        ),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("header_app_title")
                    )
                }

                // 2 Clean Borderless Google Material 3 Expressive Tonal Icon Buttons on the right
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1. 3-Widgets Manager Tonal Circle Button
                    M3ExpressiveSurfaceButton(
                        onClick = onOpenWidgetCenterClick,
                        restingCorner = 21.dp,
                        pressedCorner = 12.dp,
                        pressedScale = 0.86f,
                        containerColor = M3SurfaceContainerLow,
                        pressedContainerColor = M3PrimaryContainer,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(42.dp)
                            .testTag("pin_real_widget_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Widgets,
                                contentDescription = if (isEn) "Home Screen Widgets" else "৩টি উইজেট",
                                tint = M3Primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // 2. Settings & Security Tonal Circle Button
                    M3ExpressiveSurfaceButton(
                        onClick = onOpenSecuritySettingsClick,
                        restingCorner = 21.dp,
                        pressedCorner = 12.dp,
                        pressedScale = 0.86f,
                        containerColor = M3SurfaceContainerLow,
                        pressedContainerColor = M3PrimaryContainer,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(42.dp)
                            .testTag("header_settings_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = if (isEn) "Settings" else "সেটিংস",
                                tint = M3OnSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MaterialBottomNavBar(
    selectedTab: ClockTab,
    isTimerRunning: Boolean,
    isStopwatchRunning: Boolean,
    onTabSelected: (ClockTab) -> Unit
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isEn = lang == AppLanguage.ENGLISH

    Column {
        if (isBlackThemeState) {
            androidx.compose.material3.HorizontalDivider(
                thickness = 0.8.dp,
                color = M3OutlineVariant.copy(alpha = 0.55f)
            )
        }
        NavigationBar(
            containerColor = M3SurfaceContainerLow,
            tonalElevation = 0.dp,
            modifier = Modifier.testTag("bottom_navigation_bar")
        ) {
            val items = listOf(
                Triple(
                    ClockTab.ALARM,
                    if (isEn) "Alarm" else "অ্যালার্ম",
                    false
                ),
                Triple(
                    ClockTab.TIMER,
                    if (isEn) "Timer" else "টাইমার",
                    isTimerRunning
                ),
                Triple(
                    ClockTab.STOPWATCH,
                    if (isEn) "Stopwatch" else "স্টপওয়াচ",
                    isStopwatchRunning
                )
            )

            items.forEach { (tab, title, isRunning) ->
                val selected = selectedTab == tab
                val pressState = rememberM3ExpressivePress(
                    pressedScale = 0.88f,
                    restingCorner = 50.dp,
                    pressedCorner = 16.dp
                )
                val iconScale by animateFloatAsState(
                    targetValue = when {
                        pressState.isPressedOrDipping -> 0.86f
                        selected -> 1.15f
                        else -> 1.0f
                    },
                    animationSpec = spring(
                        dampingRatio = 0.44f,
                        stiffness = 500f
                    ),
                    label = "navIconScale"
                )
                val selectedIcon = when (tab) {
                    ClockTab.ALARM -> Icons.Rounded.Alarm
                    ClockTab.TIMER -> Icons.Rounded.HourglassBottom
                    ClockTab.STOPWATCH -> Icons.Rounded.AvTimer
                }
                val unselectedIcon = when (tab) {
                    ClockTab.ALARM -> Icons.Outlined.Alarm
                    ClockTab.TIMER -> Icons.Outlined.HourglassEmpty
                    ClockTab.STOPWATCH -> Icons.Outlined.AvTimer
                }

                NavigationBarItem(
                    selected = selected,
                    onClick = {
                        SoundAndHaptics.performMechanicalClick(context)
                        onTabSelected(tab)
                    },
                    interactionSource = pressState.interactionSource,
                    icon = {
                        BadgedBox(
                            badge = {
                                if (isRunning) {
                                    Badge(containerColor = M3Tertiary)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (selected) selectedIcon else unselectedIcon,
                                contentDescription = title,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                            )
                        }
                    },
                    label = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            maxLines = 1,
                            modifier = Modifier.graphicsLayer {
                                scaleX = pressState.scale
                                scaleY = pressState.scale
                            }
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = M3OnPrimaryContainer,
                        selectedTextColor = M3OnSurface,
                        indicatorColor = M3PrimaryContainer,
                        unselectedIconColor = M3OnSurfaceVariant,
                        unselectedTextColor = M3OnSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                )
            }
        }
    }
}

package com.example.viewmodel

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AlarmDatabase
import com.example.data.AlarmEntity
import com.example.data.AlarmRepository
import com.example.notification.AlarmRingingService
import com.example.notification.ClockNotificationHelper
import com.example.notification.NotificationActionBus
import com.example.notification.NotificationControlAction
import com.example.notification.SystemAlarmScheduler
import com.example.security.AppLockManager
import com.example.security.AppLockStateSnapshot
import com.example.security.PinChangeResult
import com.example.security.PinVerifyResult
import com.example.util.AppLanguage
import com.example.util.AppLanguageManager
import com.example.util.AppThemeManager
import com.example.util.AppThemeMode
import com.example.util.BengaliUtils
import com.example.util.SoundAndHaptics
import com.example.widget.WidgetCommandType
import com.example.widget.WidgetInteractiveEngine
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ClockTab {
    ALARM, TIMER, STOPWATCH
}

data class LapRecord(
    val lapNumber: Int,
    val lapDurationMillis: Long,
    val totalElapsedMillis: Long
)

data class ActiveRingingAlarmState(
    val alarmId: Int,
    val label: String,
    val timeDisplay: String,
    val amPm: String,
    val soundType: String,
    val customSoundUri: String,
    val customSoundName: String,
    val selectedRingMinutes: Int = 1,
    val remainingRingSeconds: Int = 60,
    val customSnoozeEnabled: Boolean = false,
    val customSnoozeMinutes: Int = 20,
    val isPreviewTest: Boolean = false
)

data class OneTimeScheduledSnooze(
    val alarmEntity: AlarmEntity,
    val snoozeMinutes: Int,
    val triggerAtMillis: Long,
    val targetTimeFormatted: String
)

data class TimerUiState(
    val totalDurationMillis: Long = 0L, // Default 00:00:00
    val remainingMillis: Long = 0L,
    val isRunning: Boolean = false,
    val isCompleted: Boolean = false,
    val focusTaskLabel: String = "ফোকাস টাইমার"
) {
    val progress: Float
        get() = if (totalDurationMillis <= 0L) 0f
        else ((totalDurationMillis - remainingMillis).toFloat() / totalDurationMillis.toFloat()).coerceIn(0f, 1f)
}

data class StopwatchUiState(
    val elapsedMillis: Long = 0L, // Default 00:00.00
    val isRunning: Boolean = false,
    val laps: List<LapRecord> = emptyList()
) {
    val totalLapsCount: Int get() = laps.size
    val bestLapMillis: Long? get() = laps.minByOrNull { it.lapDurationMillis }?.lapDurationMillis
    val worstLapMillis: Long? get() = if (laps.size > 1) laps.maxByOrNull { it.lapDurationMillis }?.lapDurationMillis else null
    val latestLapMillis: Long? get() = laps.firstOrNull()?.lapDurationMillis
}

class ClockViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: AlarmRepository = AlarmRepository(
        AlarmDatabase.getInstance(application).alarmDao()
    )

    val alarms: StateFlow<List<AlarmEntity>> = repository.allAlarms.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _selectedTab = MutableStateFlow(ClockTab.ALARM)
    val selectedTab: StateFlow<ClockTab> = _selectedTab.asStateFlow()

    private val _isWidgetCenterOpen = MutableStateFlow(false)
    val isWidgetCenterOpen: StateFlow<Boolean> = _isWidgetCenterOpen.asStateFlow()

    private val _isSecuritySettingsOpen = MutableStateFlow(false)
    val isSecuritySettingsOpen: StateFlow<Boolean> = _isSecuritySettingsOpen.asStateFlow()

    private val _appLockSnapshot = MutableStateFlow(AppLockManager.readSnapshot(application))
    val appLockSnapshot: StateFlow<AppLockStateSnapshot> = _appLockSnapshot.asStateFlow()

    private val _isAppLocked = MutableStateFlow(
        _appLockSnapshot.value.let { it.isPinSet && it.isLockEnabled }
    )
    val isAppLocked: StateFlow<Boolean> = _isAppLocked.asStateFlow()

    private var lastUnlockElapsedMs: Long = 0L

    private val _editingAlarm = MutableStateFlow<AlarmEntity?>(null)
    val editingAlarm: StateFlow<AlarmEntity?> = _editingAlarm.asStateFlow()

    private val _isAddEditSheetOpen = MutableStateFlow(false)
    val isAddEditSheetOpen: StateFlow<Boolean> = _isAddEditSheetOpen.asStateFlow()

    private val _ringingAlarmState = MutableStateFlow<ActiveRingingAlarmState?>(null)
    val ringingAlarmState: StateFlow<ActiveRingingAlarmState?> = _ringingAlarmState.asStateFlow()

    private val _oneTimeSnoozeState = MutableStateFlow<OneTimeScheduledSnooze?>(null)
    val oneTimeSnoozeState: StateFlow<OneTimeScheduledSnooze?> = _oneTimeSnoozeState.asStateFlow()

    private val _isButtonClickSoundEnabled = MutableStateFlow(
        SoundAndHaptics.isButtonClickSoundEnabled(application)
    )
    val isButtonClickSoundEnabled: StateFlow<Boolean> = _isButtonClickSoundEnabled.asStateFlow()

    private val _isClockTickSoundEnabled = MutableStateFlow(
        SoundAndHaptics.isClockTickSoundEnabled(application)
    )
    val isClockTickSoundEnabled: StateFlow<Boolean> = _isClockTickSoundEnabled.asStateFlow()

    private val _timerSoundPreference = MutableStateFlow(
        SoundAndHaptics.getTimerSoundPreference(application)
    )
    val timerSoundPreference: StateFlow<String> = _timerSoundPreference.asStateFlow()

    private val _timerSoundDurationSeconds = MutableStateFlow(
        SoundAndHaptics.getTimerSoundDurationSeconds(application)
    )
    val timerSoundDurationSeconds: StateFlow<Int> = _timerSoundDurationSeconds.asStateFlow()

    private val _appLanguage = MutableStateFlow(
        AppLanguageManager.readLanguage(application)
    )
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    private val _appThemeMode = MutableStateFlow(
        AppThemeManager.readThemeMode(application)
    )
    val appThemeMode: StateFlow<AppThemeMode> = _appThemeMode.asStateFlow()

    private val _timerState = MutableStateFlow(TimerUiState())
    val timerState: StateFlow<TimerUiState> = _timerState.asStateFlow()

    private val _stopwatchState = MutableStateFlow(StopwatchUiState())
    val stopwatchState: StateFlow<StopwatchUiState> = _stopwatchState.asStateFlow()

    private val _currentTimeMillis = MutableStateFlow(System.currentTimeMillis())
    val currentTimeMillis: StateFlow<Long> = _currentTimeMillis.asStateFlow()

    private var timerJob: Job? = null
    private var stopwatchJob: Job? = null
    private var ringingCountdownJob: Job? = null
    private val triggeredAlarmMinuteKeys = mutableSetOf<String>()
    private var lastTimerNotifSecond: Long = -1L
    private var lastStopwatchNotifSecond: Long = -1L

    @Volatile
    private var isAppInForeground: Boolean = false
    private var lastClockTickAudioSecond: Long = -1L

    init {
        ClockNotificationHelper.ensureChannelsCreated(application)

        // Attach ViewModel to WidgetInteractiveEngine so Widget & In-App Stopwatch/Timer share 1 unified engine
        WidgetInteractiveEngine.setAppViewModelAttached(true, application)
        syncWithPersistedWidgetState()

        viewModelScope.launch {
            repository.ensureDefaultAlarmsSeeded()
        }

        // Listen for Home Screen Widget commands so Widget Stopwatch & In-App Stopwatch never conflict
        viewModelScope.launch {
            WidgetInteractiveEngine.widgetCommands.collect { command ->
                when (command) {
                    WidgetCommandType.TIMER_PLUS_1 -> addTimerSecondsOrMinutes(minutes = 1)
                    WidgetCommandType.TIMER_PLUS_5 -> addTimerSecondsOrMinutes(minutes = 5)
                    WidgetCommandType.TIMER_TOGGLE -> toggleTimerStartPause()
                    WidgetCommandType.TIMER_RESET -> stopAndResetTimer()
                    WidgetCommandType.TIMER_SYNC_FROM_PREFS -> syncTimerFromPersistedWidgetState()
                    WidgetCommandType.STOPWATCH_TOGGLE -> toggleStopwatchStartStop()
                    WidgetCommandType.STOPWATCH_LAP -> recordStopwatchLapOnly()
                    WidgetCommandType.STOPWATCH_RESET -> stopAndResetStopwatch()
                    WidgetCommandType.STOPWATCH_SYNC_FROM_PREFS -> syncStopwatchFromPersistedWidgetState()
                }
            }
        }

        // Listen for real Android Notification Action buttons
        viewModelScope.launch {
            NotificationActionBus.events.collect { event ->
                when (event.action) {
                    NotificationControlAction.TIMER_ADD_ONE_MINUTE -> {
                        SoundAndHaptics.stopAllPlayback(forceStopAlarm = true)
                        syncTimerFromPersistedWidgetState()
                    }
                    NotificationControlAction.TIMER_TOGGLE_PAUSE -> syncTimerFromPersistedWidgetState()
                    NotificationControlAction.TIMER_STOP_RESET -> stopAndResetTimer()
                    NotificationControlAction.STOPWATCH_TOGGLE_PAUSE -> syncStopwatchFromPersistedWidgetState()
                    NotificationControlAction.STOPWATCH_STOP_RESET -> syncStopwatchFromPersistedWidgetState()
                    NotificationControlAction.ALARM_DISMISS -> dismissRingingAlarm()
                    NotificationControlAction.ALARM_SNOOZE_DEFAULT_30 -> snoozeRingingAlarmByMinutesOnce(30)
                    NotificationControlAction.ALARM_SNOOZE_CUSTOM -> snoozeRingingAlarmByMinutesOnce(event.customSnoozeMinutes)
                    NotificationControlAction.ALARM_SYSTEM_RING_NOW -> {
                        val target = alarms.value.firstOrNull { it.id == event.alarmId }
                        if (target != null && _ringingAlarmState.value == null) {
                            triggerAlarmRinging(target, isPreviewTest = false)
                        } else {
                            checkAlarmsForTrigger(System.currentTimeMillis())
                        }
                    }
                }
            }
        }

        // Sync interactive Alarm Home Screen Widget AND exact SystemAlarmScheduler whenever alarms change
        viewModelScope.launch {
            alarms.collect { list ->
                val app = getApplication<Application>()
                SystemAlarmScheduler.syncScheduledAlarms(app, list)
                WidgetInteractiveEngine.refreshAlarmWidgets(app, list)
                checkAlarmsForTrigger(System.currentTimeMillis())
            }
        }

        // Live clock tick & real-time alarm trigger monitor
        viewModelScope.launch {
            val app = getApplication<Application>()
            while (true) {
                val now = System.currentTimeMillis()
                _currentTimeMillis.value = now
                checkAlarmsForTrigger(now)

                val sec = now / 1000L
                val isLockBlocking = _isAppLocked.value &&
                    _appLockSnapshot.value.isPinSet &&
                    _appLockSnapshot.value.isLockEnabled
                if (sec != lastClockTickAudioSecond) {
                    lastClockTickAudioSecond = sec
                    if (isAppInForeground &&
                        _isClockTickSoundEnabled.value &&
                        !isLockBlocking &&
                        _ringingAlarmState.value == null &&
                        !_isAddEditSheetOpen.value
                    ) {
                        SoundAndHaptics.playClockTick(
                            context = app,
                            isEvenSecond = (sec % 2L == 0L)
                        )
                    }
                }

                val msUntilNextSecond = (1000L - (now % 1000L)).coerceIn(200L, 1000L)
                delay(msUntilNextSecond)
            }
        }
    }

    fun onAppForegroundStateChanged(inForeground: Boolean) {
        isAppInForeground = inForeground
        lastClockTickAudioSecond = System.currentTimeMillis() / 1000L
        val app = getApplication<Application>()
        WidgetInteractiveEngine.onAppForegroundChanged(app, inForeground)
        val snap = AppLockManager.readSnapshot(app)
        _appLockSnapshot.value = snap
        if (inForeground) {
            // Keep app unlocked while it stays alive in background; lock only on fresh process launch or manual Lock Now.
            syncWithPersistedWidgetState()
        }
    }

    fun refreshAppLockSnapshot() {
        _appLockSnapshot.value = AppLockManager.readSnapshot(getApplication())
    }

    fun setSecuritySettingsOpen(open: Boolean) {
        _isSecuritySettingsOpen.value = open
        refreshAppLockSnapshot()
    }

    fun setupNewPinPassword(newPin: String): Boolean {
        val app = getApplication<Application>()
        val ok = AppLockManager.setupNewPin(app, newPin)
        if (ok) {
            refreshAppLockSnapshot()
        }
        return ok
    }

    fun changePinPassword(oldPin: String, newPin: String): PinChangeResult {
        val app = getApplication<Application>()
        val res = AppLockManager.changePin(
            context = app,
            oldPinRaw = oldPin,
            newPinRaw = newPin
        )
        if (res is PinChangeResult.Success) {
            refreshAppLockSnapshot()
        }
        return res
    }

    fun disablePinPassword(currentPin: String): Boolean {
        val app = getApplication<Application>()
        val ok = AppLockManager.disableAppLockWithPin(
            context = app,
            currentPinRaw = currentPin
        )
        if (ok) {
            _isAppLocked.value = false
            refreshAppLockSnapshot()
        }
        return ok
    }

    fun resetAppLockFromLockScreen(resetCode: String): Boolean {
        val app = getApplication<Application>()
        val ok = AppLockManager.resetAppLockWithMasterCode(
            context = app,
            resetCodeRaw = resetCode
        )
        if (ok) {
            _isAddEditSheetOpen.value = false
            _editingAlarm.value = null
            _isSecuritySettingsOpen.value = false
            _isWidgetCenterOpen.value = false
            _selectedTab.value = ClockTab.ALARM
            lastUnlockElapsedMs = SystemClock.elapsedRealtime()
            _isAppLocked.value = false
            refreshAppLockSnapshot()
        }
        return ok
    }

    fun setScreenLockEnabled(enabled: Boolean) {
        val app = getApplication<Application>()
        AppLockManager.setScreenLockEnabled(app, enabled)
        if (!enabled) {
            _isAppLocked.value = false
        }
        refreshAppLockSnapshot()
    }

    fun setBiometricUnlockEnabled(enabled: Boolean) {
        val app = getApplication<Application>()
        AppLockManager.setBiometricEnabled(app, enabled)
        refreshAppLockSnapshot()
    }

    fun confirmFingerprintSlot(slotIndex: Int) {
        val app = getApplication<Application>()
        AppLockManager.confirmFingerprintSlot(app, slotIndex)
        refreshAppLockSnapshot()
    }

    fun removeFingerprintSlot(slotIndex: Int) {
        val app = getApplication<Application>()
        AppLockManager.removeFingerprintSlot(app, slotIndex)
        refreshAppLockSnapshot()
    }

    fun verifyPinAndRemoveFingerprintSlot(slotIndex: Int, currentPin: String): Boolean {
        val app = getApplication<Application>()
        val ok = AppLockManager.removeFingerprintSlotWithPin(app, slotIndex, currentPin)
        if (ok) {
            refreshAppLockSnapshot()
        }
        return ok
    }

    fun lockAppNow() {
        refreshAppLockSnapshot()
        if (_appLockSnapshot.value.isPinSet && _appLockSnapshot.value.isLockEnabled) {
            _isAddEditSheetOpen.value = false
            _editingAlarm.value = null
            _isWidgetCenterOpen.value = false
            _isSecuritySettingsOpen.value = false
            _isAppLocked.value = true
        }
    }

    fun verifyPinToUnlockApp(enteredPin: String): PinVerifyResult {
        val app = getApplication<Application>()
        val res = AppLockManager.verifyPin(app, enteredPin)
        refreshAppLockSnapshot()
        if (res is PinVerifyResult.Success) {
            _isAddEditSheetOpen.value = false
            _editingAlarm.value = null
            _isSecuritySettingsOpen.value = false
            _isWidgetCenterOpen.value = false
            _selectedTab.value = ClockTab.ALARM
            lastUnlockElapsedMs = SystemClock.elapsedRealtime()
            _isAppLocked.value = false
        }
        return res
    }

    fun onBiometricUnlockSucceeded() {
        val app = getApplication<Application>()
        AppLockManager.onBiometricUnlockSuccess(app)
        refreshAppLockSnapshot()
        _isAddEditSheetOpen.value = false
        _editingAlarm.value = null
        _isSecuritySettingsOpen.value = false
        _isWidgetCenterOpen.value = false
        _selectedTab.value = ClockTab.ALARM
        lastUnlockElapsedMs = SystemClock.elapsedRealtime()
        _isAppLocked.value = false
    }

    fun syncWithPersistedWidgetState() {
        syncStopwatchFromPersistedWidgetState()
        syncTimerFromPersistedWidgetState()
    }

    private fun syncStopwatchFromPersistedWidgetState() {
        val app = getApplication<Application>()
        val swSnap = WidgetInteractiveEngine.readPersistedStopwatchSnapshot(app)
        val current = _stopwatchState.value

        val updatedLaps = when {
            swSnap.elapsedMs == 0L && !swSnap.isRunning -> emptyList()
            swSnap.lapsCount == current.laps.size && current.laps.isNotEmpty() -> current.laps
            swSnap.lapsCount > 0 && swSnap.lastLapMs > 0L -> {
                if (current.laps.isEmpty()) {
                    listOf(
                        LapRecord(
                            lapNumber = swSnap.lapsCount,
                            lapDurationMillis = swSnap.lastLapMs,
                            totalElapsedMillis = swSnap.elapsedMs
                        )
                    )
                } else {
                    current.laps
                }
            }
            else -> current.laps
        }

        if (swSnap.isRunning) {
            _stopwatchState.value = StopwatchUiState(
                elapsedMillis = swSnap.elapsedMs,
                isRunning = true,
                laps = updatedLaps
            )
            startStopwatch(
                preserveBaseRealtimeMs = swSnap.baseRealtimeMs.takeIf { it > 0L }
                    ?: (SystemClock.elapsedRealtime() - swSnap.elapsedMs),
                forceRestartLoop = stopwatchJob?.isActive != true
            )
        } else {
            stopwatchJob?.cancel()
            stopwatchJob = null
            _stopwatchState.value = StopwatchUiState(
                elapsedMillis = swSnap.elapsedMs,
                isRunning = false,
                laps = updatedLaps
            )
        }
    }

    private fun syncTimerFromPersistedWidgetState() {
        val app = getApplication<Application>()
        val timerSnap = WidgetInteractiveEngine.readPersistedTimerSnapshot(app)
        val current = _timerState.value

        if (timerSnap.isRunning && timerSnap.remainingMs > 0L) {
            val total = maxOf(current.totalDurationMillis, timerSnap.remainingMs)
            _timerState.value = current.copy(
                totalDurationMillis = total,
                remainingMillis = timerSnap.remainingMs,
                isRunning = true,
                isCompleted = false
            )
            startTimer(
                preserveEndRealtimeMs = timerSnap.endRealtimeMs.takeIf { it > 0L }
                    ?: (SystemClock.elapsedRealtime() + timerSnap.remainingMs),
                forceRestartLoop = timerJob?.isActive != true
            )
        } else {
            timerJob?.cancel()
            timerJob = null
            _timerState.value = current.copy(
                totalDurationMillis = if (timerSnap.remainingMs == 0L) 0L else maxOf(current.totalDurationMillis, timerSnap.remainingMs),
                remainingMillis = timerSnap.remainingMs,
                isRunning = false,
                isCompleted = timerSnap.isCompleted && timerSnap.remainingMs == 0L
            )
        }
    }

    fun toggleButtonClickSound() {
        val app = getApplication<Application>()
        val next = !_isButtonClickSoundEnabled.value
        SoundAndHaptics.setButtonClickSoundEnabled(app, next)
        _isButtonClickSoundEnabled.value = next
        if (next) {
            SoundAndHaptics.performMechanicalClick(app)
        }
    }

    fun toggleClockTickSound() {
        val app = getApplication<Application>()
        val next = !_isClockTickSoundEnabled.value
        SoundAndHaptics.setClockTickSoundEnabled(app, next)
        _isClockTickSoundEnabled.value = next
        if (next) {
            val sec = System.currentTimeMillis() / 1000L
            lastClockTickAudioSecond = sec
            SoundAndHaptics.playClockTick(
                context = app,
                isEvenSecond = (sec % 2L == 0L),
                forceBypassSettingCheck = true
            )
        }
    }

    fun setTimerSoundPreference(soundId: String) {
        val app = getApplication<Application>()
        SoundAndHaptics.setTimerSoundPreference(app, soundId)
        _timerSoundPreference.value = SoundAndHaptics.getTimerSoundPreference(app)
    }

    fun setTimerSoundDurationSeconds(seconds: Int) {
        val app = getApplication<Application>()
        val clamped = seconds.coerceIn(1, SoundAndHaptics.MAX_TIMER_SOUND_DURATION_SEC)
        SoundAndHaptics.setTimerSoundDurationSeconds(app, clamped)
        _timerSoundDurationSeconds.value = SoundAndHaptics.getTimerSoundDurationSeconds(app)
    }

    fun setAppLanguage(language: AppLanguage) {
        val app = getApplication<Application>()
        AppLanguageManager.saveLanguage(app, language)
        _appLanguage.value = language
        ClockNotificationHelper.ensureChannelsCreated(app)
        runCatching {
            WidgetInteractiveEngine.refreshAllWidgets(app)
        }
    }

    fun setAppThemeMode(mode: AppThemeMode) {
        val app = getApplication<Application>()
        AppThemeManager.saveThemeMode(app, mode)
        _appThemeMode.value = mode
    }

    private fun checkAlarmsForTrigger(nowMillis: Long) {
        if (_ringingAlarmState.value != null) return

        // 1. Check if a one-time scheduled snooze alarm (30-min default or custom 5/10/20m/1h) is due right now
        val pendingSnooze = _oneTimeSnoozeState.value
        if (pendingSnooze != null && nowMillis >= pendingSnooze.triggerAtMillis) {
            _oneTimeSnoozeState.value = null
            triggerAlarmRinging(pendingSnooze.alarmEntity, isPreviewTest = false)
            return
        }

        // 2. Check regular scheduled alarms across the entire current minute
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val hour24 = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val dayIndex = BengaliUtils.calendarDayIndex(cal)

        val matching = alarms.value.firstOrNull { alarm ->
            val key = "${alarm.id}_${dayOfYear}_${hour24}_${minute}"
            alarm.isEnabled &&
                alarm.hour24 == hour24 &&
                alarm.minute == minute &&
                (alarm.getDaysSet().isEmpty() || alarm.getDaysSet().contains(dayIndex)) &&
                !triggeredAlarmMinuteKeys.contains(key)
        }

        if (matching != null) {
            val key = "${matching.id}_${dayOfYear}_${hour24}_${minute}"
            triggeredAlarmMinuteKeys.add(key)
            triggerAlarmRinging(matching, isPreviewTest = false)
        }
    }

    // --- NAVIGATION & BACK HANDLING ---

    fun selectTab(tab: ClockTab) {
        _selectedTab.value = tab
        if (tab == ClockTab.STOPWATCH) {
            syncStopwatchFromPersistedWidgetState()
        } else if (tab == ClockTab.TIMER) {
            syncTimerFromPersistedWidgetState()
        }
    }

    fun setWidgetCenterOpen(open: Boolean) {
        _isWidgetCenterOpen.value = open
    }

    fun handleNavigateBack(): Boolean {
        if (_ringingAlarmState.value != null) {
            dismissRingingAlarm()
            return true
        }
        if (_isAddEditSheetOpen.value) {
            closeAddEditAlarmModal()
            return true
        }
        if (_isSecuritySettingsOpen.value) {
            _isSecuritySettingsOpen.value = false
            return true
        }
        if (_isWidgetCenterOpen.value) {
            _isWidgetCenterOpen.value = false
            return true
        }
        if (_selectedTab.value != ClockTab.ALARM) {
            _selectedTab.value = ClockTab.ALARM
            return true
        }
        return false
    }

    // --- MODULE A: ALARM ACTIONS ---

    fun openAddAlarmModal() {
        if (_isAppLocked.value || (lastUnlockElapsedMs > 0L && SystemClock.elapsedRealtime() - lastUnlockElapsedMs < 500L)) {
            return
        }
        _editingAlarm.value = null
        _isAddEditSheetOpen.value = true
    }

    fun openEditAlarmModal(alarm: AlarmEntity) {
        if (_isAppLocked.value || (lastUnlockElapsedMs > 0L && SystemClock.elapsedRealtime() - lastUnlockElapsedMs < 500L)) {
            return
        }
        _editingAlarm.value = alarm
        _isAddEditSheetOpen.value = true
    }

    fun closeAddEditAlarmModal() {
        SoundAndHaptics.stopAllPlayback(forceStopAlarm = false)
        _isAddEditSheetOpen.value = false
        _editingAlarm.value = null
    }

    fun saveAlarm(
        id: Int,
        hour24: Int,
        minute: Int,
        label: String,
        daysSet: Set<Int>,
        soundType: String,
        customSoundUri: String,
        customSoundName: String,
        ringDurationMinutes: Int = 1,
        customSnoozeEnabled: Boolean = false,
        customSnoozeMinutes: Int = 20
    ) {
        viewModelScope.launch {
            SoundAndHaptics.stopAllPlayback(forceStopAlarm = false)
            val cleanLabel = label.trim().ifEmpty { "ভোরের শুরু" }
            val daysCsv = daysSet.sorted().joinToString(",")
            val validDuration = if (ringDurationMinutes in listOf(1, 2, 3, 5)) ringDurationMinutes else 1
            val validSnoozeMins = customSnoozeMinutes.coerceIn(1, 1440)
            val safeHour = hour24.coerceIn(0, 23)
            val safeMinute = minute.coerceIn(0, 59)

            // If user edits/sets an alarm to a past minute or future minute, clear previous trigger lock for this alarm
            triggeredAlarmMinuteKeys.removeAll { it.startsWith("${id}_") }

            // If user creates/edits an alarm for the exact current minute right now, do not auto-ring immediately on Save;
            // instead mark the current minute as already passed so it schedules cleanly for the next occurrence,
            // UNLESS the user set it for the upcoming minute which will ring as soon as the clock hits that minute.
            val nowCal = Calendar.getInstance()
            if (nowCal.get(Calendar.HOUR_OF_DAY) == safeHour && nowCal.get(Calendar.MINUTE) == safeMinute && id != 0) {
                triggeredAlarmMinuteKeys.remove("${id}_${nowCal.get(Calendar.DAY_OF_YEAR)}_${safeHour}_${safeMinute}")
            }

            val entity = AlarmEntity(
                id = id,
                hour24 = safeHour,
                minute = safeMinute,
                label = cleanLabel,
                daysCsv = daysCsv,
                isEnabled = true,
                soundType = soundType,
                customSoundUri = customSoundUri,
                customSoundName = customSoundName,
                ringDurationMinutes = validDuration,
                customSnoozeEnabled = customSnoozeEnabled,
                customSnoozeMinutes = validSnoozeMins
            )
            repository.saveAlarm(entity)
            closeAddEditAlarmModal()
        }
    }

    fun toggleAlarm(alarm: AlarmEntity, enabled: Boolean) {
        viewModelScope.launch {
            if (enabled) {
                triggeredAlarmMinuteKeys.removeAll { it.startsWith("${alarm.id}_") }
            }
            repository.toggleAlarm(alarm, enabled)
        }
    }

    fun deleteAlarm(id: Int) {
        viewModelScope.launch {
            triggeredAlarmMinuteKeys.removeAll { it.startsWith("${id}_") }
            repository.deleteAlarm(id)
            if (_editingAlarm.value?.id == id) {
                closeAddEditAlarmModal()
            }
        }
    }

    fun triggerTestAlarmPreview(preferredAlarm: AlarmEntity? = null) {
        val target = preferredAlarm
            ?: alarms.value.firstOrNull { it.isEnabled && it.customSnoozeEnabled }
            ?: alarms.value.firstOrNull { it.customSnoozeEnabled }
            ?: alarms.value.firstOrNull { it.isEnabled }
            ?: alarms.value.firstOrNull()
            ?: AlarmEntity(
                id = 999,
                hour24 = 6,
                minute = 30,
                label = "ভোরের শুরু",
                daysCsv = "0,1,2,3,4,5",
                isEnabled = true,
                soundType = "DEFAULT_BELL",
                ringDurationMinutes = 1,
                customSnoozeEnabled = true,
                customSnoozeMinutes = 20
            )
        triggerAlarmRinging(target, isPreviewTest = true)
    }

    private fun triggerAlarmRinging(alarm: AlarmEntity, isPreviewTest: Boolean) {
        val app = getApplication<Application>()
        val lang = _appLanguage.value
        val (timeStr, amPm) = BengaliUtils.formatAlarmTime12Hr(alarm.hour24, alarm.minute, lang)
        val durationMins = alarm.ringDurationMinutes.coerceIn(1, 5)
        val totalSeconds = durationMins * 60
        val localizedAlarmLabel = BengaliUtils.localizeAlarmLabel(alarm.label, lang)

        _ringingAlarmState.value = ActiveRingingAlarmState(
            alarmId = alarm.id,
            label = localizedAlarmLabel,
            timeDisplay = timeStr,
            amPm = amPm,
            soundType = alarm.soundType,
            customSoundUri = alarm.customSoundUri,
            customSoundName = alarm.customSoundName,
            selectedRingMinutes = durationMins,
            remainingRingSeconds = totalSeconds,
            customSnoozeEnabled = alarm.customSnoozeEnabled,
            customSnoozeMinutes = alarm.customSnoozeMinutes.coerceIn(1, 1440),
            isPreviewTest = isPreviewTest
        )

        val soundLabel = SoundAndHaptics.getSoundDisplayName(alarm.soundType, alarm.customSoundName, lang)
        SoundAndHaptics.startSoundPlayback(
            context = app,
            soundType = alarm.soundType,
            customSoundUriOrPath = alarm.customSoundUri,
            loop = true,
            isAlarmRinging = true
        )
        ClockNotificationHelper.showAlarmRingingNotification(
            context = app,
            alarmLabel = localizedAlarmLabel,
            timeFormatted = "$timeStr $amPm",
            soundLabel = soundLabel,
            customSnoozeEnabled = alarm.customSnoozeEnabled,
            customSnoozeMinutes = alarm.customSnoozeMinutes
        )

        startRingingDurationCountdown()
    }

    private fun startRingingDurationCountdown() {
        ringingCountdownJob?.cancel()
        ringingCountdownJob = viewModelScope.launch {
            while (_ringingAlarmState.value != null) {
                delay(1000L)
                val current = _ringingAlarmState.value ?: break
                val nextRemaining = current.remainingRingSeconds - 1
                if (nextRemaining <= 0) {
                    dismissRingingAlarm()
                    break
                } else {
                    _ringingAlarmState.update { it?.copy(remainingRingSeconds = nextRemaining) }
                }
            }
        }
    }

    fun updateRingingDurationMinutes(minutes: Int) {
        val validMins = if (minutes in listOf(1, 2, 3, 5)) minutes else 1
        _ringingAlarmState.update { state ->
            state?.copy(
                selectedRingMinutes = validMins,
                remainingRingSeconds = validMins * 60
            )
        }
    }

    fun dismissRingingAlarm() {
        val app = getApplication<Application>()
        ringingCountdownJob?.cancel()
        AlarmRingingService.stopRingingService(app)
        SoundAndHaptics.stopAllPlayback(forceStopAlarm = true)
        SoundAndHaptics.playSuccessChime(app)
        ClockNotificationHelper.cancelAlarmNotification(app)
        _ringingAlarmState.value = null
    }

    /**
     * Schedules the ringing alarm to ring ONE TIME after `minutes` (default 30 minutes,
     * or custom 5/10/20 min or 1/2/3 hours if configured).
     */
    fun snoozeRingingAlarmByMinutesOnce(minutes: Int = 30) {
        val current = _ringingAlarmState.value ?: return
        val app = getApplication<Application>()
        dismissRingingAlarm()

        val lang = _appLanguage.value
        val safeMins = minutes.coerceIn(1, 1440)
        val durationText = BengaliUtils.formatSnoozeDurationLabel(safeMins, lang)
        val triggerAt = System.currentTimeMillis() + (safeMins.toLong() * 60L * 1000L)
        val cal = Calendar.getInstance().apply { timeInMillis = triggerAt }
        val h24 = cal.get(Calendar.HOUR_OF_DAY)
        val min = cal.get(Calendar.MINUTE)
        val (timeDigits, amPm) = BengaliUtils.formatAlarmTime12Hr(h24, min, lang)

        val baseLabel = current.label.substringBefore(" (")
        val snoozeSuffix = if (lang == AppLanguage.ENGLISH) "in $durationText" else "$durationText পর ১ বার"
        val snoozeAlarmEntity = AlarmEntity(
            id = current.alarmId,
            hour24 = h24,
            minute = min,
            label = "$baseLabel ($snoozeSuffix)",
            daysCsv = "",
            isEnabled = true,
            soundType = current.soundType,
            customSoundUri = current.customSoundUri,
            customSoundName = current.customSoundName,
            ringDurationMinutes = current.selectedRingMinutes,
            customSnoozeEnabled = current.customSnoozeEnabled,
            customSnoozeMinutes = current.customSnoozeMinutes
        )

        SystemAlarmScheduler.scheduleOneTimeSnooze(app, snoozeAlarmEntity, triggerAt)

        _oneTimeSnoozeState.value = OneTimeScheduledSnooze(
            alarmEntity = snoozeAlarmEntity,
            snoozeMinutes = safeMins,
            triggerAtMillis = triggerAt,
            targetTimeFormatted = "$timeDigits $amPm"
        )
    }

    fun cancelOneTimeSnooze() {
        _oneTimeSnoozeState.value = null
    }

    // --- MODULE B: TIMER ACTIONS ---

    fun toggleTimerStartPause() {
        val current = _timerState.value
        when {
            current.isCompleted -> stopAndResetTimer()
            current.isRunning -> pauseTimer()
            else -> startTimer()
        }
    }

    fun startTimer(
        preserveEndRealtimeMs: Long? = null,
        forceRestartLoop: Boolean = true
    ) {
        val app = getApplication<Application>()
        val current = _timerState.value
        if (current.remainingMillis <= 0L) {
            val fallbackMillis = if (current.totalDurationMillis > 0L) current.totalDurationMillis else 60_000L
            _timerState.update {
                it.copy(
                    totalDurationMillis = fallbackMillis,
                    remainingMillis = fallbackMillis,
                    isCompleted = false
                )
            }
        }
        _timerState.update { it.copy(isRunning = true, isCompleted = false) }
        val activeRem = _timerState.value.remainingMillis
        val endRealtime = preserveEndRealtimeMs ?: (SystemClock.elapsedRealtime() + activeRem)
        WidgetInteractiveEngine.syncTimerFromApp(
            app,
            activeRem,
            true,
            endRealtimeOverride = endRealtime,
            label = _timerState.value.focusTaskLabel
        )
        if (!forceRestartLoop && timerJob?.isActive == true) return
        lastTimerNotifSecond = -1L
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_timerState.value.isRunning) {
                delay(50L)
                if (!_timerState.value.isRunning) break
                val now = SystemClock.elapsedRealtime()
                val newRemaining = (endRealtime - now).coerceAtLeast(0L)
                if (newRemaining == 0L) {
                    val activeLabel = _timerState.value.focusTaskLabel
                    _timerState.update {
                        it.copy(remainingMillis = 0L, isRunning = false, isCompleted = true)
                    }
                    runCatching {
                        WidgetInteractiveEngine.syncTimerFromApp(
                            context = app,
                            remainingMs = 0L,
                            isRunning = false,
                            label = activeLabel,
                            isCompleted = true
                        )
                        SoundAndHaptics.startTimerCompletionSound(
                            context = app,
                            loop = true,
                            isAlarmRinging = true,
                            onComplete = {
                                _timerState.update { st ->
                                    if (st.isCompleted) st.copy(isCompleted = false) else st
                                }
                                WidgetInteractiveEngine.syncTimerFromApp(
                                    context = app,
                                    remainingMs = 0L,
                                    isRunning = false,
                                    label = activeLabel,
                                    isCompleted = false
                                )
                                ClockNotificationHelper.cancelTimerNotification(app)
                            }
                        )
                        ClockNotificationHelper.showOrUpdateTimerNotification(
                            context = app,
                            formattedTimeBengali = BengaliUtils.formatCountdownHMS(0L, _appLanguage.value),
                            label = activeLabel,
                            isRunning = false,
                            isCompleted = true
                        )
                    }
                    break
                } else {
                    _timerState.update { it.copy(remainingMillis = newRemaining) }
                    val sec = newRemaining / 1000L
                    if (sec != lastTimerNotifSecond) {
                        lastTimerNotifSecond = sec
                        val lang = _appLanguage.value
                        val activeLabel = _timerState.value.focusTaskLabel
                        runCatching {
                            WidgetInteractiveEngine.syncTimerFromApp(
                                app,
                                newRemaining,
                                true,
                                endRealtimeOverride = endRealtime,
                                label = activeLabel
                            )
                            ClockNotificationHelper.showOrUpdateTimerNotification(
                                context = app,
                                formattedTimeBengali = BengaliUtils.formatCountdownHMS(newRemaining, lang),
                                label = activeLabel,
                                isRunning = true,
                                isCompleted = false
                            )
                        }
                    }
                }
            }
        }
    }

    fun pauseTimer() {
        val app = getApplication<Application>()
        val lang = _appLanguage.value
        timerJob?.cancel()
        timerJob = null
        _timerState.update { it.copy(isRunning = false) }
        val st = _timerState.value
        WidgetInteractiveEngine.syncTimerFromApp(app, st.remainingMillis, false, label = st.focusTaskLabel)
        if (st.remainingMillis > 0L) {
            ClockNotificationHelper.showOrUpdateTimerNotification(
                context = app,
                formattedTimeBengali = BengaliUtils.formatCountdownHMS(st.remainingMillis, lang),
                label = st.focusTaskLabel,
                isRunning = false,
                isCompleted = false
            )
        }
    }

    fun stopAndResetTimer() {
        val app = getApplication<Application>()
        timerJob?.cancel()
        timerJob = null
        SoundAndHaptics.stopAllPlayback(forceStopAlarm = true)
        ClockNotificationHelper.cancelTimerNotification(app)
        WidgetInteractiveEngine.syncTimerFromApp(app, 0L, false, isCompleted = false)
        _timerState.update {
            it.copy(
                totalDurationMillis = 0L,
                remainingMillis = 0L,
                isRunning = false,
                isCompleted = false
            )
        }
    }

    fun addTimerSecondsOrMinutes(minutes: Int = 0, seconds: Int = 0) {
        val app = getApplication<Application>()
        val addMillis = (minutes * 60L + seconds) * 1000L
        val wasRunning = _timerState.value.isRunning
        val wasCompleted = _timerState.value.isCompleted
        if (wasCompleted || SoundAndHaptics.isAlarmRingingActive()) {
            SoundAndHaptics.stopAllPlayback(forceStopAlarm = true)
        }
        _timerState.update { state ->
            val newRemaining = (state.remainingMillis + addMillis).coerceIn(0L, 99 * 3600 * 1000L)
            val newTotal = if (wasCompleted) newRemaining else maxOf(state.totalDurationMillis, newRemaining)
            state.copy(
                totalDurationMillis = newTotal,
                remainingMillis = newRemaining,
                isCompleted = false
            )
        }
        if (wasRunning || wasCompleted) {
            val newRem = _timerState.value.remainingMillis
            ClockNotificationHelper.showOrUpdateTimerNotification(
                context = app,
                formattedTimeBengali = BengaliUtils.formatCountdownHMS(newRem, _appLanguage.value),
                label = _timerState.value.focusTaskLabel,
                isRunning = true,
                isCompleted = false
            )
            startTimer(
                preserveEndRealtimeMs = SystemClock.elapsedRealtime() + newRem,
                forceRestartLoop = true
            )
        } else {
            WidgetInteractiveEngine.syncTimerFromApp(
                app,
                _timerState.value.remainingMillis,
                false,
                label = _timerState.value.focusTaskLabel
            )
        }
    }

    fun setCustomTimerDuration(hours: Int, minutes: Int, seconds: Int, label: String? = null) {
        val app = getApplication<Application>()
        timerJob?.cancel()
        timerJob = null
        val totalSecs = (hours.coerceIn(0, 99) * 3600L) +
            (minutes.coerceIn(0, 999) * 60L) +
            seconds.coerceIn(0, 59)
        val safeMillis = (totalSecs.coerceAtLeast(0L)) * 1000L
        _timerState.update {
            it.copy(
                totalDurationMillis = safeMillis,
                remainingMillis = safeMillis,
                isRunning = false,
                isCompleted = false,
                focusTaskLabel = label ?: it.focusTaskLabel
            )
        }
        WidgetInteractiveEngine.syncTimerFromApp(
            app,
            safeMillis,
            false,
            label = _timerState.value.focusTaskLabel
        )
        if (safeMillis == 0L) {
            ClockNotificationHelper.cancelTimerNotification(app)
        }
    }

    // --- MODULE C: STOPWATCH ACTIONS ---

    fun toggleStopwatchStartStop() {
        if (_stopwatchState.value.isRunning) {
            pauseStopwatch()
        } else {
            startStopwatch()
        }
    }

    fun startStopwatch(
        preserveBaseRealtimeMs: Long? = null,
        forceRestartLoop: Boolean = true
    ) {
        val app = getApplication<Application>()
        if (_stopwatchState.value.isRunning && stopwatchJob?.isActive == true && !forceRestartLoop) return
        _stopwatchState.update { it.copy(isRunning = true) }
        val initialSt = _stopwatchState.value
        val baseRealtime = preserveBaseRealtimeMs ?: (SystemClock.elapsedRealtime() - initialSt.elapsedMillis)
        WidgetInteractiveEngine.syncStopwatchFromApp(
            app,
            initialSt.elapsedMillis,
            true,
            initialSt.totalLapsCount,
            initialSt.latestLapMillis,
            baseRealtimeOverride = baseRealtime
        )
        runCatching {
            val lang = _appLanguage.value
            ClockNotificationHelper.showOrUpdateStopwatchNotification(
                context = app,
                formattedTimeBengali = BengaliUtils.formatStopwatchMain(initialSt.elapsedMillis, lang),
                lapsCountBengali = BengaliUtils.formatNumber(initialSt.totalLapsCount, lang),
                isRunning = true
            )
        }
        lastStopwatchNotifSecond = -1L
        stopwatchJob?.cancel()
        stopwatchJob = viewModelScope.launch {
            while (_stopwatchState.value.isRunning) {
                delay(16L)
                val now = SystemClock.elapsedRealtime()
                val updatedElapsed = (now - baseRealtime).coerceAtLeast(0L)
                _stopwatchState.update { state ->
                    state.copy(elapsedMillis = updatedElapsed)
                }
                val sec = updatedElapsed / 1000L
                if (sec != lastStopwatchNotifSecond) {
                    lastStopwatchNotifSecond = sec
                    val st = _stopwatchState.value
                    val lang = _appLanguage.value
                    runCatching {
                        WidgetInteractiveEngine.syncStopwatchFromApp(
                            app,
                            updatedElapsed,
                            true,
                            st.totalLapsCount,
                            st.latestLapMillis,
                            baseRealtimeOverride = baseRealtime
                        )
                        ClockNotificationHelper.showOrUpdateStopwatchNotification(
                            context = app,
                            formattedTimeBengali = BengaliUtils.formatStopwatchMain(updatedElapsed, lang),
                            lapsCountBengali = BengaliUtils.formatNumber(st.totalLapsCount, lang),
                            isRunning = true
                        )
                    }
                }
            }
        }
    }

    fun pauseStopwatch() {
        val app = getApplication<Application>()
        val lang = _appLanguage.value
        stopwatchJob?.cancel()
        stopwatchJob = null
        _stopwatchState.update { it.copy(isRunning = false) }
        val st = _stopwatchState.value
        WidgetInteractiveEngine.syncStopwatchFromApp(
            app,
            st.elapsedMillis,
            false,
            st.totalLapsCount,
            st.latestLapMillis
        )
        if (st.elapsedMillis > 0L) {
            ClockNotificationHelper.showOrUpdateStopwatchNotification(
                context = app,
                formattedTimeBengali = BengaliUtils.formatStopwatchMain(st.elapsedMillis, lang),
                lapsCountBengali = BengaliUtils.formatNumber(st.totalLapsCount, lang),
                isRunning = false
            )
        }
    }

    /**
     * Records a lap without ever resetting the stopwatch (used by Widget Lap button).
     */
    fun recordStopwatchLapOnly() {
        val app = getApplication<Application>()
        val current = _stopwatchState.value
        if (current.elapsedMillis <= 0L) return
        val previousTotal = current.laps.firstOrNull()?.totalElapsedMillis ?: 0L
        val lapDuration = (current.elapsedMillis - previousTotal).coerceAtLeast(10L)
        val newLap = LapRecord(
            lapNumber = current.laps.size + 1,
            lapDurationMillis = lapDuration,
            totalElapsedMillis = current.elapsedMillis
        )
        _stopwatchState.update { state ->
            state.copy(laps = listOf(newLap) + state.laps)
        }
        val st = _stopwatchState.value
        WidgetInteractiveEngine.syncStopwatchFromApp(
            app,
            st.elapsedMillis,
            st.isRunning,
            st.totalLapsCount,
            st.latestLapMillis
        )
    }

    fun recordLapOrResetStopwatch() {
        val current = _stopwatchState.value
        if (current.isRunning) {
            recordStopwatchLapOnly()
        } else {
            stopAndResetStopwatch()
        }
    }

    fun stopAndResetStopwatch() {
        val app = getApplication<Application>()
        stopwatchJob?.cancel()
        stopwatchJob = null
        ClockNotificationHelper.cancelStopwatchNotification(app)
        WidgetInteractiveEngine.syncStopwatchFromApp(app, 0L, false, 0, null)
        _stopwatchState.value = StopwatchUiState()
    }

    override fun onCleared() {
        super.onCleared()
        WidgetInteractiveEngine.setAppViewModelAttached(false, getApplication())
        ringingCountdownJob?.cancel()
        SoundAndHaptics.stopAllPlayback(forceStopAlarm = false)
    }
}

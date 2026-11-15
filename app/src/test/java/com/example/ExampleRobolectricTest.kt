package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import com.example.notification.ClockActionReceiver
import com.example.notification.ClockNotificationHelper
import com.example.notification.NotificationControlAction
import com.example.ui.theme.isBlackThemeState
import com.example.util.AppLanguage
import com.example.util.AppLanguageManager
import com.example.util.AppThemeManager
import com.example.util.AppThemeMode
import com.example.util.BengaliUtils
import com.example.util.SoundAndHaptics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun bengaliAndEnglishFormatting_liveAlarmCountdown_andClassicDefaultBell_workCorrectly() {
        assertEquals("00:00:00", BengaliUtils.formatCountdownHMS(0L, AppLanguage.ENGLISH))
        assertEquals("০০:০০:০০", BengaliUtils.formatCountdownHMS(0L, AppLanguage.BENGALI))
        assertEquals("০০:০০", BengaliUtils.formatStopwatchMain(0L, AppLanguage.BENGALI))
        assertEquals("২০ মিনিট", BengaliUtils.formatSnoozeDurationLabel(20, AppLanguage.BENGALI))
        assertEquals("1 hr", BengaliUtils.formatSnoozeDurationLabel(60, AppLanguage.ENGLISH))
        assertEquals("২ ঘণ্টা", BengaliUtils.formatSnoozeDurationLabel(120, AppLanguage.BENGALI))

        val countdownStrBn = BengaliUtils.formatAlarmLiveCountdown((15 * 60 + 42) * 1000L, lang = AppLanguage.BENGALI)
        assertTrue(countdownStrBn.contains("১৫ মিনিট"))
        assertTrue(countdownStrBn.contains("৪২ সেকেন্ড"))

        val countdownStrEn = BengaliUtils.formatAlarmLiveCountdown((15 * 60 + 42) * 1000L, lang = AppLanguage.ENGLISH)
        assertTrue(countdownStrEn.contains("15 min"))
        assertTrue(countdownStrEn.contains("42 sec"))

        val heroCountdownBn = BengaliUtils.formatAlarmHeroCountdown((21 * 3600 + 21 * 60 + 11) * 1000L, lang = AppLanguage.BENGALI)
        assertEquals("২১ ঘণ্টা ২১ মিনিট ১১ সেকেন্ড", heroCountdownBn)
        val heroCountdownEn = BengaliUtils.formatAlarmHeroCountdown((21 * 3600 + 21 * 60 + 11) * 1000L, lang = AppLanguage.ENGLISH)
        assertEquals("21 hr 21 min 11 sec", heroCountdownEn)

        assertEquals(10, SoundAndHaptics.defaultSoundOptions.size)
        assertEquals("DEFAULT_BELL", SoundAndHaptics.defaultSoundOptions.first().id)
        assertEquals("IPHONE_MARIMBA_POP", SoundAndHaptics.defaultSoundOptions[2].id)
        assertEquals("৩. বিপ, বিপ, বিপ", SoundAndHaptics.getLocalizedTitle(SoundAndHaptics.defaultSoundOptions[2], AppLanguage.BENGALI))
        assertEquals("3. Bip, Bip, Bip", SoundAndHaptics.getLocalizedTitle(SoundAndHaptics.defaultSoundOptions[2], AppLanguage.ENGLISH))
        assertTrue(SoundAndHaptics.defaultSoundOptions.any { it.id == "NOKIA_GRAN_VALS" })

        assertEquals(30, com.example.security.AppLockManager.lockoutSecondsForStage(1))
        assertEquals(60, com.example.security.AppLockManager.lockoutSecondsForStage(2))
        assertEquals(120, com.example.security.AppLockManager.lockoutSecondsForStage(3))

        // Verify completed timer notification exposes "+1 min" and "+১ মিনিট", and action stops playback & restarts 1-min timer
        val context = composeTestRule.activity.applicationContext
        AppLanguageManager.saveLanguage(context, AppLanguage.ENGLISH)
        val completedEn = ClockNotificationHelper.buildTimerNotification(
            context = context,
            formattedTimeBengali = "00:00:00",
            label = "Focus Timer",
            isRunning = false,
            isCompleted = true
        )
        assertTrue(completedEn.actions.any { it.title.toString().contains("+1 min") })

        AppLanguageManager.saveLanguage(context, AppLanguage.BENGALI)
        val completedBn = ClockNotificationHelper.buildTimerNotification(
            context = context,
            formattedTimeBengali = "০০:০০:০০",
            label = "ফোকাস টাইমার",
            isRunning = false,
            isCompleted = true
        )
        assertTrue(completedBn.actions.any { it.title.toString().contains("+১ মিনিট") })

        SoundAndHaptics.startTimerCompletionSound(
            context = context,
            soundIdOverride = "DEFAULT_BELL",
            durationSecondsOverride = 30,
            loop = true,
            isAlarmRinging = true
        )
        assertTrue(SoundAndHaptics.isAlarmRingingActive())
        val receiver = ClockActionReceiver()
        val addOneIntent = android.content.Intent(context, ClockActionReceiver::class.java).apply {
            putExtra(ClockActionReceiver.EXTRA_ACTION_NAME, NotificationControlAction.TIMER_ADD_ONE_MINUTE.name)
        }
        receiver.onReceive(context, addOneIntent)
        assertFalse(SoundAndHaptics.isAlarmRingingActive())
        val restartedTimer = com.example.widget.WidgetInteractiveEngine.readPersistedTimerSnapshot(context)
        assertTrue(restartedTimer.isRunning)
        assertTrue(restartedTimer.remainingMs in 50_000L..60_000L)
        com.example.widget.WidgetInteractiveEngine.handleTimerAction(
            context,
            com.example.widget.TimerWidgetProvider.ACTION_TIMER_RESET
        )
        AppLanguageManager.saveLanguage(context, AppLanguage.ENGLISH)
    }

    @Test
    fun appLaunchesInTimeCraftM3_supportsLanguageSwitch_rotatingDial_andSoundPreview() {
        val context = composeTestRule.activity.applicationContext
        com.example.security.AppLockManager.resetAllForTesting(context)
        AppLanguageManager.saveLanguage(context, AppLanguage.ENGLISH)
        assertEquals(SoundAndHaptics.TIMER_SOUND_SYSTEM_DEFAULT, SoundAndHaptics.getTimerSoundPreference(context))

        composeTestRule.onNodeWithTag("header_app_title")
            .assertIsDisplayed()
            .assertTextContains("Time Craft", substring = true)
        composeTestRule.waitUntil(timeoutMillis = 5000L) {
            try {
                composeTestRule.onNodeWithTag("alarm_list").performScrollToNode(hasTestTag("alarm_card_1"))
                true
            } catch (_: Throwable) {
                false
            }
        }
        composeTestRule.onNodeWithTag("alarm_number_badge_1", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("alarm_snooze_badge_1", useUnmergedTree = true).assertIsDisplayed()
        assertTrue(
            composeTestRule.onAllNodesWithTag("alarm_custom_sound_badge_1", useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isEmpty()
        )
        composeTestRule.onNodeWithTag("header_settings_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("pin_real_widget_button").assertIsDisplayed()

        // Verify PIN setup, change, progressive lockout, and 2-slot fingerprint management
        assertTrue(com.example.security.AppLockManager.setupNewPin(context, "1234"))
        assertEquals(
            com.example.security.PinChangeResult.InvalidOldPin,
            com.example.security.AppLockManager.changePin(context, "9999", "5678")
        )
        assertEquals(
            com.example.security.PinChangeResult.Success,
            com.example.security.AppLockManager.changePin(context, "1234", "5678")
        )

        val t0 = 1_000_000L
        assertTrue(com.example.security.AppLockManager.verifyPin(context, "0000", t0) is com.example.security.PinVerifyResult.WrongPin)
        assertTrue(com.example.security.AppLockManager.verifyPin(context, "0000", t0) is com.example.security.PinVerifyResult.WrongPin)
        val firstBlock = com.example.security.AppLockManager.verifyPin(context, "0000", t0)
        assertTrue(firstBlock is com.example.security.PinVerifyResult.TriggeredLockout)
        assertEquals(30, (firstBlock as com.example.security.PinVerifyResult.TriggeredLockout).lockoutSeconds)

        val tAfter30s = t0 + 31_000L
        assertTrue(com.example.security.AppLockManager.verifyPin(context, "0000", tAfter30s) is com.example.security.PinVerifyResult.WrongPin)
        assertTrue(com.example.security.AppLockManager.verifyPin(context, "0000", tAfter30s) is com.example.security.PinVerifyResult.WrongPin)
        val secondBlock = com.example.security.AppLockManager.verifyPin(context, "0000", tAfter30s)
        assertTrue(secondBlock is com.example.security.PinVerifyResult.TriggeredLockout)
        assertEquals(60, (secondBlock as com.example.security.PinVerifyResult.TriggeredLockout).lockoutSeconds)

        assertEquals(0, com.example.security.AppLockManager.readSnapshot(context).enrolledFingerprintsCount)
        assertTrue(com.example.security.AppLockManager.confirmFingerprintSlot(context, 1))
        assertEquals(1, com.example.security.AppLockManager.readSnapshot(context).enrolledFingerprintsCount)
        assertTrue(com.example.security.AppLockManager.confirmFingerprintSlot(context, 2))
        assertEquals(2, com.example.security.AppLockManager.readSnapshot(context).enrolledFingerprintsCount)
        assertFalse(com.example.security.AppLockManager.removeFingerprintSlotWithPin(context, 1, "0000"))
        assertEquals(2, com.example.security.AppLockManager.readSnapshot(context).enrolledFingerprintsCount)
        assertTrue(com.example.security.AppLockManager.removeFingerprintSlotWithPin(context, 1, "5678"))
        assertEquals(1, com.example.security.AppLockManager.readSnapshot(context).enrolledFingerprintsCount)
        assertTrue(com.example.security.AppLockManager.confirmFingerprintSlot(context, 1))
        assertEquals(2, com.example.security.AppLockManager.readSnapshot(context).enrolledFingerprintsCount)

        // Verify 4-digit 9999 fails reset when PIN is 5678, while 5-digit 99999 / ৯৯৯৯৯ resets PIN lock cleanly
        assertEquals(false, com.example.security.AppLockManager.disableAppLockWithPin(context, "999"))
        assertEquals(false, com.example.security.AppLockManager.disableAppLockWithPin(context, "1111"))
        assertEquals(false, com.example.security.AppLockManager.disableAppLockWithPin(context, "9999"))
        assertEquals(false, com.example.security.AppLockManager.resetAppLockWithMasterCode(context, "9999"))
        assertTrue(com.example.security.AppLockManager.readSnapshot(context).isPinSet)
        assertTrue(com.example.security.AppLockManager.disableAppLockWithPin(context, "99999"))
        assertEquals(false, com.example.security.AppLockManager.readSnapshot(context).isPinSet)
        assertTrue(com.example.security.AppLockManager.setupNewPin(context, "2468"))
        assertTrue(com.example.security.AppLockManager.disableAppLockWithPin(context, "৯৯৯৯৯"))
        assertEquals(false, com.example.security.AppLockManager.readSnapshot(context).isPinSet)
        assertTrue(com.example.security.AppLockManager.setupNewPin(context, "9999"))
        assertTrue(com.example.security.AppLockManager.resetAppLockWithMasterCode(context, "৯৯৯৯৯"))
        assertEquals(false, com.example.security.AppLockManager.readSnapshot(context).isPinSet)

        // Reset state, open Settings, set PIN 1357 via UI, test wrong current PIN inline error, then test PIN required to delete fingerprint, then auto-reset with 99999
        com.example.security.AppLockManager.resetAllForTesting(context)
        composeTestRule.onNodeWithTag("header_settings_button").performClick()
        composeTestRule.onNodeWithTag("security_settings_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("toggle_pin_change_section").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("settings_pin_key_1").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("settings_pin_key_3").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("settings_pin_key_5").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("settings_pin_key_7").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("save_pin_button").performScrollTo().performClick()
        composeTestRule.waitUntil(timeoutMillis = 3000L) {
            com.example.security.AppLockManager.readSnapshot(context).isPinSet
        }

        // Confirm Finger 1, tap Remove -> must require PIN (wrong PIN shows error, correct PIN 1357 removes slot 1)
        assertTrue(com.example.security.AppLockManager.confirmFingerprintSlot(context, 1))
        composeTestRule.runOnIdle {
            composeTestRule.activity.runOnUiThread { }
        }
        composeTestRule.onNodeWithTag("close_security_settings_button").performClick()
        composeTestRule.onNodeWithTag("header_settings_button").performClick()
        composeTestRule.onNodeWithTag("remove_fingerprint_slot_1").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("remove_fingerprint_pin_verification_box").performScrollTo().assertIsDisplayed()
        assertTrue(com.example.security.AppLockManager.readSnapshot(context).fingerSlot1Confirmed)
        repeat(4) {
            composeTestRule.onNodeWithTag("remove_fp_pin_key_0").performScrollTo().performClick()
        }
        composeTestRule.waitUntil(timeoutMillis = 3000L) {
            composeTestRule.onAllNodesWithTag("remove_fingerprint_pin_error").fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue(com.example.security.AppLockManager.readSnapshot(context).fingerSlot1Confirmed)
        composeTestRule.onNodeWithTag("remove_fp_pin_key_1").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("remove_fp_pin_key_3").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("remove_fp_pin_key_5").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("remove_fp_pin_key_7").performScrollTo().performClick()
        composeTestRule.waitUntil(timeoutMillis = 3000L) {
            !com.example.security.AppLockManager.readSnapshot(context).fingerSlot1Confirmed
        }

        // Lock app and unlock with 1357 -> must land strictly on Home Page, NEVER Edit Alarm page
        composeTestRule.onNodeWithTag("lock_app_now_button").performClick()
        composeTestRule.onNodeWithTag("app_lock_screen_overlay").assertIsDisplayed()
        composeTestRule.onNodeWithTag("lock_pin_key_1").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("lock_pin_key_3").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("lock_pin_key_5").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("lock_pin_key_7").performScrollTo().performClick()
        composeTestRule.waitUntil(timeoutMillis = 3000L) {
            composeTestRule.onAllNodesWithTag("alarm_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("alarm_list").assertIsDisplayed()
        assertTrue(composeTestRule.onAllNodesWithTag("circular_clock_dial").fetchSemanticsNodes().isEmpty())

        // Background -> Foreground while process is still alive MUST keep app unlocked
        composeTestRule.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.CREATED)
        composeTestRule.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED)
        composeTestRule.waitForIdle()
        assertTrue(composeTestRule.onAllNodesWithTag("app_lock_screen_overlay").fetchSemanticsNodes().isEmpty())
        composeTestRule.onNodeWithTag("alarm_list").assertIsDisplayed()

        // Re-open Settings and try updating PIN with wrong current PIN (0000) and valid new PIN (2468) -> must show inline wrong-password error
        composeTestRule.onNodeWithTag("header_settings_button").performClick()
        composeTestRule.onNodeWithTag("security_settings_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("toggle_pin_change_section").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("settings_pin_key_0").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("settings_pin_key_0").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("settings_pin_key_0").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("settings_pin_key_0").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("settings_pin_key_2").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("settings_pin_key_4").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("settings_pin_key_6").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("settings_pin_key_8").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("save_pin_button").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("pin_inline_error_banner").performScrollTo().assertIsDisplayed()

        // Enter Reset Mode -> single 5-digit box -> 99999 auto-resets
        composeTestRule.onNodeWithTag("disable_pin_lock_button").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("input_reset_pin").performScrollTo().assertIsDisplayed()
        assertTrue(composeTestRule.onAllNodesWithTag("input_old_pin").fetchSemanticsNodes().isEmpty())
        assertTrue(composeTestRule.onAllNodesWithTag("input_new_pin").fetchSemanticsNodes().isEmpty())
        assertTrue(composeTestRule.onAllNodesWithTag("save_pin_button").fetchSemanticsNodes().isEmpty())
        repeat(5) {
            composeTestRule.onNodeWithTag("settings_pin_key_9").performScrollTo().performClick()
        }
        composeTestRule.waitUntil(timeoutMillis = 3000L) {
            !com.example.security.AppLockManager.readSnapshot(context).isPinSet
        }
        composeTestRule.onNodeWithTag("close_security_settings_button").performClick()

        // Verify Lock Screen Reset option (5-digit 99999) + Direct Blue Fingerprint Scanner toggle (no OS bottom modal)
        com.example.security.AppLockManager.resetAllForTesting(context)
        assertTrue(com.example.security.AppLockManager.setupNewPin(context, "1357"))
        assertTrue(com.example.security.AppLockManager.confirmFingerprintSlot(context, 1))
        composeTestRule.onNodeWithTag("header_settings_button").performClick()
        composeTestRule.onNodeWithTag("lock_app_now_button").performClick()
        composeTestRule.onNodeWithTag("app_lock_screen_overlay").assertIsDisplayed()

        // Tapping fingerprint icon activates clean in-app blue scanner animation & toggles off on second tap
        composeTestRule.onNodeWithTag("fingerprint_unlock_sensor").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("fingerprint_blue_scanner_active", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("fingerprint_unlock_sensor").performClick()
        composeTestRule.waitForIdle()
        assertTrue(
            composeTestRule.onAllNodesWithTag("fingerprint_blue_scanner_active", useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isEmpty()
        )

        // Tapping Reset on Lock Screen switches to 5-digit reset code mode; Back returns to PIN mode; 99999 unlocks & resets
        composeTestRule.onNodeWithTag("lock_screen_reset_toggle_button").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("lock_reset_pin_row").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("lock_screen_reset_back_button").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("lock_pin_dots_row").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("lock_screen_reset_toggle_button").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("lock_reset_pin_row").performScrollTo().assertIsDisplayed()
        repeat(5) {
            composeTestRule.onNodeWithTag("lock_pin_key_9").performScrollTo().performClick()
        }
        composeTestRule.waitUntil(timeoutMillis = 3000L) {
            !com.example.security.AppLockManager.readSnapshot(context).isPinSet &&
                composeTestRule.onAllNodesWithTag("alarm_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("alarm_list").assertIsDisplayed()
        assertEquals(0, com.example.security.AppLockManager.readSnapshot(context).enrolledFingerprintsCount)

        com.example.security.AppLockManager.resetAllForTesting(context)

        // Open Settings and verify click sound toggle, clock tick sound toggle, hidden timer sound selector, R A H A T box & English <-> Bengali toggle
        assertTrue(SoundAndHaptics.isClockTickSoundEnabled(context))
        composeTestRule.onNodeWithTag("header_settings_button").performClick()
        composeTestRule.onNodeWithTag("security_settings_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("button_sound_toggle").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("clock_tick_sound_toggle").performScrollTo().assertIsDisplayed().performClick()
        assertFalse(SoundAndHaptics.isClockTickSoundEnabled(context))
        composeTestRule.onNodeWithTag("clock_tick_sound_toggle").performScrollTo().performClick()
        assertTrue(SoundAndHaptics.isClockTickSoundEnabled(context))
        composeTestRule.onNodeWithTag("rahat_animated_name_box").performScrollTo().assertIsDisplayed()
        SoundAndHaptics.setTimerSoundDurationSeconds(context, 60)
        assertEquals(60, SoundAndHaptics.getTimerSoundDurationSeconds(context))
        SoundAndHaptics.setTimerSoundDurationSeconds(context, SoundAndHaptics.DEFAULT_TIMER_SOUND_DURATION_SEC)
        composeTestRule.onNodeWithTag("toggle_timer_sound_selector").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("timer_sound_duration_slider").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("timer_sound_option_NOKIA_GRAN_VALS").performScrollTo().performClick()
        assertEquals("NOKIA_GRAN_VALS", SoundAndHaptics.getTimerSoundPreference(context))
        // Tapping again stops preview playback cleanly without unselecting; explicit reset chip reverts to system default
        composeTestRule.onNodeWithTag("timer_sound_option_NOKIA_GRAN_VALS").performScrollTo().performClick()
        assertEquals("NOKIA_GRAN_VALS", SoundAndHaptics.getTimerSoundPreference(context))
        composeTestRule.onNodeWithTag("timer_sound_reset_default_btn").performScrollTo().performClick()
        assertEquals(SoundAndHaptics.TIMER_SOUND_SYSTEM_DEFAULT, SoundAndHaptics.getTimerSoundPreference(context))
        composeTestRule.onNodeWithTag("lang_option_bn").performScrollTo().performClick()
        assertEquals(AppLanguage.BENGALI, AppLanguageManager.readLanguage(context))
        composeTestRule.onNodeWithTag("app_theme_settings_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("lang_option_en").performScrollTo().performClick()
        assertEquals(AppLanguage.ENGLISH, AppLanguageManager.readLanguage(context))
        composeTestRule.onNodeWithTag("theme_option_black").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(AppThemeMode.BLACK, AppThemeManager.readThemeMode(context))
        assertTrue(isBlackThemeState)
        composeTestRule.onNodeWithTag("theme_option_light").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(AppThemeMode.LIGHT, AppThemeManager.readThemeMode(context))
        assertFalse(isBlackThemeState)
        composeTestRule.onNodeWithTag("close_security_settings_button").performClick()

        // Open Add Alarm Page and verify Rotating Circular Clock Dial, 7 Preset Alarm Labels, Snooze Preview & Sound Picker
        assertEquals(7, BengaliUtils.presetAlarmLabels(AppLanguage.BENGALI).size)
        assertTrue(BengaliUtils.presetAlarmLabels(AppLanguage.BENGALI).contains("ফজর"))
        assertTrue(BengaliUtils.presetAlarmLabels(AppLanguage.BENGALI).contains("ঘুম থেকে ওঠা"))

        composeTestRule.onNodeWithTag("add_alarm_button").performClick()
        composeTestRule.onNodeWithTag("circular_clock_dial").assertIsDisplayed()
        composeTestRule.onNodeWithTag("preset_alarm_label_1").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("alarm_label_input").assertTextContains("Fajr Prayer", substring = true)

        composeTestRule.onNodeWithTag("toggle_sound_selector")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("1. Morning Bell", substring = true)
            .performClick()

        composeTestRule.onNodeWithTag("sound_option_TEMPLE_CHIME").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("toggle_sound_selector")
            .performScrollTo()
            .assertTextContains("10. Sweet Santoor Melody", substring = true)

        composeTestRule.onNodeWithTag("custom_snooze_switch").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("snooze_live_preview_box").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("back_alarm_sheet_button").performClick()

        // Navigate to Timer Tab and verify Collapsible Material 3 Keypad expands on click
        composeTestRule.onNodeWithTag("nav_tab_timer").performClick()
        composeTestRule.onNodeWithTag("timer_focal_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("toggle_custom_keypad_button").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("custom_numeric_keypad").performScrollTo().assertIsDisplayed()

        // Navigate to Stopwatch Tab and verify non-ring Digital Chronometer UI
        composeTestRule.onNodeWithTag("nav_tab_stopwatch").performClick()
        composeTestRule.onNodeWithTag("stopwatch_focal_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("stopwatch_digits_display").assertIsDisplayed()
        composeTestRule.onNodeWithTag("stopwatch_centiseconds_badge").assertIsDisplayed()

        // Verify Stopwatch Widget monotonic baseRealtimeMs continuity across background/foreground transitions
        com.example.widget.WidgetInteractiveEngine.handleStopwatchAction(
            context,
            com.example.widget.StopwatchWidgetProvider.ACTION_SW_RESET
        )
        com.example.widget.WidgetInteractiveEngine.handleStopwatchAction(
            context,
            com.example.widget.StopwatchWidgetProvider.ACTION_SW_TOGGLE
        )
        val snapRunning = com.example.widget.WidgetInteractiveEngine.readPersistedStopwatchSnapshot(context)
        assertTrue(snapRunning.isRunning)
        assertTrue(snapRunning.baseRealtimeMs > 0L)

        com.example.widget.WidgetInteractiveEngine.onAppForegroundChanged(context, false)
        assertTrue(com.example.widget.WidgetInteractiveEngine.readPersistedStopwatchSnapshot(context).isRunning)
        com.example.widget.WidgetInteractiveEngine.onAppForegroundChanged(context, true)
        assertTrue(com.example.widget.WidgetInteractiveEngine.readPersistedStopwatchSnapshot(context).isRunning)

        com.example.widget.WidgetInteractiveEngine.handleStopwatchAction(
            context,
            com.example.widget.StopwatchWidgetProvider.ACTION_SW_RESET
        )

        // Verify notification TIMER_STOP_RESET stops completion audio & clears isCompleted cleanly on Timer tab
        com.example.widget.WidgetInteractiveEngine.syncTimerFromApp(
            context = context,
            remainingMs = 0L,
            isRunning = false,
            isCompleted = true
        )
        SoundAndHaptics.startTimerCompletionSound(
            context = context,
            soundIdOverride = "DEFAULT_BELL",
            durationSecondsOverride = 30,
            loop = true,
            isAlarmRinging = true
        )
        assertTrue(SoundAndHaptics.isAlarmRingingActive())
        assertTrue(com.example.widget.WidgetInteractiveEngine.readPersistedTimerSnapshot(context).isCompleted)

        val resetReceiver = ClockActionReceiver()
        val resetIntent = android.content.Intent(context, ClockActionReceiver::class.java).apply {
            putExtra(ClockActionReceiver.EXTRA_ACTION_NAME, NotificationControlAction.TIMER_STOP_RESET.name)
        }
        resetReceiver.onReceive(context, resetIntent)
        composeTestRule.waitForIdle()

        assertFalse(SoundAndHaptics.isAlarmRingingActive())
        val afterResetSnap = com.example.widget.WidgetInteractiveEngine.readPersistedTimerSnapshot(context)
        assertFalse(afterResetSnap.isRunning)
        assertFalse(afterResetSnap.isCompleted)
        assertEquals(0L, afterResetSnap.remainingMs)

        composeTestRule.onNodeWithTag("nav_tab_timer").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("timer_status_badge").assertTextContains("Ready", substring = true)

        // Verify Bengali header shows "সময় কারিগর" alongside "Time Craft" and Theme card uses "থিম"
        composeTestRule.onNodeWithTag("header_settings_button").performClick()
        composeTestRule.onNodeWithTag("lang_option_bn").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("app_theme_card_title").performScrollTo().assertTextContains("থিম", substring = true)
        composeTestRule.onNodeWithTag("close_security_settings_button").performClick()
        composeTestRule.onNodeWithTag("header_app_title")
            .assertIsDisplayed()
            .assertTextContains("সময় কারিগর", substring = true)
            .assertTextContains("Time Craft", substring = true)
        AppLanguageManager.saveLanguage(context, AppLanguage.ENGLISH)
    }
}

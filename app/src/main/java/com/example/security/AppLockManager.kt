package com.example.security

import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.util.AppLanguage
import com.example.util.AppLanguageManager
import com.example.util.BengaliUtils

enum class BiometricHardwareStatus {
    READY_ENROLLED,
    HARDWARE_PRESENT_NONE_ENROLLED,
    NO_HARDWARE
}

data class AppLockStateSnapshot(
    val isPinSet: Boolean = false,
    val isLockEnabled: Boolean = false,
    val isBiometricEnabled: Boolean = true,
    val fingerSlot1Confirmed: Boolean = false,
    val fingerSlot2Confirmed: Boolean = false,
    val consecutiveWrongAttempts: Int = 0,
    val lockoutStage: Int = 0,
    val lockoutUntilWallMs: Long = 0L
) {
    val enrolledFingerprintsCount: Int
        get() = (if (fingerSlot1Confirmed) 1 else 0) + (if (fingerSlot2Confirmed) 1 else 0)

    val hasAnyConfirmedFingerprint: Boolean
        get() = enrolledFingerprintsCount > 0

    fun computeRemainingLockoutSeconds(nowWallMs: Long = System.currentTimeMillis()): Int {
        if (lockoutUntilWallMs <= nowWallMs) return 0
        return ((lockoutUntilWallMs - nowWallMs + 999L) / 1000L).toInt().coerceAtLeast(0)
    }

    val attemptsInCurrentCycle: Int
        get() = consecutiveWrongAttempts % AppLockManager.WRONG_ATTEMPTS_PER_BLOCK

    val remainingAttemptsBeforeNextBlock: Int
        get() = AppLockManager.WRONG_ATTEMPTS_PER_BLOCK - attemptsInCurrentCycle
}

sealed class PinVerifyResult {
    data object Success : PinVerifyResult()
    data class WrongPin(
        val consecutiveWrongAttempts: Int,
        val remainingBeforeBlock: Int,
        val nextBlockSeconds: Int
    ) : PinVerifyResult()
    data class TriggeredLockout(
        val lockoutSeconds: Int,
        val lockoutStage: Int,
        val totalWrongAttempts: Int
    ) : PinVerifyResult()
    data class CurrentlyBlocked(
        val remainingSeconds: Int
    ) : PinVerifyResult()
}

sealed class PinChangeResult {
    data object Success : PinChangeResult()
    data object InvalidOldPin : PinChangeResult()
    data object InvalidNewPinFormat : PinChangeResult()
}

object AppLockManager {
    private const val PREFS_NAME = "timecraft_security_prefs"
    private const val KEY_PIN_CODE = "pin_code_4_digit"
    private const val KEY_LOCK_ENABLED = "lock_enabled"
    private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
    private const val KEY_FINGER_SLOT_1_CONFIRMED = "finger_slot_1_confirmed"
    private const val KEY_FINGER_SLOT_2_CONFIRMED = "finger_slot_2_confirmed"
    private const val KEY_CONSECUTIVE_WRONG = "consecutive_wrong_attempts"
    private const val KEY_LOCKOUT_STAGE = "lockout_stage"
    private const val KEY_LOCKOUT_UNTIL_WALL_MS = "lockout_until_wall_ms"

    const val PIN_LENGTH = 4
    const val RESET_CODE_LENGTH = 5
    const val MASTER_RESET_CODE = "99999"
    const val WRONG_ATTEMPTS_PER_BLOCK = 3
    const val MAX_FINGERPRINT_SLOTS = 2

    private var activePromptSignal: CancellationSignal? = null
    private var activeSilentHardwareSignal: CancellationSignal? = null

    fun normalizePinDigits(rawInput: String): String {
        val sb = StringBuilder()
        for (ch in rawInput) {
            when (ch) {
                in '0'..'9' -> sb.append(ch)
                '০' -> sb.append('0')
                '১' -> sb.append('1')
                '২' -> sb.append('2')
                '৩' -> sb.append('3')
                '৪' -> sb.append('4')
                '৫' -> sb.append('5')
                '৬' -> sb.append('6')
                '৭' -> sb.append('7')
                '৮' -> sb.append('8')
                '৯' -> sb.append('9')
            }
        }
        return sb.toString()
    }

    fun isValidFourDigitPin(rawInput: String): Boolean {
        val normalized = normalizePinDigits(rawInput)
        return normalized.length == PIN_LENGTH && normalized.all { it in '0'..'9' }
    }

    /**
     * Progressive lockout duration in seconds:
     * - Stage 1 (after first 3 wrong attempts): 30 seconds
     * - Stage 2 (after next 3 wrong attempts): 60 seconds (1 minute)
     * - Stage 3 (after next 3 wrong attempts): 120 seconds (2 minutes)
     * - Stage 4 (after next 3 wrong attempts): 180 seconds (3 minutes)
     * - Stage N: (N - 1) * 60 seconds
     */
    fun lockoutSecondsForStage(stage: Int): Int {
        return when {
            stage <= 1 -> 30
            else -> (stage - 1) * 60
        }
    }

    fun formatDuration(seconds: Int, lang: AppLanguage = AppLanguage.BENGALI): String {
        val safeSec = seconds.coerceAtLeast(0)
        val mins = safeSec / 60
        val remSec = safeSec % 60
        if (lang == AppLanguage.ENGLISH) {
            return when {
                mins > 0 && remSec == 0 -> "$mins min"
                mins > 0 -> "$mins min $remSec sec"
                else -> "$safeSec sec"
            }
        }
        return when {
            mins > 0 && remSec == 0 -> "${BengaliUtils.toBengaliDigits(mins)} মিনিট"
            mins > 0 -> "${BengaliUtils.toBengaliDigits(mins)} মিনিট ${BengaliUtils.toBengaliDigits(remSec)} সেকেন্ড"
            else -> "${BengaliUtils.toBengaliDigits(safeSec)} সেকেন্ড"
        }
    }

    fun formatDurationBengali(seconds: Int): String = formatDuration(seconds, AppLanguage.BENGALI)

    fun formatCountdownClock(seconds: Int, lang: AppLanguage = AppLanguage.BENGALI): String {
        val safeSec = seconds.coerceAtLeast(0)
        val mins = safeSec / 60
        val remSec = safeSec % 60
        return "${BengaliUtils.formatTwoDigits(mins, lang)}:${BengaliUtils.formatTwoDigits(remSec, lang)}"
    }

    fun formatCountdownClockBengali(seconds: Int): String = formatCountdownClock(seconds, AppLanguage.BENGALI)

    fun readSnapshot(context: Context): AppLockStateSnapshot {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedPin = prefs.getString(KEY_PIN_CODE, "") ?: ""
        val isPinSet = savedPin.length == PIN_LENGTH
        val isLockEnabled = prefs.getBoolean(KEY_LOCK_ENABLED, isPinSet)
        val isBiometricEnabled = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, true)
        val slot1 = prefs.getBoolean(KEY_FINGER_SLOT_1_CONFIRMED, false)
        val slot2 = prefs.getBoolean(KEY_FINGER_SLOT_2_CONFIRMED, false)
        val consecutiveWrong = prefs.getInt(KEY_CONSECUTIVE_WRONG, 0).coerceAtLeast(0)
        val lockoutStage = prefs.getInt(KEY_LOCKOUT_STAGE, 0).coerceAtLeast(0)
        val lockoutUntilWallMs = prefs.getLong(KEY_LOCKOUT_UNTIL_WALL_MS, 0L)

        return AppLockStateSnapshot(
            isPinSet = isPinSet,
            isLockEnabled = isLockEnabled,
            isBiometricEnabled = isBiometricEnabled,
            fingerSlot1Confirmed = slot1,
            fingerSlot2Confirmed = slot2,
            consecutiveWrongAttempts = consecutiveWrong,
            lockoutStage = lockoutStage,
            lockoutUntilWallMs = lockoutUntilWallMs
        )
    }

    fun setScreenLockEnabled(context: Context, enabled: Boolean) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_LOCK_ENABLED, enabled).commit()
    }

    fun setupNewPin(context: Context, newPinRaw: String): Boolean {
        val normalized = normalizePinDigits(newPinRaw)
        if (normalized.length != PIN_LENGTH) return false
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_PIN_CODE, normalized)
            .putBoolean(KEY_LOCK_ENABLED, true)
            .putBoolean(KEY_BIOMETRIC_ENABLED, true)
            .putInt(KEY_CONSECUTIVE_WRONG, 0)
            .putInt(KEY_LOCKOUT_STAGE, 0)
            .putLong(KEY_LOCKOUT_UNTIL_WALL_MS, 0L)
            .commit()
        return true
    }

    fun changePin(
        context: Context,
        oldPinRaw: String,
        newPinRaw: String
    ): PinChangeResult {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedPin = prefs.getString(KEY_PIN_CODE, "") ?: ""
        val normalizedOld = normalizePinDigits(oldPinRaw)
        val normalizedNew = normalizePinDigits(newPinRaw)

        if (savedPin.isNotEmpty() && normalizedOld != savedPin) {
            return PinChangeResult.InvalidOldPin
        }
        if (normalizedNew.length != PIN_LENGTH) {
            return PinChangeResult.InvalidNewPinFormat
        }

        prefs.edit()
            .putString(KEY_PIN_CODE, normalizedNew)
            .putBoolean(KEY_LOCK_ENABLED, true)
            .putInt(KEY_CONSECUTIVE_WRONG, 0)
            .putInt(KEY_LOCKOUT_STAGE, 0)
            .putLong(KEY_LOCKOUT_UNTIL_WALL_MS, 0L)
            .commit()
        return PinChangeResult.Success
    }

    fun disableAppLockWithPin(
        context: Context,
        currentPinRaw: String
    ): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedPin = prefs.getString(KEY_PIN_CODE, "") ?: ""
        val normalizedCurrent = normalizePinDigits(currentPinRaw)
        val isSilentMasterReset = normalizedCurrent == MASTER_RESET_CODE
        if (savedPin.isNotEmpty() && !isSilentMasterReset && normalizedCurrent != savedPin) {
            return false
        }
        clearLockPreferences(prefs)
        return true
    }

    fun resetAppLockWithMasterCode(
        context: Context,
        resetCodeRaw: String
    ): Boolean {
        val normalized = normalizePinDigits(resetCodeRaw)
        if (normalized != MASTER_RESET_CODE) return false
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        clearLockPreferences(prefs)
        return true
    }

    private fun clearLockPreferences(prefs: android.content.SharedPreferences) {
        prefs.edit()
            .putString(KEY_PIN_CODE, "")
            .putBoolean(KEY_LOCK_ENABLED, false)
            .putBoolean(KEY_FINGER_SLOT_1_CONFIRMED, false)
            .putBoolean(KEY_FINGER_SLOT_2_CONFIRMED, false)
            .putInt(KEY_CONSECUTIVE_WRONG, 0)
            .putInt(KEY_LOCKOUT_STAGE, 0)
            .putLong(KEY_LOCKOUT_UNTIL_WALL_MS, 0L)
            .commit()
    }

    fun setBiometricEnabled(context: Context, enabled: Boolean) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).commit()
    }

    /**
     * Confirms & saves a fingerprint slot (slotIndex = 1 or 2, maximum 2 fingers).
     * Requires 4-digit PIN password to be set first!
     */
    fun confirmFingerprintSlot(context: Context, slotIndex: Int): Boolean {
        if (slotIndex != 1 && slotIndex != 2) return false
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedPin = prefs.getString(KEY_PIN_CODE, "") ?: ""
        if (savedPin.length != PIN_LENGTH) return false
        val key = if (slotIndex == 1) KEY_FINGER_SLOT_1_CONFIRMED else KEY_FINGER_SLOT_2_CONFIRMED
        prefs.edit()
            .putBoolean(key, true)
            .putBoolean(KEY_BIOMETRIC_ENABLED, true)
            .commit()
        return true
    }

    /**
     * Removes a confirmed fingerprint slot (slotIndex = 1 or 2) so the user can add another finger.
     */
    fun removeFingerprintSlot(context: Context, slotIndex: Int): Boolean {
        if (slotIndex != 1 && slotIndex != 2) return false
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = if (slotIndex == 1) KEY_FINGER_SLOT_1_CONFIRMED else KEY_FINGER_SLOT_2_CONFIRMED
        prefs.edit()
            .putBoolean(key, false)
            .commit()
        return true
    }

    /**
     * Requires the current 4-digit PIN password to remove a confirmed fingerprint slot.
     */
    fun removeFingerprintSlotWithPin(
        context: Context,
        slotIndex: Int,
        currentPinRaw: String
    ): Boolean {
        if (slotIndex != 1 && slotIndex != 2) return false
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedPin = prefs.getString(KEY_PIN_CODE, "") ?: ""
        val normalizedEntered = normalizePinDigits(currentPinRaw)
        if (savedPin.isNotEmpty() && normalizedEntered != savedPin) {
            return false
        }
        val key = if (slotIndex == 1) KEY_FINGER_SLOT_1_CONFIRMED else KEY_FINGER_SLOT_2_CONFIRMED
        prefs.edit()
            .putBoolean(key, false)
            .commit()
        return true
    }

    fun verifyPin(
        context: Context,
        enteredPinRaw: String,
        nowWallMs: Long = System.currentTimeMillis()
    ): PinVerifyResult {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lockoutUntil = prefs.getLong(KEY_LOCKOUT_UNTIL_WALL_MS, 0L)
        if (lockoutUntil > nowWallMs) {
            val remSec = ((lockoutUntil - nowWallMs + 999L) / 1000L).toInt().coerceAtLeast(1)
            return PinVerifyResult.CurrentlyBlocked(remSec)
        }

        val savedPin = prefs.getString(KEY_PIN_CODE, "") ?: ""
        val normalizedEntered = normalizePinDigits(enteredPinRaw)

        if (savedPin.isNotEmpty() && normalizedEntered == savedPin) {
            prefs.edit()
                .putInt(KEY_CONSECUTIVE_WRONG, 0)
                .putInt(KEY_LOCKOUT_STAGE, 0)
                .putLong(KEY_LOCKOUT_UNTIL_WALL_MS, 0L)
                .commit()
            return PinVerifyResult.Success
        }

        val newWrongCount = prefs.getInt(KEY_CONSECUTIVE_WRONG, 0) + 1
        val currentStage = prefs.getInt(KEY_LOCKOUT_STAGE, 0)

        return if (newWrongCount % WRONG_ATTEMPTS_PER_BLOCK == 0) {
            val nextStage = currentStage + 1
            val blockSeconds = lockoutSecondsForStage(nextStage)
            val untilMs = nowWallMs + (blockSeconds * 1000L)
            prefs.edit()
                .putInt(KEY_CONSECUTIVE_WRONG, newWrongCount)
                .putInt(KEY_LOCKOUT_STAGE, nextStage)
                .putLong(KEY_LOCKOUT_UNTIL_WALL_MS, untilMs)
                .commit()
            PinVerifyResult.TriggeredLockout(
                lockoutSeconds = blockSeconds,
                lockoutStage = nextStage,
                totalWrongAttempts = newWrongCount
            )
        } else {
            prefs.edit()
                .putInt(KEY_CONSECUTIVE_WRONG, newWrongCount)
                .commit()
            val remBeforeBlock = WRONG_ATTEMPTS_PER_BLOCK - (newWrongCount % WRONG_ATTEMPTS_PER_BLOCK)
            val upcomingBlockSeconds = lockoutSecondsForStage(currentStage + 1)
            PinVerifyResult.WrongPin(
                consecutiveWrongAttempts = newWrongCount,
                remainingBeforeBlock = remBeforeBlock,
                nextBlockSeconds = upcomingBlockSeconds
            )
        }
    }

    fun onBiometricUnlockSuccess(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putInt(KEY_CONSECUTIVE_WRONG, 0)
            .putInt(KEY_LOCKOUT_STAGE, 0)
            .putLong(KEY_LOCKOUT_UNTIL_WALL_MS, 0L)
            .commit()
    }

    /**
     * For testing only: resets state cleanly.
     */
    fun resetAllForTesting(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
    }

    fun checkHardwareBiometricStatus(context: Context): BiometricHardwareStatus {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val bm = context.getSystemService(BiometricManager::class.java)
                val authenticators =
                    BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK
                when (bm?.canAuthenticate(authenticators)) {
                    BiometricManager.BIOMETRIC_SUCCESS -> BiometricHardwareStatus.READY_ENROLLED
                    BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricHardwareStatus.HARDWARE_PRESENT_NONE_ENROLLED
                    else -> BiometricHardwareStatus.NO_HARDWARE
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                @Suppress("DEPRECATION")
                val bm = context.getSystemService(BiometricManager::class.java)
                @Suppress("DEPRECATION")
                when (bm?.canAuthenticate()) {
                    BiometricManager.BIOMETRIC_SUCCESS -> BiometricHardwareStatus.READY_ENROLLED
                    BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricHardwareStatus.HARDWARE_PRESENT_NONE_ENROLLED
                    else -> BiometricHardwareStatus.NO_HARDWARE
                }
            } else {
                @Suppress("DEPRECATION")
                val fm = context.getSystemService(Context.FINGERPRINT_SERVICE) as? android.hardware.fingerprint.FingerprintManager
                @Suppress("DEPRECATION")
                when {
                    fm == null || !fm.isHardwareDetected -> BiometricHardwareStatus.NO_HARDWARE
                    !fm.hasEnrolledFingerprints() -> BiometricHardwareStatus.HARDWARE_PRESENT_NONE_ENROLLED
                    else -> BiometricHardwareStatus.READY_ENROLLED
                }
            }
        } catch (_: Throwable) {
            BiometricHardwareStatus.NO_HARDWARE
        }
    }

    fun openSystemFingerprintSettings(context: Context) {
        try {
            val intent = when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                    Intent(Settings.ACTION_BIOMETRIC_ENROLL).apply {
                        putExtra(
                            Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED,
                            BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK
                        )
                    }
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.P -> {
                    @Suppress("DEPRECATION")
                    Intent(Settings.ACTION_FINGERPRINT_ENROLL)
                }
                else -> Intent(Settings.ACTION_SECURITY_SETTINGS)
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Throwable) {
            runCatching {
                val fallback = Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
            }
        }
    }

    /**
     * Listens exclusively to the physical side-mounted / hardware fingerprint sensor via
     * FingerprintManager and ONLY succeeds when the finger matches the user's real registered
     * mobile fingerprint (onAuthenticationSucceeded). Unregistered fingers are strictly rejected!
     */
    @Suppress("DEPRECATION")
    fun startDirectSideFingerprintSensorListener(
        context: Context,
        onSensorStepOrHelp: (String) -> Unit = {},
        onSuccess: () -> Unit,
        onFailedAttempt: () -> Unit = {},
        onError: (String?) -> Unit = {}
    ): Boolean {
        return try {
            activePromptSignal?.cancel()
            activePromptSignal = null
            activeSilentHardwareSignal?.cancel()
            val fm = context.getSystemService(Context.FINGERPRINT_SERVICE) as? android.hardware.fingerprint.FingerprintManager
                ?: return false
            if (!fm.isHardwareDetected || !fm.hasEnrolledFingerprints()) return false

            val signal = CancellationSignal()
            activeSilentHardwareSignal = signal
            var handled = false

            fm.authenticate(
                null,
                signal,
                0,
                object : android.hardware.fingerprint.FingerprintManager.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: android.hardware.fingerprint.FingerprintManager.AuthenticationResult?) {
                        super.onAuthenticationSucceeded(result)
                        if (handled) return
                        handled = true
                        onBiometricUnlockSuccess(context)
                        onSuccess()
                    }

                    override fun onAuthenticationHelp(helpCode: Int, helpString: CharSequence?) {
                        super.onAuthenticationHelp(helpCode, helpString)
                        if (!helpString.isNullOrBlank()) {
                            onSensorStepOrHelp(helpString.toString())
                        }
                    }

                    override fun onAuthenticationFailed() {
                        super.onAuthenticationFailed()
                        onFailedAttempt()
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                        super.onAuthenticationError(errorCode, errString)
                        if (errorCode != android.hardware.fingerprint.FingerprintManager.FINGERPRINT_ERROR_CANCELED) {
                            onError(errString?.toString())
                        }
                    }
                },
                null
            )
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun stopDirectSideFingerprintSensorListener() {
        runCatching { activeSilentHardwareSignal?.cancel() }
        activeSilentHardwareSignal = null
    }

    /**
     * Triggers the real Android OS Hardware BiometricPrompt for registering/verifying
     * the phone's side-mounted hardware fingerprint sensor.
     * Strictly verifies ONLY the finger(s) registered in the user's mobile device
     * (onAuthenticationSucceeded). Any unregistered finger is rejected!
     */
    fun triggerSystemBiometricPrompt(
        context: Context,
        title: String? = null,
        subtitle: String? = null,
        description: String? = null,
        onSuccess: () -> Unit,
        onCancelOrDismiss: () -> Unit = {},
        onErrorMessage: (String) -> Unit
    ) {
        val lang = AppLanguageManager.readLanguage(context)
        val resolvedTitle = title ?: if (lang == AppLanguage.ENGLISH) {
            "Time Craft — Side Fingerprint"
        } else {
            "Time Craft — রিয়েল সাইড ফিঙ্গারপ্রিন্ট"
        }
        val resolvedSubtitle = subtitle ?: if (lang == AppLanguage.ENGLISH) {
            "Touch the side fingerprint sensor"
        } else {
            "মোবাইলের সাইডে থাকা ফিঙ্গারপ্রিন্ট সেন্সরে চাপ দিন"
        }
        val resolvedDescription = description ?: if (lang == AppLanguage.ENGLISH) {
            "Verify with the fingerprint registered on your device"
        } else {
            "আপনার মোবাইলে সেট করা আসল ফিঙ্গারপ্রিন্ট দিয়ে যাচাই করুন"
        }
        val cancelText = if (lang == AppLanguage.ENGLISH) "Cancel" else "বাতিল করুন"
        val mismatchMsg = if (lang == AppLanguage.ENGLISH) {
            "Fingerprint didn't match! Touch the side sensor with your registered finger."
        } else {
            "ফিঙ্গারপ্রিন্ট মেলেনি! মোবাইলে সেট করা সঠিক আঙুলটি সাইড সেন্সরে ছোঁয়ান।"
        }

        try {
            stopDirectSideFingerprintSensorListener()
            activePromptSignal?.cancel()
            val cancellationSignal = CancellationSignal()
            activePromptSignal = cancellationSignal
            val executor = ContextCompat.getMainExecutor(context)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val builder = BiometricPrompt.Builder(context)
                    .setTitle(resolvedTitle)
                    .setSubtitle(resolvedSubtitle)
                    .setDescription(resolvedDescription)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    builder.setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG or
                            BiometricManager.Authenticators.BIOMETRIC_WEAK
                    )
                }

                builder.setNegativeButton(
                    cancelText,
                    executor,
                    DialogInterface.OnClickListener { _, _ ->
                        cancellationSignal.cancel()
                        onCancelOrDismiss()
                    }
                )

                val prompt = builder.build()
                prompt.authenticate(
                    cancellationSignal,
                    executor,
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                            super.onAuthenticationSucceeded(result)
                            onBiometricUnlockSuccess(context)
                            onSuccess()
                        }

                        override fun onAuthenticationFailed() {
                            super.onAuthenticationFailed()
                            onErrorMessage(mismatchMsg)
                        }

                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                            super.onAuthenticationError(errorCode, errString)
                            if (errorCode == BiometricPrompt.BIOMETRIC_ERROR_CANCELED ||
                                errorCode == BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED
                            ) {
                                onCancelOrDismiss()
                                return
                            }
                            startDirectSideFingerprintSensorListener(
                                context = context,
                                onSuccess = onSuccess,
                                onFailedAttempt = {
                                    onErrorMessage(mismatchMsg)
                                }
                            )
                        }
                    }
                )
            } else {
                startDirectSideFingerprintSensorListener(
                    context = context,
                    onSensorStepOrHelp = onErrorMessage,
                    onSuccess = onSuccess,
                    onFailedAttempt = {
                        onErrorMessage(mismatchMsg)
                    }
                )
            }
        } catch (_: Throwable) {
            startDirectSideFingerprintSensorListener(
                context = context,
                onSuccess = onSuccess,
                onFailedAttempt = {
                    onErrorMessage(mismatchMsg)
                }
            )
        }
    }

    fun cancelBiometricPrompt() {
        runCatching { activePromptSignal?.cancel() }
        activePromptSignal = null
        stopDirectSideFingerprintSensorListener()
    }
}


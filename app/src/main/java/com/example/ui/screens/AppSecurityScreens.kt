package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.security.AppLockManager
import com.example.security.AppLockStateSnapshot
import com.example.security.BiometricHardwareStatus
import com.example.security.PinChangeResult
import com.example.security.PinVerifyResult
import com.example.ui.components.GoogleMaterialSwitch
import com.example.ui.components.M3ElevatedSurfaceCard
import com.example.ui.components.M3ExpressiveIconButton
import com.example.ui.components.M3ExpressiveMotion
import com.example.ui.components.M3ExpressiveSurfaceButton
import com.example.ui.components.M3OutlinedPillButton
import com.example.ui.components.M3PillBadge
import com.example.ui.components.M3PrimaryPillButton
import com.example.ui.components.M3TonalCard
import com.example.ui.components.M3TonalPillButton
import com.example.ui.components.rememberM3ExpressivePress
import com.example.ui.theme.M3Background
import com.example.ui.theme.M3Error
import com.example.ui.theme.M3ErrorContainer
import com.example.ui.theme.M3OnErrorContainer
import com.example.ui.theme.M3OnPrimary
import com.example.ui.theme.M3OnPrimaryContainer
import com.example.ui.theme.M3OnSurface
import com.example.ui.theme.M3OnSurfaceVariant
import com.example.ui.theme.M3OnTertiaryContainer
import com.example.ui.theme.M3OutlineVariant
import com.example.ui.theme.M3Primary
import com.example.ui.theme.M3PrimaryContainer
import com.example.ui.theme.M3PrimaryTint
import com.example.ui.theme.M3Surface
import com.example.ui.theme.M3SurfaceContainer
import com.example.ui.theme.M3SurfaceContainerHigh
import com.example.ui.theme.M3SurfaceContainerLow
import com.example.ui.theme.M3Tertiary
import com.example.ui.theme.M3TertiaryContainer
import com.example.util.AppLanguage
import com.example.util.AppThemeMode
import com.example.util.BengaliUtils
import com.example.util.LocalAppLanguage
import com.example.util.SoundAndHaptics

/**
 * Pure Google Pixel / Material Design 3 Full-Screen App Lock Overlay.
 * Minimal, clean header, 4 rounded PIN slots (or 5-digit Master Reset mode),
 * direct hardware Fingerprint sensor with crisp blue animation (no dark OS bottom modal),
 * and a borderless Google Pixel pill keypad.
 */
@Composable
fun AppLockScreenOverlay(
    snapshot: AppLockStateSnapshot,
    currentTimeMillis: Long,
    onVerifyPin: (String) -> PinVerifyResult,
    onBiometricUnlockSuccess: () -> Unit,
    onResetPinLock: (String) -> Boolean = { false }
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isEn = lang == AppLanguage.ENGLISH
    val lockScope = rememberCoroutineScope()

    var enteredPin by remember { mutableStateOf("") }
    var isLockResetMode by remember { mutableStateOf(false) }
    var resetPinInput by remember { mutableStateOf("") }
    var isVerifyingPin by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isErrorStatus by remember { mutableStateOf(false) }
    val pinShakeOffset = remember { Animatable(0f) }

    var isFingerprintPromptOpen by remember { mutableStateOf(false) }

    suspend fun triggerPinErrorShake() {
        SoundAndHaptics.performErrorShakeHaptic(context)
        pinShakeOffset.snapTo(0f)
        val targets = listOf(18f, -16f, 12f, -8f, 4f, 0f)
        targets.forEach { target ->
            pinShakeOffset.animateTo(
                targetValue = target,
                animationSpec = tween(durationMillis = 42)
            )
        }
    }

    val lockoutRemainingSec = remember(snapshot, currentTimeMillis) {
        snapshot.computeRemainingLockoutSeconds(currentTimeMillis)
    }
    val isCurrentlyBlocked = lockoutRemainingSec > 0

    DisposableEffect(Unit) {
        onDispose {
            AppLockManager.cancelBiometricPrompt()
        }
    }

    BackHandler(enabled = isLockResetMode && !isVerifyingPin) {
        isLockResetMode = false
        resetPinInput = ""
        statusMessage = null
        isErrorStatus = false
    }

    fun closeSideFingerprintScanner(clearStatus: Boolean = true) {
        isFingerprintPromptOpen = false
        if (clearStatus) {
            statusMessage = null
            isErrorStatus = false
        }
        AppLockManager.cancelBiometricPrompt()
    }

    fun activateSideFingerprintScanner() {
        SoundAndHaptics.performMechanicalClick(context)

        if (isFingerprintPromptOpen) {
            closeSideFingerprintScanner()
            return
        }

        if (isCurrentlyBlocked) {
            isErrorStatus = true
            val waitText = AppLockManager.formatDuration(lockoutRemainingSec, lang)
            statusMessage = if (isEn) "Wait $waitText" else "$waitText অপেক্ষা করুন"
            return
        }

        if (!snapshot.hasAnyConfirmedFingerprint || !snapshot.isBiometricEnabled) {
            isErrorStatus = false
            statusMessage = if (isEn) "Enter 4-digit PIN" else "৪ সংখ্যার পিন দিন"
            return
        }

        isFingerprintPromptOpen = true
        isErrorStatus = false
        statusMessage = null

        AppLockManager.startDirectSideFingerprintSensorListener(
            context = context,
            onSensorStepOrHelp = { helpMsg ->
                if (helpMsg.isNotBlank()) {
                    statusMessage = helpMsg
                    isErrorStatus = false
                }
            },
            onSuccess = {
                isFingerprintPromptOpen = false
                SoundAndHaptics.playSuccessChime(context)
                onBiometricUnlockSuccess()
            },
            onFailedAttempt = {
                statusMessage = if (isEn) "Fingerprint not recognized" else "ফিঙ্গারপ্রিন্ট মেলেনি"
                isErrorStatus = true
                lockScope.launch { triggerPinErrorShake() }
            },
            onError = { errMsg ->
                if (!errMsg.isNullOrBlank()) {
                    statusMessage = errMsg
                    isErrorStatus = true
                }
            }
        )
    }

    fun handleDigitPress(digit: Char) {
        if (isVerifyingPin) return
        if (isLockResetMode) {
            if (resetPinInput.length >= AppLockManager.RESET_CODE_LENGTH) return
            SoundAndHaptics.performMechanicalClick(context)
            statusMessage = null
            isErrorStatus = false
            val nextResetCode = resetPinInput + digit
            resetPinInput = nextResetCode
            if (nextResetCode.length == AppLockManager.RESET_CODE_LENGTH) {
                isVerifyingPin = true
                lockScope.launch {
                    delay(220L)
                    val ok = onResetPinLock(nextResetCode)
                    if (ok) {
                        AppLockManager.cancelBiometricPrompt()
                        isFingerprintPromptOpen = false
                        SoundAndHaptics.playSuccessChime(context)
                        resetPinInput = ""
                        enteredPin = ""
                        statusMessage = null
                        isErrorStatus = false
                        isLockResetMode = false
                    } else {
                        resetPinInput = ""
                        isErrorStatus = true
                        statusMessage = if (isEn) "Wrong reset code" else "ভুল রিসেট কোড!"
                        triggerPinErrorShake()
                    }
                    isVerifyingPin = false
                }
            }
            return
        }

        if (isCurrentlyBlocked) return
        if (enteredPin.length >= AppLockManager.PIN_LENGTH) return
        SoundAndHaptics.performMechanicalClick(context)
        val nextPin = enteredPin + digit
        enteredPin = nextPin
        if (nextPin.length == AppLockManager.PIN_LENGTH) {
            isVerifyingPin = true
            lockScope.launch {
                // Keep the 4th typed digit clearly visible in the 4th PIN box before verifying/unlocking
                delay(240L)
                when (val res = onVerifyPin(nextPin)) {
                    is PinVerifyResult.Success -> {
                        AppLockManager.cancelBiometricPrompt()
                        isFingerprintPromptOpen = false
                        SoundAndHaptics.playSuccessChime(context)
                        enteredPin = ""
                        statusMessage = null
                    }
                    is PinVerifyResult.WrongPin -> {
                        enteredPin = ""
                        val remTries = BengaliUtils.formatNumber(res.remainingBeforeBlock, lang)
                        statusMessage = if (isEn) {
                            "Wrong PIN • $remTries tries left"
                        } else {
                            "ভুল পিন • আর $remTries বার সুযোগ আছে"
                        }
                        isErrorStatus = true
                        triggerPinErrorShake()
                    }
                    is PinVerifyResult.TriggeredLockout -> {
                        AppLockManager.cancelBiometricPrompt()
                        isFingerprintPromptOpen = false
                        enteredPin = ""
                        val blockLabel = AppLockManager.formatDuration(res.lockoutSeconds, lang)
                        statusMessage = if (isEn) {
                            "Locked for $blockLabel"
                        } else {
                            "$blockLabel এর জন্য লক হয়েছে"
                        }
                        isErrorStatus = true
                        triggerPinErrorShake()
                    }
                    is PinVerifyResult.CurrentlyBlocked -> {
                        enteredPin = ""
                        val waitLabel = AppLockManager.formatDuration(res.remainingSeconds, lang)
                        statusMessage = if (isEn) {
                            "Wait $waitLabel"
                        } else {
                            "$waitLabel অপেক্ষা করুন"
                        }
                        isErrorStatus = true
                        triggerPinErrorShake()
                    }
                }
                isVerifyingPin = false
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(M3Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("app_lock_screen_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Clean Google Pixel Lock Header & PIN / 5-Digit Reset Slots
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = when {
                        isLockResetMode -> M3PrimaryTint
                        isCurrentlyBlocked -> M3ErrorContainer
                        else -> M3PrimaryTint
                    },
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isLockResetMode) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                            contentDescription = if (isLockResetMode) {
                                if (isEn) "Reset lock" else "রিসেট"
                            } else {
                                if (isEn) "Lock" else "লক"
                            },
                            tint = if (!isLockResetMode && isCurrentlyBlocked) M3Error else M3Primary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Text(
                    text = if (isLockResetMode) {
                        if (isEn) "Enter reset code" else "রিসেট কোড দিন"
                    } else {
                        if (isEn) "Enter PIN" else "পিন দিন"
                    },
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = M3OnSurface
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("lock_screen_title")
                )

                AnimatedContent(
                    targetState = isLockResetMode,
                    transitionSpec = {
                        (fadeIn(tween(200)) + scaleIn(initialScale = 0.94f, animationSpec = tween(220)))
                            .togetherWith(fadeOut(tween(150)) + scaleOut(targetScale = 0.95f))
                    },
                    label = "lockPinSlotsModeTransition"
                ) { resetMode ->
                    if (resetMode) {
                        // 5 Rounded Material 3 Reset Slots (always distinct from 4-digit user PIN)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .widthIn(max = 316.dp)
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .graphicsLayer {
                                    translationX = pinShakeOffset.value * density
                                }
                                .testTag("lock_reset_pin_row")
                        ) {
                            for (i in 0 until AppLockManager.RESET_CODE_LENGTH) {
                                val ch = resetPinInput.getOrNull(i)
                                val isFilled = ch != null
                                val slotScale by animateFloatAsState(
                                    targetValue = if (isFilled) 1.06f else 1.0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.44f,
                                        stiffness = 520f
                                    ),
                                    label = "resetSlotScale_$i"
                                )
                                val slotBg by animateColorAsState(
                                    targetValue = if (isFilled) M3PrimaryContainer else M3SurfaceContainerLow,
                                    animationSpec = tween(140),
                                    label = "resetSlotBg_$i"
                                )
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = slotBg,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .graphicsLayer {
                                            scaleX = slotScale
                                            scaleY = slotScale
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        AnimatedContent(
                                            targetState = ch,
                                            transitionSpec = {
                                                (scaleIn(
                                                    initialScale = 0.55f,
                                                    animationSpec = spring(dampingRatio = 0.45f, stiffness = 600f)
                                                ) + fadeIn(tween(110))).togetherWith(fadeOut(tween(90)))
                                            },
                                            label = "resetSlotDigitPop_$i"
                                        ) { typedChar ->
                                            if (typedChar != null) {
                                                Text(
                                                    text = BengaliUtils.formatDigits(typedChar.toString(), lang),
                                                    style = MaterialTheme.typography.headlineSmall.copy(
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = M3OnPrimaryContainer,
                                                        fontSize = 22.sp
                                                    )
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .size(9.dp)
                                                        .clip(CircleShape)
                                                        .background(M3OnSurfaceVariant.copy(alpha = 0.35f))
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // 4 Rounded Material 3 PIN Slots (Shows digits only while typing)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .graphicsLayer {
                                    translationX = pinShakeOffset.value * density
                                }
                                .testTag("lock_pin_dots_row")
                        ) {
                            for (i in 0 until AppLockManager.PIN_LENGTH) {
                                val ch = enteredPin.getOrNull(i)
                                val isFilled = ch != null
                                val slotScale by animateFloatAsState(
                                    targetValue = if (isFilled) 1.06f else 1.0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.44f,
                                        stiffness = 520f
                                    ),
                                    label = "pinSlotScale_$i"
                                )
                                val slotBg by animateColorAsState(
                                    targetValue = when {
                                        isCurrentlyBlocked -> M3ErrorContainer
                                        isFilled -> M3PrimaryContainer
                                        else -> M3SurfaceContainerLow
                                    },
                                    animationSpec = tween(140),
                                    label = "pinSlotBg_$i"
                                )
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = slotBg,
                                    modifier = Modifier
                                        .size(width = 58.dp, height = 58.dp)
                                        .graphicsLayer {
                                            scaleX = slotScale
                                            scaleY = slotScale
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        AnimatedContent(
                                            targetState = ch,
                                            transitionSpec = {
                                                (scaleIn(
                                                    initialScale = 0.55f,
                                                    animationSpec = spring(dampingRatio = 0.45f, stiffness = 600f)
                                                ) + fadeIn(tween(110))).togetherWith(fadeOut(tween(90)))
                                            },
                                            label = "pinSlotDigitPop_$i"
                                        ) { typedChar ->
                                            if (typedChar != null) {
                                                Text(
                                                    text = BengaliUtils.formatDigits(typedChar.toString(), lang),
                                                    style = MaterialTheme.typography.headlineSmall.copy(
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (isCurrentlyBlocked) M3OnErrorContainer else M3OnPrimaryContainer,
                                                        fontSize = 24.sp
                                                    )
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .size(10.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isCurrentlyBlocked) M3Error.copy(alpha = 0.5f)
                                                            else M3OnSurfaceVariant.copy(alpha = 0.35f)
                                                        )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Progressive Lockout Timer Banner or Concise Status Pill
                if (!isLockResetMode && isCurrentlyBlocked) {
                    M3TonalCard(
                        containerColor = M3ErrorContainer,
                        cornerRadius = 20.dp,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pin_lockout_banner")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            val clockStr = AppLockManager.formatCountdownClock(lockoutRemainingSec, lang)
                            Text(
                                text = if (isEn) {
                                    "Try again in $clockStr"
                                } else {
                                    "আবার চেষ্টা করুন: $clockStr"
                                },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = M3Error,
                                    fontFeatureSettings = "tnum"
                                ),
                                modifier = Modifier.testTag("pin_lockout_countdown_text")
                            )
                        }
                    }
                } else {
                    AnimatedVisibility(
                        visible = statusMessage != null,
                        enter = expandVertically(spring(dampingRatio = 0.65f, stiffness = 500f)) +
                            fadeIn(tween(150)) +
                            scaleIn(initialScale = 0.90f, animationSpec = spring(dampingRatio = 0.55f, stiffness = 550f)),
                        exit = shrinkVertically(tween(140)) + fadeOut(tween(120))
                    ) {
                        if (statusMessage != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isErrorStatus) M3ErrorContainer else M3PrimaryTint,
                                modifier = Modifier.testTag("lock_status_message_box")
                            ) {
                                Text(
                                    text = statusMessage!!,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Medium,
                                        color = if (isErrorStatus) M3OnErrorContainer else M3OnPrimaryContainer
                                    ),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Compact Fingerprint Icon Trigger with Fresh Blue Halo Animation (No Dark Bottom Sheet)
            AnimatedVisibility(
                visible = !isLockResetMode && snapshot.isBiometricEnabled && snapshot.hasAnyConfirmedFingerprint,
                enter = expandVertically(tween(200)) + fadeIn(tween(150)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(120))
            ) {
                FingerprintIconTriggerAndScannerSection(
                    isBlocked = isCurrentlyBlocked,
                    isScannerOpen = isFingerprintPromptOpen,
                    onActivateScanner = { activateSideFingerprintScanner() }
                )
            }

            // 3. Clean Google Pixel Pill Numeric Keypad
            CustomInAppMaterialPinKeypad(
                enabled = (!isCurrentlyBlocked || isLockResetMode) && !isVerifyingPin,
                onDigitClick = { digit -> handleDigitPress(digit) },
                onBackspaceClick = {
                    if (!isVerifyingPin) {
                        if (isLockResetMode && resetPinInput.isNotEmpty()) {
                            SoundAndHaptics.performMechanicalClick(context)
                            resetPinInput = resetPinInput.dropLast(1)
                        } else if (!isLockResetMode && enteredPin.isNotEmpty()) {
                            SoundAndHaptics.performMechanicalClick(context)
                            enteredPin = enteredPin.dropLast(1)
                        }
                    }
                },
                onClearClick = {
                    if (!isVerifyingPin) {
                        if (isLockResetMode && resetPinInput.isNotEmpty()) {
                            SoundAndHaptics.performMechanicalClick(context)
                            resetPinInput = ""
                        } else if (!isLockResetMode && enteredPin.isNotEmpty()) {
                            SoundAndHaptics.performMechanicalClick(context)
                            enteredPin = ""
                        }
                    }
                },
                keyTagPrefix = "lock_pin_key"
            )

            // 4. Compact Lock Screen Reset / Back to PIN Option
            if (!isLockResetMode) {
                M3ExpressiveSurfaceButton(
                    onClick = {
                        closeSideFingerprintScanner(clearStatus = true)
                        enteredPin = ""
                        resetPinInput = ""
                        isLockResetMode = true
                    },
                    restingCorner = 50.dp,
                    pressedCorner = 16.dp,
                    pressedScale = 0.90f,
                    containerColor = M3SurfaceContainerLow,
                    pressedContainerColor = M3PrimaryContainer,
                    contentColor = M3OnSurfaceVariant,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("lock_screen_reset_toggle_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = M3Primary,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = if (isEn) "Reset" else "রিসেট",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Medium,
                                color = M3OnSurfaceVariant
                            )
                        )
                    }
                }
            } else {
                M3ExpressiveSurfaceButton(
                    onClick = {
                        resetPinInput = ""
                        statusMessage = null
                        isErrorStatus = false
                        isLockResetMode = false
                    },
                    restingCorner = 50.dp,
                    pressedCorner = 16.dp,
                    pressedScale = 0.90f,
                    containerColor = M3SurfaceContainerLow,
                    pressedContainerColor = M3PrimaryContainer,
                    contentColor = M3OnSurfaceVariant,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("lock_screen_reset_back_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            tint = M3OnSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = if (isEn) "Back to PIN" else "পিনে ফিরে যান",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Medium,
                                color = M3OnSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FingerprintIconTriggerAndScannerSection(
    isBlocked: Boolean,
    isScannerOpen: Boolean,
    onActivateScanner: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val isEn = lang == AppLanguage.ENGLISH
    val scanBlue = Color(0xFF1A73E8)

    val infiniteTransition = rememberInfiniteTransition(label = "visual_fp_blue_anim")
    val laserYFraction by infiniteTransition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.78f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_line_y"
    )
    val ripplePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blue_ring_ripple"
    )
    val ringSweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blue_arc_sweep"
    )

    val activeRipplePhase2 = (ripplePhase + 0.5f) % 1f

    Box(
        modifier = Modifier.size(84.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isScannerOpen && !isBlocked) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("fingerprint_blue_scanner_active")
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val baseRadius = size.minDimension * 0.37f
                val maxExpand = size.minDimension * 0.13f

                val radius1 = baseRadius + (maxExpand * ripplePhase)
                val alpha1 = (1f - ripplePhase) * 0.55f
                drawCircle(
                    color = scanBlue.copy(alpha = alpha1),
                    radius = radius1,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )

                val radius2 = baseRadius + (maxExpand * activeRipplePhase2)
                val alpha2 = (1f - activeRipplePhase2) * 0.40f
                drawCircle(
                    color = scanBlue.copy(alpha = alpha2),
                    radius = radius2,
                    center = center,
                    style = Stroke(width = 1.6.dp.toPx())
                )

                val arcSize = baseRadius * 2.15f
                drawArc(
                    color = scanBlue.copy(alpha = 0.88f),
                    startAngle = ringSweepAngle,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(center.x - arcSize / 2f, center.y - arcSize / 2f),
                    size = androidx.compose.ui.geometry.Size(arcSize, arcSize),
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        val fpPressState = rememberM3ExpressivePress(
            enabled = !isBlocked,
            pressedScale = 0.86f,
            restingCorner = 31.dp,
            pressedCorner = 18.dp
        )

        Surface(
            shape = RoundedCornerShape(fpPressState.cornerRadius),
            color = when {
                isBlocked -> M3SurfaceContainer
                isScannerOpen -> scanBlue.copy(alpha = 0.14f)
                fpPressState.isPressedOrDipping -> M3PrimaryContainer
                else -> M3SurfaceContainerLow
            },
            border = if (isScannerOpen && !isBlocked) {
                BorderStroke(1.4.dp, scanBlue.copy(alpha = 0.45f))
            } else null,
            modifier = Modifier
                .size(62.dp)
                .graphicsLayer {
                    scaleX = fpPressState.scale
                    scaleY = fpPressState.scale
                }
                .clip(RoundedCornerShape(fpPressState.cornerRadius))
                .clickable(
                    interactionSource = fpPressState.interactionSource,
                    indication = null,
                    enabled = !isBlocked,
                    role = Role.Button
                ) {
                    onActivateScanner()
                }
                .testTag("fingerprint_unlock_sensor")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Fingerprint,
                    contentDescription = if (isEn) "Fingerprint" else "ফিঙ্গারপ্রিন্ট",
                    tint = when {
                        isBlocked -> M3OnSurfaceVariant
                        isScannerOpen -> scanBlue
                        else -> M3Primary
                    },
                    modifier = Modifier.size(32.dp)
                )

                if (isScannerOpen && !isBlocked) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val y = size.height * laserYFraction
                        drawLine(
                            color = scanBlue.copy(alpha = 0.90f),
                            start = Offset(size.width * 0.22f, y),
                            end = Offset(size.width * 0.78f, y),
                            strokeWidth = 2.2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}

/**
 * Pure Google Material 3 Expressive Pill-Shaped In-App Numeric Keypad (0-9, Clear, Backspace).
 * Resting appearance is 100% clean and borderless; pressing any key morphs corners (50.dp -> 16.dp)
 * and rebounds with a Google Pixel spring bounce.
 */
@Composable
private fun CustomInAppMaterialPinKeypad(
    enabled: Boolean,
    onDigitClick: (Char) -> Unit,
    onBackspaceClick: () -> Unit,
    onClearClick: () -> Unit,
    keyTagPrefix: String = "lock_pin_key"
) {
    val lang = LocalAppLanguage.current
    val isEn = lang == AppLanguage.ENGLISH

    val rows = listOf(
        listOf('1', '2', '3'),
        listOf('4', '5', '6'),
        listOf('7', '8', '9')
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("${keyTagPrefix}_container"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { engDigit ->
                    val label = BengaliUtils.formatDigits(engDigit.toString(), lang)
                    val pressState = rememberM3ExpressivePress(
                        enabled = enabled,
                        pressedScale = 0.88f,
                        restingCorner = 50.dp,
                        pressedCorner = 16.dp
                    )
                    val keyBg by animateColorAsState(
                        targetValue = when {
                            !enabled -> M3SurfaceContainer
                            pressState.isPressedOrDipping -> M3PrimaryContainer
                            else -> M3SurfaceContainerLow
                        },
                        animationSpec = tween(100),
                        label = "pinKeyBg_$engDigit"
                    )
                    Surface(
                        onClick = { onDigitClick(engDigit) },
                        interactionSource = pressState.interactionSource,
                        enabled = enabled,
                        shape = RoundedCornerShape(pressState.cornerRadius),
                        color = keyBg,
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .graphicsLayer {
                                scaleX = pressState.scale
                                scaleY = pressState.scale
                            }
                            .testTag("${keyTagPrefix}_$engDigit")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    color = if (enabled) M3OnSurface else M3OnSurfaceVariant,
                                    fontSize = 23.sp
                                )
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val clearPressState = rememberM3ExpressivePress(
                enabled = enabled,
                pressedScale = 0.88f,
                restingCorner = 50.dp,
                pressedCorner = 16.dp
            )
            val clearBg by animateColorAsState(
                targetValue = if (clearPressState.isPressedOrDipping && enabled) M3PrimaryContainer else M3SurfaceContainer,
                animationSpec = tween(100),
                label = "pinKeyClearBg"
            )
            Surface(
                onClick = onClearClick,
                interactionSource = clearPressState.interactionSource,
                enabled = enabled,
                shape = RoundedCornerShape(clearPressState.cornerRadius),
                color = clearBg,
                modifier = Modifier
                    .weight(1f)
                    .height(58.dp)
                    .graphicsLayer {
                        scaleX = clearPressState.scale
                        scaleY = clearPressState.scale
                    }
                    .testTag("${keyTagPrefix}_clear")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (isEn) "Clear" else "মুছুন",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = M3OnSurfaceVariant
                        )
                    )
                }
            }

            val zeroPressState = rememberM3ExpressivePress(
                enabled = enabled,
                pressedScale = 0.88f,
                restingCorner = 50.dp,
                pressedCorner = 16.dp
            )
            val zeroBg by animateColorAsState(
                targetValue = when {
                    !enabled -> M3SurfaceContainer
                    zeroPressState.isPressedOrDipping -> M3PrimaryContainer
                    else -> M3SurfaceContainerLow
                },
                animationSpec = tween(100),
                label = "pinKeyBg_0"
            )
            Surface(
                onClick = { onDigitClick('0') },
                interactionSource = zeroPressState.interactionSource,
                enabled = enabled,
                shape = RoundedCornerShape(zeroPressState.cornerRadius),
                color = zeroBg,
                modifier = Modifier
                    .weight(1f)
                    .height(58.dp)
                    .graphicsLayer {
                        scaleX = zeroPressState.scale
                        scaleY = zeroPressState.scale
                    }
                    .testTag("${keyTagPrefix}_0")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = BengaliUtils.formatDigits("0", lang),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Medium,
                            color = if (enabled) M3OnSurface else M3OnSurfaceVariant,
                            fontSize = 23.sp
                        )
                    )
                }
            }

            val backspacePressState = rememberM3ExpressivePress(
                enabled = enabled,
                pressedScale = 0.88f,
                restingCorner = 50.dp,
                pressedCorner = 16.dp
            )
            val backspaceBg by animateColorAsState(
                targetValue = if (backspacePressState.isPressedOrDipping && enabled) {
                    M3Primary.copy(alpha = 0.25f)
                } else {
                    M3PrimaryContainer
                },
                animationSpec = tween(100),
                label = "pinKeyBackspaceBg"
            )
            Surface(
                onClick = onBackspaceClick,
                interactionSource = backspacePressState.interactionSource,
                enabled = enabled,
                shape = RoundedCornerShape(backspacePressState.cornerRadius),
                color = backspaceBg,
                modifier = Modifier
                    .weight(1f)
                    .height(58.dp)
                    .graphicsLayer {
                        scaleX = backspacePressState.scale
                        scaleY = backspacePressState.scale
                    }
                    .testTag("${keyTagPrefix}_backspace")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = if (isEn) "Backspace" else "এক ঘর মুছুন",
                        tint = M3OnPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

private enum class PinSettingsTargetField {
    OLD_PIN,
    NEW_PIN
}

/**
 * Pure Google Material 3 Settings & Security Screen.
 * Clean, concise Google Pixel Settings cards without redundant badges or wordy paragraphs.
 */
@Composable
fun SecuritySettingsScreen(
    snapshot: AppLockStateSnapshot,
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    selectedThemeMode: AppThemeMode = AppThemeMode.LIGHT,
    onSelectThemeMode: (AppThemeMode) -> Unit = {},
    isButtonClickSoundEnabled: Boolean = true,
    onToggleButtonClickSound: () -> Unit = {},
    isClockTickSoundEnabled: Boolean = true,
    onToggleClockTickSound: () -> Unit = {},
    selectedTimerSoundId: String = SoundAndHaptics.TIMER_SOUND_SYSTEM_DEFAULT,
    onSelectTimerSound: (String) -> Unit = {},
    timerSoundDurationSeconds: Int = SoundAndHaptics.DEFAULT_TIMER_SOUND_DURATION_SEC,
    onUpdateTimerSoundDuration: (Int) -> Unit = {},
    onSetupNewPin: (String) -> Boolean,
    onChangePin: (oldPin: String, newPin: String) -> PinChangeResult,
    onDisablePinLock: (currentPin: String) -> Boolean,
    onSetScreenLockEnabled: (Boolean) -> Unit = {},
    onSetBiometricEnabled: (Boolean) -> Unit,
    onConfirmFingerprintSlot: (Int) -> Unit,
    onRemoveFingerprintSlot: (slotIndex: Int, pin: String) -> Boolean,
    onLockAppNow: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isEn = selectedLanguage == AppLanguage.ENGLISH
    val settingsScope = rememberCoroutineScope()

    var isScreenLockMasterOpen by remember(snapshot.isLockEnabled, snapshot.isPinSet) {
        mutableStateOf(if (snapshot.isPinSet) snapshot.isLockEnabled else true)
    }

    var isPinSectionExpanded by remember { mutableStateOf(false) }
    var isResetModeActive by remember { mutableStateOf(false) }
    var isTimerSoundExpanded by remember { mutableStateOf(false) }
    var previewingTimerSoundId by remember { mutableStateOf<String?>(null) }

    var oldPinInput by remember { mutableStateOf("") }
    var newPinInput by remember { mutableStateOf("") }
    var resetCodeInput by remember { mutableStateOf("") }
    var isProcessingResetCode by remember { mutableStateOf(false) }
    var pinInlineError by remember { mutableStateOf<String?>(null) }
    var pinInlineErrorTarget by remember { mutableStateOf<PinSettingsTargetField?>(null) }
    var activeField by remember(snapshot.isPinSet) {
        mutableStateOf(
            if (snapshot.isPinSet) PinSettingsTargetField.OLD_PIN else PinSettingsTargetField.NEW_PIN
        )
    }

    var enrollingSlotIndex by remember { mutableIntStateOf(0) }
    var enrollingScanProgress by remember { mutableFloatStateOf(0f) }
    val animatedScanProgress by animateFloatAsState(
        targetValue = enrollingScanProgress,
        animationSpec = tween(durationMillis = 300),
        label = "fp_enroll_progress"
    )

    var pendingRemoveFingerSlot by remember { mutableIntStateOf(0) }
    var removeFingerPinInput by remember { mutableStateOf("") }
    var removeFingerPinError by remember { mutableStateOf<String?>(null) }
    var isProcessingRemoveFinger by remember { mutableStateOf(false) }

    var feedbackBanner by remember { mutableStateOf<String?>(null) }
    var isFeedbackError by remember { mutableStateOf(false) }

    val hwStatus = remember(snapshot, enrollingSlotIndex) {
        AppLockManager.checkHardwareBiometricStatus(context)
    }

    DisposableEffect(Unit) {
        onDispose {
            AppLockManager.cancelBiometricPrompt()
            SoundAndHaptics.stopAllPlayback(forceStopAlarm = false)
        }
    }

    fun startEnrollingFingerSlot(slotIndex: Int) {
        SoundAndHaptics.performMechanicalClick(context)
        if (!snapshot.isPinSet) {
            isFeedbackError = true
            feedbackBanner = if (isEn) {
                "Set a 4-digit PIN first"
            } else {
                "আগে ৪ সংখ্যার পিন সেট করুন"
            }
            isPinSectionExpanded = true
            activeField = PinSettingsTargetField.NEW_PIN
            return
        }
        if (hwStatus == BiometricHardwareStatus.HARDWARE_PRESENT_NONE_ENROLLED) {
            AppLockManager.openSystemFingerprintSettings(context)
            isFeedbackError = false
            feedbackBanner = if (isEn) {
                "Add a fingerprint in phone settings first"
            } else {
                "ফোনের সেটিংস থেকে ফিঙ্গারপ্রিন্ট যুক্ত করুন"
            }
            return
        }
        enrollingSlotIndex = slotIndex
        enrollingScanProgress = 0.45f
        val slotNumStr = BengaliUtils.formatNumber(slotIndex, selectedLanguage)
        isFeedbackError = false
        feedbackBanner = null

        AppLockManager.startDirectSideFingerprintSensorListener(
            context = context,
            onSensorStepOrHelp = { helpMsg ->
                if (helpMsg.isNotBlank()) {
                    isFeedbackError = false
                    feedbackBanner = helpMsg
                }
            },
            onSuccess = {
                enrollingScanProgress = 1f
                SoundAndHaptics.playSuccessChime(context)
                onConfirmFingerprintSlot(slotIndex)
                enrollingSlotIndex = 0
                enrollingScanProgress = 0f
                isFeedbackError = false
                feedbackBanner = if (isEn) {
                    "Finger $slotNumStr added"
                } else {
                    "✓ আঙুল $slotNumStr যুক্ত হয়েছে"
                }
            },
            onFailedAttempt = {
                SoundAndHaptics.performMechanicalClick(context)
                isFeedbackError = true
                feedbackBanner = if (isEn) {
                    "Fingerprint not recognized"
                } else {
                    "ফিঙ্গারপ্রিন্ট মেলেনি"
                }
            },
            onError = { errMsg ->
                if (!errMsg.isNullOrBlank()) {
                    isFeedbackError = true
                    feedbackBanner = errMsg
                }
            }
        )
    }

    fun handleCustomKeypadDigit(digit: Char) {
        SoundAndHaptics.performMechanicalClick(context)
        pinInlineError = null
        pinInlineErrorTarget = null
        if (snapshot.isPinSet && isResetModeActive) {
            if (isProcessingResetCode) return
            if (resetCodeInput.length < AppLockManager.RESET_CODE_LENGTH) {
                val updatedResetCode = resetCodeInput + digit
                resetCodeInput = updatedResetCode
                if (updatedResetCode.length == AppLockManager.RESET_CODE_LENGTH) {
                    isProcessingResetCode = true
                    settingsScope.launch {
                        delay(220L)
                        val ok = onDisablePinLock(updatedResetCode)
                        if (ok) {
                            SoundAndHaptics.playSuccessChime(context)
                            resetCodeInput = ""
                            oldPinInput = ""
                            newPinInput = ""
                            pinInlineError = null
                            pinInlineErrorTarget = null
                            isResetModeActive = false
                            isPinSectionExpanded = false
                            enrollingSlotIndex = 0
                            isFeedbackError = false
                            feedbackBanner = if (isEn) {
                                "PIN lock reset"
                            } else {
                                "পিন লক রিসেট করা হয়েছে"
                            }
                        } else {
                            resetCodeInput = ""
                            val errMsg = if (isEn) {
                                "Wrong code entered"
                            } else {
                                "ভুল কোড দিয়েছো!"
                            }
                            pinInlineError = errMsg
                            isFeedbackError = true
                            feedbackBanner = errMsg
                        }
                        isProcessingResetCode = false
                    }
                }
            }
            return
        }

        if (!snapshot.isPinSet) {
            if (newPinInput.length < AppLockManager.PIN_LENGTH) {
                newPinInput += digit
            }
        } else {
            when (activeField) {
                PinSettingsTargetField.OLD_PIN -> {
                    if (oldPinInput.length < AppLockManager.PIN_LENGTH) {
                        oldPinInput += digit
                        if (oldPinInput.length == AppLockManager.PIN_LENGTH &&
                            newPinInput.length < AppLockManager.PIN_LENGTH
                        ) {
                            activeField = PinSettingsTargetField.NEW_PIN
                        }
                    }
                }
                PinSettingsTargetField.NEW_PIN -> {
                    if (newPinInput.length < AppLockManager.PIN_LENGTH) {
                        newPinInput += digit
                    }
                }
            }
        }
    }

    fun handleCustomKeypadBackspace() {
        SoundAndHaptics.performMechanicalClick(context)
        pinInlineError = null
        pinInlineErrorTarget = null
        if (snapshot.isPinSet && isResetModeActive) {
            if (!isProcessingResetCode && resetCodeInput.isNotEmpty()) {
                resetCodeInput = resetCodeInput.dropLast(1)
            }
            return
        }
        if (!snapshot.isPinSet) {
            if (newPinInput.isNotEmpty()) {
                newPinInput = newPinInput.dropLast(1)
            }
        } else {
            when (activeField) {
                PinSettingsTargetField.OLD_PIN -> {
                    if (oldPinInput.isNotEmpty()) {
                        oldPinInput = oldPinInput.dropLast(1)
                    }
                }
                PinSettingsTargetField.NEW_PIN -> {
                    if (newPinInput.isNotEmpty()) {
                        newPinInput = newPinInput.dropLast(1)
                    } else if (oldPinInput.isNotEmpty()) {
                        activeField = PinSettingsTargetField.OLD_PIN
                        oldPinInput = oldPinInput.dropLast(1)
                    }
                }
            }
        }
    }

    fun handleCustomKeypadClear() {
        SoundAndHaptics.performMechanicalClick(context)
        pinInlineError = null
        pinInlineErrorTarget = null
        if (snapshot.isPinSet && isResetModeActive) {
            if (!isProcessingResetCode) {
                resetCodeInput = ""
            }
            return
        }
        if (!snapshot.isPinSet) {
            newPinInput = ""
        } else {
            when (activeField) {
                PinSettingsTargetField.OLD_PIN -> oldPinInput = ""
                PinSettingsTargetField.NEW_PIN -> newPinInput = ""
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(M3Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("security_settings_screen")
    ) {
        // Clean Google Material 3 Top Bar
        Surface(color = M3Surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    M3ExpressiveIconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_security_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (isEn) "Back" else "পেছনে যান",
                            tint = M3OnSurface
                        )
                    }

                    Text(
                        text = if (isEn) "Settings" else "সেটিংস",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = M3OnSurface
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (snapshot.isPinSet && snapshot.isLockEnabled && isScreenLockMasterOpen) {
                    M3TonalPillButton(
                        onClick = onLockAppNow,
                        containerColor = M3PrimaryContainer,
                        contentColor = M3OnPrimaryContainer,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("lock_app_now_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "Lock" else "লক করুন",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Concise Feedback Banner with smooth M3 Expressive spring reveal
            AnimatedVisibility(
                visible = feedbackBanner != null,
                enter = expandVertically(M3ExpressiveMotion.ExpandSpatialSpring) +
                    fadeIn(tween(180)) +
                    scaleIn(initialScale = 0.96f, animationSpec = M3ExpressiveMotion.DefaultSpatialSpring),
                exit = shrinkVertically(M3ExpressiveMotion.ExpandSpatialSpring) + fadeOut(tween(140))
            ) {
                feedbackBanner?.let { bannerMessage ->
                    M3TonalCard(
                        containerColor = if (isFeedbackError) M3ErrorContainer else M3TertiaryContainer,
                        cornerRadius = 18.dp,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 520.dp)
                            .testTag("security_feedback_banner")
                    ) {
                        Text(
                            text = bannerMessage,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = if (isFeedbackError) M3OnErrorContainer else M3OnTertiaryContainer
                            )
                        )
                    }
                }
            }

            // 1. LANGUAGE SWITCHER CARD (English / বাংলা)
            M3ElevatedSurfaceCard(
                containerColor = M3SurfaceContainerLow,
                cornerRadius = 28.dp,
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = M3Surface,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Translate,
                                    contentDescription = null,
                                    tint = M3Primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEn) "Language" else "অ্যাপের ভাষা",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = M3OnSurface
                                )
                            )
                            Text(
                                text = if (isEn) "English / বাংলা" else "বাংলা / English",
                                style = MaterialTheme.typography.bodySmall.copy(color = M3OnSurfaceVariant)
                            )
                        }
                    }

                    val options = listOf(
                        AppLanguage.ENGLISH to "English",
                        AppLanguage.BENGALI to "বাংলা"
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        options.forEachIndexed { index, (langOption, label) ->
                            val isSelected = selectedLanguage == langOption
                            SegmentedButton(
                                selected = isSelected,
                                onClick = {
                                    SoundAndHaptics.performMechanicalClick(context)
                                    onSelectLanguage(langOption)
                                },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = options.size
                                ),
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = M3PrimaryContainer,
                                    activeContentColor = M3OnPrimaryContainer,
                                    activeBorderColor = M3Primary,
                                    inactiveContainerColor = M3Surface,
                                    inactiveContentColor = M3OnSurfaceVariant,
                                    inactiveBorderColor = M3OutlineVariant
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag(
                                        if (langOption == AppLanguage.ENGLISH) {
                                            "lang_option_en"
                                        } else {
                                            "lang_option_bn"
                                        }
                                    ),
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // 1.2 THEME SWITCHER CARD (Directly below Language)
            M3ElevatedSurfaceCard(
                containerColor = M3SurfaceContainerLow,
                cornerRadius = 28.dp,
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .testTag("app_theme_settings_card")
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (selectedThemeMode != AppThemeMode.LIGHT) M3PrimaryContainer else M3Surface,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = when (selectedThemeMode) {
                                        AppThemeMode.BLACK -> Icons.Outlined.DarkMode
                                        AppThemeMode.MONOCHROME -> Icons.Outlined.Contrast
                                        AppThemeMode.LIGHT -> Icons.Outlined.LightMode
                                    },
                                    contentDescription = null,
                                    tint = M3Primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEn) "Theme" else "থিম",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = M3OnSurface
                                ),
                                modifier = Modifier.testTag("app_theme_card_title")
                            )
                            Text(
                                text = when (selectedThemeMode) {
                                    AppThemeMode.BLACK -> if (isEn) "Dark theme active" else "ডার্ক থিম চালু আছে"
                                    AppThemeMode.MONOCHROME -> if (isEn) "Monochrome ink active" else "মনোক্রোম থিম চালু আছে"
                                    AppThemeMode.LIGHT -> if (isEn) "Light theme active" else "লাইট থিম চালু আছে"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(color = M3OnSurfaceVariant)
                            )
                        }
                    }

                    val themeOptions = listOf(
                        AppThemeMode.LIGHT to (if (isEn) "Light" else "লাইট"),
                        AppThemeMode.MONOCHROME to (if (isEn) "Mono" else "মনোক্রোম"),
                        AppThemeMode.BLACK to (if (isEn) "Dark" else "ডার্ক")
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        themeOptions.forEachIndexed { index, (themeOption, label) ->
                            val isSelected = selectedThemeMode == themeOption
                            SegmentedButton(
                                selected = isSelected,
                                onClick = {
                                    SoundAndHaptics.performMechanicalClick(context)
                                    onSelectThemeMode(themeOption)
                                },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = themeOptions.size
                                ),
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = M3PrimaryContainer,
                                    activeContentColor = M3OnPrimaryContainer,
                                    activeBorderColor = M3Primary,
                                    inactiveContainerColor = M3Surface,
                                    inactiveContentColor = M3OnSurfaceVariant,
                                    inactiveBorderColor = M3OutlineVariant
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag(
                                        when (themeOption) {
                                            AppThemeMode.BLACK -> "theme_option_black"
                                            AppThemeMode.MONOCHROME -> "theme_option_monochrome"
                                            AppThemeMode.LIGHT -> "theme_option_light"
                                        }
                                    ),
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // 1.5 SOUND & TIMER SOUND CARD (Touch Click Sound On/Off + Hidden-by-Default Timer Sound Picker)
            M3ElevatedSurfaceCard(
                containerColor = M3SurfaceContainerLow,
                cornerRadius = 28.dp,
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Click Sound Toggle (Moved cleanly from Top Bar into Settings)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isButtonClickSoundEnabled) M3PrimaryContainer else M3Surface,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isButtonClickSoundEnabled) {
                                            Icons.AutoMirrored.Rounded.VolumeUp
                                        } else {
                                            Icons.AutoMirrored.Rounded.VolumeOff
                                        },
                                        contentDescription = null,
                                        tint = if (isButtonClickSoundEnabled) M3Primary else M3OnSurfaceVariant,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.padding(end = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isEn) "Button click sound" else "বাটন ক্লিক সাউন্ড",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = M3OnSurface
                                    )
                                )
                                Text(
                                    text = if (isButtonClickSoundEnabled) {
                                        if (isEn) "On" else "চালু আছে"
                                    } else {
                                        if (isEn) "Off" else "বন্ধ আছে"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (isButtonClickSoundEnabled) M3Primary else M3OnSurfaceVariant
                                    )
                                )
                            }
                        }

                        GoogleMaterialSwitch(
                            checked = isButtonClickSoundEnabled,
                            onCheckedChange = { onToggleButtonClickSound() },
                            modifier = Modifier.testTag("button_sound_toggle")
                        )
                    }

                    // Analog Clock Tick-Tick Sound Toggle (Synced with moving analog clock hand)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isClockTickSoundEnabled) M3PrimaryContainer else M3Surface,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Schedule,
                                        contentDescription = null,
                                        tint = if (isClockTickSoundEnabled) M3Primary else M3OnSurfaceVariant,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.padding(end = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isEn) "Clock tick sound" else "ঘড়ির টিক টিক সাউন্ড",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = M3OnSurface
                                    )
                                )
                                Text(
                                    text = if (isClockTickSoundEnabled) {
                                        if (isEn) "Ticking with live clock" else "চালু আছে (ঘড়ির কাঁটার সাথে)"
                                    } else {
                                        if (isEn) "Off" else "বন্ধ আছে"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (isClockTickSoundEnabled) M3Primary else M3OnSurfaceVariant
                                    )
                                )
                            }
                        }

                        GoogleMaterialSwitch(
                            checked = isClockTickSoundEnabled,
                            onCheckedChange = { onToggleClockTickSound() },
                            modifier = Modifier.testTag("clock_tick_sound_toggle")
                        )
                    }

                    // Subtle Hidden/Expandable Timer Sound Selector + Finger-Drag Duration Slider
                    var sliderDurationSec by remember(timerSoundDurationSeconds) {
                        mutableIntStateOf(timerSoundDurationSeconds.coerceIn(1, 60))
                    }
                    val formattedDurationBadge = when {
                        sliderDurationSec >= 60 -> if (isEn) "1 min (60s)" else "১ মিনিট (৬০ সেঃ)"
                        else -> if (isEn) "$sliderDurationSec sec" else "${BengaliUtils.toBengaliDigits(sliderDurationSec)} সেকেন্ড"
                    }

                    M3ExpressiveSurfaceButton(
                        onClick = {
                            isTimerSoundExpanded = !isTimerSoundExpanded
                            if (!isTimerSoundExpanded) {
                                SoundAndHaptics.stopAllPlayback(forceStopAlarm = false)
                                previewingTimerSoundId = null
                            }
                        },
                        restingCorner = 20.dp,
                        pressedCorner = 14.dp,
                        pressedScale = 0.96f,
                        containerColor = if (isTimerSoundExpanded) M3PrimaryContainer else M3Surface,
                        pressedContainerColor = M3PrimaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                            .testTag("toggle_timer_sound_selector")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = M3PrimaryTint,
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.NotificationsActive,
                                            contentDescription = null,
                                            tint = M3Primary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = if (isEn) "Timer sound (For Timer)" else "টাইমার শেষের সাউন্ড (টাইমারের জন্য)",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            color = M3OnSurface
                                        )
                                    )
                                    Text(
                                        text = "${SoundAndHaptics.getTimerSoundDisplayName(selectedTimerSoundId, selectedLanguage)} • $formattedDurationBadge",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = M3OnSurfaceVariant
                                        )
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (isTimerSoundExpanded) {
                                    Icons.Rounded.KeyboardArrowUp
                                } else {
                                    Icons.Rounded.KeyboardArrowDown
                                },
                                contentDescription = null,
                                tint = M3OnSurfaceVariant
                            )
                        }
                    }

                    // Finger-Drag Auto-Save Duration Slider for Timer (1s .. 60s / 1 minute)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = M3Surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("timer_sound_duration_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isEn) {
                                        "For Timer: Ring duration"
                                    } else {
                                        "টাইমারের জন্য: কতক্ষণ বাজবে"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = M3OnSurface
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                M3PillBadge(
                                    text = formattedDurationBadge,
                                    containerColor = M3PrimaryContainer,
                                    contentColor = M3OnPrimaryContainer,
                                    modifier = Modifier.testTag("timer_sound_duration_badge")
                                )
                            }

                            Slider(
                                value = sliderDurationSec.toFloat(),
                                onValueChange = { rawVal ->
                                    val newSec = rawVal.roundToInt().coerceIn(1, 60)
                                    if (newSec != sliderDurationSec) {
                                        sliderDurationSec = newSec
                                        SoundAndHaptics.setTimerSoundDurationSeconds(context, newSec)
                                        onUpdateTimerSoundDuration(newSec)
                                    }
                                },
                                valueRange = 1f..60f,
                                colors = SliderDefaults.colors(
                                    thumbColor = M3Primary,
                                    activeTrackColor = M3Primary,
                                    inactiveTrackColor = M3PrimaryContainer
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("timer_sound_duration_slider")
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                listOf(1, 10, 20, 30, 45, 60).forEach { secMark ->
                                    val isMarkSelected = sliderDurationSec == secMark
                                    val markText = when {
                                        secMark == 60 -> if (isEn) "1m" else "১ মিঃ"
                                        else -> if (isEn) "${secMark}s" else "${BengaliUtils.toBengaliDigits(secMark)} সেঃ"
                                    }
                                    Text(
                                        text = markText,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isMarkSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isMarkSelected) M3Primary else M3OnSurfaceVariant
                                        ),
                                        modifier = Modifier.clickable {
                                            SoundAndHaptics.performMechanicalClick(context)
                                            sliderDurationSec = secMark
                                            SoundAndHaptics.setTimerSoundDurationSeconds(context, secMark)
                                            onUpdateTimerSoundDuration(secMark)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = isTimerSoundExpanded,
                        enter = expandVertically(M3ExpressiveMotion.ExpandSpatialSpring) + fadeIn(tween(180)),
                        exit = shrinkVertically(M3ExpressiveMotion.ExpandSpatialSpring) + fadeOut(tween(140))
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Options 1..10: Tap any sound to select & listen; tap again while playing to stop
                            SoundAndHaptics.defaultSoundOptions.forEach { option ->
                                val isChosen = selectedTimerSoundId == option.id
                                val isPlaying = previewingTimerSoundId == option.id
                                val optionPress = rememberM3ExpressivePress(
                                    pressedScale = 0.96f,
                                    restingCorner = 18.dp,
                                    pressedCorner = 12.dp
                                )
                                Surface(
                                    onClick = {
                                        if (isPlaying) {
                                            SoundAndHaptics.stopAllPlayback(forceStopAlarm = false)
                                            previewingTimerSoundId = null
                                        } else {
                                            onSelectTimerSound(option.id)
                                            previewingTimerSoundId = option.id
                                            SoundAndHaptics.startTimerCompletionSound(
                                                context = context,
                                                soundIdOverride = option.id,
                                                durationSecondsOverride = sliderDurationSec,
                                                loop = false,
                                                isAlarmRinging = false
                                            ) { previewingTimerSoundId = null }
                                        }
                                    },
                                    interactionSource = optionPress.interactionSource,
                                    shape = RoundedCornerShape(optionPress.cornerRadius),
                                    color = if (isChosen || optionPress.isPressedOrDipping) M3PrimaryContainer else M3Surface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .graphicsLayer {
                                            scaleX = optionPress.scale
                                            scaleY = optionPress.scale
                                        }
                                        .testTag("timer_sound_option_${option.id}")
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
                                            if (isChosen) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = M3Primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Text(
                                                text = SoundAndHaptics.getLocalizedTitle(option, selectedLanguage),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    color = if (isChosen) M3OnPrimaryContainer else M3OnSurface,
                                                    fontWeight = if (isChosen) FontWeight.SemiBold else FontWeight.Medium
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

                            if (selectedTimerSoundId != SoundAndHaptics.TIMER_SOUND_SYSTEM_DEFAULT) {
                                M3ExpressiveSurfaceButton(
                                    onClick = {
                                        SoundAndHaptics.stopAllPlayback(forceStopAlarm = false)
                                        previewingTimerSoundId = null
                                        onSelectTimerSound(SoundAndHaptics.TIMER_SOUND_SYSTEM_DEFAULT)
                                    },
                                    restingCorner = 16.dp,
                                    pressedCorner = 12.dp,
                                    pressedScale = 0.95f,
                                    containerColor = M3SurfaceContainerHigh,
                                    pressedContainerColor = M3PrimaryContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("timer_sound_reset_default_btn")
                                ) {
                                    Text(
                                        text = if (isEn) {
                                            "Revert to phone default sound"
                                        } else {
                                            "ফোনের ডিফল্ট সাউন্ডে ফিরুন"
                                        },
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = M3OnSurfaceVariant,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        modifier = Modifier.padding(vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. MASTER CARD: SCREEN LOCK ON/OFF TOGGLE
            M3ElevatedSurfaceCard(
                containerColor = M3SurfaceContainerLow,
                cornerRadius = 28.dp,
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isScreenLockMasterOpen) M3PrimaryContainer else M3Surface,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isScreenLockMasterOpen) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                    contentDescription = null,
                                    tint = if (isScreenLockMasterOpen) M3Primary else M3OnSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.padding(end = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (isEn) "Screen lock" else "স্ক্রিন লক",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = M3OnSurface
                                )
                            )
                            Text(
                                text = if (isScreenLockMasterOpen) {
                                    if (snapshot.isPinSet) {
                                        if (isEn) "Active" else "চালু আছে"
                                    } else {
                                        if (isEn) "Set a 4-digit PIN below" else "নিচে ৪ সংখ্যার পিন সেট করুন"
                                    }
                                } else {
                                    if (isEn) "Off" else "বন্ধ আছে"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (isScreenLockMasterOpen) M3Primary else M3OnSurfaceVariant
                                )
                            )
                        }
                    }

                    GoogleMaterialSwitch(
                        checked = isScreenLockMasterOpen,
                        onCheckedChange = { enabled ->
                            isScreenLockMasterOpen = enabled
                            onSetScreenLockEnabled(enabled)
                            if (!enabled) {
                                isPinSectionExpanded = false
                                enrollingSlotIndex = 0
                                AppLockManager.cancelBiometricPrompt()
                                isFeedbackError = false
                                feedbackBanner = if (isEn) "Screen lock off" else "স্ক্রিন লক বন্ধ করা হয়েছে"
                            } else {
                                isFeedbackError = false
                                feedbackBanner = if (snapshot.isPinSet) {
                                    if (isEn) "Screen lock on" else "✓ স্ক্রিন লক চালু হয়েছে"
                                } else null
                            }
                        },
                        modifier = Modifier.testTag("toggle_screen_lock_master")
                    )
                }
            }

            // 3. SUB-SECTIONS CONTAINER (Visible ONLY when Master Screen Lock is ON)
            AnimatedVisibility(
                visible = isScreenLockMasterOpen,
                enter = expandVertically(M3ExpressiveMotion.ExpandSpatialSpring) + fadeIn(tween(180)),
                exit = shrinkVertically(M3ExpressiveMotion.ExpandSpatialSpring) + fadeOut(tween(140))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // PIN CODE CARD
                    M3ElevatedSurfaceCard(
                        containerColor = M3SurfaceContainerLow,
                        cornerRadius = 28.dp,
                        contentPadding = PaddingValues(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            M3ExpressiveSurfaceButton(
                                onClick = {
                                    isPinSectionExpanded = !isPinSectionExpanded
                                    if (!isPinSectionExpanded) {
                                        oldPinInput = ""
                                        newPinInput = ""
                                        resetCodeInput = ""
                                        pinInlineError = null
                                        pinInlineErrorTarget = null
                                        isResetModeActive = false
                                        isProcessingResetCode = false
                                    } else {
                                        isResetModeActive = false
                                        resetCodeInput = ""
                                        pinInlineError = null
                                        pinInlineErrorTarget = null
                                        isProcessingResetCode = false
                                        activeField = if (snapshot.isPinSet) {
                                            PinSettingsTargetField.OLD_PIN
                                        } else {
                                            PinSettingsTargetField.NEW_PIN
                                        }
                                    }
                                },
                                restingCorner = 20.dp,
                                pressedCorner = 14.dp,
                                pressedScale = 0.96f,
                                containerColor = if (isPinSectionExpanded) M3PrimaryContainer else M3Surface,
                                pressedContainerColor = M3PrimaryContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 56.dp)
                                    .testTag("toggle_pin_change_section")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (snapshot.isPinSet) M3TertiaryContainer else M3PrimaryTint,
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Lock,
                                                    contentDescription = null,
                                                    tint = if (snapshot.isPinSet) M3Tertiary else M3Primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }

                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = if (snapshot.isPinSet) {
                                                    if (isEn) "Change PIN" else "পিন পরিবর্তন"
                                                } else {
                                                    if (isEn) "Set 4-digit PIN" else "৪ সংখ্যার পিন সেট করুন"
                                                },
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = M3OnSurface
                                                ),
                                                modifier = Modifier.testTag("pin_status_title")
                                            )
                                            Text(
                                                text = if (snapshot.isPinSet) {
                                                    if (isEn) "4-digit PIN active" else "✓ ৪ সংখ্যার পিন চালু আছে"
                                                } else {
                                                    if (isEn) "Tap to create PIN" else "ট্যাপ করে নতুন পিন দিন"
                                                },
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = if (snapshot.isPinSet) M3Tertiary else M3OnSurfaceVariant
                                                )
                                            )
                                        }
                                    }

                                    Icon(
                                        imageVector = if (isPinSectionExpanded) {
                                            Icons.Rounded.KeyboardArrowUp
                                        } else {
                                            Icons.Rounded.KeyboardArrowDown
                                        },
                                        contentDescription = null,
                                        tint = M3OnSurfaceVariant
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = isPinSectionExpanded,
                                enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                                exit = shrinkVertically(tween(200)) + fadeOut(tween(140))
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (snapshot.isPinSet && isResetModeActive) {
                                        PinBoxesTypingRow(
                                            title = if (isEn) "Reset PIN" else "রিসেট পিন",
                                            pinValue = resetCodeInput,
                                            pinLength = AppLockManager.RESET_CODE_LENGTH,
                                            isSelected = true,
                                            isError = pinInlineError != null,
                                            onSelect = {},
                                            testTag = "input_reset_pin"
                                        )

                                        AnimatedVisibility(visible = pinInlineError != null) {
                                            M3TonalCard(
                                                containerColor = M3ErrorContainer,
                                                cornerRadius = 14.dp,
                                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("pin_inline_error_banner")
                                            ) {
                                                Text(
                                                    text = pinInlineError.orEmpty(),
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = M3OnErrorContainer
                                                    )
                                                )
                                            }
                                        }

                                        CustomInAppMaterialPinKeypad(
                                            enabled = !isProcessingResetCode,
                                            onDigitClick = { digit -> handleCustomKeypadDigit(digit) },
                                            onBackspaceClick = { handleCustomKeypadBackspace() },
                                            onClearClick = { handleCustomKeypadClear() },
                                            keyTagPrefix = "settings_pin_key"
                                        )

                                        M3TonalPillButton(
                                            onClick = {
                                                resetCodeInput = ""
                                                pinInlineError = null
                                                pinInlineErrorTarget = null
                                                isProcessingResetCode = false
                                                isResetModeActive = false
                                                feedbackBanner = null
                                            },
                                            containerColor = M3SurfaceContainer,
                                            contentColor = M3OnSurfaceVariant,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("cancel_reset_pin_mode_button")
                                        ) {
                                            Text(
                                                text = if (isEn) "Back" else "ফিরে যান",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = M3OnSurfaceVariant
                                                )
                                            )
                                        }
                                    } else {
                                        if (snapshot.isPinSet) {
                                            PinBoxesTypingRow(
                                                title = if (isEn) "Current PIN" else "পূর্বের পিন",
                                                pinValue = oldPinInput,
                                                isSelected = activeField == PinSettingsTargetField.OLD_PIN,
                                                isError = pinInlineErrorTarget == PinSettingsTargetField.OLD_PIN,
                                                onSelect = {
                                                    SoundAndHaptics.performMechanicalClick(context)
                                                    activeField = PinSettingsTargetField.OLD_PIN
                                                },
                                                testTag = "input_old_pin"
                                            )
                                        }

                                        PinBoxesTypingRow(
                                            title = if (snapshot.isPinSet) {
                                                if (isEn) "New PIN" else "নতুন পিন"
                                            } else {
                                                if (isEn) "Enter 4-digit PIN" else "৪ সংখ্যার পিন"
                                            },
                                            pinValue = newPinInput,
                                            isSelected = !snapshot.isPinSet || activeField == PinSettingsTargetField.NEW_PIN,
                                            isError = pinInlineErrorTarget == PinSettingsTargetField.NEW_PIN,
                                            onSelect = {
                                                SoundAndHaptics.performMechanicalClick(context)
                                                activeField = PinSettingsTargetField.NEW_PIN
                                            },
                                            testTag = "input_new_pin"
                                        )

                                        AnimatedVisibility(visible = pinInlineError != null) {
                                            M3TonalCard(
                                                containerColor = M3ErrorContainer,
                                                cornerRadius = 14.dp,
                                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("pin_inline_error_banner")
                                            ) {
                                                Text(
                                                    text = pinInlineError.orEmpty(),
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = M3OnErrorContainer
                                                    )
                                                )
                                            }
                                        }

                                        CustomInAppMaterialPinKeypad(
                                            enabled = true,
                                            onDigitClick = { digit -> handleCustomKeypadDigit(digit) },
                                            onBackspaceClick = { handleCustomKeypadBackspace() },
                                            onClearClick = { handleCustomKeypadClear() },
                                            keyTagPrefix = "settings_pin_key"
                                        )

                                        val cleanOldPin = AppLockManager.normalizePinDigits(oldPinInput)
                                        val cleanNewPin = AppLockManager.normalizePinDigits(newPinInput)
                                        val isSavePinReady = if (!snapshot.isPinSet) {
                                            cleanNewPin.length == AppLockManager.PIN_LENGTH
                                        } else {
                                            cleanOldPin.length == AppLockManager.PIN_LENGTH &&
                                                cleanNewPin.length == AppLockManager.PIN_LENGTH
                                        }

                                        M3PrimaryPillButton(
                                            onClick = {
                                                val cleanOld = AppLockManager.normalizePinDigits(oldPinInput)
                                                val cleanNew = AppLockManager.normalizePinDigits(newPinInput)
                                                if (snapshot.isPinSet && cleanOld.length != AppLockManager.PIN_LENGTH) {
                                                    val errMsg = if (isEn) {
                                                        "Enter 4-digit current PIN"
                                                    } else {
                                                        "৪ সংখ্যার পূর্বের পিন দাও"
                                                    }
                                                    pinInlineErrorTarget = PinSettingsTargetField.OLD_PIN
                                                    pinInlineError = errMsg
                                                    isFeedbackError = true
                                                    feedbackBanner = errMsg
                                                    activeField = PinSettingsTargetField.OLD_PIN
                                                    return@M3PrimaryPillButton
                                                }
                                                if (cleanNew.length != AppLockManager.PIN_LENGTH) {
                                                    val errMsg = if (isEn) {
                                                        "Enter 4 digits"
                                                    } else {
                                                        "৪ সংখ্যার নতুন পিন টাইপ করো"
                                                    }
                                                    pinInlineErrorTarget = PinSettingsTargetField.NEW_PIN
                                                    pinInlineError = errMsg
                                                    isFeedbackError = true
                                                    feedbackBanner = errMsg
                                                    activeField = PinSettingsTargetField.NEW_PIN
                                                    return@M3PrimaryPillButton
                                                }

                                                if (!snapshot.isPinSet) {
                                                    val ok = onSetupNewPin(cleanNew)
                                                    if (ok) {
                                                        SoundAndHaptics.playSuccessChime(context)
                                                        oldPinInput = ""
                                                        newPinInput = ""
                                                        pinInlineError = null
                                                        pinInlineErrorTarget = null
                                                        isPinSectionExpanded = false
                                                        isFeedbackError = false
                                                        feedbackBanner = if (isEn) {
                                                            "PIN saved"
                                                        } else {
                                                            "✓ ৪ সংখ্যার পিন সেভ হয়েছে"
                                                        }
                                                    }
                                                } else {
                                                    when (onChangePin(oldPinInput, cleanNew)) {
                                                        is PinChangeResult.Success -> {
                                                            SoundAndHaptics.playSuccessChime(context)
                                                            oldPinInput = ""
                                                            newPinInput = ""
                                                            pinInlineError = null
                                                            pinInlineErrorTarget = null
                                                            isPinSectionExpanded = false
                                                            isFeedbackError = false
                                                            feedbackBanner = if (isEn) {
                                                                "PIN updated"
                                                            } else {
                                                                "✓ নতুন পিন সেভ হয়েছে"
                                                            }
                                                        }
                                                        is PinChangeResult.InvalidOldPin -> {
                                                            oldPinInput = ""
                                                            activeField = PinSettingsTargetField.OLD_PIN
                                                            pinInlineErrorTarget = PinSettingsTargetField.OLD_PIN
                                                            val errMsg = if (isEn) {
                                                                "Wrong password! Current PIN is incorrect"
                                                            } else {
                                                                "ভুল পাসওয়ার্ড দিয়েছো! পূর্বের পিন সঠিক নয়"
                                                            }
                                                            pinInlineError = errMsg
                                                            isFeedbackError = true
                                                            feedbackBanner = errMsg
                                                        }
                                                        is PinChangeResult.InvalidNewPinFormat -> {
                                                            activeField = PinSettingsTargetField.NEW_PIN
                                                            pinInlineErrorTarget = PinSettingsTargetField.NEW_PIN
                                                            val errMsg = if (isEn) {
                                                                "Enter 4 digits"
                                                            } else {
                                                                "৪ সংখ্যার পিন দাও"
                                                            }
                                                            pinInlineError = errMsg
                                                            isFeedbackError = true
                                                            feedbackBanner = errMsg
                                                        }
                                                    }
                                                }
                                            },
                                            containerColor = if (isSavePinReady) M3Primary else M3SurfaceContainerHigh,
                                            contentColor = if (isSavePinReady) M3OnPrimary else M3OnSurfaceVariant,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("save_pin_button")
                                        ) {
                                            Text(
                                                text = if (!snapshot.isPinSet) {
                                                    if (isEn) "Save PIN" else "পিন সেভ করুন"
                                                } else {
                                                    if (isEn) "Update PIN" else "পিন আপডেট করুন"
                                                },
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (isSavePinReady) M3OnPrimary else M3OnSurfaceVariant
                                                )
                                            )
                                        }

                                        if (snapshot.isPinSet) {
                                            M3TonalPillButton(
                                                onClick = {
                                                    resetCodeInput = ""
                                                    pinInlineError = null
                                                    pinInlineErrorTarget = null
                                                    isProcessingResetCode = false
                                                    isResetModeActive = true
                                                    feedbackBanner = null
                                                },
                                                containerColor = M3ErrorContainer,
                                                contentColor = M3OnErrorContainer,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("disable_pin_lock_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.LockOpen,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    text = if (isEn) "Reset PIN lock" else "পিন লক রিসেট করুন",
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = M3OnErrorContainer
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // FINGERPRINT UNLOCK CARD
                    M3ElevatedSurfaceCard(
                        containerColor = M3SurfaceContainerLow,
                        cornerRadius = 28.dp,
                        contentPadding = PaddingValues(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = when {
                                            !snapshot.isPinSet || !snapshot.isBiometricEnabled -> M3Surface
                                            snapshot.hasAnyConfirmedFingerprint -> M3TertiaryContainer
                                            else -> M3PrimaryTint
                                        },
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Fingerprint,
                                                contentDescription = null,
                                                tint = when {
                                                    !snapshot.isPinSet || !snapshot.isBiometricEnabled -> M3OnSurfaceVariant
                                                    snapshot.hasAnyConfirmedFingerprint -> M3Tertiary
                                                    else -> M3Primary
                                                },
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.padding(end = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = if (isEn) "Fingerprint unlock" else "ফিঙ্গারপ্রিন্ট আনলক",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                color = M3OnSurface
                                            )
                                        )
                                        val countStr = BengaliUtils.formatNumber(snapshot.enrolledFingerprintsCount, selectedLanguage)
                                        val maxStr = BengaliUtils.formatNumber(2, selectedLanguage)
                                        Text(
                                            text = when {
                                                !snapshot.isPinSet -> if (isEn) "Requires PIN first" else "আগে পিন সেট করুন"
                                                !snapshot.isBiometricEnabled -> if (isEn) "Off" else "বন্ধ আছে"
                                                else -> if (isEn) "$countStr/$maxStr enrolled" else "$countStr/$maxStr টি যুক্ত"
                                            },
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = when {
                                                    !snapshot.isPinSet -> M3OnSurfaceVariant
                                                    !snapshot.isBiometricEnabled -> M3OnSurfaceVariant
                                                    snapshot.hasAnyConfirmedFingerprint -> M3Tertiary
                                                    else -> M3Primary
                                                }
                                            ),
                                            modifier = Modifier.testTag("fingerprint_enrolled_count_badge")
                                        )
                                    }
                                }

                                if (snapshot.isPinSet) {
                                    GoogleMaterialSwitch(
                                        checked = snapshot.isBiometricEnabled,
                                        onCheckedChange = { enabled ->
                                            onSetBiometricEnabled(enabled)
                                            if (!enabled) {
                                                enrollingSlotIndex = 0
                                                pendingRemoveFingerSlot = 0
                                                removeFingerPinInput = ""
                                                removeFingerPinError = null
                                                isProcessingRemoveFinger = false
                                                AppLockManager.cancelBiometricPrompt()
                                                isFeedbackError = false
                                                feedbackBanner = if (isEn) "Fingerprint off" else "ফিঙ্গারপ্রিন্ট বন্ধ করা হয়েছে"
                                            } else {
                                                isFeedbackError = false
                                                feedbackBanner = if (isEn) "Fingerprint on" else "✓ ফিঙ্গারপ্রিন্ট চালু হয়েছে"
                                            }
                                        },
                                        modifier = Modifier.testTag("toggle_biometric_switch")
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = !snapshot.isPinSet || snapshot.isBiometricEnabled,
                                enter = expandVertically(tween(200)) + fadeIn(tween(150)),
                                exit = shrinkVertically(tween(180)) + fadeOut(tween(120))
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (!snapshot.isPinSet) {
                                        M3TonalCard(
                                            containerColor = M3Surface,
                                            cornerRadius = 18.dp,
                                            onClick = {
                                                isPinSectionExpanded = true
                                                activeField = PinSettingsTargetField.NEW_PIN
                                            },
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("require_pin_before_fingerprint_notice")
                                        ) {
                                            Text(
                                                text = if (isEn) {
                                                    "Tap here to set a 4-digit PIN first"
                                                } else {
                                                    "ফিঙ্গারপ্রিন্ট যোগ করতে আগে এখানে ট্যাপ করে পিন সেট করুন"
                                                },
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontWeight = FontWeight.Medium,
                                                    color = M3Primary
                                                )
                                            )
                                        }
                                    }

                                    FingerprintSlotRow(
                                        slotNumber = 1,
                                        isPinSet = snapshot.isPinSet,
                                        isConfirmed = snapshot.fingerSlot1Confirmed,
                                        isCurrentlyEnrolling = enrollingSlotIndex == 1,
                                        onEnrollClick = {
                                            pendingRemoveFingerSlot = 0
                                            removeFingerPinInput = ""
                                            removeFingerPinError = null
                                            startEnrollingFingerSlot(1)
                                        },
                                        onRemoveClick = {
                                            SoundAndHaptics.performMechanicalClick(context)
                                            AppLockManager.cancelBiometricPrompt()
                                            enrollingSlotIndex = 0
                                            pendingRemoveFingerSlot = 1
                                            removeFingerPinInput = ""
                                            removeFingerPinError = null
                                            isProcessingRemoveFinger = false
                                        }
                                    )

                                    FingerprintSlotRow(
                                        slotNumber = 2,
                                        isPinSet = snapshot.isPinSet,
                                        isConfirmed = snapshot.fingerSlot2Confirmed,
                                        isCurrentlyEnrolling = enrollingSlotIndex == 2,
                                        onEnrollClick = {
                                            pendingRemoveFingerSlot = 0
                                            removeFingerPinInput = ""
                                            removeFingerPinError = null
                                            startEnrollingFingerSlot(2)
                                        },
                                        onRemoveClick = {
                                            SoundAndHaptics.performMechanicalClick(context)
                                            AppLockManager.cancelBiometricPrompt()
                                            enrollingSlotIndex = 0
                                            pendingRemoveFingerSlot = 2
                                            removeFingerPinInput = ""
                                            removeFingerPinError = null
                                            isProcessingRemoveFinger = false
                                        }
                                    )

                                    AnimatedVisibility(
                                        visible = snapshot.isPinSet && (pendingRemoveFingerSlot == 1 || pendingRemoveFingerSlot == 2),
                                        enter = expandVertically(tween(200)) + fadeIn(tween(150)),
                                        exit = shrinkVertically(tween(180)) + fadeOut(tween(120))
                                    ) {
                                        val targetSlot = pendingRemoveFingerSlot
                                        val targetSlotStr = BengaliUtils.formatNumber(targetSlot, selectedLanguage)
                                        M3TonalCard(
                                            containerColor = M3Surface,
                                            cornerRadius = 20.dp,
                                            borderColor = if (removeFingerPinError != null) M3Error else M3Primary.copy(alpha = 0.35f),
                                            contentPadding = PaddingValues(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("remove_fingerprint_pin_verification_box")
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = M3ErrorContainer,
                                                        modifier = Modifier.size(34.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(
                                                                imageVector = Icons.Outlined.Lock,
                                                                contentDescription = null,
                                                                tint = M3OnErrorContainer,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    }
                                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        Text(
                                                            text = if (isEn) {
                                                                "Enter PIN to remove Finger $targetSlotStr"
                                                            } else {
                                                                "আঙুল $targetSlotStr মুছতে পিন দিন"
                                                            },
                                                            style = MaterialTheme.typography.labelLarge.copy(
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = M3OnSurface
                                                            )
                                                        )
                                                        Text(
                                                            text = if (isEn) {
                                                                "Verify your 4-digit PIN password"
                                                            } else {
                                                                "নিরাপত্তার জন্য ৪ সংখ্যার পাসওয়ার্ড দিন"
                                                            },
                                                            style = MaterialTheme.typography.bodySmall.copy(
                                                                color = M3OnSurfaceVariant
                                                            )
                                                        )
                                                    }
                                                }

                                                PinBoxesTypingRow(
                                                    title = if (isEn) "Current PIN" else "বর্তমান পিন",
                                                    pinValue = removeFingerPinInput,
                                                    pinLength = AppLockManager.PIN_LENGTH,
                                                    isSelected = true,
                                                    isError = removeFingerPinError != null,
                                                    onSelect = {},
                                                    testTag = "remove_fingerprint_pin_input"
                                                )

                                                AnimatedVisibility(visible = removeFingerPinError != null) {
                                                    M3TonalCard(
                                                        containerColor = M3ErrorContainer,
                                                        cornerRadius = 14.dp,
                                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .testTag("remove_fingerprint_pin_error")
                                                    ) {
                                                        Text(
                                                            text = removeFingerPinError.orEmpty(),
                                                            style = MaterialTheme.typography.labelLarge.copy(
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = M3OnErrorContainer
                                                            )
                                                        )
                                                    }
                                                }

                                                CustomInAppMaterialPinKeypad(
                                                    enabled = !isProcessingRemoveFinger,
                                                    onDigitClick = { digit ->
                                                        SoundAndHaptics.performMechanicalClick(context)
                                                        if (isProcessingRemoveFinger) return@CustomInAppMaterialPinKeypad
                                                        removeFingerPinError = null
                                                        if (removeFingerPinInput.length < AppLockManager.PIN_LENGTH) {
                                                            val updatedPin = removeFingerPinInput + digit
                                                            removeFingerPinInput = updatedPin
                                                            if (updatedPin.length == AppLockManager.PIN_LENGTH) {
                                                                isProcessingRemoveFinger = true
                                                                settingsScope.launch {
                                                                    delay(200L)
                                                                    val ok = onRemoveFingerprintSlot(targetSlot, updatedPin)
                                                                    if (ok) {
                                                                        SoundAndHaptics.playSuccessChime(context)
                                                                        if (enrollingSlotIndex == targetSlot) {
                                                                            enrollingSlotIndex = 0
                                                                        }
                                                                        pendingRemoveFingerSlot = 0
                                                                        removeFingerPinInput = ""
                                                                        removeFingerPinError = null
                                                                        isFeedbackError = false
                                                                        feedbackBanner = if (isEn) {
                                                                            "Finger $targetSlotStr removed"
                                                                        } else {
                                                                            "✓ আঙুল $targetSlotStr মুছে ফেলা হয়েছে"
                                                                        }
                                                                    } else {
                                                                        removeFingerPinInput = ""
                                                                        val errMsg = if (isEn) {
                                                                            "Wrong password! Enter your current PIN"
                                                                        } else {
                                                                            "ভুল পাসওয়ার্ড দিয়েছো! সঠিক পিন দাও"
                                                                        }
                                                                        removeFingerPinError = errMsg
                                                                        isFeedbackError = true
                                                                        feedbackBanner = errMsg
                                                                    }
                                                                    isProcessingRemoveFinger = false
                                                                }
                                                            }
                                                        }
                                                    },
                                                    onBackspaceClick = {
                                                        SoundAndHaptics.performMechanicalClick(context)
                                                        if (!isProcessingRemoveFinger && removeFingerPinInput.isNotEmpty()) {
                                                            removeFingerPinError = null
                                                            removeFingerPinInput = removeFingerPinInput.dropLast(1)
                                                        }
                                                    },
                                                    onClearClick = {
                                                        SoundAndHaptics.performMechanicalClick(context)
                                                        if (!isProcessingRemoveFinger) {
                                                            removeFingerPinError = null
                                                            removeFingerPinInput = ""
                                                        }
                                                    },
                                                    keyTagPrefix = "remove_fp_pin_key"
                                                )

                                                M3TonalPillButton(
                                                    onClick = {
                                                        pendingRemoveFingerSlot = 0
                                                        removeFingerPinInput = ""
                                                        removeFingerPinError = null
                                                        isProcessingRemoveFinger = false
                                                    },
                                                    containerColor = M3SurfaceContainer,
                                                    contentColor = M3OnSurfaceVariant,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("cancel_remove_fingerprint_pin_button")
                                                ) {
                                                    Text(
                                                        text = if (isEn) "Cancel" else "বাতিল",
                                                        style = MaterialTheme.typography.labelLarge.copy(
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = M3OnSurfaceVariant
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    AnimatedVisibility(
                                        visible = snapshot.isPinSet && (enrollingSlotIndex == 1 || enrollingSlotIndex == 2),
                                        enter = expandVertically(tween(200)) + fadeIn(tween(150)),
                                        exit = shrinkVertically(tween(180)) + fadeOut(tween(120))
                                    ) {
                                        val slotStr = BengaliUtils.formatNumber(enrollingSlotIndex, selectedLanguage)
                                        M3TonalCard(
                                            containerColor = M3Surface,
                                            cornerRadius = 20.dp,
                                            contentPadding = PaddingValues(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("active_fingerprint_enroll_box")
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Text(
                                                    text = if (isEn) {
                                                        "Touch side fingerprint sensor (Finger $slotStr)"
                                                    } else {
                                                        "সাইড ফিঙ্গারপ্রিন্ট সেন্সরে স্পর্শ করুন (আঙুল $slotStr)"
                                                    },
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = M3OnSurface
                                                    )
                                                )

                                                LinearProgressIndicator(
                                                    progress = { animatedScanProgress.coerceIn(0f, 1f) },
                                                    color = M3Primary,
                                                    trackColor = M3PrimaryTint,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(6.dp)
                                                        .clip(RoundedCornerShape(50))
                                                )

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    M3PrimaryPillButton(
                                                        onClick = { startEnrollingFingerSlot(enrollingSlotIndex) },
                                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Refresh,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(Modifier.width(6.dp))
                                                        Text(
                                                            text = if (isEn) "Scan again" else "আবার স্ক্যান",
                                                            style = MaterialTheme.typography.labelMedium.copy(
                                                                fontWeight = FontWeight.SemiBold
                                                            )
                                                        )
                                                    }

                                                    M3OutlinedPillButton(
                                                        onClick = {
                                                            AppLockManager.cancelBiometricPrompt()
                                                            enrollingSlotIndex = 0
                                                            enrollingScanProgress = 0f
                                                        },
                                                        contentColor = M3Error,
                                                        borderColor = M3Error.copy(alpha = 0.45f),
                                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                                                    ) {
                                                        Text(
                                                            text = if (isEn) "Cancel" else "বাতিল",
                                                            style = MaterialTheme.typography.labelMedium.copy(
                                                                fontWeight = FontWeight.SemiBold
                                                            )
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

            // 4. ANIMATED COLOR-SHIFTING SIGNATURE BOX (R A H A T)
            RahatAnimatedNameBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun RahatAnimatedNameBox(
    modifier: Modifier = Modifier
) {
    val letters = remember { listOf("R", "A", "H", "A", "T") }
    val palette = remember {
        listOf(
            Color(0xFF1A73E8), // Google Blue
            Color(0xFF8E24AA), // Vivid Violet
            Color(0xFFE91E63), // Rose Magenta
            Color(0xFFEA4335), // Google Red
            Color(0xFFF9AB00), // Google Amber
            Color(0xFF188038), // Google Green
            Color(0xFF00897B)  // Material Teal
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "rahatColorSignature")
    val colorPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rahatColorPhase"
    )
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rahatWavePhase"
    )

    fun colorAtPhase(phase: Float): Color {
        val wrapped = ((phase % 1f) + 1f) % 1f
        val scaled = wrapped * palette.size
        val index = scaled.toInt() % palette.size
        val nextIndex = (index + 1) % palette.size
        val fraction = scaled - scaled.toInt()
        return lerp(palette[index], palette[nextIndex], fraction)
    }

    val borderStart = colorAtPhase(colorPhase)
    val borderEnd = colorAtPhase(colorPhase + 0.38f)

    Surface(
        modifier = modifier.testTag("rahat_animated_name_box"),
        shape = RoundedCornerShape(28.dp),
        color = M3SurfaceContainerLow,
        border = BorderStroke(
            width = 1.6.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    borderStart.copy(alpha = 0.72f),
                    borderEnd.copy(alpha = 0.72f)
                )
            )
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            borderStart.copy(alpha = 0.08f),
                            M3Surface.copy(alpha = 0.9f),
                            borderEnd.copy(alpha = 0.08f)
                        )
                    )
                )
                .padding(horizontal = 20.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = M3Surface,
                border = BorderStroke(
                    width = 1.dp,
                    color = borderStart.copy(alpha = 0.22f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    letters.forEachIndexed { idx, letter ->
                        val letterColor = colorAtPhase(colorPhase + idx * 0.14f)
                        val floatOffset = sin(wavePhase + idx * 0.85f) * 2.5f
                        Text(
                            text = letter,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = letterColor,
                                letterSpacing = 2.sp
                            ),
                            modifier = Modifier.graphicsLayer {
                                translationY = floatOffset
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FingerprintSlotRow(
    slotNumber: Int,
    isPinSet: Boolean,
    isConfirmed: Boolean,
    isCurrentlyEnrolling: Boolean,
    onEnrollClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val isEn = lang == AppLanguage.ENGLISH
    val slotStr = BengaliUtils.formatNumber(slotNumber, lang)

    M3TonalCard(
        containerColor = when {
            isConfirmed -> M3Surface
            isCurrentlyEnrolling -> M3PrimaryContainer
            else -> M3Surface
        },
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fingerprint_slot_row_$slotNumber")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = if (isEn) "Finger $slotStr" else "আঙুল $slotStr",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = if (isPinSet) M3OnSurface else M3OnSurfaceVariant
                    )
                )
                Text(
                    text = when {
                        !isPinSet -> if (isEn) "Set PIN first" else "আগে পিন সেট করুন"
                        isConfirmed -> if (isEn) "Added" else "✓ যুক্ত আছে"
                        isCurrentlyEnrolling -> if (isEn) "Scanning..." else "স্ক্যান হচ্ছে..."
                        else -> if (isEn) "Not added" else "যুক্ত নেই"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (isConfirmed) M3Tertiary else M3OnSurfaceVariant
                    ),
                    modifier = Modifier.testTag("fingerprint_slot_${slotNumber}_status")
                )
            }

            if (isConfirmed && isPinSet) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    M3PillBadge(
                        text = if (isEn) "Active" else "চালু",
                        containerColor = M3TertiaryContainer,
                        contentColor = M3OnTertiaryContainer,
                        modifier = Modifier.testTag("fingerprint_slot_${slotNumber}_confirmed_badge")
                    )

                    val removePressState = rememberM3ExpressivePress(
                        pressedScale = 0.89f,
                        restingCorner = 50.dp,
                        pressedCorner = 14.dp
                    )
                    Surface(
                        onClick = onRemoveClick,
                        interactionSource = removePressState.interactionSource,
                        shape = RoundedCornerShape(removePressState.cornerRadius),
                        color = M3ErrorContainer,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 38.dp)
                            .graphicsLayer {
                                scaleX = removePressState.scale
                                scaleY = removePressState.scale
                            }
                            .testTag("remove_fingerprint_slot_$slotNumber")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = if (isEn) "Remove" else "মুছুন",
                                tint = M3OnErrorContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isEn) "Remove" else "মুছুন",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = M3OnErrorContainer
                                )
                            )
                        }
                    }
                }
            } else {
                val enrollPressState = rememberM3ExpressivePress(
                    pressedScale = 0.89f,
                    restingCorner = 50.dp,
                    pressedCorner = 14.dp
                )
                Surface(
                    onClick = onEnrollClick,
                    interactionSource = enrollPressState.interactionSource,
                    shape = RoundedCornerShape(enrollPressState.cornerRadius),
                    color = if (isPinSet) M3PrimaryContainer else M3SurfaceContainerHigh,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 38.dp)
                        .graphicsLayer {
                            scaleX = enrollPressState.scale
                            scaleY = enrollPressState.scale
                        }
                        .testTag("enroll_fingerprint_slot_$slotNumber")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isPinSet) Icons.Outlined.Fingerprint else Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = if (isPinSet) M3OnPrimaryContainer else M3OnSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isEn) "Add" else "যুক্ত করুন",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = if (isPinSet) M3OnPrimaryContainer else M3OnSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PinBoxesTypingRow(
    title: String,
    pinValue: String,
    isSelected: Boolean,
    onSelect: () -> Unit,
    testTag: String,
    pinLength: Int = AppLockManager.PIN_LENGTH,
    isError: Boolean = false
) {
    val lang = LocalAppLanguage.current
    val isEn = lang == AppLanguage.ENGLISH

    M3TonalCard(
        containerColor = M3Surface,
        cornerRadius = 20.dp,
        borderColor = when {
            isError -> M3Error
            isSelected -> M3Primary
            else -> null
        },
        onClick = onSelect,
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = M3OnSurface
                    )
                )
                if (isSelected) {
                    M3PillBadge(
                        text = if (isEn) "Typing" else "টাইপ করুন",
                        containerColor = M3PrimaryContainer,
                        contentColor = M3OnPrimaryContainer
                    )
                }
            }

            Row(
                modifier = Modifier
                    .widthIn(max = if (pinLength <= 4) 268.dp else 312.dp)
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(if (pinLength > 4) 8.dp else 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until pinLength) {
                    val ch = pinValue.getOrNull(i)
                    val isFilled = ch != null
                    val isCursorSlot = isSelected && i == pinValue.length
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = when {
                            isFilled -> M3PrimaryContainer
                            isCursorSlot -> M3PrimaryTint
                            else -> M3SurfaceContainerLow
                        },
                        border = if (isCursorSlot) BorderStroke(1.5.dp, M3Primary) else null,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isFilled) {
                                Text(
                                    text = if (isSelected) BengaliUtils.formatDigits(ch.toString(), lang) else "●",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = M3OnPrimaryContainer,
                                        fontSize = 21.sp
                                    )
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isCursorSlot) M3Primary
                                            else M3OnSurfaceVariant.copy(alpha = 0.35f)
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

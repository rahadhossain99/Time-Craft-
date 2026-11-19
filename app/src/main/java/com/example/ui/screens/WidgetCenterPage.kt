package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AlarmEntity
import com.example.ui.components.M3ExpressiveIconButton
import com.example.ui.components.M3ExpressiveSurfaceButton
import com.example.ui.components.M3PillBadge
import com.example.ui.components.M3PrimaryPillButton
import com.example.ui.components.M3TonalCard
import com.example.ui.components.M3TonalPillButton
import com.example.ui.components.TabularDigitsText
import com.example.ui.theme.M3Background
import com.example.ui.theme.M3OnPrimary
import com.example.ui.theme.M3OnPrimaryContainer
import com.example.ui.theme.M3OnSurface
import com.example.ui.theme.M3OnSurfaceVariant
import com.example.ui.theme.M3OnTertiaryContainer
import com.example.ui.theme.M3OutlineVariant
import com.example.ui.theme.M3Primary
import com.example.ui.theme.M3PrimaryContainer
import com.example.ui.theme.M3Surface
import com.example.ui.theme.M3SurfaceContainerHigh
import com.example.ui.theme.M3SurfaceContainerLow
import com.example.ui.theme.M3TertiaryContainer
import com.example.ui.theme.MonoDigitsFontFamily
import androidx.compose.ui.text.TextStyle
import com.example.util.AppLanguage
import com.example.util.BengaliUtils
import com.example.util.LocalAppLanguage
import com.example.util.SoundAndHaptics
import com.example.viewmodel.StopwatchUiState
import com.example.viewmodel.TimerUiState
import com.example.widget.BauhausWidgetType
import com.example.widget.WidgetInteractiveEngine

private val TabularNumStyle: TextStyle
    get() = TextStyle(
        fontFamily = MonoDigitsFontFamily,
        fontFeatureSettings = "tnum"
    )

private val GoogleWidgetSurface: Color get() = M3SurfaceContainerLow
private val GoogleWidgetBorder: Color get() = M3OutlineVariant
private val GoogleWidgetPrimaryBlue: Color get() = M3Primary
private val GoogleWidgetBlueContainer: Color get() = M3PrimaryContainer
private val GoogleWidgetOnBlueContainer: Color get() = M3OnPrimaryContainer
private val GoogleWidgetNeutralPill: Color get() = M3SurfaceContainerHigh

/**
 * Pure Google Pixel Material 3 Expressive Widget Center Page.
 * Showcases all 3 redesigned Google Clock style Home Screen Widgets with live interactive controls
 * and one-tap home screen pinning.
 */
@Composable
fun WidgetCenterPage(
    alarms: List<AlarmEntity>,
    timerState: TimerUiState,
    stopwatchState: StopwatchUiState,
    onToggleAlarm: (AlarmEntity, Boolean) -> Unit,
    onTimerAddMinutes: (Int) -> Unit,
    onTimerToggle: () -> Unit,
    onTimerReset: () -> Unit,
    onStopwatchToggle: () -> Unit,
    onStopwatchLapOrReset: () -> Unit,
    onStopwatchReset: () -> Unit,
    onBack: () -> Unit,
    currentTimeMillis: Long = System.currentTimeMillis()
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isEn = lang == AppLanguage.ENGLISH

    var pinStatusBanner by remember { mutableStateOf<String?>(null) }
    var selectedAlarmIdx by remember(alarms.size) { mutableIntStateOf(0) }
    val safeAlarmIdx = if (alarms.isEmpty()) 0 else selectedAlarmIdx.coerceIn(0, alarms.size - 1)
    val currentAlarm = alarms.getOrNull(safeAlarmIdx)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(M3Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("widget_center_page")
    ) {
        // Google Material 3 Top App Bar
        Surface(color = M3Surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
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
                            .testTag("close_widget_center_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (isEn) "Back" else "পেছনে যান",
                            tint = M3OnSurface
                        )
                    }
                    Column {
                        Text(
                            text = if (isEn) "Google Clock Widgets" else "গুগল ক্লক উইজেটসমূহ",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = M3OnSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Text(
                            text = if (isEn) "Material You interactive home widgets" else "হোম স্ক্রিনের জন্য ৩টি প্রিমিয়াম গুগল উইজেট",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = M3OnSurfaceVariant
                            )
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = GoogleWidgetBlueContainer,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Widgets,
                            contentDescription = null,
                            tint = GoogleWidgetPrimaryBlue,
                            modifier = Modifier.size(20.dp)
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = pinStatusBanner != null,
                enter = expandVertically(
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 460f)
                ) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(150)) + fadeOut(tween(130))
            ) {
                pinStatusBanner?.let { bannerText ->
                    M3TonalCard(
                        containerColor = M3TertiaryContainer,
                        cornerRadius = 18.dp,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 520.dp)
                    ) {
                        Text(
                            text = bannerText,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = M3OnTertiaryContainer,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }

            // 1. GOOGLE PIXEL SMART ALARM WIDGET PREVIEW
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = GoogleWidgetSurface,
                border = BorderStroke(1.dp, GoogleWidgetBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .testTag("widget_card_alarm")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header Row: Tonal Chip + Index Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GoogleWidgetBlueContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Alarm,
                                    contentDescription = null,
                                    tint = GoogleWidgetPrimaryBlue,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (isEn) "Smart Alarm" else "স্মার্ট অ্যালার্ম",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = GoogleWidgetPrimaryBlue,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GoogleWidgetNeutralPill
                        ) {
                            Text(
                                text = if (alarms.isEmpty()) {
                                    "${BengaliUtils.formatNumber(0, lang)}/${BengaliUtils.formatNumber(0, lang)}"
                                } else {
                                    val idxTxt = BengaliUtils.formatNumber(safeAlarmIdx + 1, lang)
                                    val totTxt = BengaliUtils.formatNumber(alarms.size, lang)
                                    if (isEn) "Alarm $idxTxt/$totTxt" else "অ্যালার্ম $idxTxt/$totTxt"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = M3OnSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // Floating Hero Time Card
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = M3Surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (currentAlarm != null) {
                                val (timeStr, amPm) = BengaliUtils.formatAlarmTime12Hr(
                                    currentAlarm.hour24,
                                    currentAlarm.minute,
                                    lang
                                )
                                val localizedLabel = BengaliUtils.localizeAlarmLabel(currentAlarm.label, lang)
                                val daysSummary = BengaliUtils.formatDaysSummary(currentAlarm.getDaysSet(), lang)

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(
                                            text = timeStr,
                                            style = MaterialTheme.typography.headlineMedium.merge(TabularNumStyle).copy(
                                                color = M3OnSurface,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 32.sp
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = amPm,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = GoogleWidgetPrimaryBlue,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.padding(bottom = 4.dp)
                                        )
                                    }

                                    Text(
                                        text = "$localizedLabel • $daysSummary",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = M3OnSurfaceVariant,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }

                                val remMs = BengaliUtils.computeAlarmRemainingMillis(
                                    hour24 = currentAlarm.hour24,
                                    minute = currentAlarm.minute,
                                    daysSet = currentAlarm.getDaysSet(),
                                    nowMillis = currentTimeMillis
                                )

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (currentAlarm.isEnabled) GoogleWidgetBlueContainer else GoogleWidgetNeutralPill,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = if (currentAlarm.isEnabled) {
                                            "⏳ ${BengaliUtils.formatAlarmLiveCountdown(remMs, compact = false, lang = lang)}"
                                        } else {
                                            if (isEn) "Alarm is off • Tap below to enable" else "অ্যালার্মটি বন্ধ আছে • চালু করতে নিচে ট্যাপ করুন"
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelMedium.merge(TabularNumStyle).copy(
                                            color = if (currentAlarm.isEnabled) GoogleWidgetOnBlueContainer else M3OnSurfaceVariant,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = if (isEn) "No alarms set" else "কোনো অ্যালার্ম নেই",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = M3OnSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }

                    // Bottom Pill Controls Row (Prev | Active Toggle | Next)
                    if (currentAlarm != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            M3ExpressiveSurfaceButton(
                                onClick = {
                                    if (alarms.isNotEmpty()) {
                                        selectedAlarmIdx = if (safeAlarmIdx - 1 < 0) alarms.size - 1 else safeAlarmIdx - 1
                                    }
                                },
                                restingCorner = 50.dp,
                                pressedCorner = 12.dp,
                                pressedScale = 0.88f,
                                containerColor = GoogleWidgetBlueContainer,
                                contentColor = GoogleWidgetPrimaryBlue,
                                modifier = Modifier
                                    .width(48.dp)
                                    .height(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronLeft,
                                        contentDescription = if (isEn) "Previous" else "পূর্ববর্তী",
                                        tint = GoogleWidgetPrimaryBlue
                                    )
                                }
                            }

                            M3ExpressiveSurfaceButton(
                                onClick = {
                                    onToggleAlarm(currentAlarm, !currentAlarm.isEnabled)
                                },
                                restingCorner = if (currentAlarm.isEnabled) 50.dp else 18.dp,
                                pressedCorner = 12.dp,
                                pressedScale = 0.92f,
                                containerColor = if (currentAlarm.isEnabled) GoogleWidgetPrimaryBlue else GoogleWidgetNeutralPill,
                                contentColor = if (currentAlarm.isEnabled) M3OnPrimary else M3OnSurface,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (currentAlarm.isEnabled) {
                                            if (isEn) "Active ✓" else "চালু আছে ✓"
                                        } else {
                                            if (isEn) "Off" else "বন্ধ আছে"
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = if (currentAlarm.isEnabled) M3OnPrimary else M3OnSurface,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }

                            M3ExpressiveSurfaceButton(
                                onClick = {
                                    if (alarms.isNotEmpty()) {
                                        selectedAlarmIdx = (safeAlarmIdx + 1) % alarms.size
                                    }
                                },
                                restingCorner = 50.dp,
                                pressedCorner = 12.dp,
                                pressedScale = 0.88f,
                                containerColor = GoogleWidgetBlueContainer,
                                contentColor = GoogleWidgetPrimaryBlue,
                                modifier = Modifier
                                    .width(48.dp)
                                    .height(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = if (isEn) "Next" else "পরবর্তী",
                                        tint = GoogleWidgetPrimaryBlue
                                    )
                                }
                            }
                        }
                    }

                    // Pin to Home Screen Button
                    M3PrimaryPillButton(
                        onClick = {
                            WidgetInteractiveEngine.requestPinSpecificWidget(context, BauhausWidgetType.ALARM)
                            pinStatusBanner = if (isEn) {
                                "✓ Tap 'Add' in the popup to pin the Alarm widget to Home screen"
                            } else {
                                "✓ হোম স্ক্রিনে অ্যালার্ম উইজেট যুক্ত করতে কনফার্ম চাপুন"
                            }
                        },
                        containerColor = GoogleWidgetPrimaryBlue,
                        contentColor = M3OnPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("pin_alarm_widget_btn")
                    ) {
                        Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "Add Alarm Widget to Home" else "হোম স্ক্রিনে অ্যালার্ম উইজেট যুক্ত করুন",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = M3OnPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }

            // 2. GOOGLE PIXEL FOCUS TIMER WIDGET PREVIEW
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = GoogleWidgetSurface,
                border = BorderStroke(1.dp, GoogleWidgetBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .testTag("widget_card_timer")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GoogleWidgetBlueContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.HourglassEmpty,
                                    contentDescription = null,
                                    tint = GoogleWidgetPrimaryBlue,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (isEn) "Focus Timer" else "ফোকাস টাইমার",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = GoogleWidgetPrimaryBlue,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (timerState.isRunning) GoogleWidgetBlueContainer else GoogleWidgetNeutralPill
                        ) {
                            Text(
                                text = when {
                                    timerState.isRunning -> if (isEn) "Running ●" else "চলমান ●"
                                    timerState.remainingMillis > 0L -> if (isEn) "Paused" else "বিরতি"
                                    else -> if (isEn) "Ready" else "প্রস্তুত"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (timerState.isRunning) GoogleWidgetPrimaryBlue else M3OnSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // Floating Countdown Card
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = M3Surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            TabularDigitsText(
                                text = BengaliUtils.formatCountdownHMS(timerState.remainingMillis, lang),
                                digitCellWidth = 22.dp,
                                colonCellWidth = 10.dp,
                                animateDigits = true,
                                style = MaterialTheme.typography.headlineLarge.merge(TabularNumStyle).copy(
                                    color = M3OnSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 32.sp
                                )
                            )
                        }
                    }

                    // Interactive Google Pill Controls: +1m | +5m | Start/Pause | Reset
                    val widgetTimerStartWeight by animateFloatAsState(
                        targetValue = if (timerState.isRunning) 1.32f else 1.15f,
                        animationSpec = spring(dampingRatio = 0.58f, stiffness = 420f),
                        label = "widgetTimerStartWeight"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        M3ExpressiveSurfaceButton(
                            onClick = { onTimerAddMinutes(1) },
                            restingCorner = 50.dp,
                            pressedCorner = 12.dp,
                            pressedScale = 0.90f,
                            containerColor = GoogleWidgetBlueContainer,
                            contentColor = GoogleWidgetOnBlueContainer,
                            modifier = Modifier
                                .weight(0.88f)
                                .height(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (isEn) "+1m" else "+১ মিঃ",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = GoogleWidgetOnBlueContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        M3ExpressiveSurfaceButton(
                            onClick = { onTimerAddMinutes(5) },
                            restingCorner = 50.dp,
                            pressedCorner = 12.dp,
                            pressedScale = 0.90f,
                            containerColor = GoogleWidgetBlueContainer,
                            contentColor = GoogleWidgetOnBlueContainer,
                            modifier = Modifier
                                .weight(0.88f)
                                .height(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (isEn) "+5m" else "+৫ মিঃ",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = GoogleWidgetOnBlueContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        M3ExpressiveSurfaceButton(
                            onClick = onTimerToggle,
                            restingCorner = if (timerState.isRunning) 16.dp else 50.dp,
                            pressedCorner = 12.dp,
                            pressedScale = 0.90f,
                            containerColor = GoogleWidgetPrimaryBlue,
                            contentColor = M3OnPrimary,
                            modifier = Modifier
                                .weight(widgetTimerStartWeight)
                                .height(38.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (timerState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = M3OnPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (timerState.isRunning) {
                                        if (isEn) "Pause" else "বিরতি"
                                    } else {
                                        if (isEn) "Start" else "শুরু"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = M3OnPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        M3ExpressiveSurfaceButton(
                            onClick = onTimerReset,
                            restingCorner = 50.dp,
                            pressedCorner = 12.dp,
                            pressedScale = 0.90f,
                            containerColor = GoogleWidgetNeutralPill,
                            contentColor = M3OnSurfaceVariant,
                            modifier = Modifier
                                .weight(0.86f)
                                .height(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (isEn) "Reset" else "রিসেট",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = M3OnSurfaceVariant,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }

                    M3PrimaryPillButton(
                        onClick = {
                            WidgetInteractiveEngine.requestPinSpecificWidget(context, BauhausWidgetType.TIMER)
                            pinStatusBanner = if (isEn) {
                                "✓ Tap 'Add' in the popup to pin the Timer widget to Home screen"
                            } else {
                                "✓ হোম স্ক্রিনে টাইমার উইজেট যুক্ত করতে কনফার্ম চাপুন"
                            }
                        },
                        containerColor = GoogleWidgetPrimaryBlue,
                        contentColor = M3OnPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("pin_timer_widget_btn")
                    ) {
                        Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "Add Timer Widget to Home" else "হোম স্ক্রিনে টাইমার উইজেট যুক্ত করুন",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = M3OnPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }

            // 3. GOOGLE PIXEL STOPWATCH WIDGET PREVIEW
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = GoogleWidgetSurface,
                border = BorderStroke(1.dp, GoogleWidgetBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .testTag("widget_card_stopwatch")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GoogleWidgetBlueContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Timer,
                                    contentDescription = null,
                                    tint = GoogleWidgetPrimaryBlue,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (isEn) "Stopwatch" else "স্টপওয়াচ",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = GoogleWidgetPrimaryBlue,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        val lapsStr = BengaliUtils.formatNumber(stopwatchState.totalLapsCount, lang)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (stopwatchState.isRunning) GoogleWidgetBlueContainer else GoogleWidgetNeutralPill
                        ) {
                            Text(
                                text = if (isEn) "Laps: $lapsStr" else "মোট ল্যাপ: $lapsStr",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (stopwatchState.isRunning) GoogleWidgetPrimaryBlue else M3OnSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // Floating Stopwatch Readout Card
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = M3Surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            TabularDigitsText(
                                text = BengaliUtils.formatStopwatchMain(stopwatchState.elapsedMillis, lang),
                                digitCellWidth = 22.dp,
                                colonCellWidth = 10.dp,
                                animateDigits = true,
                                style = MaterialTheme.typography.headlineLarge.merge(TabularNumStyle).copy(
                                    color = M3OnSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 32.sp
                                )
                            )
                        }
                    }

                    // Interactive Google Pill Controls: Start/Pause | Lap | Reset
                    val widgetStopwatchStartWeight by animateFloatAsState(
                        targetValue = if (stopwatchState.isRunning) 1.38f else 1.2f,
                        animationSpec = spring(dampingRatio = 0.58f, stiffness = 420f),
                        label = "widgetStopwatchStartWeight"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        M3ExpressiveSurfaceButton(
                            onClick = onStopwatchToggle,
                            restingCorner = if (stopwatchState.isRunning) 16.dp else 50.dp,
                            pressedCorner = 12.dp,
                            pressedScale = 0.90f,
                            containerColor = GoogleWidgetPrimaryBlue,
                            contentColor = M3OnPrimary,
                            modifier = Modifier
                                .weight(widgetStopwatchStartWeight)
                                .height(38.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (stopwatchState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = M3OnPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (stopwatchState.isRunning) {
                                        if (isEn) "Pause" else "থামুন"
                                    } else {
                                        if (isEn) "Start" else "শুরু"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = M3OnPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        M3ExpressiveSurfaceButton(
                            onClick = onStopwatchLapOrReset,
                            restingCorner = 50.dp,
                            pressedCorner = 12.dp,
                            pressedScale = 0.90f,
                            containerColor = GoogleWidgetBlueContainer,
                            contentColor = GoogleWidgetOnBlueContainer,
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Flag,
                                    contentDescription = null,
                                    tint = GoogleWidgetOnBlueContainer,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isEn) "Lap" else "ল্যাপ",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = GoogleWidgetOnBlueContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        M3ExpressiveSurfaceButton(
                            onClick = onStopwatchReset,
                            restingCorner = 50.dp,
                            pressedCorner = 12.dp,
                            pressedScale = 0.90f,
                            containerColor = GoogleWidgetNeutralPill,
                            contentColor = M3OnSurfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = M3OnSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isEn) "Reset" else "রিসেট",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = M3OnSurfaceVariant,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }

                    M3PrimaryPillButton(
                        onClick = {
                            WidgetInteractiveEngine.requestPinSpecificWidget(context, BauhausWidgetType.STOPWATCH)
                            pinStatusBanner = if (isEn) {
                                "✓ Tap 'Add' in the popup to pin the Stopwatch widget to Home screen"
                            } else {
                                "✓ হোম স্ক্রিনে স্টপওয়াচ উইজেট যুক্ত করতে কনফার্ম চাপুন"
                            }
                        },
                        containerColor = GoogleWidgetPrimaryBlue,
                        contentColor = M3OnPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("pin_stopwatch_widget_btn")
                    ) {
                        Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "Add Stopwatch Widget to Home" else "হোম স্ক্রিনে স্টপওয়াচ উইজেট যুক্ত করুন",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = M3OnPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.NetworkPing
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ConnectionStatus
import com.example.model.SpeedTestPhase
import com.example.ui.components.SpeedStabilitySparkline
import com.example.ui.components.SpeedometerGauge
import com.example.ui.theme.AmberSteel
import com.example.ui.theme.BrushedAluminum
import com.example.ui.theme.BrushedSteelElevated
import com.example.ui.theme.CarbonBlack
import com.example.ui.theme.ChromeSilver
import com.example.ui.theme.CoralSteel
import com.example.ui.theme.DeepNavyBlack
import com.example.ui.theme.EmeraldSteel
import com.example.ui.theme.GunmetalSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSteelText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlatinumHighlight
import com.example.ui.theme.SilverEdgeBorder
import com.example.ui.theme.SteelCardSurface
import com.example.ui.theme.SubtleSteelBorder
import com.example.viewmodel.DaniVpnUiState
import java.util.Locale

@Composable
fun SpeedTestScreen(
    uiState: DaniVpnUiState,
    onBackToHome: () -> Unit,
    onStartSpeedTest: () -> Unit,
    onStopSpeedTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToHome)

    val speedState = uiState.speedTestState
    val scrollState = rememberScrollState()

    val animatedProgress by animateFloatAsState(
        targetValue = speedState.progress,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "speed_test_overall_progress"
    )

    val phaseAccentColor = when (speedState.phase) {
        SpeedTestPhase.PING -> AmberSteel
        SpeedTestPhase.DOWNLOAD -> EmeraldSteel
        SpeedTestPhase.UPLOAD -> ChromeSilver
        SpeedTestPhase.COMPLETED -> EmeraldSteel
        SpeedTestPhase.ERROR -> CoralSteel
        SpeedTestPhase.IDLE -> ChromeSilver
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianBlack, DeepNavyBlack, CarbonBlack, ObsidianBlack)
                )
            )
            .testTag("speed_test_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(scrollState)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackToHome,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SteelCardSurface)
                            .border(1.dp, SilverEdgeBorder, RoundedCornerShape(12.dp))
                            .testTag("speed_test_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = stringResource(R.string.back_to_home_desc),
                            tint = PlatinumHighlight
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.speed_test_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = PlatinumHighlight
                        )
                        Text(
                            text = stringResource(R.string.speed_test_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSteelText,
                            fontSize = 11.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = GunmetalSurface,
                    border = BorderStroke(
                        1.dp,
                        if (uiState.connectionStatus == ConnectionStatus.CONNECTED) EmeraldSteel.copy(alpha = 0.7f)
                        else SubtleSteelBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (uiState.connectionStatus == ConnectionStatus.CONNECTED) EmeraldSteel
                                    else ChromeSilver
                                )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (uiState.connectionStatus == ConnectionStatus.CONNECTED) {
                                uiState.selectedServer.countryNameFa
                            } else {
                                "شبکه مستقیم"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = PlatinumHighlight,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SteelCardSurface.copy(alpha = 0.85f)),
                border = BorderStroke(
                    width = 1.2.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(SilverEdgeBorder, SubtleSteelBorder, CarbonBlack)
                    )
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = null,
                                tint = ChromeSilver,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = speedState.testedServerLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrushedAluminum,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        if (speedState.peakSpeedMbps > 0f) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = "Peak: ${String.format(Locale.US, "%.1f", speedState.peakSpeedMbps)} Mbps",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ChromeSilver,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    SpeedometerGauge(
                        liveSpeedMbps = speedState.liveSpeedMbps,
                        phase = speedState.phase,
                        isRunning = speedState.isRunning,
                        pingMs = speedState.pingMs,
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .padding(vertical = 4.dp)
                    )

                    Text(
                        text = speedState.stageLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PlatinumHighlight,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("speed_test_stage_label")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = phaseAccentColor,
                        trackColor = CarbonBlack
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    SpeedStabilitySparkline(
                        samples = speedState.speedSamples,
                        accentColor = phaseAccentColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            AnimatedVisibility(
                visible = speedState.errorMessage != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("speed_test_error_card"),
                    shape = RoundedCornerShape(14.dp),
                    color = CoralSteel.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, CoralSteel.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = CoralSteel,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = speedState.errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = PlatinumHighlight,
                            fontSize = 12.sp,
                            lineHeight = 19.sp
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SpeedResultMetricCard(
                    title = "پینگ (Ping)",
                    value = speedState.pingMs?.toString() ?: "--",
                    unit = "ms",
                    subtitle = speedState.jitterMs?.let { "Jitter: ${it}ms" } ?: "تاخیر شبکه",
                    icon = Icons.Default.NetworkPing,
                    accentColor = AmberSteel,
                    isHighlighted = speedState.phase == SpeedTestPhase.PING,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("speed_result_ping_card")
                )

                SpeedResultMetricCard(
                    title = "دانلود",
                    value = speedState.downloadMbps?.let { String.format(Locale.US, "%.1f", it) } ?: "--",
                    unit = "Mbps",
                    subtitle = "دریافت داده",
                    icon = Icons.Default.ArrowDownward,
                    accentColor = EmeraldSteel,
                    isHighlighted = speedState.phase == SpeedTestPhase.DOWNLOAD,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("speed_result_download_card")
                )

                SpeedResultMetricCard(
                    title = "آپلود",
                    value = speedState.uploadMbps?.let { String.format(Locale.US, "%.1f", it) } ?: "--",
                    unit = "Mbps",
                    subtitle = "ارسال داده",
                    icon = Icons.Default.ArrowUpward,
                    accentColor = ChromeSilver,
                    isHighlighted = speedState.phase == SpeedTestPhase.UPLOAD,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("speed_result_upload_card")
                )
            }

            AnimatedVisibility(
                visible = speedState.phase == SpeedTestPhase.COMPLETED && speedState.downloadMbps != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                val dl = speedState.downloadMbps ?: 0f
                val ping = speedState.pingMs ?: 100
                val qualitySummary = when {
                    dl >= 40f && ping <= 80 -> "کیفیت اتصال عالی • مناسب استریم 4K و بازی آنلاین بدون لگ"
                    dl >= 15f && ping <= 130 -> "کیفیت اتصال خوب • مناسب ویدیو HD، تماس تصویری و وب‌گردی سریع"
                    dl >= 5f -> "کیفیت اتصال متوسط • مناسب وب‌گردی و پیام‌رسان‌ها"
                    else -> "سرعت شبکه پایین است • پیشنهاد می‌شود سرور سریع‌تری انتخاب کنید"
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .testTag("speed_test_summary_banner"),
                    shape = RoundedCornerShape(14.dp),
                    color = GunmetalSurface,
                    border = BorderStroke(1.dp, EmeraldSteel.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = qualitySummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PlatinumHighlight,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = {
                    if (speedState.isRunning) onStopSpeedTest() else onStartSpeedTest()
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (speedState.isRunning) GunmetalSurface else BrushedSteelElevated,
                    contentColor = PlatinumHighlight
                ),
                border = BorderStroke(
                    width = 1.4.dp,
                    brush = Brush.horizontalGradient(
                        colors = if (speedState.isRunning) {
                            listOf(CoralSteel, SilverEdgeBorder, CoralSteel)
                        } else {
                            listOf(PlatinumHighlight, ChromeSilver, PlatinumHighlight)
                        }
                    )
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("speed_test_primary_button")
            ) {
                Icon(
                    imageVector = when {
                        speedState.isRunning -> Icons.Default.Stop
                        speedState.phase == SpeedTestPhase.COMPLETED || speedState.phase == SpeedTestPhase.ERROR -> Icons.Default.Refresh
                        else -> Icons.Default.PlayArrow
                    },
                    contentDescription = null,
                    tint = if (speedState.isRunning) CoralSteel else PlatinumHighlight,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when {
                        speedState.isRunning -> "توقف تست سرعت"
                        speedState.phase == SpeedTestPhase.COMPLETED -> "تست مجدد سرعت"
                        speedState.phase == SpeedTestPhase.ERROR -> "تلاش مجدد"
                        else -> "شروع تست سرعت"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = PlatinumHighlight,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SpeedResultMetricCard(
    title: String,
    value: String,
    unit: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (isHighlighted) BrushedSteelElevated else GunmetalSurface,
        border = BorderStroke(
            width = if (isHighlighted) 1.4.dp else 1.dp,
            color = if (isHighlighted) accentColor else SubtleSteelBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(CarbonBlack)
                    .border(1.dp, accentColor.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = BrushedAluminum,
                fontSize = 11.sp,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(4.dp))

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        ),
                        color = PlatinumHighlight,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.labelMedium,
                        color = accentColor,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedSteelText,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

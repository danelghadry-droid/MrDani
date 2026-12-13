package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SpeedTestPhase
import com.example.ui.theme.AmberSteel
import com.example.ui.theme.BrushedAluminum
import com.example.ui.theme.CarbonBlack
import com.example.ui.theme.ChromeSilver
import com.example.ui.theme.CoralSteel
import com.example.ui.theme.EmeraldSteel
import com.example.ui.theme.GunmetalSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSteelText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlatinumHighlight
import com.example.ui.theme.SilverEdgeBorder
import com.example.ui.theme.SubtleSteelBorder
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val GAUGE_TICKS_MBPS = listOf(0f, 5f, 10f, 25f, 50f, 100f, 250f, 500f)

fun mapSpeedToGaugeFraction(speedMbps: Float): Float {
    if (speedMbps <= 0f) return 0f
    val maxTick = GAUGE_TICKS_MBPS.last()
    if (speedMbps >= maxTick) return 1f
    val segments = GAUGE_TICKS_MBPS.size - 1
    for (i in 0 until segments) {
        val low = GAUGE_TICKS_MBPS[i]
        val high = GAUGE_TICKS_MBPS[i + 1]
        if (speedMbps <= high) {
            val localFraction = (speedMbps - low) / (high - low)
            return ((i + localFraction) / segments.toFloat()).coerceIn(0f, 1f)
        }
    }
    return 1f
}

@Composable
fun SpeedometerGauge(
    liveSpeedMbps: Float,
    phase: SpeedTestPhase,
    isRunning: Boolean,
    pingMs: Int?,
    modifier: Modifier = Modifier
) {
    val targetFraction = mapSpeedToGaugeFraction(liveSpeedMbps)

    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessLow
        ),
        label = "speedometer_needle_fraction"
    )

    val animatedDisplayedMbps by animateFloatAsState(
        targetValue = liveSpeedMbps,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "speedometer_number_value"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "speedometer_ambient")
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "speedometer_pulse_glow"
    )

    val pingRadarAngle by infiniteTransition.animateFloat(
        initialValue = 150f,
        targetValue = 390f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ping_radar_sweep"
    )

    val textMeasurer = rememberTextMeasurer()

    val accentColor = when (phase) {
        SpeedTestPhase.PING -> AmberSteel
        SpeedTestPhase.DOWNLOAD -> EmeraldSteel
        SpeedTestPhase.UPLOAD -> ChromeSilver
        SpeedTestPhase.COMPLETED -> EmeraldSteel
        SpeedTestPhase.ERROR -> CoralSteel
        SpeedTestPhase.IDLE -> ChromeSilver
    }

    val matteWhite = Color(0xFFF8FAFC)
    val brightSilver = Color(0xFFE2E8F0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.06f)
            .testTag("speedometer_gauge"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            val center = Offset(size.width / 2f, size.height * 0.54f)
            val radius = (minOf(size.width, size.height) * 0.44f)
            val startAngle = 150f
            val sweepTotal = 240f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = if (isRunning) 0.16f * pulseGlow else 0.08f),
                        ChromeSilver.copy(alpha = 0.04f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius * 1.18f
                ),
                radius = radius * 1.18f,
                center = center
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1D2430),
                        Color(0xFF121720),
                        Color(0xFF0A0D13)
                    ),
                    center = center,
                    radius = radius * 0.96f
                ),
                radius = radius * 0.96f,
                center = center
            )

            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        matteWhite.copy(alpha = 0.55f),
                        SilverEdgeBorder.copy(alpha = 0.35f),
                        SubtleSteelBorder.copy(alpha = 0.65f)
                    )
                ),
                radius = radius * 0.96f,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )

            val arcRadius = radius * 0.84f
            val arcTopLeft = Offset(center.x - arcRadius, center.y - arcRadius)
            val arcSize = Size(arcRadius * 2f, arcRadius * 2f)

            drawArc(
                color = CarbonBlack,
                startAngle = startAngle,
                sweepAngle = sweepTotal,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
            )

            drawArc(
                color = SubtleSteelBorder.copy(alpha = 0.55f),
                startAngle = startAngle,
                sweepAngle = sweepTotal,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
            )

            val activeSweep = (sweepTotal * animatedFraction).coerceIn(0f, sweepTotal)
            if (phase == SpeedTestPhase.PING && isRunning) {
                drawArc(
                    color = AmberSteel.copy(alpha = 0.28f),
                    startAngle = (pingRadarAngle - 24f).coerceAtLeast(startAngle),
                    sweepAngle = 48f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = AmberSteel,
                    startAngle = (pingRadarAngle - 16f).coerceAtLeast(startAngle),
                    sweepAngle = 32f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                )
            } else if (activeSweep > 0.5f) {
                drawArc(
                    color = accentColor.copy(alpha = 0.25f),
                    startAngle = startAngle,
                    sweepAngle = activeSweep,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.sweepGradient(
                        0.0f to SilverEdgeBorder,
                        0.45f to brightSilver,
                        0.75f to accentColor,
                        1.0f to matteWhite,
                        center = center
                    ),
                    startAngle = startAngle,
                    sweepAngle = activeSweep,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            val totalMajor = GAUGE_TICKS_MBPS.size
            val minorPerMajor = 4
            val totalTicks = (totalMajor - 1) * minorPerMajor

            for (i in 0..totalTicks) {
                val frac = i.toFloat() / totalTicks.toFloat()
                val angleDeg = startAngle + (sweepTotal * frac)
                val angleRad = angleDeg * (PI / 180.0)
                val isMajor = (i % minorPerMajor == 0)

                val outerTickR = radius * 0.72f
                val innerTickR = if (isMajor) radius * 0.61f else radius * 0.66f
                val startPt = Offset(
                    center.x + (cos(angleRad) * innerTickR).toFloat(),
                    center.y + (sin(angleRad) * innerTickR).toFloat()
                )
                val endPt = Offset(
                    center.x + (cos(angleRad) * outerTickR).toFloat(),
                    center.y + (sin(angleRad) * outerTickR).toFloat()
                )

                val isTickActive = frac <= animatedFraction + 0.01f && animatedFraction > 0.005f
                drawLine(
                    color = when {
                        isTickActive && isMajor -> matteWhite
                        isTickActive -> accentColor.copy(alpha = 0.85f)
                        isMajor -> BrushedAluminum.copy(alpha = 0.75f)
                        else -> SubtleSteelBorder.copy(alpha = 0.65f)
                    },
                    start = startPt,
                    end = endPt,
                    strokeWidth = if (isMajor) 2.2.dp.toPx() else 1.2.dp.toPx(),
                    cap = StrokeCap.Round
                )

                if (isMajor) {
                    val tickIndex = i / minorPerMajor
                    val labelText = GAUGE_TICKS_MBPS[tickIndex].toInt().toString()
                    val labelR = radius * 0.49f
                    val measured = textMeasurer.measure(
                        text = labelText,
                        style = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = if (isTickActive) FontWeight.Bold else FontWeight.Medium,
                            color = if (isTickActive) matteWhite else MutedSteelText
                        )
                    )
                    val tx = center.x + (cos(angleRad) * labelR).toFloat() - (measured.size.width / 2f)
                    val ty = center.y + (sin(angleRad) * labelR).toFloat() - (measured.size.height / 2f)
                    drawText(
                        textLayoutResult = measured,
                        topLeft = Offset(tx, ty)
                    )
                }
            }

            val needleAngleDeg = if (phase == SpeedTestPhase.PING && isRunning) {
                startAngle + 8f + ((pingRadarAngle - startAngle) * 0.08f)
            } else {
                startAngle + (sweepTotal * animatedFraction)
            }
            val needleRad = needleAngleDeg * (PI / 180.0)
            val perpRad = (needleAngleDeg + 90f) * (PI / 180.0)

            val needleTipR = radius * 0.75f
            val needleTailR = radius * 0.14f
            val needleBaseHalfW = 4.2.dp.toPx()

            val tipPoint = Offset(
                center.x + (cos(needleRad) * needleTipR).toFloat(),
                center.y + (sin(needleRad) * needleTipR).toFloat()
            )
            val tailPoint = Offset(
                center.x - (cos(needleRad) * needleTailR).toFloat(),
                center.y - (sin(needleRad) * needleTailR).toFloat()
            )
            val baseLeft = Offset(
                center.x + (cos(perpRad) * needleBaseHalfW).toFloat(),
                center.y + (sin(perpRad) * needleBaseHalfW).toFloat()
            )
            val baseRight = Offset(
                center.x - (cos(perpRad) * needleBaseHalfW).toFloat(),
                center.y - (sin(perpRad) * needleBaseHalfW).toFloat()
            )

            drawLine(
                color = accentColor.copy(alpha = 0.42f),
                start = center,
                end = tipPoint,
                strokeWidth = 7.dp.toPx(),
                cap = StrokeCap.Round
            )

            val needlePath = Path().apply {
                moveTo(tipPoint.x, tipPoint.y)
                lineTo(baseLeft.x, baseLeft.y)
                lineTo(tailPoint.x, tailPoint.y)
                lineTo(baseRight.x, baseRight.y)
                close()
            }
            drawPath(
                path = needlePath,
                brush = Brush.linearGradient(
                    colors = listOf(matteWhite, accentColor, SilverEdgeBorder),
                    start = tipPoint,
                    end = tailPoint
                )
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(matteWhite, ChromeSilver, Color(0xFF2B3342)),
                    center = Offset(center.x - 2f, center.y - 2f),
                    radius = 14.dp.toPx()
                ),
                radius = 12.dp.toPx(),
                center = center
            )
            drawCircle(
                color = ObsidianBlack,
                radius = 4.5.dp.toPx(),
                center = center
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                val formattedValue = if (phase == SpeedTestPhase.PING && isRunning) {
                    pingMs?.toString() ?: "..."
                } else {
                    String.format(Locale.US, "%.1f", animatedDisplayedMbps)
                }

                Text(
                    text = formattedValue,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    ),
                    color = PlatinumHighlight,
                    modifier = Modifier.testTag("speedometer_live_value")
                )
            }

            Text(
                text = if (phase == SpeedTestPhase.PING && isRunning) "ms  •  PING" else "Mbps",
                style = MaterialTheme.typography.labelMedium,
                color = accentColor,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = GunmetalSurface.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = phase.labelEn,
                        style = MaterialTheme.typography.labelMedium,
                        color = PlatinumHighlight,
                        fontSize = 10.sp,
                        letterSpacing = 1.4.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SpeedStabilitySparkline(
    samples: List<Float>,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(12.dp),
        color = CarbonBlack.copy(alpha = 0.8f),
        border = BorderStroke(0.8.dp, SubtleSteelBorder)
    ) {
        if (samples.size < 2) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "نمودار لحظه‌ای پایداری سرعت پس از شروع تست نمایش داده می‌شود",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSteelText,
                    fontSize = 10.sp
                )
            }
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                val maxVal = (samples.maxOrNull() ?: 10f).coerceAtLeast(10f) * 1.15f
                val stepX = size.width / (samples.size - 1).coerceAtLeast(1)

                val strokePath = Path()
                val fillPath = Path()

                samples.forEachIndexed { index, value ->
                    val x = index * stepX
                    val y = size.height - ((value / maxVal).coerceIn(0f, 1f) * size.height)
                    if (index == 0) {
                        strokePath.moveTo(x, y)
                        fillPath.moveTo(x, size.height)
                        fillPath.lineTo(x, y)
                    } else {
                        strokePath.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                }
                fillPath.lineTo(size.width, size.height)
                fillPath.close()

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.28f),
                            Color.Transparent
                        )
                    )
                )
                drawPath(
                    path = strokePath,
                    color = accentColor,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }
}

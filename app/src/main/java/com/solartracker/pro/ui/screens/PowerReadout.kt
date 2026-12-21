package com.solartracker.pro.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.solartracker.pro.R
import com.solartracker.pro.ui.Format
import com.solartracker.pro.ui.components.LocalReducedMotion

internal val powerBackground = Brush.linearGradient(listOf(Color(0xFF102339), Color(0xFF103C46), Color(0xFF092635)))
internal val powerDim = Color(0xFFC1D6DE)

@Composable
internal fun PowerReadout(model: Double, measured: Double?, peak: Double, modifier: Modifier = Modifier) {
    val power = measured ?: model
    val share = if (peak > 0) power / peak else 0.0
    val accent = if (measured == null) Color(0xFFFFCF72) else Color(0xFF68EACE)
    val fraction by animateFloatAsState(share.coerceIn(0.0, 1.0).toFloat(),
        if (LocalReducedMotion.current) snap() else tween(450), label = "power fraction")
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Outlined.WbSunny, null, tint = accent, modifier = Modifier.size(20.dp))
        Text(stringResource(R.string.dash_current_power), Modifier.weight(1f), color = Color.White,
            style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Text(stringResource(if (measured == null) R.string.estimate_badge else R.string.power_meter),
            Modifier.background(accent.copy(alpha = 0.13f), RoundedCornerShape(8.dp)).padding(8.dp, 4.dp),
            color = accent, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
    }
    val value = if (power >= 1.0) Format.kw(power) else Format.watts(power)
    val shareText = Format.percent(share * 100)
    val peakText = Format.decimal(peak) + " kWp"
    val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val compact = maxWidth.value / fontScale < 250 || value.length > 9
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(value, modifier = modifier, color = Color.White, fontWeight = FontWeight.Bold,
                    fontSize = if (compact || value.length > 7) 32.sp else 40.sp, lineHeight = 46.sp)
                Text(if (compact) stringResource(R.string.dash_share_of_peak, shareText, Format.decimal(peak))
                    else stringResource(R.string.power_installed, peakText),
                    color = powerDim, style = MaterialTheme.typography.bodyMedium)
            }
            if (!compact) {
                Box(Modifier.size(90.dp), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) {
                        val radius = size.minDimension / 2 - 2.dp.toPx()
                        val ticks = 51
                        for (i in 0 until ticks) {
                            val angle = Math.toRadians(135.0 + 270.0 * i / (ticks - 1))
                            val vector = Offset(kotlin.math.cos(angle).toFloat(), kotlin.math.sin(angle).toFloat())
                            val length = if (i % 5 == 0) 10.dp.toPx() else 6.dp.toPx()
                            val fill = (fraction * ticks - i).coerceIn(0f, 1f)
                            drawLine(androidx.compose.ui.graphics.lerp(Color(0xFF547684), accent, fill),
                                center + vector * (radius - length), center + vector * radius, 2.dp.toPx(), StrokeCap.Round)
                        }
                    }
                    Text(shareText, color = accent, fontSize = if (shareText.length > 3) 16.sp else 20.sp,
                        fontWeight = FontWeight.Bold)
                }
            }
        }
    }
    if (measured != null) {
        Text(stringResource(R.string.live_model_power, Format.watts(model)), color = powerDim, style = MaterialTheme.typography.bodyMedium)
    }
}

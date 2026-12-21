package com.solartracker.pro.ui.components

import androidx.compose.ui.res.stringResource
import com.solartracker.pro.R
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.solartracker.pro.core.pv.PowerPoint
import com.solartracker.pro.ui.Format
import java.time.Instant
import java.time.ZoneId
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.input.pointer.pointerInput

/**
 * Area chart: hour of day → estimated PV power [kW].
 * The x axis spans from the first to the last point; [now] is drawn as a marker.
 */
@Composable
fun PowerChart(
    points: List<PowerPoint>,
    now: Instant?,
    peakPowerKw: Double,
    zone: ZoneId,
    modifier: Modifier = Modifier,
) {
    if (points.size < 2) return
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val nowColor = MaterialTheme.colorScheme.secondary
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = TextStyle(fontSize = 11.sp, color = labelColor)

    val start = points.first().time.toEpochMilli()
    val end = points.last().time.toEpochMilli()
    if (end <= start) return
    var selection by remember(start, end) { mutableStateOf<Instant?>(null) }
    val selected = points.firstOrNull { it.time == selection }
    val peak = points.maxBy { it.powerKw }
    val focus = selected ?: peak
    Text((if (selected == null) stringResource(R.string.power_maximum) + "  " else "") +
        Format.time(focus.time, zone) + "  ·  " + Format.watts(focus.powerKw),
        style = MaterialTheme.typography.titleMedium, color = lineColor)
    val maxPower = if (peak.powerKw > 0) (peak.powerKw * 1.12).coerceAtLeast(0.04) else peakPowerKw.coerceAtLeast(0.1)
    val description = stringResource(R.string.chart_power_desc, Format.kw(points.maxOf { it.powerKw }))

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .pointerInput(start, end) {
                detectTapGestures { tap ->
                    val left = 44.dp.toPx() * fontScale.coerceIn(1f, 1.8f)
                    val fraction = ((tap.x - left) / (size.width - left).coerceAtLeast(1f)).coerceIn(0f, 1f)
                    val target = start + ((end - start) * fraction.toDouble()).toLong()
                    val nearest = points.minBy { kotlin.math.abs(it.time.toEpochMilli() - target) }
                    selection = nearest.time.takeUnless { it == selection }
                }
            }
            .revealOnAppear()
            .semantics { contentDescription = description },
    ) {
        val leftPad = 44.dp.toPx() * fontScale.coerceIn(1f, 1.8f)
        val bottomPad = 20.dp.toPx() * fontScale.coerceAtLeast(1f)
        val topPad = 10.dp.toPx() * fontScale.coerceAtLeast(1f)
        val chartW = size.width - leftPad
        if (chartW <= 0f) return@Canvas
        val chartH = size.height - bottomPad - topPad

        fun x(t: Long) = leftPad + chartW * (t - start).toFloat() / (end - start).toFloat()
        fun y(p: Double) = topPad + chartH * (1f - (p / maxPower).toFloat())

        // Horizontal grid with kW labels.
        for (i in 0..4) {
            val value = maxPower * i / 4
            val yy = y(value)
            drawLine(gridColor, Offset(leftPad, yy), Offset(size.width, yy), strokeWidth = 1f)
            val label = textMeasurer.measure(Format.decimal(value, if (maxPower < 0.1) 3 else if (maxPower < 1) 2 else 1), labelStyle)
            drawText(label, topLeft = Offset(leftPad - label.size.width - 6.dp.toPx(), yy - label.size.height / 2))
        }

        // Hour labels every 6 hours.
        val date = points.first().time.atZone(zone).toLocalDate()
        var labelEnd = 0f
        for (h in 0..24 step 6) {
            val t = date.atStartOfDay().plusHours(h.toLong()).atZone(zone).toInstant().toEpochMilli()
            if (t !in start..end) continue
            val xx = x(t)
            drawLine(gridColor, Offset(xx, topPad), Offset(xx, topPad + chartH), strokeWidth = 1f)
            val label = textMeasurer.measure("${h.toString().padStart(2, '0')}:00", labelStyle)
            if (label.size.width > chartW) continue
            val lx = (xx - label.size.width / 2).coerceIn(leftPad, size.width - label.size.width)
            if (lx < labelEnd) continue
            labelEnd = lx + label.size.width + 3.dp.toPx()
            drawText(label, topLeft = Offset(lx, topPad + chartH + 4.dp.toPx()))
        }

        val line = Path()
        points.forEachIndexed { i, p ->
            val px = x(p.time.toEpochMilli())
            val py = y(p.powerKw)
            if (i == 0) line.moveTo(px, py) else line.lineTo(px, py)
        }
        val area = Path().apply {
            moveTo(x(start), y(0.0))
            points.forEach { p -> lineTo(x(p.time.toEpochMilli()), y(p.powerKw)) }
            lineTo(x(end), y(0.0))
            lineTo(x(start), y(0.0))
            close()
        }
        drawPath(
            area,
            brush = Brush.verticalGradient(
                listOf(lineColor.copy(alpha = 0.45f), lineColor.copy(alpha = 0.05f)),
                startY = topPad,
                endY = topPad + chartH,
            ),
        )
        drawPath(line, color = lineColor, style = Stroke(width = 2.5.dp.toPx()))

        val marker = selected?.time ?: now
        if (marker != null) {
            val t = marker.toEpochMilli()
            if (t in start..end) {
                val nx = x(t)
                drawLine(
                    nowColor,
                    Offset(nx, topPad),
                    Offset(nx, topPad + chartH),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                )
                val right = points.indexOfFirst { it.time >= marker }.coerceAtLeast(1)
                val a = points[right - 1]
                val b = points[right]
                val weight = (t - a.time.toEpochMilli()).toDouble() / (b.time.toEpochMilli() - a.time.toEpochMilli()).coerceAtLeast(1L)
                val dot = Offset(nx, y(a.powerKw + weight * (b.powerKw - a.powerKw)))
                drawCircle(nowColor.copy(alpha = 0.2f), 10.dp.toPx(), dot)
                drawCircle(nowColor, 5.dp.toPx(), dot)
            }
        }
    }
    Text(stringResource(R.string.power_inspect), style = MaterialTheme.typography.bodySmall, color = labelColor)
}

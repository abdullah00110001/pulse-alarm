package com.pulsealarm.app.ui.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulsealarm.app.PulseAlarmApp
import com.pulsealarm.app.domain.progress.DisciplineCalculator
import com.pulsealarm.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProgressScreen() {
    val ctx = LocalContext.current
    val app = ctx.applicationContext as PulseAlarmApp
    val events by app.alarmEventRepository.all.collectAsState(initial = emptyList())
    val stats = remember(events) { DisciplineCalculator.compute(events) }

    // Last 7 days reps
    val dayReps = remember(events) { groupByDay(events) }

    Column(Modifier.fillMaxSize().background(BgDark).verticalScroll(rememberScrollState()).padding(24.dp)) {
        Spacer(Modifier.height(24.dp))
        Text("Progress", color = CreamHeading, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))

        Box(Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
            Gauge(stats.score)
        }
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PillCard("Mornings", "${stats.morningsPct}%", Modifier.weight(1f))
            PillCard("Exercise", "${stats.exercisePct}%", Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PillCard("Total reps", "${stats.totalReps}", Modifier.weight(1f))
            PillCard("Completed", "${stats.completed}/${stats.totalEvents}", Modifier.weight(1f))
        }
        Spacer(Modifier.height(24.dp))

        Text("Reps — last 7 days", color = CreamHeading, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        BarChart(dayReps)
        Spacer(Modifier.height(24.dp))
    }
}

private fun groupByDay(events: List<com.pulsealarm.app.data.local.entity.AlarmEventEntity>): List<Pair<String, Int>> {
    val fmt = SimpleDateFormat("dd/MM", Locale.getDefault())
    val map = LinkedHashMap<String, Int>()
    val cal = Calendar.getInstance()
    // build last 7 day labels
    val keys = mutableListOf<String>()
    for (i in 6 downTo 0) {
        val c = cal.clone() as Calendar
        c.add(Calendar.DAY_OF_YEAR, -i)
        val k = fmt.format(c.time)
        keys.add(k)
        map[k] = 0
    }
    events.forEach { e ->
        val k = fmt.format(Date(e.ringAt))
        if (map.containsKey(k)) map[k] = (map[k] ?: 0) + e.repsDone
    }
    return keys.map { it to (map[it] ?: 0) }
}

@Composable
private fun Gauge(score: Int) {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(200.dp)) {
            val stroke = 22.dp.toPx()
            val arcSize = size.minDimension - stroke
            val topLeft = Offset((size.width - arcSize) / 2f, (size.height - arcSize) / 2f)
            val rect = Rect(topLeft, Size(arcSize, arcSize))
            drawArc(BorderDark, 140f, 260f, false, topLeft, rect.size, style = Stroke(stroke, cap = StrokeCap.Round))
            drawArc(AccentAmber, 140f, 260f * (score / 100f), false, topLeft, rect.size, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$score", color = TextPrimary, fontSize = 56.sp, fontWeight = FontWeight.Bold)
            Text("DISCIPLINE SCORE", color = TextMuted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun PillCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.background(SurfaceDark, RoundedCornerShape(16.dp)).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = AccentAmber, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(label, color = TextMuted, fontSize = 12.sp)
    }
}

@Composable
private fun BarChart(data: List<Pair<String, Int>>) {
    val max = (data.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    Box(Modifier.fillMaxWidth().height(160.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val padBottom = 24.dp.toPx()
            val barSpace = size.width / data.size
            val barWidth = barSpace * 0.55f
            data.forEachIndexed { i, (_, v) ->
                val h = (v.toFloat() / max) * (size.height - padBottom)
                val x = i * barSpace + (barSpace - barWidth) / 2
                drawRoundRect(
                    color = AccentAmber,
                    topLeft = Offset(x, size.height - padBottom - h),
                    size = Size(barWidth, h),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
                )
            }
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        data.forEach { (label, _) ->
            Text(label, color = TextMuted, fontSize = 10.sp)
        }
    }
}

package com.pulsealarm.app.ui.alarm

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.pulsealarm.app.PulseAlarmApp
import com.pulsealarm.app.data.local.entity.AlarmEntity
import com.pulsealarm.app.domain.alarm.AlarmScheduler
import com.pulsealarm.app.service.AlarmRingService
import com.pulsealarm.app.ui.theme.*
import kotlinx.coroutines.launch

private val DAY_LABELS = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")

@Composable
fun NewAlarmScreen(onSaved: () -> Unit) {
    val ctx = LocalContext.current
    val app = ctx.applicationContext as PulseAlarmApp
    val repo = app.alarmRepository
    val scope = rememberCoroutineScope()

    var hour by remember { mutableStateOf(7) }
    var minute by remember { mutableStateOf(0) }
    var name by remember { mutableStateOf("Wake Up!") }
    var exercise by remember { mutableStateOf("PUSHUP") }
    var reps by remember { mutableStateOf(20) }
    var daysMask by remember { mutableStateOf(0b1111111) }

    Column(
        Modifier
            .fillMaxSize()
            .background(BgDark)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        Text("New Alarm", color = CreamHeading, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))

        Text("Time: ${"%02d:%02d".format(hour, minute)}", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { hour = (hour + 1) % 24 }) { Text("+1h") }
            OutlinedButton(onClick = { hour = (hour + 23) % 24 }) { Text("-1h") }
            OutlinedButton(onClick = { minute = (minute + 5) % 60 }) { Text("+5m") }
        }
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Alarm name") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        Text("Exercise", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val isPush = exercise == "PUSHUP"
            Button(
                onClick = { exercise = "PUSHUP" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPush) AccentAmber else SurfaceDark,
                    contentColor = if (isPush) AccentText else TextPrimary
                ),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Push-ups") }
            Button(
                onClick = { exercise = "SQUAT" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!isPush) AccentAmber else SurfaceDark,
                    contentColor = if (!isPush) AccentText else TextPrimary
                ),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Squats") }
        }
        Spacer(Modifier.height(16.dp))

        Text("Required reps: $reps", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { if (reps > 5) reps -= 5 }) { Text("-5") }
            OutlinedButton(onClick = { if (reps < 100) reps += 5 }) { Text("+5") }
        }
        Spacer(Modifier.height(16.dp))

        Text("Repeat days", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DAY_LABELS.forEachIndexed { i, label ->
                val on = (daysMask and (1 shl i)) != 0
                Box(
                    Modifier
                        .size(42.dp)
                        .background(if (on) AccentAmber else SurfaceDark, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    TextButton(
                        onClick = { daysMask = daysMask xor (1 shl i) },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Text(label, color = if (on) AccentText else TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = {
                    val svc = Intent(ctx, AlarmRingService::class.java).apply {
                        action = AlarmRingService.ACTION_START
                        putExtra("alarmId", 0L)
                        putExtra("exercise", exercise)
                        putExtra("reps", reps)
                        putExtra("name", name)
                    }
                    ContextCompat.startForegroundService(ctx, svc)
                },
                modifier = Modifier.weight(1f)
            ) { Text("Test Now") }

            Button(
                onClick = {
                    scope.launch {
                        val entity = AlarmEntity(
                            hour = hour, minute = minute, name = name,
                            exerciseType = exercise, requiredReps = reps,
                            repeatDaysMask = daysMask, enabled = true
                        )
                        val id = repo.save(entity)
                        AlarmScheduler.schedule(ctx, entity.copy(id = id))
                        onSaved()
                    }
                },
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentAmber, contentColor = AccentText)
            ) { Text("Save", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        }
        Spacer(Modifier.height(32.dp))
    }
}

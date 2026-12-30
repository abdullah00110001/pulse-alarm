package com.pulsealarm.app.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulsealarm.app.PulseAlarmApp
import com.pulsealarm.app.data.local.entity.AlarmEntity
import com.pulsealarm.app.domain.alarm.AlarmScheduler
import com.pulsealarm.app.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    onNewAlarm: () -> Unit,
    onOpenProgress: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onTestChallenge: (String, Int, String) -> Unit = { _, _, _ -> }
) {
    val ctx = LocalContext.current
    val app = ctx.applicationContext as PulseAlarmApp
    val repo = app.alarmRepository
    val alarms by repo.all.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = BgDark,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNewAlarm,
                containerColor = AccentAmber,
                contentColor = AccentText
            ) { Icon(Icons.Filled.Add, contentDescription = "Add alarm") }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Alarms", color = CreamHeading, fontSize = 32.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = onOpenProgress) { Text("📊", fontSize = 24.sp) }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = TextPrimary)
                }
            }
            Spacer(Modifier.height(16.dp))

            // Test Challenge button
            Button(
                onClick = { onTestChallenge("PUSHUP", 10, "Test Challenge") },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentAmber, contentColor = AccentText)
            ) { Text("Test Challenge (10 Push-ups)", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
            Spacer(Modifier.height(16.dp))

            if (alarms.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    border = BorderStroke(1.dp, BorderDark)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text("No alarms yet", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text("Tap + to add your first alarm", color = TextMuted, fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(alarms, key = { it.id }) { alarm ->
                        AlarmCard(
                            alarm = alarm,
                            onToggle = { enabled ->
                                scope.launch {
                                    repo.setEnabled(alarm.id, enabled)
                                    val updated = alarm.copy(enabled = enabled)
                                    if (enabled) AlarmScheduler.schedule(ctx, updated)
                                    else AlarmScheduler.cancel(ctx, updated)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlarmCard(alarm: AlarmEntity, onToggle: (Boolean) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        border = BorderStroke(1.dp, BorderDark)
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("%02d:%02d".format(alarm.hour, alarm.minute), color = CreamHeading, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                Text(alarm.name.ifBlank { "Alarm" }, color = TextMuted, fontSize = 14.sp)
                Text("${alarm.requiredReps} × ${if (alarm.exerciseType == "PUSHUP") "Push-ups" else "Squats"}", color = AccentAmber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Switch(
                checked = alarm.enabled, onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(checkedThumbColor = AccentText, checkedTrackColor = AccentAmber)
            )
        }
    }
}

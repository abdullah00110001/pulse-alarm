package com.pulsealarm.app.ui.ringing

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulsealarm.app.domain.alarm.EmergencyLimit
import com.pulsealarm.app.ui.theme.*

@Composable
fun RingingScreen(
    alarmName: String,
    exercise: String,
    requiredReps: Int,
    onStart: () -> Unit,
    onEmergencyUnlock: () -> Unit
) {
    val ctx = LocalContext.current
    val remaining = remember { EmergencyLimit.remaining(ctx) }
    var confirm by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().background(BgDark).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(Modifier.height(40.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("⏰", fontSize = 72.sp)
            Spacer(Modifier.height(12.dp))
            Text("WAKE UP!", color = CreamHeading, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Text(alarmName, color = TextMuted, fontSize = 18.sp)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("REQUIRED:", color = AccentAmber, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text("$requiredReps", color = TextPrimary, fontSize = 64.sp, fontWeight = FontWeight.Bold)
            Text(if (exercise == "SQUAT") "SQUATS" else "PUSH-UPS", color = TextMuted, fontSize = 16.sp)
        }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Button(
                onClick = onStart,
                modifier = Modifier.fillMaxWidth().height(64.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentAmber, contentColor = AccentText)
            ) {
                Text(if (exercise == "SQUAT") "▶ Start Squats" else "▶ Start Push-ups", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
            TextButton(onClick = {
                if (remaining <= 0) return@TextButton
                if (!confirm) confirm = true
                else {
                    EmergencyLimit.recordUse(ctx)
                    onEmergencyUnlock()
                }
            }) {
                Text(
                    if (remaining <= 0) "Emergency unlock used up ($remaining left)"
                    else if (confirm) "Tap again to confirm — uses 1 of $remaining"
                    else "Emergency Unlock ($remaining left)",
                    color = Danger, fontSize = 14.sp, textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

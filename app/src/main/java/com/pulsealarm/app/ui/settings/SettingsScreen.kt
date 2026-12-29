package com.pulsealarm.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulsealarm.app.ui.theme.*

@Composable
fun SettingsScreen() {
    Column(Modifier.fillMaxSize().background(BgDark).verticalScroll(rememberScrollState()).padding(24.dp)) {
        Spacer(Modifier.height(24.dp))
        Text("Settings", color = CreamHeading, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))
        SettingRow("Default exercise", "Push-ups")
        SettingRow("Default reps", "20")
        SettingRow("Emergency unlock limit", "3 / month")
        SettingRow("Battery saver guide", "Keep alarms working on Xiaomi/Oppo/Samsung")
        SettingRow("Privacy", "All data stays on your device. Camera frames are never saved.")
        SettingRow("About", "Pulse Alarm v1.0.0")
        Spacer(Modifier.height(24.dp))
        Text(
            "Disclaimer: This app is for general fitness only. Not medical advice. Consult a doctor before starting any exercise program.",
            color = TextMuted, fontSize = 12.sp
        )
    }
}

@Composable
private fun SettingRow(title: String, subtitle: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp)
            .background(SurfaceDark, RoundedCornerShape(12.dp))
            .clickable { }.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = TextMuted, fontSize = 13.sp)
        }
    }
}

package com.pulsealarm.app.ui.success

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulsealarm.app.ui.theme.*

@Composable
fun SuccessScreen(
    reps: Int,
    seconds: Int,
    formScore: Int,
    onDone: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(BgDark).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(Modifier.height(60.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🎉", fontSize = 72.sp)
            Spacer(Modifier.height(16.dp))
            Text("Good morning!", color = CreamHeading, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Text("Challenge complete", color = TextMuted, fontSize = 16.sp)
        }

        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard("REPS", "$reps", Modifier.weight(1f))
                StatCard("TIME", "${seconds}s", Modifier.weight(1f))
                StatCard("FORM", "$formScore", Modifier.weight(1f))
            }
            Spacer(Modifier.height(24.dp))
            Text(
                "Discipline score updated",
                color = Success, fontSize = 14.sp, fontWeight = FontWeight.SemiBold
            )
        }

        Button(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentAmber, contentColor = AccentText)
        ) {
            Text("Done", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(SurfaceDark, RoundedCornerShape(16.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = AccentAmber, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(label, color = TextMuted, fontSize = 12.sp)
    }
}

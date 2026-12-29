package com.pulsealarm.app.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulsealarm.app.ui.theme.*

private data class Slide(val title: String, val body: String)

@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    val slides = listOf(
        Slide("Stop Oversleeping", "Alarm that only turns off after push-ups or squats"),
        Slide("Push-Up To Dismiss", "Camera counts each rep, no cheating"),
        Slide("Set Alarm & Reps", "Pick push-ups or squats and how many you need"),
        Slide("Track Your Progress", "Discipline score, streaks, reps, mornings"),
    )
    var index by remember { mutableStateOf(0) }
    val isLast = index == slides.lastIndex
    Column(
        Modifier.fillMaxSize().background(BgDark).padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Spacer(Modifier.height(48.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(slides[index].title, color = CreamHeading, fontSize = 34.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            Text(slides[index].body, color = TextMuted, fontSize = 16.sp, textAlign = TextAlign.Center)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                slides.indices.forEach { i ->
                    Box(Modifier.size(if (i == index) 24.dp else 8.dp, 8.dp)
                        .background(if (i == index) AccentAmber else BorderDark, RoundedCornerShape(4.dp)))
                }
            }
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = { if (isLast) onDone() else index++ },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentAmber, contentColor = AccentText),
            ) {
                Text(if (isLast) "Get Started" else "Continue", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

package com.pulsealarm.app.ui.getready

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulsealarm.app.domain.model.ExerciseType
import com.pulsealarm.app.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun GetReadyScreen(
    exercise: ExerciseType,
    requiredReps: Int,
    onCountdownDone: () -> Unit
) {
    var count by remember { mutableStateOf(3) }

    LaunchedEffect(Unit) {
        for (i in 3 downTo 1) {
            count = i
            delay(1000)
        }
        onCountdownDone()
    }

    Column(
        Modifier.fillMaxSize().background(BgDark).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (exercise == ExerciseType.PUSHUP) "Get Ready for Push-ups!" else "Get Ready for Squats!",
            color = CreamHeading,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Position yourself so your whole body is in frame",
            color = TextMuted,
            fontSize = 14.sp
        )
        Spacer(Modifier.height(32.dp))
        Text(
            text = "$count",
            color = AccentAmber,
            fontSize = 120.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(24.dp))
        Text(
            text = "Required: $requiredReps reps",
            color = TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

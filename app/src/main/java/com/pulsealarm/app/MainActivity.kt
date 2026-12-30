package com.pulsealarm.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.pulsealarm.app.ui.navigation.AppNavHost
import com.pulsealarm.app.ui.theme.PulseAlarmTheme

data class LaunchPayload(
    val fromAlarm: Boolean = false,
    val startChallenge: Boolean = false,
    val alarmId: Long = 0L,
    val exercise: String = "PUSHUP",
    val reps: Int = 20,
    val name: String = "Alarm",
    val nonce: Long = System.currentTimeMillis()
)

class MainActivity : ComponentActivity() {
    private val payload = mutableStateOf(LaunchPayload())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        payload.value = parseIntent(intent)

        setContent {
            PulseAlarmTheme {
                val p = payload.value
                AppNavHost(
                    launchFromAlarm = p.fromAlarm,
                    startChallenge = p.startChallenge,
                    alarmId = p.alarmId,
                    alarmExercise = p.exercise,
                    alarmReps = p.reps,
                    alarmName = p.name,
                    nonce = p.nonce
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        payload.value = parseIntent(intent)
    }

    private fun parseIntent(intent: Intent?): LaunchPayload {
        if (intent == null) return LaunchPayload()
        return LaunchPayload(
            fromAlarm = intent.getBooleanExtra("fromAlarm", false),
            startChallenge = intent.getBooleanExtra("startChallenge", false),
            alarmId = intent.getLongExtra("alarmId", 0L),
            exercise = intent.getStringExtra("exercise") ?: "PUSHUP",
            reps = intent.getIntExtra("reps", 20),
            name = intent.getStringExtra("name") ?: "Alarm",
            nonce = System.currentTimeMillis()
        )
    }
}

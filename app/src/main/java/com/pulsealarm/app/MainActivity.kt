package com.pulsealarm.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pulsealarm.app.ui.navigation.AppNavHost
import com.pulsealarm.app.ui.theme.PulseAlarmTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val fromAlarm = intent?.getBooleanExtra("fromAlarm", false) ?: false
        val exercise  = intent?.getStringExtra("exercise") ?: "PUSHUP"
        val reps      = intent?.getIntExtra("reps", 20) ?: 20
        val name      = intent?.getStringExtra("name") ?: "Alarm"

        setContent {
            PulseAlarmTheme {
                AppNavHost(
                    launchFromAlarm = fromAlarm,
                    alarmExercise = exercise,
                    alarmReps = reps,
                    alarmName = name
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}

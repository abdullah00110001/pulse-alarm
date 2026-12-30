package com.pulsealarm.app.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.pulsealarm.app.MainActivity
import com.pulsealarm.app.R

class AlarmRingService : Service() {
    private lateinit var sound: AlarmSoundPlayer
    private var notifId = 7001

    companion object {
        const val ACTION_START = "com.pulsealarm.app.ACTION_START"
        const val ACTION_STOP  = "com.pulsealarm.app.ACTION_STOP"
        const val CHANNEL_ID   = "alarm_ring_channel"
    }

    override fun onCreate() {
        super.onCreate()
        sound = AlarmSoundPlayer(this)
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                sound.stop()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                val alarmId  = intent?.getLongExtra("alarmId", 0L) ?: 0L
                val exercise = intent?.getStringExtra("exercise") ?: "PUSHUP"
                val reps     = intent?.getIntExtra("reps", 20) ?: 20
                val name     = intent?.getStringExtra("name") ?: "Alarm"

                startForeground(notifId, buildNotification(alarmId, name, reps, exercise))

                val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                sound.start(uri)

                // Try to open Ringing screen over the lock screen
                try {
                    val fullIntent = Intent(this, MainActivity::class.java).apply {
                        addFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP or
                            Intent.FLAG_ACTIVITY_NO_USER_ACTION
                        )
                        putExtra("fromAlarm", true)
                        putExtra("alarmId", alarmId)
                        putExtra("exercise", exercise)
                        putExtra("reps", reps)
                        putExtra("name", name)
                    }
                    startActivity(fullIntent)
                } catch (_: Exception) { /* fallback to notification tap */ }
            }
        }
        return START_STICKY
    }

    private fun buildNotification(alarmId: Long, name: String, reps: Int, exercise: String): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
            putExtra("fromAlarm", true)
            putExtra("alarmId", alarmId)
            putExtra("exercise", exercise)
            putExtra("reps", reps)
            putExtra("name", name)
        }
        val pi = PendingIntent.getActivity(
            this, 100, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action button to go directly to the challenge
        val actionIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra("fromAlarm", true)
            putExtra("startChallenge", true)
            putExtra("alarmId", alarmId)
            putExtra("exercise", exercise)
            putExtra("reps", reps)
            putExtra("name", name)
        }
        val actionPi = PendingIntent.getActivity(
            this, 200, actionIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_fg)
            .setContentTitle("Wake up! — $name")
            .setContentText("Do $reps ${if (exercise == "SQUAT") "SQUATS" else "PUSH-UPS"} to stop")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(pi, true)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(pi)
            .addAction(0, "Start Challenge", actionPi)
            .build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                CHANNEL_ID, "Alarm ringing",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alarm ringing channel"
                setBypassDnd(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(ch)
        }
    }

    override fun onDestroy() {
        sound.stop()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

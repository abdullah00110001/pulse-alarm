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
                val exercise = intent?.getStringExtra("exercise") ?: "PUSHUP"
                val reps = intent?.getIntExtra("reps", 20) ?: 20
                val name = intent?.getStringExtra("name") ?: "Alarm"
                startForeground(notifId, buildNotification(name, reps, exercise))
                val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                sound.start(uri)
                launchFullScreen(exercise, reps, name)
            }
        }
        return START_STICKY
    }

    private fun launchFullScreen(exercise: String, reps: Int, name: String) {
        val fullIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra("fromAlarm", true)
            putExtra("exercise", exercise)
            putExtra("reps", reps)
            putExtra("name", name)
        }
        val pi = PendingIntent.getActivity(
            this, 0, fullIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_fg)
            .setContentTitle("Wake up!")
            .setContentText("$name — do $reps $exercise")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(pi, true)
            .setOngoing(true)
            .setContentIntent(pi)
            .build()
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(notifId, notif)
        startActivity(fullIntent)
    }

    private fun buildNotification(name: String, reps: Int, exercise: String): Notification {
        val fullIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra("fromAlarm", true)
            putExtra("exercise", exercise)
            putExtra("reps", reps)
            putExtra("name", name)
        }
        val pi = PendingIntent.getActivity(
            this, 0, fullIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_fg)
            .setContentTitle("Alarm — $name")
            .setContentText("Do $reps $exercise to dismiss")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .setContentIntent(pi)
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

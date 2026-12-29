package com.pulsealarm.app.service

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build

class AlarmSoundPlayer(private val ctx: Context) {
    private var player: MediaPlayer? = null

    fun start(uri: Uri? = null) {
        stop()
        player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            if (uri != null) setDataSource(ctx, uri)
            else {
                // Default alarm tone (system)
                val def = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_ALARM)
                setDataSource(ctx, def)
            }
            isLooping = true
            prepare()
            start()
        }
    }

    fun stop() {
        try { player?.stop() } catch (_: Exception) {}
        try { player?.release() } catch (_: Exception) {}
        player = null
    }
}

package com.hraj9258.kmpmusicplayer.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.os.Binder
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.hraj9258.kmpmusicplayer.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MusicService : Service(), MediaPlayer.OnPreparedListener, MediaPlayer.OnCompletionListener {

    private var mediaPlayer: MediaPlayer? = null
    private val binder = MusicServiceBinder()
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var progressJob: Job? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()

    private val _progress = MutableStateFlow(0L)
    val progress = _progress.asStateFlow()

    private val _isComplete = MutableStateFlow(false)
    val isComplete = _isComplete.asStateFlow()

    companion object {
        const val ACTION_PLAY = "com.hraj9258.kmpmusicplayer.ACTION_PLAY"
        const val EXTRA_URL = "extra_url"
        const val NOTIFICATION_CHANNEL_ID = "MusicServiceChannel"
        const val NOTIFICATION_ID = 1
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == ACTION_PLAY) {
            val url = intent.getStringExtra(EXTRA_URL)
            url?.let { play(it) }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    override fun onPrepared(mp: MediaPlayer?) {
        _isPlaying.value = true
        mp?.start()
        startProgressUpdates()
        startForeground(NOTIFICATION_ID, createNotification())
    }

    override fun onCompletion(mp: MediaPlayer?) {
        _isPlaying.value = false
        stopProgressUpdates()
        _isComplete.value = true
        stopForeground(true)
    }

    fun play(url: String) {
        _isComplete.value = false
        mediaPlayer?.release()
        mediaPlayer = MediaPlayer().apply {
            setDataSource(url)
            setOnPreparedListener(this@MusicService)
            setOnCompletionListener(this@MusicService)
            prepareAsync()
        }
    }

    fun pause() {
        mediaPlayer?.pause()
        _isPlaying.value = false
        stopProgressUpdates()
        updateNotification()
    }

    fun resume() {
        mediaPlayer?.start()
        _isPlaying.value = true
        startProgressUpdates()
        updateNotification()
    }

    fun seekTo(position: Long) {
        mediaPlayer?.seekTo(position.toInt())
    }

    private fun startProgressUpdates() {
        progressJob?.cancel()
        progressJob = serviceScope.launch {
            while (_isPlaying.value) {
                _progress.value = mediaPlayer?.currentPosition?.toLong() ?: 0L
                delay(200)
            }
        }
    }

    private fun stopProgressUpdates() {
        progressJob?.cancel()
    }

    private fun createNotification(): Notification {
        // Create notification channel if needed
        val channel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            "Music Playback",
            NotificationManager.IMPORTANCE_LOW
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("Playing Music")
            .setContentText("Your track is playing in the background")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .build()
    }

    private fun updateNotification() {
        val notification = createNotification() // Re-create to update content if needed
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, notification)
    }

    inner class MusicServiceBinder : Binder() {
        fun getService(): MusicService = this@MusicService
    }
}
package com.videomerger.tablet.service

import com.videomerger.tablet.localized

import android.app.Notification
import android.app.NotificationChannel
import com.videomerger.tablet.app.CompletionFeedback
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.Handler
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.videomerger.tablet.MainActivity
import com.videomerger.tablet.R
import com.videomerger.tablet.app.AppPreferences
import com.videomerger.tablet.model.RunUiState
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

class MergeForegroundService : Service() {
    private val executor = Executors.newSingleThreadExecutor()
    private val workerStarted = AtomicBoolean(false)
    private val handler = Handler(Looper.getMainLooper())
    private val refresh = object : Runnable {
        private var last: String? = null

        override fun run() {
            val state = MergeRuntime.state.value
            if (!state.isRunning) return
            val key = "${state.progressPercent}|${state.currentLabel}|${state.status}|${state.currentFile}|${state.clipProgress.number}"
            if (last != key) {
                try {
                    getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, buildNotification(state))
                    last = key
                } catch (_: SecurityException) {
                    // A notification permission change must never abort an export.
                }
            }
            handler.postDelayed(this, 750L)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            MergeRuntime.requestStop()
            return START_NOT_STICKY
        }

        if (workerStarted.get()) return START_NOT_STICKY
        val notification = buildNotification(MergeRuntime.state.value)
        when {
            Build.VERSION.SDK_INT >= 35 -> startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROCESSING
            )
            Build.VERSION.SDK_INT >= 34 -> startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
            else -> startForeground(NOTIFICATION_ID, notification)
        }

        val request = MergeRuntime.takeRequest()
        if (request == null) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf(startId)
            return START_NOT_STICKY
        }
        if (workerStarted.compareAndSet(false, true)) {
            handler.post(refresh)
            executor.execute {
                try {
                    MergeCoordinator(applicationContext).execute(request)
                    playCompletionFeedbackIfEnabled()
                } catch (error: Exception) {
                    MergeRuntime.resetAfterServiceFailure(error.message ?: error.javaClass.simpleName)
                } finally {
                    handler.post {
                        handler.removeCallbacks(refresh)
                        workerStarted.set(false)
                        stopForeground(STOP_FOREGROUND_REMOVE)
                        stopSelf()
                    }
                }
            }
        }
        return START_NOT_STICKY
    }

    override fun onTimeout(startId: Int, fgsType: Int) {
        handler.removeCallbacks(refresh)
        MergeRuntime.requestStop()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf(startId)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        handler.removeCallbacks(refresh)
        executor.shutdown()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                localized(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = localized(R.string.notification_channel_description)
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(state: RunUiState): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            10,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this,
            11,
            Intent(this, MergeForegroundService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val percent = state.progressPercent
        val title = if (percent == null) localized(R.string.merging) else localized(R.string.overall, percent)
        val phase = if (state.clipProgress.isEncoding && !MergeRuntime.shouldStop())
            localized(R.string.transcoding) else state.status
        val file = state.clipProgress.fileLabel(state.currentFile).ifBlank { state.currentLabel }
        val details = listOf(file, state.clipProgress.reason, state.currentLabel)
            .filter { it.isNotBlank() }.distinct().joinToString("\n")
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle("$title · $phase")
            .setContentText(file)
            .setStyle(NotificationCompat.BigTextStyle().bigText(details))
            .setProgress(100, percent ?: 0, percent == null)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setShowWhen(false)
            .setSilent(true)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openIntent)
            .addAction(android.R.drawable.ic_media_pause, localized(R.string.stop), stopIntent)
            .build()
    }

    private fun playCompletionFeedbackIfEnabled() {
        val state = MergeRuntime.state.value
        if (!state.finished || state.wasStopped) return
        val prefs = AppPreferences(this)
        if (prefs.soundEnabled) CompletionFeedback.sound(this, prefs.soundCount)
        if (prefs.vibrationEnabled) CompletionFeedback.vibrate(this, prefs.vibrationCount)
    }

    companion object {
        const val ACTION_STOP = "com.videomerger.tablet.action.STOP"
        private const val CHANNEL_ID = "video_merger_work"
        private const val NOTIFICATION_ID = 4201
    }
}

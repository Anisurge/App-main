package com.r3ap3redit.anisurgex.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.r3ap3redit.anisurgex.MainActivity
import com.r3ap3redit.anisurgex.utils.DownloadManager

/**
 * Foreground service (type [ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC]) that keeps
 * download progress visible while the app is backgrounded.
 *
 * Android 15+ enforces a **6-hour / 24h** cap on dataSync FGS runtime. When the quota is
 * exhausted the system calls [onTimeout]; we must [stopSelf] within a few seconds or the
 * process is crashed with [android.app.RemoteServiceException.ForegroundServiceDidNotStopInTimeException].
 */
class DownloadService : Service() {
    private companion object {
        const val NOTIFICATION_ID = 1001
        const val CHANNEL_ID = "anisurge_downloads"
        const val TIMEOUT_NOTIF_ID = 1002
        /** Cap wake lock so a leaked service cannot hold the CPU forever. */
        const val WAKE_LOCK_TIMEOUT_MS = 6L * 60L * 60L * 1000L
    }

    private var wakeLock: PowerManager.WakeLock? = null

    override fun onCreate() {
        super.onCreate()
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock =
            powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Anisurge::DownloadWakeLock").apply {
                setReferenceCounted(false)
                acquire(WAKE_LOCK_TIMEOUT_MS)
            }
    }

    override fun onDestroy() {
        releaseWakeLock()
        super.onDestroy()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createChannelIfNeeded()

        val count = intent?.getIntExtra("count", 1) ?: 1
        val prog = intent?.getFloatExtra("progress", 0f) ?: 0f
        val progressInt = (prog * 100).toInt().coerceIn(0, 100)

        val contentTitle = if (count == 1) "Downloading Anime" else "Downloading $count items"
        val contentText = "$progressInt% total progress"

        val launch = Intent(this, MainActivity::class.java).apply {
            setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val pending = android.app.PendingIntent.getActivity(
            this,
            NOTIFICATION_ID,
            launch,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    android.app.PendingIntent.FLAG_IMMUTABLE
                } else {
                    0
                },
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(com.r3ap3redit.anisurgex.R.mipmap.ic_launcher_foreground)
            .setContentTitle(contentTitle)
            .setContentText(contentText)
            .setProgress(100, progressInt, progressInt <= 0)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(pending)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (e: Exception) {
            // Quota exhausted or FGS start denied — leave a normal notification and exit.
            e.printStackTrace()
            val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            manager.notify(NOTIFICATION_ID, notification)
            stopSelfSafely()
            return START_NOT_STICKY
        }

        // Refresh wake-lock lease on each start (progress updates).
        wakeLock?.let { lock ->
            if (!lock.isHeld) {
                runCatching { lock.acquire(WAKE_LOCK_TIMEOUT_MS) }
            }
        }
        return START_NOT_STICKY
    }

    /**
     * Android 15+ (API 35): dataSync FGS hit its time limit. Must stop within a few seconds.
     */
    override fun onTimeout(startId: Int, fgsType: Int) {
        handleFgsTimeout()
    }

    /**
     * Android 14 (API 34): short-service timeout path (not used for dataSync, but safe).
     */
    @Deprecated("Deprecated in Java")
    override fun onTimeout(startId: Int) {
        handleFgsTimeout()
    }

    private fun handleFgsTimeout() {
        // Pause work first so the notification collector does not immediately restart this FGS.
        runCatching {
            DownloadManager.pauseAllActiveDownloads(
                statusMessage = "Paused — system limit, tap Resume",
            )
        }
        postTimeoutNotification()
        stopSelfSafely()
    }

    private fun stopSelfSafely() {
        runCatching {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        }
        releaseWakeLock()
        stopSelf()
    }

    private fun releaseWakeLock() {
        wakeLock?.let {
            runCatching {
                if (it.isHeld) it.release()
            }
        }
        wakeLock = null
    }

    private fun postTimeoutNotification() {
        createChannelIfNeeded()
        val launch = Intent(this, MainActivity::class.java).apply {
            setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val pending = android.app.PendingIntent.getActivity(
            this,
            TIMEOUT_NOTIF_ID,
            launch,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    android.app.PendingIntent.FLAG_IMMUTABLE
                } else {
                    0
                },
        )
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(com.r3ap3redit.anisurgex.R.mipmap.ic_launcher_foreground)
            .setContentTitle("Downloads paused")
            .setContentText("Android stopped background downloads after the time limit. Open the app and tap Resume.")
            .setOngoing(false)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(TIMEOUT_NOTIF_ID, notification)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannelIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Active Downloads",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = "Shows progress of active anime downloads"
                    setSound(null, null)
                    enableVibration(false)
                    setShowBadge(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }
}

package com.mingzhiyuzi.awai.main.profile.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import com.mingzhiyuzi.awai.R

class AvatarUploadService : Service() {

    companion object {
        private const val TAG = "AvatarUploadService"
        private const val CHANNEL_ID = "avatar_upload"
        private const val NOTIFICATION_ID = 1001
        private const val PROGRESS_UPDATE_INTERVAL_MILLIS = 1_000L
        private const val PROGRESS_STEP = 20
        const val ACTION_AVATAR_UPLOAD_FINISHED = "com.mingzhiyuzi.awai.action.AVATAR_UPLOAD_FINISHED"
    }

    // 上传任务工作流程
    private lateinit var uploadWorkThread: HandlerThread
    private lateinit var uploadWorkHandler: Handler

    private val uploadLock = Any()

    private var activeUploadRunnable: Runnable? = null

    override fun onCreate() {
        Log.d(TAG, "onCreate")
        super.onCreate()
        createNotificationChannel()
        uploadWorkThread = HandlerThread("AvatarUploadWorker").apply {
            start()
        }
        uploadWorkHandler = Handler(uploadWorkThread.looper)

    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "onStartCommand, startId=$startId")


        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            buildUploadNotification(0),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        )

        val uploadRunnable = createUploadProgressRunnable(startId)

        synchronized(uploadLock) {
            uploadWorkHandler.removeCallbacksAndMessages(null)
            activeUploadRunnable = uploadRunnable
        }

        uploadWorkHandler.postDelayed(
            uploadRunnable,
            PROGRESS_UPDATE_INTERVAL_MILLIS
        )

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent): IBinder? {
        return null
    }

    override fun onDestroy() {
        Log.d(TAG, "onDestroy")

        synchronized(uploadLock) {
            activeUploadRunnable = null
            uploadWorkHandler.removeCallbacksAndMessages(null)
        }

        uploadWorkThread.quitSafely()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return
        }

        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.avatar_upload_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        )

        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }

    private fun buildUploadNotification(uploadProgress: Int): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_profile_24)
            .setContentTitle(
                getString(R.string.avatar_upload_notification_title)
            )
            .setContentText(
                getString(R.string.avatar_upload_notification_progress, uploadProgress)
            )
            .setProgress(100, uploadProgress, false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
    }

    private fun createUploadProgressRunnable(startId: Int): Runnable {

        return object : Runnable {

            private var uploadProgress = 0

            override fun run() {

                synchronized(uploadLock) {

                    // 对象身份比较
                    if (activeUploadRunnable !== this) {
                        return
                    }

                    uploadProgress += PROGRESS_STEP

                    val notificationManager = NotificationManagerCompat.from(
                        this@AvatarUploadService
                    )

                    val hasNotificationPermission =
                        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                                checkSelfPermission(
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED

                    if (hasNotificationPermission && notificationManager.areNotificationsEnabled()) {
                        notificationManager.notify(
                            NOTIFICATION_ID,
                            buildUploadNotification(uploadProgress)
                        )
                    }

                    // 模拟上传完成
                    if (uploadProgress >= 100) {
                        activeUploadRunnable = null
                        // 上传完成，发送服务完成广播
                        sendBroadcast(Intent(ACTION_AVATAR_UPLOAD_FINISHED).setPackage(packageName))
                        stopSelf(startId)
                    } else {
                        uploadWorkHandler.postDelayed(this, PROGRESS_UPDATE_INTERVAL_MILLIS)
                    }

                }

            }

        }

    }


}
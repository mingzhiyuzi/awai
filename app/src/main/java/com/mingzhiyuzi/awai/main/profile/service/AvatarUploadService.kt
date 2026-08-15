package com.mingzhiyuzi.awai.main.profile.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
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
        private const val UPLOAD_DURATION_MILLIS = 5_000L
        private const val PROGRESS_UPDATE_INTERVAL_MILLIS = 1_000L
        private const val PROGRESS_STEP = 20
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private var uploadProgress = 0
    private var activeStartId = 0

    private val updateUploadProgressRunnable = object :Runnable {

        override fun run() {

            uploadProgress += PROGRESS_STEP

            NotificationManagerCompat
                .from(this@AvatarUploadService)
                .notify(NOTIFICATION_ID, buildUploadNotification())

            if(uploadProgress >= 100) {
                stopSelf(activeStartId)
            }else {
                // 自己把自己再次投递，形成循环
                mainHandler.postDelayed(
                    this,
                    PROGRESS_UPDATE_INTERVAL_MILLIS
                )
            }
        }

    }

    override fun onCreate() {
        Log.d(TAG, "onCreate")
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "onStartCommand, startId=$startId")
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            buildUploadNotification(),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        )

        // 模拟上传过程


        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent): IBinder? {
        return null
    }

    override fun onDestroy() {
        Log.d(TAG, "onDestroy")
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return
        }

        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.avatar_upload_channel_name),
            NotificationManager.IMPORTANCE_LOW
        )

        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }

    private fun buildUploadNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_profile_24)
            .setContentTitle(
                getString(R.string.avatar_upload_notification_title)
            )
            .setContentText(
                getString(R.string.avatar_upload_notification_content)
            )
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
    }


}
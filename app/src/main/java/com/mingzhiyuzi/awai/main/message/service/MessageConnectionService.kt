package com.mingzhiyuzi.awai.main.message.service

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.util.Log

class MessageConnectionService : Service() {

    private companion object {
        const val TAG = "MessageConnectionService"
    }

    inner class LocalBinder : Binder() {

        fun getService(): MessageConnectionService {
            return this@MessageConnectionService
        }

    }

    private val binder = LocalBinder()

    // region 生命周期日志
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate")
    }

    override fun onBind(intent: Intent?): IBinder {
        Log.d(TAG, "onBind")
        return binder
    }

    override fun onUnbind(intent: Intent?): Boolean {
        Log.d(TAG, "onUnbind")
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        Log.d(TAG, "onDestroy")
        super.onDestroy()
    }
    // endregion

}
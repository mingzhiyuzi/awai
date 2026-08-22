package com.mingzhiyuzi.awai.main.message.ipc

import android.app.Service
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process
import android.os.RemoteException
import android.util.Log
import kotlin.random.Random

class MessageSyncIpcService: Service() {

    companion object {
        private const val TAG = "MessageSyncIpcService"
    }

    private val serviceHandler = object : Handler(
        Looper.getMainLooper()
    ) {

        override fun handleMessage(msg: Message) {

            when(msg.what) {

                MessageIpcContract.WHAT_REQUEST_UNREAD_COUNT -> {
                    replyUnreadCount(msg)
                }

                else -> super.handleMessage(msg)

            }
        }

    }

    private val serviceMessenger = Messenger(serviceHandler)

    override fun onBind(intent: Intent): IBinder {
        return serviceMessenger.binder
    }

    private fun replyUnreadCount(requestMessage: Message) {

        Log.d(
            TAG,
            "同步进程处理未读数请求，pid=${Process.myPid()}"
        )

        /**
         * 获取 requestMessage 对象中的 replyTo 属性。在 Android 的 Messenger 跨进程通信（IPC）场景中，
         * replyTo 通常是一个 Messenger 对象，它代表“发送方”用来接收回复消息的通道
         */
        val clientMessenger = requestMessage.replyTo ?: return

        val unreadCount = Random.nextInt(
            from = 1,
            until = 10
        )

        val responseMessage = Message.obtain(
            null,
            MessageIpcContract.WHAT_RESPONSE_UNREAD_COUNT
        ).apply {

            data = Bundle().apply {
                putInt(
                    MessageIpcContract.KEY_UNREAD_COUNT,
                    unreadCount
                )
            }

        }

        try {
            clientMessenger.send(responseMessage)
        } catch (exception: RemoteException) {
            Log.w(
                TAG,
                "客户端在收到未读数前已断开连接",
                exception
            )
        }

    }

    // region 生命周期
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate，pid=${Process.myPid()}")
    }

    override fun onUnbind(intent: Intent?): Boolean {
        Log.d(TAG, "onUnbind，pid=${Process.myPid()}")
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        Log.d(TAG, "onDestroy，pid=${Process.myPid()}")
        super.onDestroy()
    }
    // endregion

}
package com.mingzhiyuzi.awai.main.message

import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mingzhiyuzi.awai.R

class MessageViewModel : ViewModel() {

    private companion object {
        const val TAG = "MessageViewModel"
    }

    private val _uiState = MutableLiveData(MessageUiState())
    val uiState: LiveData<MessageUiState> = _uiState

    private val messageProcessorThread =
        HandlerThread("IncomingMessageProcessor").apply {
            start()
        }

    private val workerHandler = Handler(messageProcessorThread.looper)
    private val mainHandler = Handler(Looper.getMainLooper())

    // 后台任务
    private var nextRequestId = 0L
    private var pendingRequestId: Long? = null

    private var pendingWorkerRunnable: Runnable? = null
    private var pendingDeliveryRunnable: Runnable? = null

    fun receiveMessage() {

        val currentState = _uiState.value ?: return

        if (currentState.isReceiving) {
            return
        }

        val requestId = ++nextRequestId
        pendingRequestId = requestId

        _uiState.value = currentState.copy(
            statusResId = R.string.message_waiting,
            isReceiving = true
        )

        val deliveryRunnable = Runnable {

            if (pendingRequestId != requestId) {
                return@Runnable
            }

            // 更新未读消息+1
            val latestState = _uiState.value ?: return@Runnable

            _uiState.value = latestState.copy(
                unreadCount = latestState.unreadCount + 1,
                statusResId = R.string.message_received,
                isReceiving = false
            )

            pendingRequestId = null
            pendingDeliveryRunnable = null
            pendingWorkerRunnable = null
        }


        // 后台线程处理消息，模拟异步操作，之后更新UI
        val workerRunnable = Runnable {
            Log.d(
                TAG,
                "后台线程处理消息：${Thread.currentThread().name}"
            )

            mainHandler.post(deliveryRunnable)
        }

        pendingWorkerRunnable = workerRunnable
        pendingDeliveryRunnable = deliveryRunnable

        workerHandler.postDelayed(workerRunnable, 2000L)

    }

    fun cancelReceiveMessage() {
        val currentState = _uiState.value ?: return

        if (!currentState.isReceiving) {
            return
        }

        pendingWorkerRunnable?.let { workerHandler.removeCallbacks(it) }
        pendingDeliveryRunnable?.let { mainHandler.removeCallbacks(it) }

        pendingRequestId = null
        pendingWorkerRunnable = null
        pendingDeliveryRunnable = null

        _uiState.value = currentState.copy(
            statusResId = R.string.message_cancelled,
            isReceiving = false
        )

    }

    override fun onCleared() {
        workerHandler.removeCallbacksAndMessages(null)
        mainHandler.removeCallbacksAndMessages(null)

        messageProcessorThread.quitSafely()

        super.onCleared()
    }


}
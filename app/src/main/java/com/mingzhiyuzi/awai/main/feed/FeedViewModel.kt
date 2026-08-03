package com.mingzhiyuzi.awai.main.feed

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class FeedViewModel : ViewModel() {

    private val _uiState = MutableLiveData(FeedUiState())
    val uiState: LiveData<FeedUiState> = _uiState

    companion object {
        private const val TAG = "FeedViewModel"
    }

    fun refreshFeed() {
        val currentState = _uiState.value ?: FeedUiState()

        _uiState.value = currentState.copy(
            refreshCount = currentState.refreshCount.plus(1),
            statusMessage = "刷新成功"
        )

    }

    // region ViewModel 生命周期
    override fun onCleared() {
        Log.d(TAG, "onCleared")
        super.onCleared()
    }
    // endregion

}
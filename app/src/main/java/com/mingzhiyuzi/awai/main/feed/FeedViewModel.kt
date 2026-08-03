package com.mingzhiyuzi.awai.main.feed

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class FeedViewModel : ViewModel() {

    private val _uiState = MutableLiveData(FeedUiState())
    val uiState: LiveData<FeedUiState> = _uiState

    fun refreshFeed() {
        val currentState = _uiState.value ?: FeedUiState()

        _uiState.value = currentState.copy(
            refreshCount = currentState.refreshCount.plus(1),
            statusMessage = "刷新成功"
        )

    }

}
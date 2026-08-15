package com.mingzhiyuzi.awai.main.message

import androidx.annotation.StringRes
import com.mingzhiyuzi.awai.R

data class MessageUiState(
    val unreadCount: Int = 0,
    @StringRes val statusResId: Int = R.string.message_ready,
    val isReceiving: Boolean = false
)

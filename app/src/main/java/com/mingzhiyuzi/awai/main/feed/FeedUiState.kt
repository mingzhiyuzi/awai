package com.mingzhiyuzi.awai.main.feed

data class FeedUiState(
    val refreshCount: Int = 0,
    val statusMessage: String = "暂无刷新记录"
)
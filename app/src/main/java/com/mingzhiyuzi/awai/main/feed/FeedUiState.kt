package com.mingzhiyuzi.awai.main.feed

import com.mingzhiyuzi.awai.model.Post

data class FeedUiState(
    val posts: List<Post> = emptyList(),
    val isInitialLoading: Boolean = true, // 首次进入是否正在加载
    val isRefreshing: Boolean = false, // 是否下拉正在刷新
    val isLoadingMore: Boolean = false, // 是否正在加载下一页
    val hasMore: Boolean = false // 服务端是否还有下一页
)
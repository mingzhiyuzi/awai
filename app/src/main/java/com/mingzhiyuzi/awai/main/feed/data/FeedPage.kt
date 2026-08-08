package com.mingzhiyuzi.awai.main.feed.data

import com.mingzhiyuzi.awai.model.Post

data class FeedPage(
    val posts: List<Post>,
    val hasMore: Boolean,
    val source: FeedDataSource
)

enum class FeedDataSource {
    NETWORK,
    CACHE
}
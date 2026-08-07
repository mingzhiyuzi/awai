package com.mingzhiyuzi.awai.main.feed.data

import com.mingzhiyuzi.awai.main.feed.data.remote.FeedApi
import com.mingzhiyuzi.awai.main.feed.data.remote.NetworkClient
import com.mingzhiyuzi.awai.main.feed.data.remote.toPost

class FeedRepository(
    private val feedApi: FeedApi = NetworkClient.feedApi
) {

    suspend fun loadPage(
        page: Int,
        pageSize: Int
    ): FeedPage {

        val postDtos = feedApi.getPosts(page, pageSize)

        return FeedPage(
            posts = postDtos.map { it.toPost() },
            hasMore = postDtos.size == pageSize
        )
    }

}
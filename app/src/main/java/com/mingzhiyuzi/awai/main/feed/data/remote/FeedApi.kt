package com.mingzhiyuzi.awai.main.feed.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface FeedApi {

    @GET("posts")
    suspend fun getPosts(
        @Query("_page") page: Int,
        @Query("_limit") pageSize: Int
    ): List<PostDto>

}
package com.mingzhiyuzi.awai.main.feed.data.remote

import com.google.gson.annotations.SerializedName


data class PostDto(
    @SerializedName("userId")
    val userId: Int,

    @SerializedName("id")
    val id: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("body")
    val body: String
)
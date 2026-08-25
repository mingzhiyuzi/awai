package com.mingzhiyuzi.awai.main.feed.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feed_remote_keys")
data class FeedRemoteKeyEntity(
    @PrimaryKey
    val postId: Int,
    val prevKey: Int?,
    val nextKey: Int?
)
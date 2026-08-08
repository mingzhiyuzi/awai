package com.mingzhiyuzi.awai.main.feed.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 这里把 User 展开成多个字段，没有直接写：
 * val author: User
 * 因为 SQLite 原生并不认识 User 对象。当前缓存场景只需要随动态一起读取作者信息，展开字段比额外建立用户表和关联查询更简单。
 */
@Entity(tableName = "feed_posts")
data class PostEntity(
    @PrimaryKey
    val id: Int,
    val authorId: Int,
    val authorPhone: String,
    val authorDisplayName: String,
    val authorAvatarUrl: String,
    val content: String,
    val imageUrls: List<String>,
    val createdAtMillis: Long,
    val isLiked: Boolean,
    val likeCount: Int,
    val feedOrder: Int
)
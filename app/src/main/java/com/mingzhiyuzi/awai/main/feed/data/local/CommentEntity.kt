package com.mingzhiyuzi.awai.main.feed.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "post_comments",
    indices = [
        Index(
            value = ["postId", "commentOrder"]
        )
    ]
)
data class CommentEntity(
    @PrimaryKey
    val id: Long,
    val postId: Int,
    val authorId: Int,
    val authorPhone: String,
    val authorDisplayName: String,
    val authorAvatarUrl: String,
    val content: String,
    val createdAtMillis: Long,
    val replyToCommentId: Long?,
    val replyToUserName: String?,
    val commentOrder: Int
)
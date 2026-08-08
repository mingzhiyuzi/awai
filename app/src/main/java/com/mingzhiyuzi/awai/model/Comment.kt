package com.mingzhiyuzi.awai.model

data class Comment(
    val id: Long,
    val postId: Int,
    val author: User,
    val content: String,
    val createdAtMillis: Long,
    val replyToCommentId: Long? = null,
    val replyToUserName: String? = null
)
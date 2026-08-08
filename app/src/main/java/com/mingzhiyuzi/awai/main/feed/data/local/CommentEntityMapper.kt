package com.mingzhiyuzi.awai.main.feed.data.local

import com.mingzhiyuzi.awai.model.Comment
import com.mingzhiyuzi.awai.model.User

fun Comment.toEntity(
    commentOrder: Int
): CommentEntity {
    return CommentEntity(
        id = id,
        postId = postId,
        authorId = author.id,
        authorPhone = author.phone,
        authorDisplayName = author.displayName,
        authorAvatarUrl = author.avatarUrl,
        content = content,
        createdAtMillis = createdAtMillis,
        replyToCommentId = replyToCommentId,
        replyToUserName = replyToUserName,
        commentOrder = commentOrder
    )
}

fun CommentEntity.toComment(): Comment {
    return Comment(
        id = id,
        postId = postId,
        author = User(
            id = authorId,
            phone = authorPhone,
            displayName = authorDisplayName,
            avatarUrl = authorAvatarUrl
        ),
        content = content,
        createdAtMillis = createdAtMillis,
        replyToCommentId = replyToCommentId,
        replyToUserName = replyToUserName
    )
}
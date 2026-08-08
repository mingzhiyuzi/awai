package com.mingzhiyuzi.awai.main.feed.data.local

import com.mingzhiyuzi.awai.model.Post
import com.mingzhiyuzi.awai.model.User

fun Post.toEntity(feedOrder: Int): PostEntity {
    return PostEntity(
        id = id,
        authorId = author.id,
        authorPhone = author.phone,
        authorDisplayName = author.displayName,
        authorAvatarUrl = author.avatarUrl,
        content = content,
        imageUrls = imageUrls,
        createdAtMillis = createdAtMillis,
        isLiked = isLiked,
        likeCount = likeCount,
        feedOrder = feedOrder
    )
}

fun PostEntity.toPost(): Post {
    return Post(
        id = id,
        author = User(
            id = authorId,
            phone = authorPhone,
            displayName = authorDisplayName,
            avatarUrl = authorAvatarUrl
        ),
        content = content,
        imageUrls = imageUrls,
        createdAtMillis = createdAtMillis,
        isLiked = isLiked,
        likeCount = likeCount
    )
}
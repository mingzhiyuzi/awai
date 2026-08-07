package com.mingzhiyuzi.awai.main.feed.data.remote

import com.mingzhiyuzi.awai.model.Post
import com.mingzhiyuzi.awai.model.User

/**
 * 在 Kotlin 中，当访问当前作用域内的成员时，this 可以省略。
 */
private val mockBaseTimeMillis =
    System.currentTimeMillis()

fun PostDto.toPost(): Post {
    return Post(
        id = id, // 这里的 id 是 this.id
        author = User(
            id = userId,
            phone = "",
            displayName = "淡友 $userId",
            avatarUrl =
                "https://picsum.photos/seed/user-$userId/200/200"
        ),
        content = "$title\n\n$body",
        imageUrls = createImageUrls(), // 这里的 createImageUrls() 是 this.createImageUrls()
        createdAtMillis =
            mockBaseTimeMillis - id * 60_000L,
        isLiked = false,
        likeCount = id * 7 % 100
    )
}

private fun PostDto.createImageUrls(): List<String> {
    return when (id % 3) {
        0 -> emptyList()

        1 -> listOf(
            "https://picsum.photos/seed/post-$id/1200/675"
        )

        else -> (1..4).map { imageIndex ->
            "https://picsum.photos/seed/post-$id-$imageIndex/600/600"
        }
    }
}

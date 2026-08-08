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

private val mockImageCounts = listOf(
    0,  // 纯文字
    1,  // 单图
    4,  // 四图
    9,  // 九图
    2,  // 两图
    3,  // 三图
    5,  // 五图
    6,  // 六图
    7,  // 七图
    8   // 八图
)

private fun PostDto.createImageUrls(): List<String> {
    val imageCount =
        mockImageCounts[id % mockImageCounts.size]

    return when (imageCount) {
        0 -> emptyList()

        1 -> listOf(
            "https://picsum.photos/seed/post-$id/1200/675"
        )

        else -> (1..imageCount).map { imageIndex ->
            "https://picsum.photos/seed/post-$id-$imageIndex/600/600"
        }
    }
}

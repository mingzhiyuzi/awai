package com.mingzhiyuzi.awai.main.feed.data

import com.mingzhiyuzi.awai.model.Post
import com.mingzhiyuzi.awai.model.User

data class FeedPage(
    val posts: List<Post>,
    val hasMore: Boolean
)

class FeedMockDataStore {

    private val nowMillis = System.currentTimeMillis()

    private val minuteMillis = 60_000L
    private val hourMillis = 60 * minuteMillis
    private val dayMillis = 24 * hourMillis

    private var shouldFailNextLoadMore = true

    private fun createPosts(): List<Post> {
        val castleWalker = User(
            id = 1,
            phone = "18800000001",
            displayName = "尾张散步者",
            avatarUrl = "https://picsum.photos/seed/oda-castle/200/200"
        )
        val galaxyX = User(
            id = 2,
            phone = "18800000002",
            displayName = "银河系第七颗星",
            avatarUrl = "https://picsum.photos/seed/xg-galaxy/200/200"
        )
        val filmDiary = User(
            id = 3,
            phone = "18800000003",
            displayName = "胶片里的小松",
            avatarUrl = "https://picsum.photos/seed/nana-film/200/200"
        )

        return listOf(
            Post(
                id = 101,
                author = castleWalker,
                content = "如果穿越到战国时代，我大概当不了军师，只想在城下町开一家按时打烊的茶屋。",
                imageUrls = emptyList(),
                createdAtMillis = nowMillis - 10 * minuteMillis,
                isLiked = false,
                likeCount = 16
            ),
            Post(
                id = 102,
                author = galaxyX,
                content = "下班循环 XG 的歌，走出地铁时突然觉得今天也有自己的出场音乐。",
                imageUrls = listOf("https://picsum.photos/seed/xg-stage/1200/675"),
                createdAtMillis = nowMillis - 3 * hourMillis,
                isLiked = true,
                likeCount = 39
            ),
            Post(
                id = 103,
                author = filmDiary,
                content = "重看小松菜奈的电影，把喜欢的色调截成了四格。阴天、胶片和安静的街道很相配。",
                imageUrls = (1..4).map { index ->
                    "https://picsum.photos/seed/nana-film-$index/600/600"
                },
                createdAtMillis = nowMillis - 1 * dayMillis,
                isLiked = false,
                likeCount = 28
            ),
            Post(
                id = 104,
                author = castleWalker,
                content = "周末的九张战国城迹巡礼：天守、石垣、护城河，还有一份比预想中更好吃的兵粮丸。",
                imageUrls = (1..9).map { index ->
                    "https://picsum.photos/seed/sengoku-castle-$index/600/600"
                },
                createdAtMillis = nowMillis - 3 * dayMillis,
                isLiked = false,
                likeCount = 47
            ),
            Post(
                id = 105,
                author = galaxyX,
                content = "今日小目标：练会一小段 XG 的编舞。完成度不重要，先让客厅成为五分钟舞台。",
                imageUrls = emptyList(),
                createdAtMillis = nowMillis - 7 * dayMillis,
                isLiked = true,
                likeCount = 51
            )
        )
    }

    fun loadPage(
        page: Int,
        pageSize: Int
    ): FeedPage {

        if (page == 2 && shouldFailNextLoadMore) {
            shouldFailNextLoadMore = false
            throw IllegalStateException("模拟加载更多失败")
        }

        val allPosts = createPosts()

        val fromIndex = (page - 1) * pageSize

        if (fromIndex >= allPosts.size) {
            return FeedPage(
                posts = emptyList(),
                hasMore = false
            )
        }

        val toIndex = minOf(
            fromIndex + pageSize,
            allPosts.size
        )

        return FeedPage(
            posts = allPosts.subList(fromIndex, toIndex),
            hasMore = toIndex < allPosts.size
        )
    }

}

package com.mingzhiyuzi.awai.main.feed.data

import com.mingzhiyuzi.awai.main.feed.data.local.PostDao
import com.mingzhiyuzi.awai.main.feed.data.local.toEntity
import com.mingzhiyuzi.awai.main.feed.data.local.toPost
import com.mingzhiyuzi.awai.main.feed.data.remote.FeedApi
import com.mingzhiyuzi.awai.main.feed.data.remote.toPost
import com.mingzhiyuzi.awai.model.Post
import kotlin.coroutines.cancellation.CancellationException

class FeedRepository(
    private val feedApi: FeedApi,
    private val postDao: PostDao
) {

    suspend fun getPostDetail(postId: Int): Post? {
        return postDao.getPostById(postId)?.toPost()
    }

    suspend fun toggleLike(postId: Int): Post? {
        val postEntity = postDao.getPostById(postId) ?: return null

        val updatedPostEntity = postEntity.copy(
            isLiked = !postEntity.isLiked,
            likeCount = if (postEntity.isLiked) {
                (postEntity.likeCount - 1).coerceAtLeast(0)
            } else {
                postEntity.likeCount + 1
            }
        )

        postDao.updatePost(updatedPostEntity)
        return updatedPostEntity.toPost()
    }

    suspend fun loadPage(
        page: Int,
        pageSize: Int
    ): FeedPage {

        try {
            val postDtos = feedApi.getPosts(page, pageSize)

            val posts = postDtos.map { it.toPost() }

            val postEntities =
                posts.mapIndexed { index, post ->
                    val feedOrder =
                        (page - 1) * pageSize + index

                    post.toEntity(feedOrder)
                }

            if (page == 1) {
                postDao.replaceAllPosts(postEntities)
            } else {
                postDao.insertPosts(postEntities)
            }

            return FeedPage(
                posts = posts,
                hasMore = postDtos.size == pageSize,
                source = FeedDataSource.NETWORK
            )
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            if (page != 1) {
                throw exception
            }

            val cachedPosts =
                postDao.getAllPosts()
                    .map { entity ->
                        entity.toPost()
                    }

            if (cachedPosts.isEmpty()) {
                throw exception
            }

            return FeedPage(
                posts = cachedPosts,
                hasMore = false,
                source = FeedDataSource.CACHE
            )
        }


    }

}
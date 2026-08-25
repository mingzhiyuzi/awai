package com.mingzhiyuzi.awai.main.feed.data

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.mingzhiyuzi.awai.main.feed.data.local.AwaiDatabase
import com.mingzhiyuzi.awai.main.feed.data.local.PostDao
import com.mingzhiyuzi.awai.main.feed.data.local.toPost
import com.mingzhiyuzi.awai.main.feed.data.paging.FeedRemoteMediator
import com.mingzhiyuzi.awai.main.feed.data.remote.FeedApi
import com.mingzhiyuzi.awai.model.Post
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FeedRepository(
    private val feedApi: FeedApi,
    private val postDao: PostDao,
    private val database: AwaiDatabase
) {

    private companion object {
        const val PAGING_PAGE_SIZE = 10
        const val PREFETCH_DISTANCE = 3
    }

    @OptIn(ExperimentalPagingApi::class)
    fun getPagedPosts(): Flow<PagingData<Post>> {
        return Pager(
            config = PagingConfig(
                pageSize = PAGING_PAGE_SIZE,
                initialLoadSize = PAGING_PAGE_SIZE,
                prefetchDistance = PREFETCH_DISTANCE,
                enablePlaceholders = false
            ),
            remoteMediator = FeedRemoteMediator(
                feedApi = feedApi,
                database = database
            ),
            pagingSourceFactory = {
                postDao.getPagingSource()
            }
        ).flow.map { pagingData ->
            pagingData.map { entity ->
                entity.toPost()
            }
        }
    }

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


}
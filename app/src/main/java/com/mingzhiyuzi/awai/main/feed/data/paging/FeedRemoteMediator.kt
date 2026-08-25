package com.mingzhiyuzi.awai.main.feed.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.mingzhiyuzi.awai.main.feed.data.local.AwaiDatabase
import com.mingzhiyuzi.awai.main.feed.data.local.FeedRemoteKeyEntity
import com.mingzhiyuzi.awai.main.feed.data.local.PostEntity
import com.mingzhiyuzi.awai.main.feed.data.local.toEntity
import com.mingzhiyuzi.awai.main.feed.data.remote.FeedApi
import com.mingzhiyuzi.awai.main.feed.data.remote.toPost
import kotlin.coroutines.cancellation.CancellationException

@OptIn(ExperimentalPagingApi::class)
class FeedRemoteMediator(
    private val feedApi: FeedApi,
    private val database: AwaiDatabase
) : RemoteMediator<Int, PostEntity>() {

    private val postDao = database.postDao()
    private val remoteKeyDao = database.feedRemoteKeyDao()

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, PostEntity>
    ): MediatorResult {
        val page = when (loadType) {
            LoadType.REFRESH -> {
                val remoteKey = getRemoteKeyClosestToCurrentPosition(state)

                remoteKey?.nextKey?.minus(1) ?: INITIAL_PAGE
            }

            LoadType.PREPEND -> {
                return MediatorResult.Success(
                    endOfPaginationReached = true
                )
            }

            LoadType.APPEND -> {
                val lastPost = state.lastItemOrNull()
                    ?: return MediatorResult.Success(
                        endOfPaginationReached = true
                    )

                val remoteKey =
                    remoteKeyDao.remoteKeyByPostId(lastPost.id)

                remoteKey?.nextKey
                    ?: return MediatorResult.Success(
                        endOfPaginationReached = true
                    )
            }
        }

        try {
            val postDtos = feedApi.getPosts(
                page = page,
                pageSize = state.config.pageSize
            )

            val posts = postDtos.map { it.toPost() }
            val endReached = posts.isEmpty()

            database.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    remoteKeyDao.clearRemoteKeys()
                    postDao.deleteAllPosts()
                }

                val prevKey =
                    if (page == INITIAL_PAGE) null else page - 1
                val nextKey =
                    if (endReached) null else page + 1

                val postEntities =
                    posts.mapIndexed { index, post ->
                        post.toEntity(
                            feedOrder =
                                (page - INITIAL_PAGE) *
                                        state.config.pageSize + index
                        )
                    }

                val remoteKeys =
                    posts.map {
                        FeedRemoteKeyEntity(
                            postId = it.id,
                            prevKey = prevKey,
                            nextKey = nextKey
                        )
                    }

                postDao.insertPosts(postEntities)
                remoteKeyDao.insertAll(remoteKeys)
            }

            return MediatorResult.Success(
                endOfPaginationReached = endReached
            )
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            return MediatorResult.Error(exception)
        }
    }

    private suspend fun getRemoteKeyClosestToCurrentPosition(
        state: PagingState<Int, PostEntity>
    ): FeedRemoteKeyEntity? {
        val anchorPosition = state.anchorPosition ?: return null
        val post = state.closestItemToPosition(anchorPosition)
            ?: return null

        return remoteKeyDao.remoteKeyByPostId(post.id)
    }

    private companion object {
        const val INITIAL_PAGE = 1
    }

}
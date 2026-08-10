package com.mingzhiyuzi.awai.main.feed

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mingzhiyuzi.awai.main.feed.data.FeedDataSource
import com.mingzhiyuzi.awai.main.feed.data.FeedRepository
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class FeedViewModel(
    private val feedRepository: FeedRepository
) : ViewModel() {

    companion object {
        private const val TAG = "FeedViewModel"
        private const val PAGE_SIZE = 3
    }

    /**
     * 当 ViewModel 有构造参数时，系统无法自动创建，需要工厂来提供依赖
     */
    class Factory(
        private val feedRepository: FeedRepository
    ): ViewModelProvider.Factory {

        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {
            if (
                modelClass.isAssignableFrom(
                    FeedViewModel::class.java
                )
            ) {
                @Suppress("UNCHECKED_CAST")
                return FeedViewModel(feedRepository) as T
            }

            throw IllegalArgumentException(
                "Unknown ViewModel class: ${modelClass.name}"
            )
        }

    }


    private val _uiState = MutableLiveData(FeedUiState())
    val uiState: LiveData<FeedUiState> = _uiState

    private val _uiEvent =
        MutableLiveData<ConsumableEvent<FeedUiEvent>>()

    val uiEvent: LiveData<ConsumableEvent<FeedUiEvent>> =
        _uiEvent

    private var currentPage = 0

    init {
        loadInitial()
    }

    // region ViewModel 生命周期
    override fun onCleared() {
        Log.d(TAG, "onCleared")
        super.onCleared()
    }
    // endregion

    // region 数据加载
    private fun loadInitial() {

        val currentState = _uiState.value ?: FeedUiState()

        if(currentState.isInitialLoading) {
            return
        }

        // 没有在进行初始化，那么则获取数据
        _uiState.value = currentState.copy(
            isInitialLoading = true
        )

        viewModelScope.launch {
            try {
                val firstPage = feedRepository.loadPage(1, PAGE_SIZE)

                currentPage = 1

                val latestState = _uiState.value ?: return@launch

                _uiState.value = latestState.copy(
                    posts = firstPage.posts,
                    isInitialLoading = false,
                    hasMore = firstPage.hasMore,
                    loadError = null
                )

                notifyIfShowingCached(firstPage.source)

            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e(TAG, "initial load failed", exception)

                val latestState = _uiState.value ?: return@launch

                _uiState.value = latestState.copy(
                    isInitialLoading = false,
                    loadError = FeedLoadError.INITIAL
                )

            }

        }

    }

    fun loadMore() {
        val currentState = _uiState.value ?: return

        if (
            currentState.isInitialLoading ||
            currentState.isRefreshing ||
            currentState.isLoadingMore ||
            !currentState.hasMore
        ) {
            return
        }

        _uiState.value = currentState.copy(
            isLoadingMore = true
        )

        viewModelScope.launch {

            try {
                val nextPageNumber = currentPage + 1
                val nextPage = feedRepository.loadPage(
                    page = nextPageNumber,
                    pageSize = PAGE_SIZE
                )

                currentPage = nextPageNumber

                val latestState = _uiState.value ?: return@launch

                _uiState.value = latestState.copy(
                    posts = latestState.posts + nextPage.posts,
                    isLoadingMore = false,
                    hasMore = nextPage.hasMore,
                    loadError = null
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e(TAG, "loadMore failed", exception)

                val latestState = _uiState.value ?: return@launch

                _uiState.value = latestState.copy(
                    isLoadingMore = false,
                )
                _uiEvent.value = ConsumableEvent(FeedUiEvent.LOAD_MORE_FAILED)
            }
        }

    }

    fun refresh() {
        val currentState = _uiState.value ?: FeedUiState()

        if (
            currentState.isInitialLoading ||
            currentState.isRefreshing ||
            currentState.isLoadingMore
        ) {
            return
        }

        // 刷新数据
        _uiState.value = currentState.copy(
            isRefreshing = true
        )

        viewModelScope.launch {
            try {
                val firstPage = feedRepository.loadPage(
                    page = 1,
                    pageSize = PAGE_SIZE
                )

                currentPage = 1

                val latestState = _uiState.value ?: return@launch

                _uiState.value = latestState.copy(
                    posts = firstPage.posts,
                    isRefreshing = false,
                    hasMore = firstPage.hasMore,
                    loadError = null
                )

                notifyIfShowingCached(firstPage.source)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e(TAG, "refresh failed", exception)

                val latestState = _uiState.value ?: return@launch

                _uiState.value = latestState.copy(
                    isRefreshing = false,
                )
                _uiEvent.value = ConsumableEvent(FeedUiEvent.REFRESH_FAILED)
            }
        }
    }

    /**
     * 现在 loadError 只负责首次加载失败
     */
    fun retry() {
        val currentState = _uiState.value ?: return

        if (currentState.loadError != FeedLoadError.INITIAL) {
            return
        }

        _uiState.value = currentState.copy(
            loadError = null
        )

        loadInitial()
    }
    // endregion

    // region 数据操作
    fun toggleLike(postId: Int) {
        viewModelScope.launch {
            val updatedPost = feedRepository.toggleLike(postId)
                ?: return@launch

            updatePostLike(
                postId = updatedPost.id,
                isLiked = updatedPost.isLiked,
                likeCount = updatedPost.likeCount
            )
        }
    }

    fun updatePostLike(
        postId: Int,
        isLiked: Boolean,
        likeCount: Int
    ) {
        val currentState = _uiState.value
            ?: return

        _uiState.value = currentState.copy(
            posts = currentState.posts.map { post ->
                if (post.id == postId) {
                    post.copy(
                        isLiked = isLiked,
                        likeCount = likeCount
                    )
                } else {
                    post
                }
            }
        )
    }
    // endregion

    // region 判断数据来源
    private fun notifyIfShowingCached(source: FeedDataSource) {
        if (source == FeedDataSource.CACHE) {
            _uiEvent.value = ConsumableEvent(
                FeedUiEvent.SHOWING_CACHED_DATA
            )
        }
    }
    // endregion

}
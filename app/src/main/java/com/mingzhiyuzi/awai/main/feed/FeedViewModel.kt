package com.mingzhiyuzi.awai.main.feed

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mingzhiyuzi.awai.main.feed.data.FeedMockDataStore
import com.mingzhiyuzi.awai.model.Post
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class FeedViewModel : ViewModel() {

    companion object {
        private const val TAG = "FeedViewModel"
        private const val PAGE_SIZE = 3
    }


    private val feedDataStore = FeedMockDataStore()

    private val _uiState = MutableLiveData(FeedUiState())
    val uiState: LiveData<FeedUiState> = _uiState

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
            delay(800)
            val firstPage = feedDataStore.loadPage(1, PAGE_SIZE)

            currentPage = 1

            _uiState.value = currentState.copy(
                posts = firstPage.posts,
                isInitialLoading = false,
                hasMore = firstPage.hasMore
            )
        }

    }

    fun loadMore() {
        val currentState = _uiState.value ?: return

        if (
            currentState.isInitialLoading ||
            currentState.isRefreshing ||
            currentState.isLoadingMore ||
            !currentState.hasMore ||
            currentState.loadError != null
        ) {
            return
        }

        _uiState.value = currentState.copy(
            isLoadingMore = true
        )

        viewModelScope.launch {
            delay(800)

            try {
                val nextPageNumber = currentPage + 1
                val nextPage = feedDataStore.loadPage(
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
            } catch (exception: Exception) {
                Log.e(TAG, "loadMore failed", exception)

                val latestState = _uiState.value ?: return@launch

                _uiState.value = latestState.copy(
                    isLoadingMore = false,
                    loadError = FeedLoadError.LOAD_MORE
                )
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
            delay(800)
            val firstPage = feedDataStore.loadPage(1, PAGE_SIZE)

            currentPage = 1

            val latestState = _uiState.value ?: return@launch

            _uiState.value = latestState.copy(
                posts = firstPage.posts,
                isRefreshing = false,
                hasMore = firstPage.hasMore
            )
        }
    }

    fun retryLoadMore() {
        val currentState = _uiState.value ?: return

        if (currentState.loadError != FeedLoadError.LOAD_MORE) {
            return
        }

        _uiState.value = currentState.copy(
            loadError = null
        )

        loadMore()
    }
    // endregion

    // region 数据操作
    fun toggleLike(postId: Int) {

        val currentState = _uiState.value ?: FeedUiState()

        val updatedPosts = currentState.posts.map { post ->
            if (post.id == postId) {
                post.copy(
                    isLiked = !post.isLiked,
                    likeCount = if (post.isLiked) {
                        (post.likeCount - 1).coerceAtLeast(0)
                    } else {
                        post.likeCount + 1
                    }
                )
            } else {
                post
            }
        }

        _uiState.value = currentState.copy(
            posts = updatedPosts
        )

    }
    // endregion

}
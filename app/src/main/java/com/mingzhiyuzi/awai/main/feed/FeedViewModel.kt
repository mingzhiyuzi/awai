package com.mingzhiyuzi.awai.main.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.mingzhiyuzi.awai.main.feed.data.FeedRepository
import kotlinx.coroutines.launch

class FeedViewModel(
    private val feedRepository: FeedRepository
) : ViewModel() {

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


    val pagedPosts = feedRepository
        .getPagedPosts()
        .cachedIn(viewModelScope)

    fun toggleLike(postId: Int) {
        viewModelScope.launch {
            feedRepository.toggleLike(postId)
        }
    }



}
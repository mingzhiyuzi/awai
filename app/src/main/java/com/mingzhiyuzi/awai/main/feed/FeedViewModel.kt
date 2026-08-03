package com.mingzhiyuzi.awai.main.feed

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mingzhiyuzi.awai.main.feed.data.FeedMockDataStore
import com.mingzhiyuzi.awai.model.Post

class FeedViewModel : ViewModel() {

    companion object {
        private const val TAG = "FeedViewModel"
    }


    private val feedDataStore = FeedMockDataStore()

    private val _posts = MutableLiveData(feedDataStore.createPosts())
    val posts: LiveData<List<Post>> = _posts

    // region ViewModel 生命周期
    override fun onCleared() {
        Log.d(TAG, "onCleared")
        super.onCleared()
    }
    // endregion

    // region 数据操作
    fun toggleLike(postId: Int) {

        val currentPosts = _posts.value.orEmpty()

        val updatedPosts = currentPosts.map { post ->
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

        _posts.value = updatedPosts

    }
    // endregion

}
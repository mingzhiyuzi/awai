package com.mingzhiyuzi.awai.main.feed

import android.util.Log
import androidx.lifecycle.ViewModel
import com.mingzhiyuzi.awai.main.feed.data.FeedMockDataStore
import com.mingzhiyuzi.awai.model.Post

class FeedViewModel : ViewModel() {

    companion object {
        private const val TAG = "FeedViewModel"
    }


    private val feedDataStore = FeedMockDataStore()

    val originalPosts: List<Post> = feedDataStore.createPosts()
    val posts: List<Post> = buildList {
        repeat(5) { groupIndex ->
            originalPosts.forEach { post ->
                add(
                    post.copy(
                        id = post.id + groupIndex * 1000
                    )
                )
            }
        }
    }

    // region ViewModel 生命周期
    override fun onCleared() {
        Log.d(TAG, "onCleared")
        super.onCleared()
    }
    // endregion

}
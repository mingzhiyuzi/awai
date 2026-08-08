package com.mingzhiyuzi.awai.postdetail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mingzhiyuzi.awai.main.feed.data.FeedRepository
import com.mingzhiyuzi.awai.postdetail.data.CommentRepository
import com.mingzhiyuzi.awai.utils.Event
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class PostDetailViewModel(
    private val postId: Int,
    private val feedRepository: FeedRepository,
    private val commentRepository: CommentRepository
) : ViewModel() {

    private val _uiState =
        MutableLiveData(PostDetailUiState())

    val uiState: LiveData<PostDetailUiState> =
        _uiState

    private val _event = MutableLiveData<Event<PostDetailEvent>>()

    val event: LiveData<Event<PostDetailEvent>> = _event

    init {
        loadPostDetail()
    }

    // region ViewModel 工厂
    class Factory(
        private val postId: Int,
        private val feedRepository: FeedRepository,
        private val commentRepository: CommentRepository
    ) : ViewModelProvider.Factory {

        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {
            if (
                modelClass.isAssignableFrom(
                    PostDetailViewModel::class.java
                )
            ) {
                @Suppress("UNCHECKED_CAST")
                return PostDetailViewModel(
                    postId = postId,
                    feedRepository = feedRepository,
                    commentRepository = commentRepository
                ) as T
            }

            throw IllegalArgumentException(
                "Unknown ViewModel class: ${modelClass.name}"
            )
        }
    }
    // endregion

    // region 加载数据
    private fun loadPostDetail() {
        _uiState.value = PostDetailUiState(
            isLoading = true
        )

        viewModelScope.launch {
            try {
                val post =
                    feedRepository.getPostDetail(postId)

                _uiState.value =
                    if (post == null) {
                        PostDetailUiState(
                            isLoading = false,
                            isError = true
                        )
                    } else {
                        val comments = commentRepository.getComments(postId)
                        PostDetailUiState(
                            isLoading = false,
                            post = post,
                            comments = comments
                        )
                    }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = PostDetailUiState(
                    isLoading = false,
                    isError = true
                )
            }
        }
    }

    fun retry() {
        loadPostDetail()
    }
    // endregion

    // region 数据操作
    fun toggleLike(postId: Int) {

        val currentState = _uiState.value ?: PostDetailUiState()

        val updatePost = currentState.post?.let { post ->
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
            post = updatePost
        )

    }

    fun publishComment(content: String) {
        val currentState = _uiState.value ?: return

        if (currentState.isSendingComment) {
            return
        }

        _uiState.value = currentState.copy(
            isSendingComment = true,
        )

        viewModelScope.launch {
            try {
                val comment = commentRepository.publishComment(
                    postId = postId,
                    content = content
                )

                val latestState = _uiState.value ?: return@launch

                _uiState.value = latestState.copy(
                    isSendingComment = false,
                    comments = latestState.comments + comment
                )
                _event.value = Event(PostDetailEvent.CommentPublished)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                val latestState = _uiState.value ?: return@launch

                _uiState.value = latestState.copy(
                    isSendingComment = false
                )

                _event.value = Event(
                    PostDetailEvent.CommentPublishFailed(
                        exception.message ?: "发送评论失败"
                    )
                )
            }
        }
    }
    // endregion

}
package com.mingzhiyuzi.awai.postdetail

import com.mingzhiyuzi.awai.model.Comment
import com.mingzhiyuzi.awai.model.Post

data class PostDetailUiState(
    val isLoading: Boolean = true,
    val post: Post? = null,
    val comments: List<Comment> = emptyList(),
    val isError: Boolean = false,
    val isSendingComment: Boolean = false, // isSendingComment 防止用户连续点击发送，产生重复评论
    val replyTarget: Comment? = null,
)
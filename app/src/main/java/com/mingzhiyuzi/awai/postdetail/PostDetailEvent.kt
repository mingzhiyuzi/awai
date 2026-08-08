package com.mingzhiyuzi.awai.postdetail

sealed interface PostDetailEvent {

    data object CommentPublished : PostDetailEvent

    data class CommentPublishFailed(val message: String) : PostDetailEvent

}
package com.mingzhiyuzi.awai.postdetail

sealed interface PostDetailEvent {

    data object CommentPublished : PostDetailEvent

    data class CommentPublishFailed(val message: String) : PostDetailEvent

    // 它只负责“让输入框获取焦点、弹出键盘”，不能放进 UiState，否则旋转会重复弹键盘。
    data object RequestCommentInputFocus: PostDetailEvent

}
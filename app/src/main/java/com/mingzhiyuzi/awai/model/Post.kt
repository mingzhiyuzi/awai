package com.mingzhiyuzi.awai.model

/**
 * 用图片数量区分动态类型
 * 0 张图片 → 纯文字动态
 * 1 张图片 → 单图动态
 * 2～9 张图片 → 九宫格动态
 */
data class Post(
    val id: Int,
    val author: User,
    val content: String,
    val imageUrls: List<String>,
    val createdAtMillis: Long,
    val isLiked: Boolean,
    val likeCount: Int
)

package com.mingzhiyuzi.awai.postdetail.data

import com.mingzhiyuzi.awai.main.feed.data.local.CommentDao
import com.mingzhiyuzi.awai.main.feed.data.local.toComment
import com.mingzhiyuzi.awai.main.feed.data.local.toEntity
import com.mingzhiyuzi.awai.model.Comment
import com.mingzhiyuzi.awai.model.User

class CommentRepository(
    private val commentDao: CommentDao
) {

    /**
     * 这里返回 Comment 的意义是：ViewModel 在写入成功后，
     * 可以把这条确定的评论追加到 uiState.comments，UI 再通过 ListAdapter.submitList() 刷新。
     */
    suspend fun publishComment(
        postId: Int,
        content: String,
        replyToCommentId: Long? = null,
        replyToUserName: String? = null
    ): Comment {
        val trimmedContent = content.trim()

        require(trimmedContent.isNotEmpty()) {
            "Comment content cannot be empty."
        }

        val comment = Comment(
            id = System.currentTimeMillis(),
            postId = postId,
            author = User(
                id = 1,
                phone = "",
                displayName = "淡用户",
                avatarUrl = "https://picsum.photos/seed/awai-user/200/200"
            ),
            content = trimmedContent,
            createdAtMillis = System.currentTimeMillis(),
            replyToCommentId = replyToCommentId,
            replyToUserName = replyToUserName,
        )

        val commentOrder = commentDao
            .getCommentsByPostId(postId)
            .size

        commentDao.insertComment(
            comment.toEntity(commentOrder = commentOrder)
        )

        return comment
    }

    suspend fun getComments(
        postId: Int
    ): List<Comment> {
        val cacheComments = commentDao.getCommentsByPostId(postId)
            .map { entity ->
                entity.toComment()
            }

        if(cacheComments.isNotEmpty()) {
            return cacheComments
        }

        val mockComments = createMockComments(postId)

        commentDao.insertComments(
            mockComments.mapIndexed { index, comment ->
                comment.toEntity( index)
            }
        )

        return mockComments
    }

    private fun createMockComments(
        postId: Int
    ): List<Comment> {
        val now = System.currentTimeMillis()

        return listOf(
            Comment(
                id = postId.toLong() * 100 + 1,
                postId = postId,
                author = User(
                    id = 11,
                    phone = "",
                    displayName = "织田信长",
                    avatarUrl =
                        "https://picsum.photos/seed/nobunaga/200/200"
                ),
                content = "天下布武，不如先把眼前这一页读完。",
                createdAtMillis = now - 12 * 60_000L
            ),
            Comment(
                id = postId.toLong() * 100 + 2,
                postId = postId,
                author = User(
                    id = 12,
                    phone = "",
                    displayName = "小松菜奈",
                    avatarUrl =
                        "https://picsum.photos/seed/nana-comment/200/200"
                ),
                content = "今天的风很适合慢慢走，也适合安静看一会儿。",
                createdAtMillis = now - 8 * 60_000L
            ),
            Comment(
                id = postId.toLong() * 100 + 3,
                postId = postId,
                author = User(
                    id = 13,
                    phone = "",
                    displayName = "上杉谦信",
                    avatarUrl =
                        "https://picsum.photos/seed/kenshin/200/200"
                ),
                content = "说得很好。",
                createdAtMillis = now - 3 * 60_000L,
                replyToCommentId = postId.toLong() * 100 + 1,
                replyToUserName = "织田信长"
            )
        )
    }

}
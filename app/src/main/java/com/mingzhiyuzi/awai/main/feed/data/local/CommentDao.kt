package com.mingzhiyuzi.awai.main.feed.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CommentDao {

    @Query(
        """
        SELECT * FROM post_comments
        WHERE postId = :postId
        ORDER BY commentOrder ASC
        """
    )
    suspend fun getCommentsByPostId(
        postId: Int
    ): List<CommentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComments(
        comments: List<CommentEntity>
    )

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(
        comment: CommentEntity
    )

    @Query(
        """
        DELETE FROM post_comments
        WHERE postId = :postId
        """
    )
    suspend fun deleteCommentsByPostId(
        postId: Int
    )
}
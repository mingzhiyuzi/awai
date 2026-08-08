package com.mingzhiyuzi.awai.main.feed.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface PostDao {

    @Query(
        """
        SELECT * FROM feed_posts
        ORDER BY feedOrder ASC
        """
    )
    suspend fun getAllPosts(): List<PostEntity>

    @Query(
        """
    SELECT * FROM feed_posts
    WHERE id = :postId
    LIMIT 1
    """
    )
    suspend fun getPostById(
        postId: Int
    ): PostEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<PostEntity>)

    @Query("DELETE FROM feed_posts")
    suspend fun deleteAllPosts()

    @Transaction
    suspend fun replaceAllPosts(posts: List<PostEntity>) {
        deleteAllPosts()
        insertPosts(posts)
    }

}
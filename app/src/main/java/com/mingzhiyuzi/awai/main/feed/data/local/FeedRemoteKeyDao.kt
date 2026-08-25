package com.mingzhiyuzi.awai.main.feed.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface FeedRemoteKeyDao {

    @Query(
        """
        SELECT * FROM feed_remote_keys
        WHERE postId = :postId
        """
    )
    suspend fun remoteKeyByPostId(
        postId: Int
    ): FeedRemoteKeyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(
        remoteKeys: List<FeedRemoteKeyEntity>
    )

    @Query("DELETE FROM feed_remote_keys")
    suspend fun clearRemoteKeys()
}
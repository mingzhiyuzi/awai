package com.mingzhiyuzi.awai.main.feed.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        PostEntity::class,
        CommentEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(PostTypeConverters::class)
abstract class AwaiDatabase : RoomDatabase() {

    companion object {
        val MIGRATION_1_2 = object : Migration(1,2) {
            override fun migrate(
                database: SupportSQLiteDatabase
            ) {
                database.execSQL(
                    """
                CREATE TABLE IF NOT EXISTS post_comments (
                    id INTEGER NOT NULL,
                    postId INTEGER NOT NULL,
                    authorId INTEGER NOT NULL,
                    authorPhone TEXT NOT NULL,
                    authorDisplayName TEXT NOT NULL,
                    authorAvatarUrl TEXT NOT NULL,
                    content TEXT NOT NULL,
                    createdAtMillis INTEGER NOT NULL,
                    replyToCommentId INTEGER,
                    replyToUserName TEXT,
                    commentOrder INTEGER NOT NULL,
                    PRIMARY KEY(id)
                )
                """.trimIndent()
                )

                database.execSQL(
                    """
                CREATE INDEX IF NOT EXISTS
                index_post_comments_postId_commentOrder
                ON post_comments(postId, commentOrder)
                """.trimIndent()
                )
            }
        }
    }

    abstract fun postDao(): PostDao

    abstract fun commentDao(): CommentDao

}
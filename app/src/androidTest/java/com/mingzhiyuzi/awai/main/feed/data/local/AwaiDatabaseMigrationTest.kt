package com.mingzhiyuzi.awai.main.feed.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AwaiDatabaseMigrationTest {

    private companion object {
        const val TEST_DB_NAME = "awai-migration-test"
    }

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AwaiDatabase::class.java
    )

    @Test
    fun migrate2To3_preservesPostsAndCreatesRemoteKeyTable() {

        helper.createDatabase(TEST_DB_NAME, 2).apply {
            execSQL(
                """
                INSERT INTO feed_posts (
                    id,
                    authorId,
                    authorPhone,
                    authorDisplayName,
                    authorAvatarUrl,
                    content,
                    imageUrls,
                    createdAtMillis,
                    isLiked,
                    likeCount,
                    feedOrder
                ) VALUES (
                    101,
                    1,
                    '',
                    '淡友 1',
                    '',
                    '迁移前的动态',
                    '[]',
                    0,
                    0,
                    0,
                    0
                )
                """.trimIndent()
            )

            close()
        }

        val migratedDatabase =
            helper.runMigrationsAndValidate(
                TEST_DB_NAME,
                3,
                true,
                AwaiDatabase.MIGRATION_2_3
            )

        migratedDatabase.query(
            "SELECT id FROM feed_posts WHERE id = 101"
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(101, cursor.getInt(0))
        }

        migratedDatabase.execSQL(
            """
            INSERT INTO feed_remote_keys (
                postId,
                prevKey,
                nextKey
            ) VALUES (
                101,
                NULL,
                2
            )
            """.trimIndent()
        )

        migratedDatabase.close()

    }

}

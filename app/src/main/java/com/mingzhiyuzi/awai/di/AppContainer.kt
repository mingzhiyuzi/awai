package com.mingzhiyuzi.awai.di

import android.content.Context
import androidx.room.Room
import com.mingzhiyuzi.awai.main.feed.data.FeedRepository
import com.mingzhiyuzi.awai.network.NetworkClient
import com.mingzhiyuzi.awai.data.session.SessionStorage
import com.mingzhiyuzi.awai.main.feed.data.local.AwaiDatabase
import com.mingzhiyuzi.awai.postdetail.data.CommentRepository

/**
 * AppContainer 是当前项目的“手动依赖注入容器”。后面学习 Dagger 2 时，它会帮助你理解依赖注入框架解决的是什么。
 */
class AppContainer(
    context: Context
) {

    private val database = Room.databaseBuilder(
        context.applicationContext,
        AwaiDatabase::class.java,
        "awai.db"
    ).addMigrations(AwaiDatabase.MIGRATION_1_2, AwaiDatabase.MIGRATION_2_3).build()

    private val postDao = database.postDao()
    private val commentDao = database.commentDao()

    val sessionStorage =
        SessionStorage(context)


    private val feedApi =
        NetworkClient.createFeedApi(
            sessionStorage
        )

    val feedRepository =
        FeedRepository(
            feedApi = feedApi,
            postDao = postDao,
            database = database
        )

    val commentRepository =
        CommentRepository(
            commentDao = commentDao
        )

}
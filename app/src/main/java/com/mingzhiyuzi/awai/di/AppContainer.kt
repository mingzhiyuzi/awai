package com.mingzhiyuzi.awai.di

import android.content.Context
import com.mingzhiyuzi.awai.main.feed.data.FeedRepository
import com.mingzhiyuzi.awai.network.NetworkClient
import com.mingzhiyuzi.awai.data.session.SessionStorage

/**
 * AppContainer 是当前项目的“手动依赖注入容器”。后面学习 Dagger 2 时，它会帮助你理解依赖注入框架解决的是什么。
 */
class AppContainer(
    context: Context
) {

    val sessionStorage =
        SessionStorage(context)


    private val feedApi =
        NetworkClient.createFeedApi(
            sessionStorage
        )

    val feedRepository =
        FeedRepository(feedApi)

}
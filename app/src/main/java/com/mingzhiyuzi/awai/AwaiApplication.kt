package com.mingzhiyuzi.awai

import android.app.Application
import com.mingzhiyuzi.awai.di.AppContainer

/**
 * Application的生命周期与应用进程一致，因此它适合持有应用级依赖容器。
 */
class AwaiApplication : Application() {

    val appContainer: AppContainer by lazy {
        AppContainer(this)
    }

}
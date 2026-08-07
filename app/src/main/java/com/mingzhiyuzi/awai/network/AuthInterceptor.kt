package com.mingzhiyuzi.awai.network

import com.mingzhiyuzi.awai.data.session.SessionStorage
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val sessionStorage: SessionStorage): Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originRequest = chain.request()
        val accessToken =
            sessionStorage.getAccessToken()
        if(accessToken.isNullOrEmpty()) {
            return chain.proceed(originRequest)
        }

        /**
         * 使用：
         * header("Authorization", ...)
         * 而不是：
         * addHeader("Authorization", ...)
         * 因为鉴权头通常只允许一个。header() 会覆盖已有同名 Header，避免重复添加。
         */
        val authenticatedRequest = originRequest.newBuilder()
            .header("Authorization", "Bearer ${sessionStorage.getAccessToken()}")
            .build()

        return chain.proceed(authenticatedRequest)

    }

}
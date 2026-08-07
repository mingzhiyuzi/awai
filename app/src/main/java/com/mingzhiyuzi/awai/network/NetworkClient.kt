package com.mingzhiyuzi.awai.network

import com.mingzhiyuzi.awai.BuildConfig
import com.mingzhiyuzi.awai.data.session.SessionStorage
import com.mingzhiyuzi.awai.main.feed.data.remote.FeedApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NetworkClient {

    private const val BASE_URL =
        "https://jsonplaceholder.typicode.com/"

    fun createFeedApi(
        sessionStorage: SessionStorage
    ): FeedApi {
        val loggingInterceptor =
            HttpLoggingInterceptor().apply {
                /**
                 * 这行很重要：
                 * redactHeader("Authorization")
                 * 否则 Debug日志会打印完整 Token。配置后应该显示为脱敏内容。
                 */
                redactHeader("Authorization")
                level = if(BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
            }

        val okHttpClient =
            OkHttpClient.Builder()
                .addInterceptor(AuthInterceptor(sessionStorage))
                .addInterceptor(loggingInterceptor)
                .build()

        val retrofit =
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(
                    GsonConverterFactory.create()
                )
                .build()


        return retrofit.create(FeedApi::class.java)
    }



}
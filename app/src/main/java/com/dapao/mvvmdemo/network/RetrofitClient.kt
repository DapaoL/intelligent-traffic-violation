package com.dapao.mvvmdemo.network

import com.dapao.mvvmdemo.utils.LogUtils
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * 应用中的 Retrofit 创建入口。
 */
object RetrofitClient {

    /**
     * Demo 使用的占位域名。
     */
    private const val BASE_URL = "https://example.com/api/"

    /**
     * 在调试阶段输出 HTTP 请求和响应日志。
     */
    private val loggingInterceptor = HttpLoggingInterceptor { message ->
        LogUtils.d("Retrofit", message)
    }.apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    /**
     * 共享 OkHttpClient，统一配置超时时间。
     */
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    /**
     * 共享 Retrofit 实例，统一配置序列化能力。
     */
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            // 这里是示例占位地址，接入真实接口时替换为正式域名。
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * 按需创建的 ApiService 实例。
     */
    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}

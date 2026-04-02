package com.dapao.mvvmdemo.network

import com.dapao.mvvmdemo.data.baidu.BaiduConfig
import com.dapao.mvvmdemo.utils.LogUtils
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * 百度 AI 接口专用 Retrofit 实例。
 */
object BaiduRetrofitClient {

    private val loggingInterceptor = HttpLoggingInterceptor { message ->
        LogUtils.d("BaiduRetrofit", message)
    }.apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    /**
     * 强制将响应体的 Content-Type 标记为 UTF-8，
     * 不对原始字节做任何转码，仅修正 mediaType 让 Gson 按 UTF-8 解析。
     * 解决百度部分接口 Content-Type 未带 charset（或标错）导致中文乱码的问题。
     */
    private val utf8Interceptor = Interceptor { chain ->
        val response = chain.proceed(chain.request())
        val body = response.body ?: return@Interceptor response
        val rawBytes = body.bytes()
        val utf8Type = "application/json; charset=utf-8".toMediaType()
        val newBody = rawBytes.toResponseBody(utf8Type)
        response.newBuilder().body(newBody).build()
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(utf8Interceptor)       // 先修正编码（此时 GZIP 已解压）
            .addInterceptor(loggingInterceptor)    // 再打印日志（看到的是正确中文）
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BaiduConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiService: BaiduOcrApiService by lazy {
        retrofit.create(BaiduOcrApiService::class.java)
    }
}

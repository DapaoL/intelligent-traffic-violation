package com.dapao.mvvmdemo.network

import com.dapao.mvvmdemo.model.home.BannerDto
import retrofit2.http.GET

/**
 * Demo 工程中使用的 Retrofit 接口定义。
 */
interface ApiService {

    /**
     * 获取首页 Banner 数据。
     */
    @GET("banners")
    suspend fun getBanners(): BaseResponse<List<BannerDto>>
}

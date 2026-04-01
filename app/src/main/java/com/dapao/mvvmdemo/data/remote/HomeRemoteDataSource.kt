package com.dapao.mvvmdemo.data.remote

import com.dapao.mvvmdemo.model.home.BannerDto
import com.dapao.mvvmdemo.network.ApiService
import com.dapao.mvvmdemo.network.BaseResponse
import com.dapao.mvvmdemo.network.RetrofitClient

/**
 * 首页远端数据源，负责调用 Banner 接口。
 */
class HomeRemoteDataSource(
    private val apiService: ApiService = RetrofitClient.apiService
) {

    /**
     * 向后端请求 Banner 数据。
     */
    suspend fun getBanners(): BaseResponse<List<BannerDto>> {
        return apiService.getBanners()
    }
}

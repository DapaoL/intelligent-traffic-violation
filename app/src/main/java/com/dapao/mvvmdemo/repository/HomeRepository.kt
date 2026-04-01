package com.dapao.mvvmdemo.repository

import com.dapao.mvvmdemo.common.ResultState
import com.dapao.mvvmdemo.model.home.BannerItem

/**
 * 首页数据仓库接口。
 */
interface HomeRepository {
    /**
     * 获取 Banner 列表，并转换成 UI 可直接使用的模型。
     */
    suspend fun getBannerList(): ResultState<List<BannerItem>>
}

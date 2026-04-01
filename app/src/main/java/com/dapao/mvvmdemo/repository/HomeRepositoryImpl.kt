package com.dapao.mvvmdemo.repository

import com.dapao.mvvmdemo.common.ResultState
import com.dapao.mvvmdemo.data.local.HomeLocalDataSource
import com.dapao.mvvmdemo.data.remote.HomeRemoteDataSource
import com.dapao.mvvmdemo.model.home.BannerItem
import com.dapao.mvvmdemo.network.NetworkResult
import com.dapao.mvvmdemo.network.safeApiCall

/**
 * 棣栭〉浠撳簱瀹炵幇锛屼紭鍏堣鍙栬繙绔暟鎹紝蹇呰鏃跺洖閫€鍒版湰鍦版暟鎹€? */
class HomeRepositoryImpl(
    private val remoteDataSource: HomeRemoteDataSource = HomeRemoteDataSource(),
    private val localDataSource: HomeLocalDataSource = HomeLocalDataSource()
) : HomeRepository {

    /**
     * 鍏堣姹傝繙绔?Banner锛屽繀瑕佹椂浣跨敤鏈湴婕旂ず鏁版嵁鍏滃簳銆?     */
    override suspend fun getBannerList(): ResultState<List<BannerItem>> {
        return when (val result = safeApiCall { remoteDataSource.getBanners() }) {
            is NetworkResult.Success -> {
                val data = result.data.orEmpty()
                if (data.isNotEmpty()) {
                    ResultState.Success(
                        data.mapIndexed { index, dto ->
                            BannerItem(
                                id = dto.id ?: "remote_$index",
                                title = dto.title ?: "远程横幅 ${index + 1}",
                                description = dto.description ?: "已从远程占位接口加载数据。",
                                source = "remote"
                            )
                        }
                    )
                } else {
                    ResultState.Success(localDataSource.getCachedBanners())
                }
            }

            is NetworkResult.Error -> {
                ResultState.Error(
                    message = result.message.ifBlank { "请求失败。" },
                    code = result.code
                )
            }

            is NetworkResult.Exception -> {
                ResultState.Exception(
                    throwable = result.throwable,
                    fallbackMessage = "示例接口暂不可用，已切换为本地演示内容。"
                )
            }
        }
    }
}

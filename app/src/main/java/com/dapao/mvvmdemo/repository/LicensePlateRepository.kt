package com.dapao.mvvmdemo.repository

import com.dapao.mvvmdemo.data.baidu.BaiduConfig
import com.dapao.mvvmdemo.model.ocr.CarTypeResponse
import com.dapao.mvvmdemo.model.ocr.LicensePlateResponse
import com.dapao.mvvmdemo.network.BaiduRetrofitClient

/**
 * 车牌识别数据仓库。
 *
 * 负责：
 * 1. 用 API Key + Secret Key 换取 access_token；
 * 2. 携带 token 调用车牌 OCR 接口。
 */
class LicensePlateRepository {

    private val api = BaiduRetrofitClient.apiService

    /**
     * 识别车牌。
     *
     * @param imageBase64 图片 Base64 字符串（不含 "data:image/..." 前缀）
     * @return 识别结果，识别失败时 [LicensePlateResponse.isSuccess] 为 false
     */
    suspend fun recognize(imageBase64: String): Result<LicensePlateResponse> {
        return runCatching {
            // 使用 OCR 应用的凭证获取 token
            val tokenResponse = api.getAccessToken(
                clientId = BaiduConfig.OCR_API_KEY,
                clientSecret = BaiduConfig.OCR_SECRET_KEY
            )
            if (!tokenResponse.error.isNullOrEmpty()) {
                error("获取 OCR token 失败：${tokenResponse.errorDescription ?: tokenResponse.error}")
            }
            api.recognizeLicensePlate(
                accessToken = tokenResponse.accessToken,
                image = imageBase64
            )
        }
    }

    /**
     * 识别车辆型号。
     *
     * @param imageBase64 图片 Base64 字符串（不含 "data:image/..." 前缀）
     * @return 车辆识别结果
     */
    suspend fun recognizeCarType(imageBase64: String): Result<CarTypeResponse> {
        return runCatching {
            // 使用车辆识别应用的凭证获取 token
            val tokenResponse = api.getAccessToken(
                clientId = BaiduConfig.CAR_API_KEY,
                clientSecret = BaiduConfig.CAR_SECRET_KEY
            )
            if (!tokenResponse.error.isNullOrEmpty()) {
                error("获取车辆识别 token 失败：${tokenResponse.errorDescription ?: tokenResponse.error}")
            }
            api.recognizeCarType(
                accessToken = tokenResponse.accessToken,
                image = imageBase64
            ).normalized()
        }
    }
}

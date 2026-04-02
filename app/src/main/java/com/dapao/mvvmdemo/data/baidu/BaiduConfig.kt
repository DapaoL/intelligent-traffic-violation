package com.dapao.mvvmdemo.data.baidu

import com.dapao.mvvmdemo.BuildConfig

/**
 * 百度 AI 开放平台应用凭证。
 * API Key / Secret Key 通过 local.properties → BuildConfig 注入，不会出现在版本控制里。
 *
 * 注意：车牌识别（OCR）和车辆型号识别（图像分类）属于不同的百度应用，
 * 各自有独立的 API Key / Secret Key，获取的 access_token 也不同。
 */
object BaiduConfig {
    /** 车牌识别（OCR）凭证 */
    val OCR_API_KEY: String get() = BuildConfig.BAIDU_OCR_API_KEY
    val OCR_SECRET_KEY: String get() = BuildConfig.BAIDU_OCR_SECRET_KEY

    /** 车辆型号识别（图像分类）凭证 */
    val CAR_API_KEY: String get() = BuildConfig.BAIDU_CAR_API_KEY
    val CAR_SECRET_KEY: String get() = BuildConfig.BAIDU_CAR_SECRET_KEY

    const val BASE_URL = "https://aip.baidubce.com/"
}

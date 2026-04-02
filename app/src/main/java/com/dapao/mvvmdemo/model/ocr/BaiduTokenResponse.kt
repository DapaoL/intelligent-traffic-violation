package com.dapao.mvvmdemo.model.ocr

import com.google.gson.annotations.SerializedName

/**
 * 百度 OAuth 接口返回的 token 数据。
 */
data class BaiduTokenResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("expires_in") val expiresIn: Long,
    @SerializedName("error") val error: String? = null,
    @SerializedName("error_description") val errorDescription: String? = null
)

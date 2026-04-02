package com.dapao.mvvmdemo.model.ocr

import com.google.gson.annotations.SerializedName

/**
 * 车牌识别接口返回结构。
 *
 * 接口文档：https://aip.baidubce.com/rest/2.0/ocr/v1/license_plate
 */
data class LicensePlateResponse(
    @SerializedName("log_id") val logId: Long = 0,
    @SerializedName("words_result") val wordsResult: WordsResult? = null,
    @SerializedName("error_code") val errorCode: Int? = null,
    @SerializedName("error_msg") val errorMsg: String? = null
) {
    val isSuccess: Boolean get() = errorCode == null && wordsResult != null
}

data class WordsResult(
    /** 车牌号码，例如 "粤A12345" */
    @SerializedName("number") val number: String,
    /** 车牌颜色，例如 "blue"、"green"、"yellow" */
    @SerializedName("color") val color: String,
    /** 每个字符的置信度列表 */
    @SerializedName("probability") val probability: List<Float>? = null
)

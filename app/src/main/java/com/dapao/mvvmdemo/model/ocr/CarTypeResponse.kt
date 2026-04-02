package com.dapao.mvvmdemo.model.ocr

import com.dapao.mvvmdemo.utils.TextEncodingUtils
import com.google.gson.annotations.SerializedName

/**
 * 车辆识别接口返回结构。
 *
 * 接口文档：https://aip.baidubce.com/rest/2.0/image-classify/v1/car
 */
data class CarTypeResponse(
    @SerializedName("log_id") val logId: Long = 0,
    @SerializedName("result") val result: List<CarResult>? = null,
    @SerializedName("location_result") val locationResult: LocationResult? = null,
    @SerializedName("color_result") val colorResult: String? = null,
    @SerializedName("error_code") val errorCode: Int? = null,
    @SerializedName("error_msg") val errorMsg: String? = null
) {
    val isSuccess: Boolean get() = errorCode == null && !result.isNullOrEmpty()

    val topResult: CarResult? get() = result?.firstOrNull()

    fun normalized(): CarTypeResponse {
        return copy(
            result = result?.map(CarResult::normalized),
            colorResult = TextEncodingUtils.recoverUtf8FromGbkMojibake(colorResult),
            errorMsg = TextEncodingUtils.recoverUtf8FromGbkMojibake(errorMsg)
        )
    }
}

data class CarResult(
    @SerializedName("name") val name: String,
    @SerializedName("score") val score: Double,
    @SerializedName("year") val year: String? = null
) {
    fun normalized(): CarResult {
        return copy(
            name = TextEncodingUtils.recoverUtf8FromGbkMojibake(name) ?: name,
            year = TextEncodingUtils.recoverUtf8FromGbkMojibake(year)
        )
    }
}

data class LocationResult(
    @SerializedName("left") val left: Int = 0,
    @SerializedName("top") val top: Int = 0,
    @SerializedName("width") val width: Int = 0,
    @SerializedName("height") val height: Int = 0
)

package com.dapao.mvvmdemo.network

import com.dapao.mvvmdemo.model.ocr.BaiduTokenResponse
import com.dapao.mvvmdemo.model.ocr.CarTypeResponse
import com.dapao.mvvmdemo.model.ocr.LicensePlateResponse
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.Query


/**
 * 百度 AI 开放平台接口定义。
 */
interface BaiduOcrApiService {

    /**
     * 获取 access_token。
     * POST https://aip.baidubce.com/oauth/2.0/token?client_id=xxx&client_secret=xxx&grant_type=client_credentials
     */
    @POST("oauth/2.0/token")
    suspend fun getAccessToken(
        @Query("client_id") clientId: String,
        @Query("client_secret") clientSecret: String,
        @Query("grant_type") grantType: String = "client_credentials"
    ): BaiduTokenResponse

    /**
     * 车牌识别。
     * POST https://aip.baidubce.com/rest/2.0/ocr/v1/license_plate
     *
     * @param accessToken 通过 getAccessToken 获取的令牌
     * @param image       图片 Base64 编码字符串（不含 data:image 前缀）
     * @param multiDetect 是否检测多个车牌，传 "true" 开启
     */
    @POST("rest/2.0/ocr/v1/license_plate")
    @FormUrlEncoded
    suspend fun recognizeLicensePlate(
        @Query("access_token") accessToken: String,
        @Field("image") image: String,
        @Field("multi_detect") multiDetect: String = "false"
    ): LicensePlateResponse

    /**
     * 车辆识别（获取车辆型号）。
     * POST https://aip.baidubce.com/rest/2.0/image-classify/v1/car
     *
     * @param accessToken 通过 getAccessToken 获取的令牌
     * @param image       图片 Base64 编码字符串（不含 data:image 前缀）
     * @param topNum      返回预测结果 Top 数，默认 5
     */
    @POST("rest/2.0/image-classify/v1/car")
    @FormUrlEncoded
    suspend fun recognizeCarType(
        @Query("access_token") accessToken: String,
        @Field("image") image: String,
        @Field("top_num") topNum: Int = 5
    ): CarTypeResponse
}

package com.dapao.mvvmdemo

import com.dapao.mvvmdemo.network.BaiduRetrofitClient
import kotlinx.coroutines.runBlocking
import org.junit.Test
import java.io.File
import java.util.Base64

/**
 * 车牌识别接口联调测试。
 *
 * 使用项目根目录下的 aaa.jpg（鲁C·D80673 绿牌特斯拉）验证接口连通性。
 * 运行方式：右键 Run 或命令行 ./gradlew test --tests "*.LicensePlateApiTest"
 */
class LicensePlateApiTest {

    private val api = BaiduRetrofitClient.apiService

    @Test
    fun `test recognize license plate from aaa_jpg`() = runBlocking {
        // 1. 读取图片并转 Base64
        val imageFile = File("../aaa.jpg")
        assert(imageFile.exists()) { "测试图片不存在：${imageFile.absolutePath}" }
        val imageBase64 = Base64.getEncoder().encodeToString(imageFile.readBytes())
        println("图片大小：${imageFile.length() / 1024}KB，Base64 长度：${imageBase64.length}")

        // 2. 获取 access_token
        val tokenResponse = api.getAccessToken(
            clientId = BuildConfig.BAIDU_OCR_API_KEY,
            clientSecret = BuildConfig.BAIDU_OCR_SECRET_KEY
        )
        assert(tokenResponse.error.isNullOrEmpty()) {
            "获取 token 失败：${tokenResponse.errorDescription}"
        }
        println("access_token：${tokenResponse.accessToken.take(20)}...")

        // 3. 调用车牌识别
        val ocrResponse = api.recognizeLicensePlate(
            accessToken = tokenResponse.accessToken,
            image = imageBase64
        )
        println("========== 识别结果 ==========")
        if (ocrResponse.isSuccess) {
            val plate = ocrResponse.wordsResult!!
            println("车牌号码：${plate.number}")
            println("车牌颜色：${plate.color}")
            plate.probability?.let {
                println("各字符置信度：$it")
            }
        } else {
            println("识别失败：[${ocrResponse.errorCode}] ${ocrResponse.errorMsg}")
        }
        println("log_id：${ocrResponse.logId}")
        println("==============================")

        // 4. 断言
        assert(ocrResponse.isSuccess) { "接口返回错误：${ocrResponse.errorMsg}" }
        assert(ocrResponse.wordsResult!!.number.isNotEmpty()) { "车牌号为空" }
        println("测试通过！预期识别到绿牌：鲁C·D80673")
    }
}

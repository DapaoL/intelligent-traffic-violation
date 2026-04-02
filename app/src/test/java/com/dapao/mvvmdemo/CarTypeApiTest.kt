package com.dapao.mvvmdemo

import com.dapao.mvvmdemo.network.BaiduRetrofitClient
import kotlinx.coroutines.runBlocking
import org.junit.Test
import java.io.File
import java.util.Base64

/**
 * 车辆识别接口联调测试。
 *
 * 使用项目根目录下的 aaa.jpg 验证接口连通性。
 * 运行方式：右键 Run 或命令行 ./gradlew test --tests "*.CarTypeApiTest"
 */
class CarTypeApiTest {

    private val api = BaiduRetrofitClient.apiService

    @Test
    fun `test recognize car type from aaa_jpg`() = runBlocking {
        // 1. 读取图片并转 Base64
        val imageFile = File("../aaa.jpg")
        assert(imageFile.exists()) { "测试图片不存在：${imageFile.absolutePath}" }
        val imageBase64 = Base64.getEncoder().encodeToString(imageFile.readBytes())
        println("图片大小：${imageFile.length() / 1024}KB，Base64 长度：${imageBase64.length}")

        // 2. 获取 access_token
        val tokenResponse = api.getAccessToken(
            clientId = BuildConfig.BAIDU_CAR_API_KEY,
            clientSecret = BuildConfig.BAIDU_CAR_SECRET_KEY
        )
        assert(tokenResponse.error.isNullOrEmpty()) {
            "获取 token 失败：${tokenResponse.errorDescription}"
        }
        println("access_token：${tokenResponse.accessToken.take(20)}...")

        // 3. 调用车辆识别
        val carResponse = api.recognizeCarType(
            accessToken = tokenResponse.accessToken,
            image = imageBase64
        )
        println("========== 识别结果 ==========")
        if (carResponse.isSuccess) {
            println("车身颜色：${carResponse.colorResult ?: "未知"}")
            carResponse.locationResult?.let {
                println("车辆位置：left=${it.left}, top=${it.top}, width=${it.width}, height=${it.height}")
            }
            println("---------- Top 结果 ----------")
            carResponse.result?.forEachIndexed { index, car ->
                println("#${index + 1} 车型：${car.name}，置信度：${"%.2f".format(car.score * 100)}%，年款：${car.year ?: "未知"}")
            }
        } else {
            println("识别失败：[${carResponse.errorCode}] ${carResponse.errorMsg}")
        }
        println("log_id：${carResponse.logId}")
        println("==============================")

        // 4. 断言
        assert(carResponse.isSuccess) { "接口返回错误：${carResponse.errorMsg}" }
        assert(carResponse.result!!.isNotEmpty()) { "识别结果为空" }
        assert(carResponse.topResult!!.name.isNotEmpty()) { "车型名称为空" }
        println("测试通过！识别到车型：${carResponse.topResult!!.name}")
    }
}

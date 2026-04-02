package com.dapao.mvvmdemo.ui.main.camera

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.dapao.mvvmdemo.base.BaseViewModel
import com.dapao.mvvmdemo.model.ocr.CarTypeResponse
import com.dapao.mvvmdemo.model.ocr.LicensePlateResponse
import com.dapao.mvvmdemo.repository.LicensePlateRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

/**
 * 相机页面 ViewModel，负责 UI 状态和车牌识别请求。
 */
class CameraViewModel : BaseViewModel() {

    private val licensePlateRepository = LicensePlateRepository()

    private val _title = MutableLiveData("相机预览")
    val title: LiveData<String> = _title

    private val _description = MutableLiveData(
        "支持预览、拍照、保存到相册、切换镜头和闪光灯控制。"
    )
    val description: LiveData<String> = _description

    private val _status = MutableLiveData("等待相机权限")
    val status: LiveData<String> = _status

    /** 车牌识别结果，null 表示尚未识别 */
    private val _ocrResult = MutableLiveData<LicensePlateResponse?>(null)
    val ocrResult: LiveData<LicensePlateResponse?> = _ocrResult

    /** 车辆型号识别结果，null 表示尚未识别 */
    private val _carTypeResult = MutableLiveData<CarTypeResponse?>(null)
    val carTypeResult: LiveData<CarTypeResponse?> = _carTypeResult

    fun updateStatus(status: String) {
        _status.value = status
    }

    /**
     * 同时识别车牌和车辆型号（并行请求）。
     *
     * @param imageBase64 图片 Base64 字符串（不含 data:image 前缀）
     */
    fun recognizeAll(imageBase64: String) {
        viewModelScope.launch {
            showLoading()
            updateStatus("正在识别车牌和车型...")

            val plateDeferred = async {
                licensePlateRepository.recognize(imageBase64)
            }
            val carTypeDeferred = async {
                licensePlateRepository.recognizeCarType(imageBase64)
            }

            // 车牌结果
            plateDeferred.await()
                .onSuccess { response -> _ocrResult.value = response }
                .onFailure { throwable -> postError("车牌识别异常：${throwable.message}") }

            // 车型结果
            carTypeDeferred.await()
                .onSuccess { response -> _carTypeResult.value = response }
                .onFailure { throwable -> postError("车型识别异常：${throwable.message}") }

            updateStatus("识别完成")
            hideLoading()
        }
    }
}

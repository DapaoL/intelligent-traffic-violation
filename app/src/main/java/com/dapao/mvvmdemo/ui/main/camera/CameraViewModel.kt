package com.dapao.mvvmdemo.ui.main.camera

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.dapao.mvvmdemo.base.BaseViewModel

/**
 * ??????? ViewModel???????????????
 */
class CameraViewModel : BaseViewModel() {

    /**
     * ?????
     */
    private val _title = MutableLiveData("相机预览")
    val title: LiveData<String> = _title

    /**
     * ???????
     */
    private val _description = MutableLiveData(
        "支持预览、拍照、保存到相册、切换镜头和闪光灯控制。"
    )
    val description: LiveData<String> = _description

    /**
     * ?????????
     */
    private val _status = MutableLiveData("等待相机权限")
    val status: LiveData<String> = _status

    /**
     * ???????
     */
    fun updateStatus(status: String) {
        _status.value = status
    }
}

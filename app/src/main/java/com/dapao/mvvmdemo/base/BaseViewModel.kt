package com.dapao.mvvmdemo.base

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/**
 * ViewModel 基类，统一暴露加载状态和一次性错误消息。
 */
open class BaseViewModel : ViewModel() {

    /**
     * 子类内部使用的加载状态。
     */
    private val _loading = MutableLiveData(false)

    /**
     * 提供给页面观察的加载状态。
     */
    val loading: LiveData<Boolean> = _loading

    /**
     * 页面消费后会被清空的错误消息。
     */
    private val _errorMessage = MutableLiveData<String?>(null)

    /**
     * 提供给基类页面观察的错误流。
     */
    val errorMessage: LiveData<String?> = _errorMessage

    /**
     * 标记当前页面进入加载中状态。
     */
    protected fun showLoading() {
        _loading.value = true
    }

    /**
     * 标记当前页面结束加载。
     */
    protected fun hideLoading() {
        _loading.value = false
    }

    /**
     * 向页面发布一条错误消息。
     */
    protected fun postError(message: String?) {
        _errorMessage.value = message
    }

    /**
     * 页面处理完错误后清空消息，避免重复消费。
     */
    fun consumeError() {
        _errorMessage.value = null
    }
}

package com.dapao.mvvmdemo.utils

import android.util.Log

/**
 * 轻量日志工具，可根据构建类型统一开关。
 */
object LogUtils {

    /**
     * 是否允许输出日志。
     */
    private var enableLog = false

    /**
     * 设置日志开关。
     */
    fun init(enable: Boolean) {
        enableLog = enable
    }

    /**
     * 输出 Debug 日志。
     */
    fun d(tag: String, message: String) {
        if (enableLog) {
            Log.d(tag, message)
        }
    }

    /**
     * 输出 Error 日志。
     */
    fun e(tag: String, message: String, throwable: Throwable? = null) {
        if (enableLog) {
            Log.e(tag, message, throwable)
        }
    }
}

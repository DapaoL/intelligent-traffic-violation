package com.dapao.mvvmdemo.utils

import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.dapao.mvvmdemo.app.MyApplication

/**
 * Toast 工具类，支持在任意线程安全弹出提示。
 */
object ToastUtils {

    /**
     * 当调用发生在子线程时，借助主线程 Handler 切回 UI 线程。
     */
    private val mainHandler = Handler(Looper.getMainLooper())

    /**
     * 在任意线程展示短 Toast。
     */
    fun show(message: CharSequence) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            showInternal(message)
        } else {
            mainHandler.post {
                showInternal(message)
            }
        }
    }

    /**
     * 真正执行 Toast 展示的方法，要求运行在主线程。
     */
    private fun showInternal(message: CharSequence) {
        Toast.makeText(MyApplication.appContext(), message, Toast.LENGTH_SHORT).show()
    }
}

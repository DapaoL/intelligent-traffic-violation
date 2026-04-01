package com.dapao.mvvmdemo.app

import android.app.Application
import android.content.Context
import com.dapao.mvvmdemo.BuildConfig
import com.dapao.mvvmdemo.utils.LogUtils

/**
 * 应用入口，用于保存全局上下文并初始化应用级能力。
 */
class MyApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
        initAppConfig()
    }

    /**
     * 初始化需要在页面展示前就准备好的全局配置。
     */
    private fun initAppConfig() {
        LogUtils.init(BuildConfig.DEBUG)
        LogUtils.d(TAG, "Application initialized")
    }

    companion object {
        private const val TAG = "MyApplication"

        /**
         * 全局应用实例，便于轻量访问。
         */
        lateinit var instance: MyApplication
            private set

        /**
         * 返回进程级别的 Application Context。
         */
        fun appContext(): Context = instance.applicationContext
    }
}

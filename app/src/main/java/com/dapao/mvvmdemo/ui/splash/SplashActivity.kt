package com.dapao.mvvmdemo.ui.splash

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import com.dapao.mvvmdemo.R
import com.dapao.mvvmdemo.base.BaseActivity
import com.dapao.mvvmdemo.databinding.ActivitySplashBinding
import com.dapao.mvvmdemo.ui.main.MainActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 启动页，短暂展示欢迎信息后进入主页面。
 */
class SplashActivity : BaseActivity<ActivitySplashBinding, SplashViewModel>() {

    override fun getLayoutResId(): Int = R.layout.activity_splash

    override fun getViewModelClass(): Class<SplashViewModel> = SplashViewModel::class.java

    override fun initView(savedInstanceState: Bundle?) {
        binding.tvSubtitle.text = getString(R.string.splash_subtitle)
        lifecycleScope.launch {
            // 启动阶段的初始化逻辑可以放在这里，后续可扩展隐私校验或远端配置。
            delay(1200)
            startActivity(Intent(this@SplashActivity, MainActivity::class.java))
            finish()
        }
    }
}

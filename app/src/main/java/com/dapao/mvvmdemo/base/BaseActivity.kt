package com.dapao.mvvmdemo.base

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.ViewModelProvider
import com.dapao.mvvmdemo.utils.ToastUtils

/**
 * Activity 基类，统一处理 DataBinding、ViewModel 创建和通用错误提示。
 */
abstract class BaseActivity<DB : ViewDataBinding, VM : BaseViewModel> : AppCompatActivity() {

    /**
     * 根据 [getLayoutResId] 创建出的页面绑定对象。
     */
    protected lateinit var binding: DB
        private set

    /**
     * 根据 [getViewModelClass] 创建出的页面 ViewModel。
     */
    protected lateinit var viewModel: VM
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, getLayoutResId())
        binding.lifecycleOwner = this
        viewModel = ViewModelProvider(this)[getViewModelClass()]
        observeBaseState()
        initView(savedInstanceState)
        initData()
    }

    /**
     * 监听基类 ViewModel 提供的通用 UI 状态。
     */
    private fun observeBaseState() {
        viewModel.errorMessage.observe(this) { message ->
            if (!message.isNullOrBlank()) {
                ToastUtils.show(message)
                viewModel.consumeError()
            }
        }
    }

    /**
     * 返回当前页面使用的布局资源。
     */
    abstract fun getLayoutResId(): Int

    /**
     * 返回当前页面需要创建的 ViewModel 类型。
     */
    abstract fun getViewModelClass(): Class<VM>

    /**
     * 在 binding 和 ViewModel 就绪后初始化页面和监听事件。
     */
    abstract fun initView(savedInstanceState: Bundle?)

    /**
     * 加载初始化数据，子类按需重写。
     */
    open fun initData() = Unit
}

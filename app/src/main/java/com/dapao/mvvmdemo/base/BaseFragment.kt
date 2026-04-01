package com.dapao.mvvmdemo.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.dapao.mvvmdemo.utils.ToastUtils

/**
 * Fragment 基类，统一处理 binding 生命周期、ViewModel 创建和通用错误提示。
 */
abstract class BaseFragment<DB : ViewDataBinding, VM : BaseViewModel> : Fragment() {

    /**
     * 在 [onDestroyView] 中置空，避免持有 View 导致内存泄漏。
     */
    private var _binding: DB? = null

    /**
     * 非空 binding，只能在 [onCreateView] 到 [onDestroyView] 之间访问。
     */
    protected val binding: DB
        get() = requireNotNull(_binding) {
            "Binding can only be accessed between onCreateView and onDestroyView."
        }

    /**
     * 当前 Fragment 作用域下的 ViewModel。
     */
    protected lateinit var viewModel: VM
        private set

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DataBindingUtil.inflate(inflater, getLayoutResId(), container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.lifecycleOwner = viewLifecycleOwner
        viewModel = ViewModelProvider(this)[getViewModelClass()]
        observeBaseState()
        initArguments(arguments)
        initView(savedInstanceState)
        initData()
    }

    /**
     * 监听基类 ViewModel 提供的通用 UI 状态。
     */
    private fun observeBaseState() {
        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                ToastUtils.show(message)
                viewModel.consumeError()
            }
        }
    }

    /**
     * 在初始化页面前读取外部传入参数。
     */
    open fun initArguments(bundle: Bundle?) = Unit

    /**
     * 返回当前 Fragment 使用的布局资源。
     */
    abstract fun getLayoutResId(): Int

    /**
     * 返回当前 Fragment 需要创建的 ViewModel 类型。
     */
    abstract fun getViewModelClass(): Class<VM>

    /**
     * 在 binding、参数和 ViewModel 就绪后初始化页面和监听事件。
     */
    abstract fun initView(savedInstanceState: Bundle?)

    /**
     * 加载初始化数据，子类按需重写。
     */
    open fun initData() = Unit

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

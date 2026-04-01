package com.dapao.mvvmdemo.ui.main.placeholder

import android.os.Bundle
import com.dapao.mvvmdemo.R
import com.dapao.mvvmdemo.base.BaseFragment
import com.dapao.mvvmdemo.databinding.FragmentSimpleTextBinding

/**
 * 广场页占位 Fragment。
 */
class SquareFragment : BaseFragment<FragmentSimpleTextBinding, SquareViewModel>() {

    override fun getLayoutResId(): Int = R.layout.fragment_simple_text

    override fun getViewModelClass(): Class<SquareViewModel> = SquareViewModel::class.java

    override fun initView(savedInstanceState: Bundle?) {
        binding.viewModel = viewModel
    }

    companion object {
        /**
         * 创建广场页实例。
         */
        fun newInstance(): SquareFragment = SquareFragment()
    }
}

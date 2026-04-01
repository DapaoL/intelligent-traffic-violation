package com.dapao.mvvmdemo.ui.main.placeholder

import android.os.Bundle
import com.dapao.mvvmdemo.R
import com.dapao.mvvmdemo.base.BaseFragment
import com.dapao.mvvmdemo.databinding.FragmentSimpleTextBinding

/**
 * 我的页占位 Fragment。
 */
class MineFragment : BaseFragment<FragmentSimpleTextBinding, MineViewModel>() {

    override fun getLayoutResId(): Int = R.layout.fragment_simple_text

    override fun getViewModelClass(): Class<MineViewModel> = MineViewModel::class.java

    override fun initView(savedInstanceState: Bundle?) {
        binding.viewModel = viewModel
    }

    companion object {
        /**
         * 创建我的页实例。
         */
        fun newInstance(): MineFragment = MineFragment()
    }
}

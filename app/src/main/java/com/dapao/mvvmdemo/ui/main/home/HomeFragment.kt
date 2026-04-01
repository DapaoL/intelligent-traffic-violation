package com.dapao.mvvmdemo.ui.main.home

import android.os.Bundle
import android.view.View
import com.dapao.mvvmdemo.R
import com.dapao.mvvmdemo.base.BaseFragment
import com.dapao.mvvmdemo.databinding.FragmentHomeBinding
import com.dapao.mvvmdemo.ui.main.MainActivity
import com.dapao.mvvmdemo.ui.main.camera.CameraFragment

/**
 * 首页，负责绑定首页 ViewModel 并跳转到详情页。
 */
class HomeFragment : BaseFragment<FragmentHomeBinding, HomeViewModel>() {

    override fun getLayoutResId(): Int = R.layout.fragment_home

    override fun getViewModelClass(): Class<HomeViewModel> = HomeViewModel::class.java

    override fun initView(savedInstanceState: Bundle?) {
        binding.page = this
        binding.viewModel = viewModel
        binding.btnOpenDetail.setOnClickListener {
            (activity as? MainActivity)?.openDetail(
                title = getString(R.string.detail_title_default),
                description = getString(R.string.detail_description_demo)
            )
        }
    }

    override fun initData() {
        viewModel.loadDemoData()
    }

    fun onCamera(view: View) {
        CameraFragment.start(requireContext())
    }

    companion object {
        /**
         * 创建首页实例。
         */
        fun newInstance(): HomeFragment = HomeFragment()
    }


}

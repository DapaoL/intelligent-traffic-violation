package com.dapao.mvvmdemo.ui.main.home

import android.os.Bundle
import com.dapao.mvvmdemo.R
import com.dapao.mvvmdemo.base.BaseFragment
import com.dapao.mvvmdemo.databinding.FragmentDetailBinding

/**
 * 详情页，用来展示首页传入的标题和描述内容。
 */
class DetailFragment : BaseFragment<FragmentDetailBinding, DetailViewModel>() {

    /**
     * 上一个页面传入的标题参数。
     */
    private var titleArg: String = ""

    /**
     * 上一个页面传入的可选描述参数。
     */
    private var descriptionArg: String? = null

    override fun getLayoutResId(): Int = R.layout.fragment_detail

    override fun getViewModelClass(): Class<DetailViewModel> = DetailViewModel::class.java

    override fun initArguments(bundle: Bundle?) {
        titleArg = bundle?.getString(ARG_TITLE).orEmpty()
        descriptionArg = bundle?.getString(ARG_DESCRIPTION)
    }

    override fun initView(savedInstanceState: Bundle?) {
        binding.viewModel = viewModel
        viewModel.bindArgs(titleArg, descriptionArg)
        binding.toolbar.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    companion object {
        const val TAG = "DetailFragment"
        private const val ARG_TITLE = "arg_title"
        private const val ARG_DESCRIPTION = "arg_description"

        /**
         * 创建带有导航参数的详情页实例。
         */
        fun newInstance(title: String, description: String?): DetailFragment {
            return DetailFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_TITLE, title)
                    putString(ARG_DESCRIPTION, description)
                }
            }
        }
    }
}

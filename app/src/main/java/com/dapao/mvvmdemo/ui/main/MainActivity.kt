package com.dapao.mvvmdemo.ui.main

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.dapao.mvvmdemo.R
import com.dapao.mvvmdemo.base.BaseActivity
import com.dapao.mvvmdemo.databinding.ActivityMainBinding
import com.dapao.mvvmdemo.ui.main.home.DetailFragment
import com.dapao.mvvmdemo.ui.main.home.HomeFragment
import com.dapao.mvvmdemo.ui.main.placeholder.MineFragment
import com.dapao.mvvmdemo.ui.main.placeholder.SquareFragment

/**
 * 主容器页面，承载底部导航和各个根 Fragment。
 */
class MainActivity : BaseActivity<ActivityMainBinding, MainViewModel>() {

    /**
     * 底部导航每个 Tab 对应的根 Fragment。
     */
    private val rootFragments: Map<Int, Fragment> by lazy {
        mapOf(
            R.id.menu_home to HomeFragment.newInstance(),
            R.id.menu_square to SquareFragment.newInstance(),
            R.id.menu_mine to MineFragment.newInstance()
        )
    }

    override fun getLayoutResId(): Int = R.layout.activity_main

    override fun getViewModelClass(): Class<MainViewModel> = MainViewModel::class.java

    override fun initView(savedInstanceState: Bundle?) {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            switchRootFragment(item.itemId)
            true
        }

        if (savedInstanceState == null) {
            binding.bottomNavigation.selectedItemId = R.id.menu_home
        }

        supportFragmentManager.addOnBackStackChangedListener {
            binding.bottomNavigation.visibility =
                if (supportFragmentManager.backStackEntryCount == 0) View.VISIBLE else View.GONE
        }
    }

    /**
     * 在当前根页面之上打开详情页。
     */
    fun openDetail(title: String, description: String?) {
        supportFragmentManager.beginTransaction()
            .replace(
                R.id.mainContainer,
                DetailFragment.newInstance(title, description),
                DetailFragment.TAG
            )
            .addToBackStack(DetailFragment.TAG)
            .commit()
        binding.bottomNavigation.visibility = View.GONE
    }

    /**
     * 切换底部导航对应的根页面，并清空详情页返回栈。
     */
    private fun switchRootFragment(menuId: Int) {
        if (supportFragmentManager.backStackEntryCount > 0) {
            supportFragmentManager.popBackStackImmediate(
                null,
                FragmentManager.POP_BACK_STACK_INCLUSIVE
            )
        }
        binding.bottomNavigation.visibility = View.VISIBLE
        val fragment = rootFragments.getValue(menuId)
        supportFragmentManager.beginTransaction()
            .replace(R.id.mainContainer, fragment, fragment::class.java.simpleName)
            .commit()
    }
}

package com.dapao.mvvmdemo.data.local

import com.dapao.mvvmdemo.model.home.BannerItem

/**
 * 棣栭〉鏈湴鏁版嵁婧愶紝鍦ㄨ繙绔暟鎹笉鍙敤鏃舵彁渚涘厹搴曞唴瀹广€? */
class HomeLocalDataSource {

    /**
     * 杩斿洖闈欐€?Banner 鏁版嵁锛屼繚璇佺ず渚嬮〉闈㈠湪绂荤嚎鍦烘櫙涓嬩篃鑳藉睍绀哄唴瀹广€?     */
    fun getCachedBanners(): List<BannerItem> {
        return listOf(
            BannerItem(
                id = "local_1",
                title = "MVVM 基础层",
                description = "BaseActivity、BaseFragment 和 BaseViewModel 已可复用。",
                source = "local"
            ),
            BannerItem(
                id = "local_2",
                title = "仓库层",
                description = "远程与本地数据源已经拆分，维护起来更方便。",
                source = "local"
            ),
            BannerItem(
                id = "local_3",
                title = "导航示例",
                description = "HomeFragment 可以通过 Bundle 携带参数打开 DetailFragment。",
                source = "local"
            )
        )
    }
}

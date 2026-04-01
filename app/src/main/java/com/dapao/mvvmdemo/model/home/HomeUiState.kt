package com.dapao.mvvmdemo.model.home

/**
 * 棣栭〉闇€瑕佹覆鏌撶殑鑱氬悎 UI 鐘舵€併€? */
data class HomeUiState(
    val welcomeText: String = "欢迎来到 MVVM 示例",
    val bannerText: String = "点击下方按钮可打开详情页，并携带参数进行跳转。",
    val banners: List<BannerItem> = emptyList()
)

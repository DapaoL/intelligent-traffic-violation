package com.dapao.mvvmdemo.model.home

/**
 * 提供给首页 UI 使用的 Banner 展示模型。
 */
data class BannerItem(
    val id: String,
    val title: String,
    val description: String,
    val source: String
)

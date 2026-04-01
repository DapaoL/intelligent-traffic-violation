package com.dapao.mvvmdemo.network

/**
 * 示例后端统一返回结构。
 */
data class BaseResponse<T>(
    val code: Int,
    val message: String,
    val data: T?
) {
    /**
     * 当业务码为 0 时视为请求成功。
     */
    fun isSuccess(): Boolean = code == 0
}

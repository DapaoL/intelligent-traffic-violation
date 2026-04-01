package com.dapao.mvvmdemo.network

/**
 * 数据层内部使用的网络结果类型。
 */
sealed class NetworkResult<out T> {
    /**
     * 请求成功并返回了数据。
     */
    data class Success<T>(val data: T?) : NetworkResult<T>()

    /**
     * 请求完成，但后端返回了业务错误。
     */
    data class Error(val code: Int, val message: String) : NetworkResult<Nothing>()

    /**
     * 请求异常中断，例如超时或解析失败。
     */
    data class Exception(val throwable: Throwable) : NetworkResult<Nothing>()
}

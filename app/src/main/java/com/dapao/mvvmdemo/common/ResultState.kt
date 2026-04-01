package com.dapao.mvvmdemo.common

/**
 * Repository 层返回给 ViewModel 层的统一结果类型。
 */
sealed class ResultState<out T> {
    /**
     * 业务数据加载成功。
     */
    data class Success<T>(val data: T) : ResultState<T>()

    /**
     * 请求完成，但服务端返回了业务错误。
     */
    data class Error(val message: String, val code: Int? = null) : ResultState<Nothing>()

    /**
     * 请求异常中断，保留原始异常并携带兜底提示语。
     */
    data class Exception(val throwable: Throwable, val fallbackMessage: String) :
        ResultState<Nothing>()
}

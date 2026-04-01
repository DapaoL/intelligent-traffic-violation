package com.dapao.mvvmdemo.network

/**
 * 执行挂起请求，并把网络异常转换为统一结果类型。
 */
suspend fun <T> safeApiCall(request: suspend () -> BaseResponse<T>): NetworkResult<T> {
    return try {
        val response = request()
        if (response.isSuccess()) {
            NetworkResult.Success(response.data)
        } else {
            NetworkResult.Error(response.code, response.message)
        }
    } catch (throwable: Throwable) {
        NetworkResult.Exception(throwable)
    }
}

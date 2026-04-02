package com.dapao.mvvmdemo.utils

import java.nio.charset.Charset

object TextEncodingUtils {

    private val gb18030: Charset = Charset.forName("GB18030")

    fun recoverUtf8FromGbkMojibake(value: String?): String? {
        if (value.isNullOrBlank()) return value

        val recovered = runCatching {
            String(value.toByteArray(gb18030), Charsets.UTF_8)
        }.getOrElse { return value }

        return if (recovered.contains('\uFFFD')) value else recovered
    }
}

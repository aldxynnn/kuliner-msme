package com.kuliner.msme.admin.data.api

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenProvider: TokenProvider,
    private val onUnauthorized: (() -> Unit)? = null
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val requestBuilder = originalRequest.newBuilder()

        val token = tokenProvider.getToken()
        if (!token.isNullOrBlank()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }

        val response = chain.proceed(requestBuilder.build())
        val isLoginRequest = originalRequest.url.encodedPath.endsWith("auth/login")
        if (response.code == 401 && !isLoginRequest) {
            onUnauthorized?.invoke()
        }
        return response
    }
}

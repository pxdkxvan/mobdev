package io.github.mobdev.network

import io.github.mobdev.data.session.AuthTokenProvider
import okhttp3.Interceptor
import okhttp3.Response

class AuthHeaderInterceptor(
    private val tokenProvider: AuthTokenProvider
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath

        val requiresToken =
            path.startsWith("/inbox/") ||
                path == "/messages" ||
                path == "/logout"

        val token = tokenProvider.currentToken()

        val nextRequest = if (requiresToken && !token.isNullOrBlank()) {
            request.newBuilder()
                .addHeader("X-Auth-Token", token)
                .build()
        } else {
            request
        }

        return chain.proceed(nextRequest)
    }
}

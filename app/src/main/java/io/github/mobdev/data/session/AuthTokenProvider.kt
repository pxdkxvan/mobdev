package io.github.mobdev.data.session

interface AuthTokenProvider {
    fun currentToken(): String?
}

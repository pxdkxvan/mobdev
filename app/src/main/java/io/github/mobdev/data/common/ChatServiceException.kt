package io.github.mobdev.data.common

sealed class ChatServiceException : Exception()

data object InvalidCredentialsException : ChatServiceException()

data object UnauthorizedException : ChatServiceException()

data class RemoteServiceException(
    val code: Int? = null,
    val serverMessage: String? = null
) : ChatServiceException()

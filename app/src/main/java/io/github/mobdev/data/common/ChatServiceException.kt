package io.github.mobdev.data.common

sealed class ChatServiceException : Exception()

data object InvalidCredentialsException : ChatServiceException()

data object UnauthorizedException : ChatServiceException()

data object RemoteServiceException : ChatServiceException()

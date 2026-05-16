package io.github.mobdev.data.auth

import io.github.mobdev.data.common.InvalidCredentialsException
import io.github.mobdev.data.common.RemoteServiceException
import io.github.mobdev.network.ChatApi
import io.github.mobdev.network.model.LoginRequestDto
import retrofit2.HttpException
import java.io.IOException

class AuthRepository(
    private val chatApi: ChatApi
) {

    suspend fun login(
        username: String,
        password: String
    ): String {
        try {
            return chatApi.login(
                LoginRequestDto(
                    name = username,
                    password = password
                )
            ).use { body ->
                body.string().trim()
            }
        } catch (exception: HttpException) {
            if (exception.code() == 401) {
                throw InvalidCredentialsException
            }

            throw RemoteServiceException(
                code = exception.code(),
                serverMessage = exception.response()?.errorBody()?.string()?.trim()
            )
        } catch (exception: IOException) {
            throw exception
        }
    }

    suspend fun logout() {
        try {
            chatApi.logout().close()
        } catch (_: Exception) {
            // Logout on the server is best-effort; local cleanup is the important part.
        }
    }
}

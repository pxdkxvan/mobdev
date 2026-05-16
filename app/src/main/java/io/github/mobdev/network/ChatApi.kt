package io.github.mobdev.network

import io.github.mobdev.network.model.LoginRequestDto
import io.github.mobdev.network.model.MessageDto
import io.github.mobdev.network.model.MessageRequestDto
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ChatApi {

    @POST("login")
    suspend fun login(
        @Body request: LoginRequestDto
    ): ResponseBody

    @POST("logout")
    suspend fun logout(): ResponseBody

    @GET("channels")
    suspend fun getChannels(): List<String>

    @GET("channel/{channelName}")
    suspend fun getChannelMessages(
        @Path("channelName") channelName: String,
        @Query("limit") limit: Int,
        @Query("lastKnownId") lastKnownId: String,
        @Query("reverse") reverse: Boolean
    ): List<MessageDto>

    @GET("1ch")
    suspend fun getDefaultChannelMessages(
        @Query("limit") limit: Int,
        @Query("lastKnownId") lastKnownId: String,
        @Query("reverse") reverse: Boolean
    ): List<MessageDto>

    @GET("inbox/{username}")
    suspend fun getInbox(
        @Path("username") username: String,
        @Query("limit") limit: Int,
        @Query("lastKnownId") lastKnownId: String,
        @Query("reverse") reverse: Boolean
    ): List<MessageDto>

    @POST("messages")
    suspend fun sendMessage(
        @Body message: MessageRequestDto
    ): ResponseBody
}

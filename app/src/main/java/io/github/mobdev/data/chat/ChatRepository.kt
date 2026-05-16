package io.github.mobdev.data.chat

import io.github.mobdev.constants.ApiConstants
import io.github.mobdev.data.common.RemoteServiceException
import io.github.mobdev.data.common.UnauthorizedException
import io.github.mobdev.model.ChatMessage
import io.github.mobdev.model.MessageContent
import io.github.mobdev.network.ChatApi
import io.github.mobdev.network.model.ImagePayloadDto
import io.github.mobdev.network.model.MessageDto
import io.github.mobdev.network.model.MessagePayloadDto
import io.github.mobdev.network.model.MessageRequestDto
import io.github.mobdev.network.model.TextPayloadDto
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

class ChatRepository(
    private val chatApi: ChatApi
) {

    suspend fun getChannels(): List<String> =
        runRequest {
            chatApi.getChannels()
                .filter(String::isNotBlank)
                .sorted()
        }

    suspend fun getMessages(
        channelName: String,
        limit: Int = ApiConstants.PAGE_SIZE,
        lastKnownId: String = Long.MAX_VALUE.toString(),
        reverse: Boolean = true
    ): List<ChatMessage> =
        runRequest {
            val messages = if (channelName == ApiConstants.DEFAULT_CHANNEL) {
                chatApi.getDefaultChannelMessages(
                    limit = limit,
                    lastKnownId = lastKnownId,
                    reverse = reverse
                )
            } else {
                chatApi.getChannelMessages(
                    channelName = channelName,
                    limit = limit,
                    lastKnownId = lastKnownId,
                    reverse = reverse
                )
            }

            messages
                .mapNotNull(::mapMessage)
                .sortedBy { it.numericId ?: Long.MAX_VALUE }
        }

    suspend fun sendTextMessage(
        username: String,
        channelName: String,
        text: String
    ): ChatMessage =
        runRequest {
            val time = (System.currentTimeMillis() / 1000L).toString()
            val request = MessageRequestDto(
                from = username,
                to = channelName,
                data = MessagePayloadDto(
                    text = TextPayloadDto(text.trim())
                ),
                time = time
            )

            val messageId = chatApi.sendMessage(request).use { body ->
                body.string().trim()
            }

            ChatMessage(
                id = messageId,
                from = username,
                to = channelName,
                content = MessageContent.Text(text.trim()),
                time = time
            )
        }

    private suspend fun <T> runRequest(block: suspend () -> T): T {
        try {
            return block()
        } catch (exception: HttpException) {
            if (exception.code() == 401) {
                throw UnauthorizedException
            }

            throw RemoteServiceException(
                code = exception.code(),
                serverMessage = exception.response()?.errorBody()?.string()?.trim()
            )
        } catch (exception: SerializationException) {
            throw RemoteServiceException(
                code = null,
                serverMessage = exception.message
            )
        } catch (exception: IOException) {
            throw exception
        }
    }

    private fun mapMessage(messageDto: MessageDto): ChatMessage? {
        val content = when {
            !messageDto.data.text?.text.isNullOrBlank() ->
                MessageContent.Text(messageDto.data.text?.text.orEmpty())

            !messageDto.data.image?.link.isNullOrBlank() ->
                MessageContent.Image(messageDto.data.image?.link.orEmpty())

            else -> null
        } ?: return null

        return ChatMessage(
            id = messageDto.id,
            from = messageDto.from,
            to = messageDto.to.ifBlank { ApiConstants.DEFAULT_CHANNEL },
            content = content,
            time = messageDto.time
        )
    }
}

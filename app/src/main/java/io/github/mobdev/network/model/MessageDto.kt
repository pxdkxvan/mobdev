package io.github.mobdev.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MessageDto(
    @SerialName("id")
    val id: String = "",
    @SerialName("from")
    val from: String,
    @SerialName("to")
    val to: String = "",
    @SerialName("data")
    val data: MessagePayloadDto,
    @SerialName("time")
    val time: String? = null
)

@Serializable
data class MessagePayloadDto(
    @SerialName("Text")
    val text: TextPayloadDto? = null,
    @SerialName("Image")
    val image: ImagePayloadDto? = null
)

@Serializable
data class TextPayloadDto(
    @SerialName("text")
    val text: String
)

@Serializable
data class ImagePayloadDto(
    @SerialName("link")
    val link: String
)

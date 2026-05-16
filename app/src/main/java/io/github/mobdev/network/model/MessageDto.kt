package io.github.mobdev.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MessageDto(
    @SerialName("id")
    @Serializable(with = FlexibleStringSerializer::class)
    val id: String = "",
    @SerialName("from")
    val from: String = "",
    @SerialName("to")
    val to: String = "",
    @SerialName("data")
    val data: MessagePayloadDto = MessagePayloadDto(),
    @SerialName("time")
    @Serializable(with = FlexibleStringSerializer::class)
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
    val text: String? = null
)

@Serializable
data class ImagePayloadDto(
    @SerialName("link")
    val link: String? = null
)

package io.github.mobdev.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MessageRequestDto(
    @SerialName("id")
    val id: String? = null,
    @SerialName("from")
    val from: String,
    @SerialName("to")
    val to: String,
    @SerialName("data")
    val data: MessagePayloadDto,
    @SerialName("time")
    val time: String? = null
)

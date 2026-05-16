package io.github.mobdev.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    @SerialName("name")
    val name: String,
    @SerialName("pwd")
    val password: String
)

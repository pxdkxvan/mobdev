package io.github.mobdev.data.session

data class StoredSession(
    val username: String,
    val password: String,
    val token: String?
)

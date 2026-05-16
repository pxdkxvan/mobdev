package io.github.mobdev.model

data class ChatMessage(
    val id: String,
    val from: String,
    val to: String,
    val content: MessageContent,
    val time: String?
) {
    val numericId = id.toLongOrNull()
}

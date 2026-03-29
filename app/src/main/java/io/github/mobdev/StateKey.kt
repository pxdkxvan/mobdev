package io.github.mobdev

enum class StateKey(
    val value: String
) {
    CURRENT_INPUT("key_current_input"),
    STORED_VALUE("key_stored_value"),
    PENDING_OPERATION("key_pending_operation"),
    SHOULD_RESET_INPUT("key_should_reset_input"),
    ERROR_STATE("key_error_state")
}

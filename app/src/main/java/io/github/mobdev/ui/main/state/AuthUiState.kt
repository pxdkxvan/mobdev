package io.github.mobdev.ui.main.state

sealed interface AuthUiState

data object AuthLoadingState : AuthUiState

data class AuthLoggedOutState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val usernameErrorResId: Int? = null,
    val passwordErrorResId: Int? = null,
    val generalErrorResId: Int? = null
) : AuthUiState

data class AuthAuthorizedState(
    val username: String
) : AuthUiState

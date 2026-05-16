package io.github.mobdev.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.activity.viewModels
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import io.github.mobdev.R
import io.github.mobdev.ui.main.MainViewModel
import io.github.mobdev.ui.main.state.AuthLoadingState
import io.github.mobdev.ui.main.state.AuthLoggedOutState
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    private val viewModel: MainViewModel by activityViewModels()

    private lateinit var usernameLayout: TextInputLayout
    private lateinit var passwordLayout: TextInputLayout
    private lateinit var usernameInput: TextInputEditText
    private lateinit var passwordInput: TextInputEditText
    private lateinit var loginButton: MaterialButton
    private lateinit var progressBar: ProgressBar
    private lateinit var errorView: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ) = inflater.inflate(R.layout.fragment_login, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bindViews(view)
        setupListeners()
        observeUiState()
    }

    private fun bindViews(view: View) {
        usernameLayout = view.findViewById(R.id.layoutUsername)
        passwordLayout = view.findViewById(R.id.layoutPassword)
        usernameInput = view.findViewById(R.id.inputUsername)
        passwordInput = view.findViewById(R.id.inputPassword)
        loginButton = view.findViewById(R.id.btnLogin)
        progressBar = view.findViewById(R.id.progressLogin)
        errorView = view.findViewById(R.id.tvLoginError)
    }

    private fun setupListeners() {
        usernameInput.doAfterTextChanged { editable ->
            viewModel.onUsernameChanged(editable?.toString().orEmpty())
        }

        passwordInput.doAfterTextChanged { editable ->
            viewModel.onPasswordChanged(editable?.toString().orEmpty())
        }

        loginButton.setOnClickListener {
            viewModel.submitLogin()
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (val authState = state.authState) {
                        AuthLoadingState -> render(
                            AuthLoggedOutState(
                                isLoading = true
                            )
                        )

                        is AuthLoggedOutState -> render(authState)
                        else -> Unit
                    }
                }
            }
        }
    }

    private fun render(state: AuthLoggedOutState) {
        if (usernameInput.text?.toString() != state.username) {
            usernameInput.setText(state.username)
            usernameInput.setSelection(usernameInput.text?.length ?: 0)
        }

        if (passwordInput.text?.toString() != state.password) {
            passwordInput.setText(state.password)
            passwordInput.setSelection(passwordInput.text?.length ?: 0)
        }

        usernameLayout.error = state.usernameErrorResId?.let(::getString)
        passwordLayout.error = state.passwordErrorResId?.let(::getString)

        errorView.isVisible = state.generalErrorResId != null
        errorView.text = state.generalErrorResId?.let(::getString).orEmpty()

        progressBar.isVisible = state.isLoading
        loginButton.isEnabled = !state.isLoading
        usernameInput.isEnabled = !state.isLoading
        passwordInput.isEnabled = !state.isLoading
    }
}

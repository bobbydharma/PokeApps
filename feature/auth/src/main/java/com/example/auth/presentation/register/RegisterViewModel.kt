package com.example.auth.presentation.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterState())
    val state: StateFlow<RegisterState> = _state.asStateFlow()

    private val _effect = Channel<RegisterEffect>()
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: RegisterIntent) {
        when (intent) {
            is RegisterIntent.UsernameChanged -> {
                _state.update { it.copy(username = intent.username, error = null) }
            }
            is RegisterIntent.EmailChanged -> {
                _state.update { it.copy(email = intent.email, error = null) }
            }
            is RegisterIntent.PasswordChanged -> {
                _state.update { it.copy(password = intent.password, error = null) }
            }
            is RegisterIntent.ConfirmPasswordChanged -> {
                _state.update { it.copy(confirmPassword = intent.confirmPassword, error = null) }
            }
            is RegisterIntent.SubmitRegister -> {
                performRegister()
            }
        }
    }

    private fun performRegister() {
        val currentState = _state.value

        if (currentState.isLoading) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            val result = registerUseCase(
                username = currentState.username,
                email = currentState.email,
                password = currentState.password,
                confirmPassword = currentState.confirmPassword
            )

            result.fold(
                onSuccess = {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            username = "",
                            email = "",
                            password = "",
                            confirmPassword = "",
                            error = null
                        )
                    }
                    _effect.send(RegisterEffect.SuccessRegisterSnackBar)
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Registration failed"
                        )
                    }
                }
            )
        }
    }
}

data class RegisterState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed interface RegisterEffect {
    object SuccessRegisterSnackBar : RegisterEffect
}

sealed interface RegisterIntent {
    data class UsernameChanged(val username: String) : RegisterIntent
    data class EmailChanged(val email: String) : RegisterIntent
    data class PasswordChanged(val password: String) : RegisterIntent
    data class ConfirmPasswordChanged(val confirmPassword: String) : RegisterIntent
    object SubmitRegister : RegisterIntent
}

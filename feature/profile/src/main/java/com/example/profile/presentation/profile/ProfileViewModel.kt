package com.example.profile.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.profile.domain.model.UserProfileDomainModel
import com.example.profile.domain.usecase.GetProfileUseCase
import com.example.profile.domain.usecase.LogoutUseCase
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
class ProfileViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _eventFlow = Channel<ProfileEvent>()
    val eventFlow = _eventFlow.receiveAsFlow()

    init {
        loadProfile()
    }

    fun onIntent(intent: ProfileIntent) {
        when (intent) {
            is ProfileIntent.LogoutClicked -> performLogout()
            is ProfileIntent.Retry -> loadProfile()
        }
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val user = getProfileUseCase()
            _uiState.update { it.copy(user = user, isLoading = false) }
        }
    }

    private fun performLogout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            logoutUseCase.invoke()
            _eventFlow.send(ProfileEvent.NavigateToLogin)
        }
    }
}

sealed interface ProfileIntent {
    data object LogoutClicked : ProfileIntent
    data object Retry : ProfileIntent
}

sealed interface ProfileEvent {
    data object NavigateToLogin : ProfileEvent
}

data class ProfileUiState(
    val user: UserProfileDomainModel? = null,
    val isLoading: Boolean = true
)
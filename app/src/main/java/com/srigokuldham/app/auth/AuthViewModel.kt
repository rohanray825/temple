package com.srigokuldham.app.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

class AuthViewModel(
    private val sessionRepository: SessionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun signIn(context: Context) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            runCatching {
                sessionRepository.signIn(context)
            }.onFailure { throwable ->
                _uiState.value = AuthUiState(
                    isLoading = false,
                    errorMessage = throwable.message ?: "Unable to continue with Google sign-in."
                )
            }.onSuccess {
                _uiState.value = AuthUiState()
            }
        }
    }
}

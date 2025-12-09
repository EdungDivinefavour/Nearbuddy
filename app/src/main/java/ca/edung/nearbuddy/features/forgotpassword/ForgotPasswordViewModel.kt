package ca.edung.nearbuddy.features.forgotpassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.edung.nearbuddy.services.IUserService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ForgotPasswordUiState {
    object Idle : ForgotPasswordUiState()
    object Loading : ForgotPasswordUiState()
    object Success : ForgotPasswordUiState()
    sealed class Error : ForgotPasswordUiState() {
        data class SendFailed(val message: String) : Error()
    }
}

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val userService: IUserService
) : ViewModel() {

    val uiState = MutableStateFlow<ForgotPasswordUiState>(ForgotPasswordUiState.Idle)

    fun sendPasswordResetEmail(email: String) {
        viewModelScope.launch {
            uiState.value = ForgotPasswordUiState.Loading
            try {
                userService.sendPasswordResetEmail(email)
                uiState.value = ForgotPasswordUiState.Success
            } catch (e: Exception) {
                uiState.value = ForgotPasswordUiState.Error.SendFailed(e.message ?: "Failed to send password reset email")
            }
        }
    }
}


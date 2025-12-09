package ca.edung.nearbuddy.features.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.edung.nearbuddy.models.User
import ca.edung.nearbuddy.services.IUserService
import ca.edung.nearbuddy.utils.ValidationUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class LoginUiState {
    object Idle : LoginUiState()
    object Loading : LoginUiState()
    data class Success(val user: User) : LoginUiState()
    sealed class Error : LoginUiState() {
        data class ValidationError(val emailError: String?, val passwordError: String?) : Error()
        data class LoginFailed(val message: String) : Error()
    }
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val userService: IUserService
) : ViewModel() {

    val uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)

    fun login(email: String, password: String) {
        // Validate inputs first
        val validation = ValidationUtils.validateLoginInputs(email.trim(), password)

        if (validation is ValidationUtils.ValidationResult.Error) {
            val emailError = if (!ValidationUtils.isValidEmail(email.trim())) {
                validation.message
            } else null
            val passwordError = if (password.isBlank()) {
                validation.message
            } else null

            uiState.value = LoginUiState.Error.ValidationError(emailError, passwordError)
            return
        }

        viewModelScope.launch {
            uiState.value = LoginUiState.Loading
            try {
                val user = userService.login(email.trim(), password)
                uiState.value = LoginUiState.Success(user)
            } catch (e: Exception) {
                uiState.value = LoginUiState.Error.LoginFailed(e.message ?: "Login failed")
            }
        }
    }
}


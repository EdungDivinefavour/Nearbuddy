package ca.edung.nearbuddy.features.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.edung.nearbuddy.models.User
import ca.edung.nearbuddy.services.IUserService
import ca.edung.nearbuddy.utils.ValidationUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class RegisterUiState {
    object Idle : RegisterUiState()
    object Loading : RegisterUiState()
    data class Success(val user: User) : RegisterUiState()
    sealed class Error : RegisterUiState() {
        data class ValidationError(
            val firstNameError: String?,
            val lastNameError: String?,
            val emailError: String?,
            val passwordError: String?
        ) : Error()
        data class RegistrationFailed(val message: String) : Error()
    }
}

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val userService: IUserService
) : ViewModel() {

    val uiState = MutableStateFlow<RegisterUiState>(RegisterUiState.Idle)

    fun register(firstName: String, lastName: String, email: String, password: String, lat: Double, lng: Double) {
        // Validate inputs first
        val validation = ValidationUtils.validateRegistrationInputs(
            firstName.trim(),
            lastName.trim(),
            email.trim(),
            password
        )

        if (validation is ValidationUtils.ValidationResult.Error) {
            val firstNameError = if (!ValidationUtils.isValidName(firstName.trim())) {
                validation.message
            } else null
            val lastNameError = if (!ValidationUtils.isValidName(lastName.trim())) {
                validation.message
            } else null
            val emailError = if (!ValidationUtils.isValidEmail(email.trim())) {
                validation.message
            } else null
            val passwordError = if (!ValidationUtils.isValidPassword(password)) {
                validation.message
            } else null

            uiState.value = RegisterUiState.Error.ValidationError(
                firstNameError,
                lastNameError,
                emailError,
                passwordError
            )
            return
        }

        viewModelScope.launch {
            uiState.value = RegisterUiState.Loading
            try {
                val user = userService.register(firstName.trim(), lastName.trim(), email.trim(), password, lat, lng)
                uiState.value = RegisterUiState.Success(user)
            } catch (e: Exception) {
                uiState.value = RegisterUiState.Error.RegistrationFailed(e.message ?: "Registration failed")
            }
        }
    }
}


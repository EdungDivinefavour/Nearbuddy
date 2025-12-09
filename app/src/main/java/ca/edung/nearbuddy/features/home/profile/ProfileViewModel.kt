package ca.edung.nearbuddy.features.home.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.edung.nearbuddy.models.User
import ca.edung.nearbuddy.services.IUserService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ProfileUiState {
    object Loading : ProfileUiState()
    data class Success(val user: User) : ProfileUiState()
    object Saving : ProfileUiState()
    object UploadingPhoto : ProfileUiState()
    sealed class Error : ProfileUiState() {
        object FailedToLoad : Error()
        data class FailedToUpdate(val message: String) : Error()
        data class FailedToUploadPhoto(val message: String) : Error()
    }
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userService: IUserService
) : ViewModel() {

    val uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)

    init {
        loadUserProfile()
    }

    fun loadUserProfile() {
        viewModelScope.launch {
            try {
                val user = userService.getCurrentUser()
                if (user != null) {
                    uiState.value = ProfileUiState.Success(user)
                } else {
                    uiState.value = ProfileUiState.Error.FailedToLoad
                }
            } catch (e: Exception) {
                uiState.value = ProfileUiState.Error.FailedToLoad
            }
        }
    }

    fun updateProfile(
        currentUser: User,
        firstName: String,
        lastName: String,
        username: String?,
        prefersUsername: Boolean,
        country: ca.edung.nearbuddy.constants.Country,
        status: ca.edung.nearbuddy.constants.Status,
        presence: ca.edung.nearbuddy.constants.Presence
    ) {
        viewModelScope.launch {
            uiState.value = ProfileUiState.Saving
            try {
                val updatedUser = currentUser.copy(
                    firstName = firstName.trim(),
                    lastName = lastName.trim(),
                    userName = username?.takeIf { it.isNotBlank() },
                    prefersToShowUserName = prefersUsername,
                    country = country,
                    status = status,
                    presence = presence
                )
                val savedUser = userService.updateProfile(updatedUser)
                uiState.value = ProfileUiState.Success(savedUser)
            } catch (e: Exception) {
                uiState.value = ProfileUiState.Error.FailedToUpdate(e.message ?: "Failed to update profile")
            }
        }
    }

    fun updateProfile(user: User) {
        viewModelScope.launch {
            uiState.value = ProfileUiState.Saving
            try {
                val updatedUser = userService.updateProfile(user)
                uiState.value = ProfileUiState.Success(updatedUser)
            } catch (e: Exception) {
                uiState.value = ProfileUiState.Error.FailedToUpdate(e.message ?: "Failed to update profile")
            }
        }
    }
    
    fun validateProfileInputs(
        firstName: String,
        lastName: String
    ): ca.edung.nearbuddy.utils.ValidationUtils.ValidationResult {
        return when {
            !ca.edung.nearbuddy.utils.ValidationUtils.isValidName(firstName.trim()) -> {
                ca.edung.nearbuddy.utils.ValidationUtils.ValidationResult.Error("First name is required and must be valid")
            }
            !ca.edung.nearbuddy.utils.ValidationUtils.isValidName(lastName.trim()) -> {
                ca.edung.nearbuddy.utils.ValidationUtils.ValidationResult.Error("Last name is required and must be valid")
            }
            else -> ca.edung.nearbuddy.utils.ValidationUtils.ValidationResult.Success
        }
    }

    fun uploadProfilePhoto(imageUri: Uri, currentUser: User) {
        viewModelScope.launch {
            uiState.value = ProfileUiState.UploadingPhoto
            try {
                val photoUrl = userService.uploadProfilePhoto(imageUri)
                val updatedUser = currentUser.copy(profilePhoto = photoUrl)
                val savedUser = userService.updateProfile(updatedUser)
                uiState.value = ProfileUiState.Success(savedUser)
            } catch (e: Exception) {
                uiState.value = ProfileUiState.Error.FailedToUploadPhoto(e.message ?: "Failed to upload photo")
            }
        }
    }

    suspend fun logout() {
        userService.logout()
    }
}



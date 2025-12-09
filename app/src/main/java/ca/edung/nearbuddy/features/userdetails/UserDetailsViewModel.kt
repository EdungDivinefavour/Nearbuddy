package ca.edung.nearbuddy.features.userdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.edung.nearbuddy.repositories.IAuthRepository
import ca.edung.nearbuddy.services.IChatService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class UserDetailsUiState {
    data class ChatExists(val exists: Boolean) : UserDetailsUiState()
    sealed class Error : UserDetailsUiState() {
        object FailedToCheckChat : Error()
    }
}

@HiltViewModel
class UserDetailsViewModel @Inject constructor(
    private val chatService: IChatService,
    private val authRepository: IAuthRepository
) : ViewModel() {

    val uiState = MutableStateFlow<UserDetailsUiState?>(null)

    fun checkChatExists(userId1: String, userId2: String) {
        viewModelScope.launch {
            try {
                val exists = chatService.chatExists(userId1, userId2)
                uiState.value = UserDetailsUiState.ChatExists(exists)
            } catch (e: Exception) {
                uiState.value = UserDetailsUiState.Error.FailedToCheckChat
            }
        }
    }

    fun getChatId(userId1: String, userId2: String): String {
        return chatService.getChatId(userId1, userId2)
    }

    fun getCurrentUserId(): String? {
        return authRepository.getCurrentUserId()
    }
}


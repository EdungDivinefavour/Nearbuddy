package ca.edung.nearbuddy.features.chatroom

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.edung.nearbuddy.models.ChatMessage
import ca.edung.nearbuddy.models.User
import ca.edung.nearbuddy.repositories.IAuthRepository
import ca.edung.nearbuddy.services.IChatService
import ca.edung.nearbuddy.services.IUserService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ChatRoomUiState {
    object Loading : ChatRoomUiState()
    data class Success(val otherUser: User?) : ChatRoomUiState()
    sealed class Error : ChatRoomUiState() {
        object FailedToLoadUser : Error()
        object FailedToSendMessage : Error()
    }
}

@HiltViewModel
class ChatRoomViewModel @Inject constructor(
    private val chatService: IChatService,
    private val userService: IUserService,
    private val authRepository: IAuthRepository
) : ViewModel() {

    val uiState = MutableStateFlow<ChatRoomUiState>(ChatRoomUiState.Loading)

    fun getMessagesFlow(chatId: String): Flow<List<ChatMessage>> {
        return chatService.getMessagesFlow(chatId)
    }

    fun getOtherUser(otherUserId: String, otherUser: User?) {
        if (otherUser != null) {
            uiState.value = ChatRoomUiState.Success(otherUser)
        } else {
            viewModelScope.launch {
                try {
                    val user = userService.getUserById(otherUserId)
                    uiState.value = ChatRoomUiState.Success(user)
                } catch (e: Exception) {
                    uiState.value = ChatRoomUiState.Error.FailedToLoadUser
                }
            }
        }
    }

    fun sendMessage(receiverId: String, messageText: String) {
        viewModelScope.launch {
            try {
                chatService.sendMessage(receiverId, messageText)
            } catch (e: Exception) {
                uiState.value = ChatRoomUiState.Error.FailedToSendMessage
            }
        }
    }

    fun getCurrentUserId(): String? {
        return authRepository.getCurrentUserId()
    }

    fun getDisplayName(user: User?): String? {
        return user?.displayName
    }
}


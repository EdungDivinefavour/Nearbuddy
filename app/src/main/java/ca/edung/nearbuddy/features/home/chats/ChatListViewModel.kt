package ca.edung.nearbuddy.features.home.chats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.edung.nearbuddy.models.ChatRoom
import ca.edung.nearbuddy.models.User
import ca.edung.nearbuddy.services.IChatService
import ca.edung.nearbuddy.services.IUserService
import ca.edung.nearbuddy.repositories.IAuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ChatListUiState {
    object Loading : ChatListUiState()
    data class Success(val chatRooms: List<ChatRoom>) : ChatListUiState()
    sealed class Error : ChatListUiState() {
        object UserNotLoggedIn : Error()
        object FailedToLoad : Error()
        data class Unknown(val message: String?) : Error()
    }
}

@HiltViewModel
class ChatListViewModel @Inject constructor(
    private val chatService: IChatService,
    private val userService: IUserService,
    private val authRepository: IAuthRepository
) : ViewModel() {

    val uiState = MutableStateFlow<ChatListUiState>(ChatListUiState.Loading)

    suspend fun getUserDisplayName(userId: String): String? {
        return try {
            val user = userService.getUserById(userId)
            user?.displayName
        } catch (e: Exception) {
            null
        }
    }

    init {
        loadChatRooms()
    }

    private fun loadChatRooms() {
        viewModelScope.launch {
            try {
                val currentUser = authRepository.getCurrentUser()
                if (currentUser == null) {
                    uiState.value = ChatListUiState.Error.UserNotLoggedIn
                    return@launch
                }

                chatService.getChatRoomsFlow(currentUser.id)
                    .catch { e ->
                        uiState.value = ChatListUiState.Error.Unknown(e.message)
                    }
                    .collect { rooms ->
                        uiState.value = ChatListUiState.Success(rooms)
                    }
            } catch (e: Exception) {
                uiState.value = ChatListUiState.Error.FailedToLoad
            }
        }
    }
}

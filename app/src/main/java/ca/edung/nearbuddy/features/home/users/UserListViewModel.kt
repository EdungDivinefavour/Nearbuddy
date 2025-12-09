package ca.edung.nearbuddy.features.home.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.edung.nearbuddy.models.User
import ca.edung.nearbuddy.services.IUserService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class UserListUiState {
    object Loading : UserListUiState()
    data class Success(val users: List<User>, val greeting: String) : UserListUiState()
    sealed class Error : UserListUiState() {
        object FailedToLoad : Error()
        object FailedToLoadGreeting : Error()
    }
}

@HiltViewModel
class UserListViewModel @Inject constructor(
    private val userService: IUserService
) : ViewModel() {

    val uiState = MutableStateFlow<UserListUiState>(UserListUiState.Loading)

    init {
        loadGreeting()
    }

    fun startListeningForUsers(lat: Double, lng: Double, radius: Double) {
        userService.listenForUsersNearLocation(lat, lng, radius) { nearbyUsers ->
            updateState(nearbyUsers)
        }
    }

    fun stopListening() {
        userService.stopListening()
    }

    private fun loadGreeting() {
        viewModelScope.launch {
            try {
                val user = userService.getCurrentUser()
                val nameToShow = user?.let {
                    if (it.prefersToShowUserName && !it.userName.isNullOrBlank()) {
                        it.userName
                    } else {
                        it.firstName
                    }
                }?.takeIf { name -> name.isNotBlank() }
                
                val greeting = nameToShow ?: ""
                updateState(emptyList(), greeting)
            } catch (e: Exception) {
                uiState.value = UserListUiState.Error.FailedToLoadGreeting
            }
        }
    }

    private fun updateState(users: List<User> = emptyList(), greeting: String = "") {
        val currentState = uiState.value
        val currentUsers = if (users.isNotEmpty()) users else {
            (currentState as? UserListUiState.Success)?.users ?: emptyList()
        }
        val currentGreeting = if (greeting.isNotEmpty()) greeting else {
            (currentState as? UserListUiState.Success)?.greeting ?: ""
        }
        
        if (currentUsers.isNotEmpty() || currentGreeting.isNotEmpty()) {
            uiState.value = UserListUiState.Success(currentUsers, currentGreeting)
        }
    }
}


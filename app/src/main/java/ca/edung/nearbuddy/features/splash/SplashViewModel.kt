package ca.edung.nearbuddy.features.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.edung.nearbuddy.repositories.IAuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class SplashUiState {
    object Loading : SplashUiState()
    data class NavigateToHome(val delay: Long = 0L) : SplashUiState()
    data class NavigateToLanding(val delay: Long = 0L) : SplashUiState()
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: IAuthRepository
) : ViewModel() {

    val uiState = MutableStateFlow<SplashUiState>(SplashUiState.Loading)

    init {
        checkAuthState()
    }

    private fun checkAuthState() {
        viewModelScope.launch {
            delay(2000L)
            val isLoggedIn = authRepository.getCurrentUserId() != null
            uiState.value = if (isLoggedIn) {
                SplashUiState.NavigateToHome()
            } else {
                SplashUiState.NavigateToLanding()
            }
        }
    }
}


package ca.edung.nearbuddy.features.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.edung.nearbuddy.services.IUserService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userService: IUserService
) : ViewModel() {

    fun updateLocation(lat: Double, lng: Double) {
        viewModelScope.launch {
            try {
                userService.updateLocation(lat, lng)
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Failed to update location", e)
            }
        }
    }
}


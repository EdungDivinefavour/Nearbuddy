package ca.edung.nearbuddy.services

import android.net.Uri
import ca.edung.nearbuddy.models.User
import ca.edung.nearbuddy.constants.Country
import ca.edung.nearbuddy.constants.Presence
import ca.edung.nearbuddy.constants.Status
import ca.edung.nearbuddy.repositories.IAuthRepository
import ca.edung.nearbuddy.repositories.IUserRepository
import ca.edung.nearbuddy.utils.DistanceUtils
import javax.inject.Inject


interface IUserService {
    fun listenForUsersNearLocation(lat: Double, lng: Double, radius: Double, onUpdate: (List<User>) -> Unit = {})
    fun stopListening()
    suspend fun register(firstName: String, lastName: String, email: String, password: String, lat: Double, lng: Double): User
    suspend fun login(email: String, password: String): User
    suspend fun getCurrentUser(): User?
    suspend fun getUserById(userId: String): User?
    suspend fun updateProfile(user: User): User
    suspend fun updateLocation(lat: Double, lng: Double): Boolean
    suspend fun uploadProfilePhoto(imageUri: Uri): String
    suspend fun sendPasswordResetEmail(email: String)
    suspend fun logout()
}

class UserService @Inject constructor(
    private val authRepository: IAuthRepository,
    private val userRepository: IUserRepository
) : IUserService {

    override fun listenForUsersNearLocation(lat: Double, lng: Double, radius: Double, onUpdate: (List<User>) -> Unit) {
        val minLat = lat - DistanceUtils.latDelta(radius)
        val maxLat = lat + DistanceUtils.latDelta(radius)
        val minLng = lng - DistanceUtils.lngDelta(lat, radius)
        val maxLng = lng + DistanceUtils.lngDelta(lat, radius)

        // Delegate basic geo-query to repository
        userRepository.listenForUsersInBounds(minLat, maxLat) { usersInLatBounds ->
            // Perform precise filtering in Service
            val currentUserId = authRepository.getCurrentUserId()
            
            val nearby = usersInLatBounds.mapNotNull { user ->
                // Don't include the current user
                if (user.id == currentUserId) return@mapNotNull null

                // Filter by longitude bounds
                if (user.lng !in minLng..maxLng) return@mapNotNull null

                // Precise distance check
                val distance = DistanceUtils.haversineDistance(lat, lng, user.lat, user.lng)
                if (distance <= radius) user else null
            }
            onUpdate(nearby)
        }
    }

    override fun stopListening() {
        userRepository.stopListening()
    }

    override suspend fun register(firstName: String, lastName: String, email: String, password: String, lat: Double, lng: Double): User {
        val uid = authRepository.register(email, password)
        
        val newUser = User(
            id = uid,
            firstName = firstName,
            lastName = lastName,
            userName = null,
            prefersToShowUserName = false,
            email = email,
            country = Country.CANADA,
            status = Status.JUST_HANGING_OUT,
            presence = Presence.ONLINE,
            profilePhoto = null,
            lat = lat,
            lng = lng
        )
        
        return userRepository.saveUser(newUser)
    }

    override suspend fun login(email: String, password: String): User {
        return authRepository.login(email, password)
    }

    override suspend fun getCurrentUser(): User? {
        return authRepository.getCurrentUser()
    }

    override suspend fun getUserById(userId: String): User? {
        return userRepository.getUserById(userId)
    }

    override suspend fun updateProfile(user: User): User {
        return userRepository.updateProfile(user)
    }

    override suspend fun updateLocation(lat: Double, lng: Double): Boolean {
        return userRepository.updateLocation(lat, lng)
    }

    override suspend fun uploadProfilePhoto(imageUri: Uri): String {
        return userRepository.uploadProfilePhoto(imageUri)
    }

    override suspend fun sendPasswordResetEmail(email: String) {
        authRepository.sendPasswordResetEmail(email)
    }

    override suspend fun logout() {
        authRepository.logout()
    }
}
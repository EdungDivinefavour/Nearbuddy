package ca.edung.nearbuddy.repositories

import android.net.Uri
import ca.edung.nearbuddy.exceptions.StorageException
import ca.edung.nearbuddy.exceptions.UserNotLoggedInException
import ca.edung.nearbuddy.models.User
import ca.edung.nearbuddy.utils.DistanceUtils
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

interface IUserRepository {
    suspend fun getUserById(userId: String): User?
    suspend fun updateProfile(user: User): User
    suspend fun updateLocation(lat: Double, lng: Double): Boolean
    suspend fun uploadProfilePhoto(imageUri: Uri): String
    fun listenForUsersInBounds(minLat: Double, maxLat: Double, onUpdate: (List<User>) -> Unit)
    fun stopListening()
    suspend fun saveUser(user: User): User
}



class UserRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firebaseFirestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) : IUserRepository {
    private var listenerRegistration: ListenerRegistration? = null

    override suspend fun getUserById(userId: String): User? {
        if (userId.isEmpty()) {
            return null
        }

        val doc = firebaseFirestore.collection("users")
            .document(userId)
            .get()
            .await()

        return doc.data?.let { User.fromMap(it) }
    }

    override suspend fun updateProfile(user: User): User {
        val currentUser = firebaseAuth.currentUser
            ?: throw UserNotLoggedInException()

        firebaseFirestore.collection("users")
            .document(currentUser.uid)
            .set(user.toMap())
            .await()

        return user
    }

    override suspend fun updateLocation(lat: Double, lng: Double): Boolean {
        val currentUser = firebaseAuth.currentUser ?: return false

        val locationData = mapOf(
            "lat" to lat,
            "lng" to lng
        )

        firebaseFirestore.collection("users")
            .document(currentUser.uid)
            .update(locationData)
            .await()

        return true
    }

    override suspend fun uploadProfilePhoto(imageUri: Uri): String {
        val currentUser = firebaseAuth.currentUser
            ?: throw UserNotLoggedInException()

        val storageRef = storage.reference
        val profilePhotoRef = storageRef.child("profile_photos/${currentUser.uid}.jpg")

        val taskSnapshot = profilePhotoRef.putFile(imageUri).await()
        val downloadUri = taskSnapshot.metadata?.reference?.downloadUrl?.await()
            ?: throw StorageException("Failed to get download URL")

        return downloadUri.toString()
    }

    override fun listenForUsersInBounds(minLat: Double, maxLat: Double, onUpdate: (List<User>) -> Unit) {
        listenerRegistration?.remove()
        listenerRegistration = firebaseFirestore.collection("users")
            .whereGreaterThanOrEqualTo("lat", minLat)
            .whereLessThanOrEqualTo("lat", maxLat)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener

                val users = snapshot.documents.mapNotNull { doc ->
                    val map = doc.data ?: return@mapNotNull null
                    User.fromMap(map)
                }

                onUpdate(users)
            }
    }

    override fun stopListening() {
        listenerRegistration?.remove()
        listenerRegistration = null
    }

    override suspend fun saveUser(user: User): User {
        firebaseFirestore.collection("users")
            .document(user.id)
            .set(user.toMap())
            .await()
        return user
    }
}

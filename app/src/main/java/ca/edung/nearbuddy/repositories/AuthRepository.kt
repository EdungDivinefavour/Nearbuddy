package ca.edung.nearbuddy.repositories

import ca.edung.nearbuddy.exceptions.UserCreationException
import ca.edung.nearbuddy.exceptions.UserNotFoundException
import ca.edung.nearbuddy.utils.FirebaseErrorMapper.toLoginMessage
import ca.edung.nearbuddy.utils.FirebaseErrorMapper.toPasswordResetMessage
import ca.edung.nearbuddy.utils.FirebaseErrorMapper.toRegistrationMessage
import ca.edung.nearbuddy.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

interface IAuthRepository {
    suspend fun register(email: String, password: String): String
    suspend fun login(email: String, password: String): User
    suspend fun logout()
    suspend fun sendPasswordResetEmail(email: String)
    suspend fun getCurrentUser(): User?
    fun getCurrentUserId(): String?
}


class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firebaseFirestore: FirebaseFirestore
) : IAuthRepository {

    override suspend fun register(email: String, password: String): String {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            result.user?.uid ?: throw UserCreationException("User creation succeeded but user is null")
        } catch (e: FirebaseAuthException) {
            throw UserCreationException(e.toRegistrationMessage())
        }
    }

    override suspend fun login(email: String, password: String): User {
        return try {
            val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user ?: throw UserNotFoundException("Login succeeded but user is null")
            
            val snapshot = firebaseFirestore.collection("users")
                .document(firebaseUser.uid)
                .get()
                .await()
            
            val userData = snapshot.data ?: throw UserNotFoundException("User document not found")
            User.fromMap(userData)
        } catch (e: FirebaseAuthException) {
            throw UserNotFoundException(e.toLoginMessage())
        }
    }

    override suspend fun getCurrentUser(): User? {
        val currentUser = firebaseAuth.currentUser ?: return null
        
        val snapshot = firebaseFirestore.collection("users")
            .document(currentUser.uid)
            .get()
            .await()
        
        return snapshot.data?.let { User.fromMap(it) }
    }

    override fun getCurrentUserId(): String? {
        return firebaseAuth.currentUser?.uid
    }

    override suspend fun logout() {
        firebaseAuth.signOut()
    }

    override suspend fun sendPasswordResetEmail(email: String) {
        try {
            firebaseAuth.sendPasswordResetEmail(email).await()
        } catch (e: FirebaseAuthException) {
            throw UserNotFoundException(e.toPasswordResetMessage())
        }
    }
}

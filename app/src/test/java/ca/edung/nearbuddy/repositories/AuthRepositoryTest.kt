package ca.edung.nearbuddy.repositories

import ca.edung.nearbuddy.constants.Country
import ca.edung.nearbuddy.constants.Presence
import ca.edung.nearbuddy.constants.Status
import ca.edung.nearbuddy.models.User
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class AuthRepositoryTest {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firebaseFirestore: FirebaseFirestore
    private lateinit var authRepository: AuthRepository

    @Before
    fun setup() {
        firebaseAuth = mockk(relaxed = true)
        firebaseFirestore = mockk(relaxed = true)
        authRepository = AuthRepository(firebaseAuth, firebaseFirestore)
    }

    @Test
    fun `getCurrentUserId returns user ID when logged in`() {
        val userId = "test-user-id"
        val firebaseUser = mockk<FirebaseUser> {
            every { uid } returns userId
        }
        every { firebaseAuth.currentUser } returns firebaseUser

        assertEquals(userId, authRepository.getCurrentUserId())
    }
}


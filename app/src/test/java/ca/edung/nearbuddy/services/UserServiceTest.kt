package ca.edung.nearbuddy.services

import ca.edung.nearbuddy.constants.Country
import ca.edung.nearbuddy.constants.Presence
import ca.edung.nearbuddy.constants.Status
import ca.edung.nearbuddy.models.User
import ca.edung.nearbuddy.repositories.IAuthRepository
import ca.edung.nearbuddy.repositories.IUserRepository
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class UserServiceTest {

    private lateinit var authRepository: IAuthRepository
    private lateinit var userRepository: IUserRepository
    private lateinit var userService: UserService

    @Before
    fun setup() {
        authRepository = mockk()
        userRepository = mockk()
        userService = UserService(authRepository, userRepository)
    }

    @Test
    fun `register creates user with correct default values`() = runTest {
        val uid = "test-uid-123"
        coEvery { authRepository.register(any(), any()) } returns uid
        coEvery { userRepository.saveUser(any()) } answers { firstArg<User>() }

        val result = userService.register("John", "Doe", "john@example.com", "password123", 43.65, -79.38)

        assertEquals(uid, result.id)
        assertEquals(Country.CANADA, result.country)
        assertEquals(Status.JUST_HANGING_OUT, result.status)
        assertEquals(Presence.ONLINE, result.presence)
    }

    @Test
    fun `listenForUsersNearLocation filters out current user`() {
        val currentUserId = "current-user-id"
        val otherUser = createTestUser("other-user-id", 43.65, -79.38)
        val currentUser = createTestUser(currentUserId, 43.65, -79.38)

        every { authRepository.getCurrentUserId() } returns currentUserId
        every { userRepository.listenForUsersInBounds(any(), any(), any()) } answers {
            thirdArg<(List<User>) -> Unit>()(listOf(currentUser, otherUser))
        }

        var filteredUsers: List<User>? = null
        userService.listenForUsersNearLocation(43.65, -79.38, 10.0) { users ->
            filteredUsers = users
        }

        assertEquals(1, filteredUsers!!.size)
        assertFalse(filteredUsers!!.any { it.id == currentUserId })
    }

    private fun createTestUser(id: String, lat: Double, lng: Double): User {
        return User(
            id = id,
            firstName = "Test",
            lastName = "User",
            userName = null,
            prefersToShowUserName = false,
            email = "test@example.com",
            country = Country.CANADA,
            status = Status.JUST_HANGING_OUT,
            presence = Presence.ONLINE,
            profilePhoto = null,
            lat = lat,
            lng = lng
        )
    }
}


package ca.edung.nearbuddy.services

import ca.edung.nearbuddy.constants.Country
import ca.edung.nearbuddy.constants.Presence
import ca.edung.nearbuddy.constants.Status
import ca.edung.nearbuddy.exceptions.UserNotLoggedInException
import ca.edung.nearbuddy.models.User
import ca.edung.nearbuddy.repositories.IAuthRepository
import ca.edung.nearbuddy.repositories.IChatRepository
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ChatServiceTest {

    private lateinit var chatRepository: IChatRepository
    private lateinit var authRepository: IAuthRepository
    private lateinit var chatService: ChatService

    @Before
    fun setup() {
        chatRepository = mockk()
        authRepository = mockk()
        chatService = ChatService(chatRepository, authRepository)
    }

    @Test
    fun `getChatId returns consistent ID regardless of user order`() {
        val chatId1 = chatService.getChatId("user1", "user2")
        val chatId2 = chatService.getChatId("user2", "user1")
        assertEquals(chatId1, chatId2)
    }

    @Test
    fun `sendMessage creates message with correct data`() = runTest {
        val currentUser = createTestUser("sender-id")
        coEvery { authRepository.getCurrentUser() } returns currentUser
        every { chatRepository.generateNewMessageId(any()) } returns "message-id"
        coEvery { chatRepository.sendMessage(any(), any(), any(), any()) } returns Unit

        val result = chatService.sendMessage("receiver-id", "Hello")

        assertEquals("sender-id", result.senderId)
        assertEquals("receiver-id", result.receiverId)
        assertEquals("Hello", result.text)
        assertTrue(result.timestamp > 0)
    }

    @Test
    fun `sendMessage throws exception when user is not logged in`() = runTest {
        coEvery { authRepository.getCurrentUser() } returns null

        try {
            chatService.sendMessage("receiver-id", "Hello")
            fail("Should have thrown UserNotLoggedInException")
        } catch (e: UserNotLoggedInException) {
            assertEquals("User not logged in", e.message)
        }
    }

    private fun createTestUser(id: String): User {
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
            lat = 43.65,
            lng = -79.38
        )
    }
}


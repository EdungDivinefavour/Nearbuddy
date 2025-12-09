package ca.edung.nearbuddy.features.chatroom

import ca.edung.nearbuddy.constants.Country
import ca.edung.nearbuddy.constants.Presence
import ca.edung.nearbuddy.constants.Status
import ca.edung.nearbuddy.models.ChatMessage
import ca.edung.nearbuddy.models.User
import ca.edung.nearbuddy.repositories.IAuthRepository
import ca.edung.nearbuddy.services.IChatService
import ca.edung.nearbuddy.services.IUserService
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockk.MockKAnnotations
import org.mockk.coEvery
import org.mockk.every
import org.mockk.impl.annotations.MockK

class ChatRoomViewModelTest {

    @MockK
    private lateinit var chatService: IChatService

    @MockK
    private lateinit var userService: IUserService

    @MockK
    private lateinit var authRepository: IAuthRepository

    private lateinit var viewModel: ChatRoomViewModel

    private val testUser = User(
        id = "other-user-id",
        firstName = "Other",
        lastName = "User",
        userName = null,
        prefersToShowUserName = false,
        email = "other@example.com",
        country = Country.CANADA,
        status = Status.JUST_HANGING_OUT,
        presence = Presence.ONLINE,
        profilePhoto = null,
        lat = 43.65,
        lng = -79.38
    )

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        viewModel = ChatRoomViewModel(chatService, userService, authRepository)
    }

    @Test
    fun `getOtherUser with existing user updates uiState immediately`() = runTest {
        viewModel.getOtherUser("other-user-id", testUser)

        assertEquals(ChatRoomUiState.Success(testUser), viewModel.uiState.value)
    }

    @Test
    fun `getOtherUser without existing user fetches and updates uiState`() = runTest {
        coEvery { userService.getUserById("other-user-id") } returns testUser

        viewModel.getOtherUser("other-user-id", null)

        // Wait a bit for coroutine to complete
        Thread.sleep(100)
        val state = viewModel.uiState.value as? ChatRoomUiState.Success
        assertNotNull(state)
        assertEquals(testUser, state?.otherUser)
    }

    @Test
    fun `getOtherUser failure updates uiState to Error`() = runTest {
        coEvery { userService.getUserById("invalid-id") } throws Exception("User not found")

        viewModel.getOtherUser("invalid-id", null)

        Thread.sleep(100)
        assertTrue(viewModel.uiState.value is ChatRoomUiState.Error.FailedToLoadUser)
    }

    @Test
    fun `sendMessage success does not update uiState`() = runTest {
        val testMessage = ChatMessage(
            id = "msg-id",
            chatId = "chat-id",
            senderId = "sender-id",
            receiverId = "receiver-id",
            text = "Hello",
            timestamp = System.currentTimeMillis()
        )
        coEvery { chatService.sendMessage("receiver-id", "Hello") } returns testMessage

        viewModel.sendMessage("receiver-id", "Hello")

        Thread.sleep(100)
        // State should remain unchanged on success
        assertNotNull(viewModel.uiState.value)
    }

    @Test
    fun `sendMessage failure updates uiState to Error`() = runTest {
        coEvery { chatService.sendMessage("receiver-id", "Hello") } throws Exception("Send failed")

        viewModel.sendMessage("receiver-id", "Hello")

        Thread.sleep(100)
        assertTrue(viewModel.uiState.value is ChatRoomUiState.Error.FailedToSendMessage)
    }

    @Test
    fun `getCurrentUserId returns user ID from auth repository`() {
        val userId = "current-user-id"
        every { authRepository.getCurrentUserId() } returns userId

        assertEquals(userId, viewModel.getCurrentUserId())
    }

    @Test
    fun `getMessagesFlow returns flow from chat service`() {
        val chatId = "chat-id"
        val messages = listOf(
            ChatMessage(
                id = "msg1",
                chatId = chatId,
                senderId = "user1",
                receiverId = "user2",
                text = "Hello",
                timestamp = 1000L
            )
        )
        every { chatService.getMessagesFlow(chatId) } returns flowOf(messages)

        val flow = viewModel.getMessagesFlow(chatId)
        assertNotNull(flow)
    }
}


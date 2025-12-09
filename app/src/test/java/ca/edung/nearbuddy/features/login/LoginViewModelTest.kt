package ca.edung.nearbuddy.features.login

import app.cash.turbine.test
import ca.edung.nearbuddy.constants.Country
import ca.edung.nearbuddy.constants.Presence
import ca.edung.nearbuddy.constants.Status
import ca.edung.nearbuddy.models.User
import ca.edung.nearbuddy.services.IUserService
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockk.MockKAnnotations
import org.mockk.coEvery
import org.mockk.impl.annotations.MockK

class LoginViewModelTest {

    @MockK
    private lateinit var userService: IUserService

    private lateinit var viewModel: LoginViewModel

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        viewModel = LoginViewModel(userService)
    }

    @Test
    fun `login success updates uiState to Success`() = runTest {
        val testUser = User(
            id = "test-id",
            firstName = "Test",
            lastName = "User",
            userName = null,
            prefersToShowUserName = false,
            email = "test@example.com",
            country = Country.CANADA,
            status = Status.JUST_HANGING_OUT,
            presence = Presence.ONLINE,
            profilePhoto = null,
            lat = 0.0,
            lng = 0.0
        )

        coEvery { userService.login("test@example.com", "password123") } returns testUser

        viewModel.uiState.test {
            assertEquals(LoginUiState.Idle, awaitItem())
            
            viewModel.login("test@example.com", "password123")
            
            assertEquals(LoginUiState.Loading, awaitItem())
            val successState = awaitItem() as? LoginUiState.Success
            assertNotNull(successState)
            assertEquals(testUser, successState?.user)
        }
    }

    @Test
    fun `login failure updates uiState to Error`() = runTest {
        val errorMessage = "Invalid credentials"
        coEvery { userService.login("test@example.com", "wrong") } throws Exception(errorMessage)

        viewModel.uiState.test {
            assertEquals(LoginUiState.Idle, awaitItem())
            
            viewModel.login("test@example.com", "wrong")
            
            assertEquals(LoginUiState.Loading, awaitItem())
            val errorState = awaitItem() as? LoginUiState.Error.LoginFailed
            assertNotNull(errorState)
            assertEquals(errorMessage, errorState?.message)
        }
    }
}


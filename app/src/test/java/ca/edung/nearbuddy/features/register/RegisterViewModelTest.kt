package ca.edung.nearbuddy.features.register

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

class RegisterViewModelTest {

    @MockK
    private lateinit var userService: IUserService

    private lateinit var viewModel: RegisterViewModel

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        viewModel = RegisterViewModel(userService)
    }

    @Test
    fun `register success updates uiState to Success`() = runTest {
        val testUser = User(
            id = "new-user-id",
            firstName = "John",
            lastName = "Doe",
            userName = null,
            prefersToShowUserName = false,
            email = "john@example.com",
            country = Country.CANADA,
            status = Status.JUST_HANGING_OUT,
            presence = Presence.ONLINE,
            profilePhoto = null,
            lat = 43.65,
            lng = -79.38
        )

        coEvery {
            userService.register("John", "Doe", "john@example.com", "password123", 43.65, -79.38)
        } returns testUser

        viewModel.uiState.test {
            assertEquals(RegisterUiState.Idle, awaitItem())
            
            viewModel.register("John", "Doe", "john@example.com", "password123", 43.65, -79.38)
            
            assertEquals(RegisterUiState.Loading, awaitItem())
            val successState = awaitItem() as? RegisterUiState.Success
            assertNotNull(successState)
            assertEquals(testUser, successState?.user)
        }
    }

    @Test
    fun `register failure updates uiState to Error`() = runTest {
        val errorMessage = "Email already in use"
        coEvery {
            userService.register("John", "Doe", "existing@example.com", "password123", 0.0, 0.0)
        } throws Exception(errorMessage)

        viewModel.uiState.test {
            assertEquals(RegisterUiState.Idle, awaitItem())
            
            viewModel.register("John", "Doe", "existing@example.com", "password123", 0.0, 0.0)
            
            assertEquals(RegisterUiState.Loading, awaitItem())
            val errorState = awaitItem() as? RegisterUiState.Error.RegistrationFailed
            assertNotNull(errorState)
            assertEquals(errorMessage, errorState?.message)
        }
    }
}


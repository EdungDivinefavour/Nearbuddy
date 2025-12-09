package ca.edung.nearbuddy.features.home.profile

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

class ProfileViewModelTest {

    @MockK
    private lateinit var userService: IUserService

    private lateinit var viewModel: ProfileViewModel

    private val testUser = User(
        id = "user-id",
        firstName = "Test",
        lastName = "User",
        userName = "testuser",
        prefersToShowUserName = true,
        email = "test@example.com",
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
    }

    @Test
    fun `loadUserProfile success updates uiState to Success`() = runTest {
        coEvery { userService.getCurrentUser() } returns testUser
        viewModel = ProfileViewModel(userService)

        viewModel.uiState.test {
            assertEquals(ProfileUiState.Loading, awaitItem())
            val successState = awaitItem() as? ProfileUiState.Success
            assertNotNull(successState)
            assertEquals(testUser, successState?.user)
        }
    }

    @Test
    fun `loadUserProfile failure when user is null updates uiState to FailedToLoad`() = runTest {
        coEvery { userService.getCurrentUser() } returns null
        viewModel = ProfileViewModel(userService)

        viewModel.uiState.test {
            assertEquals(ProfileUiState.Loading, awaitItem())
            assertTrue(awaitItem() is ProfileUiState.Error.FailedToLoad)
        }
    }

    @Test
    fun `updateProfile success updates uiState to Success`() = runTest {
        coEvery { userService.getCurrentUser() } returns testUser
        val updatedUser = testUser.copy(firstName = "Updated")
        coEvery { userService.updateProfile(updatedUser) } returns updatedUser
        
        viewModel = ProfileViewModel(userService)
        // Wait for initial load to complete
        viewModel.uiState.test {
            awaitItem() // Loading
            awaitItem() // Initial Success
        }

        viewModel.updateProfile(updatedUser)

        viewModel.uiState.test {
            assertEquals(ProfileUiState.Saving, awaitItem())
            val successState = awaitItem() as? ProfileUiState.Success
            assertNotNull(successState)
            assertEquals("Updated", successState?.user?.firstName)
        }
    }

    @Test
    fun `updateProfile failure updates uiState to Error`() = runTest {
        coEvery { userService.getCurrentUser() } returns testUser
        val errorMessage = "Update failed"
        coEvery { userService.updateProfile(any()) } throws Exception(errorMessage)
        
        viewModel = ProfileViewModel(userService)
        // Wait for initial load to complete
        viewModel.uiState.test {
            awaitItem() // Loading
            awaitItem() // Initial Success
        }

        viewModel.updateProfile(testUser)

        viewModel.uiState.test {
            assertEquals(ProfileUiState.Saving, awaitItem())
            val errorState = awaitItem() as? ProfileUiState.Error.FailedToUpdate
            assertNotNull(errorState)
            assertEquals(errorMessage, errorState?.message)
        }
    }
}


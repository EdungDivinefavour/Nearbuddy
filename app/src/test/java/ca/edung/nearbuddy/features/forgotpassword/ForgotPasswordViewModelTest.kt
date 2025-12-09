package ca.edung.nearbuddy.features.forgotpassword

import app.cash.turbine.test
import ca.edung.nearbuddy.services.IUserService
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockk.MockKAnnotations
import org.mockk.coEvery
import org.mockk.impl.annotations.MockK

class ForgotPasswordViewModelTest {

    @MockK
    private lateinit var userService: IUserService

    private lateinit var viewModel: ForgotPasswordViewModel

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        viewModel = ForgotPasswordViewModel(userService)
    }

    @Test
    fun `sendPasswordResetEmail success updates uiState to Success`() = runTest {
        coEvery { userService.sendPasswordResetEmail("test@example.com") } returns Unit

        viewModel.uiState.test {
            assertEquals(ForgotPasswordUiState.Idle, awaitItem())
            
            viewModel.sendPasswordResetEmail("test@example.com")
            
            assertEquals(ForgotPasswordUiState.Loading, awaitItem())
            assertTrue(awaitItem() is ForgotPasswordUiState.Success)
        }
    }

    @Test
    fun `sendPasswordResetEmail failure updates uiState to Error`() = runTest {
        val errorMessage = "User not found"
        coEvery { userService.sendPasswordResetEmail("invalid@example.com") } throws Exception(errorMessage)

        viewModel.uiState.test {
            assertEquals(ForgotPasswordUiState.Idle, awaitItem())
            
            viewModel.sendPasswordResetEmail("invalid@example.com")
            
            assertEquals(ForgotPasswordUiState.Loading, awaitItem())
            val errorState = awaitItem() as? ForgotPasswordUiState.Error.SendFailed
            assertNotNull(errorState)
            assertEquals(errorMessage, errorState?.message)
        }
    }
}


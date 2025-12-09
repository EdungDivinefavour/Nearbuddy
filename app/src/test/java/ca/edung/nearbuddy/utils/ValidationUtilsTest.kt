package ca.edung.nearbuddy.utils

import android.content.Context
import ca.edung.nearbuddy.R
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ValidationUtilsTest {

    private lateinit var mockContext: Context

    @Before
    fun setup() {
        mockContext = mockk(relaxed = true)
        every { mockContext.getString(any()) } returns "Test error message"
    }

    @Test
    fun `isValidEmail validates email format correctly`() {
        assertTrue(ValidationUtils.isValidEmail("test@example.com"))
        assertFalse(ValidationUtils.isValidEmail("invalid"))
        assertFalse(ValidationUtils.isValidEmail("test@"))
        assertFalse(ValidationUtils.isValidEmail(""))
    }

    @Test
    fun `isValidPassword enforces minimum length of 8 characters`() {
        assertTrue(ValidationUtils.isValidPassword("password"))
        assertFalse(ValidationUtils.isValidPassword("short"))
        assertFalse(ValidationUtils.isValidPassword("1234567"))
    }

    @Test
    fun `isValidName validates name format and length`() {
        assertTrue(ValidationUtils.isValidName("John"))
        assertTrue(ValidationUtils.isValidName("  John  "))
        assertFalse(ValidationUtils.isValidName(""))
        assertFalse(ValidationUtils.isValidName("   "))
        assertFalse(ValidationUtils.isValidName("a".repeat(51)))
    }

    @Test
    fun `validateRegistrationInputs validates all fields`() {
        every { mockContext.getString(any()) } returns "Error message"

        val validResult = ValidationUtils.validateRegistrationInputs(
            mockContext, "John", "Doe", "john@example.com", "password123"
        )
        assertTrue(validResult is ValidationUtils.ValidationResult.Success)

        every { mockContext.getString(R.string.validation_first_name_required) } returns "First name required"
        val invalidResult = ValidationUtils.validateRegistrationInputs(
            mockContext, "", "Doe", "john@example.com", "password123"
        )
        assertTrue(invalidResult is ValidationUtils.ValidationResult.Error)
    }

    @Test
    fun `validateLoginInputs validates email and password`() {
        every { mockContext.getString(any()) } returns "Error message"

        val validResult = ValidationUtils.validateLoginInputs(
            mockContext, "john@example.com", "password123"
        )
        assertTrue(validResult is ValidationUtils.ValidationResult.Success)

        every { mockContext.getString(R.string.validation_email_required) } returns "Email required"
        val invalidResult = ValidationUtils.validateLoginInputs(
            mockContext, "", "password123"
        )
        assertTrue(invalidResult is ValidationUtils.ValidationResult.Error)
    }
}


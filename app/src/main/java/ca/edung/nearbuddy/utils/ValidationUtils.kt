package ca.edung.nearbuddy.utils

import android.content.Context
import android.util.Patterns
import ca.edung.nearbuddy.R

object ValidationUtils {
    
    fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
    
    fun isValidPassword(password: String): Boolean {
        // At least 8 characters
        return password.length >= 8
    }
    
    fun isValidName(name: String): Boolean {
        // Non-empty, no leading/trailing spaces, reasonable length
        return name.trim().isNotEmpty() && name.trim().length <= 50
    }
    
    fun validateRegistrationInputs(
        context: Context?,
        firstName: String,
        lastName: String,
        email: String,
        password: String
    ): ValidationResult {
        return when {
            !isValidName(firstName) -> ValidationResult.Error(
                context?.getString(R.string.validation_first_name_required) ?: "First name is required and must be valid"
            )
            !isValidName(lastName) -> ValidationResult.Error(
                context?.getString(R.string.validation_last_name_required) ?: "Last name is required and must be valid"
            )
            !isValidEmail(email) -> ValidationResult.Error(
                context?.getString(R.string.validation_email_invalid) ?: "Please enter a valid email address"
            )
            !isValidPassword(password) -> ValidationResult.Error(
                context?.getString(R.string.validation_password_min_length) ?: "Password must be at least 8 characters"
            )
            else -> ValidationResult.Success
        }
    }
    
    fun validateRegistrationInputs(
        firstName: String,
        lastName: String,
        email: String,
        password: String
    ): ValidationResult {
        return validateRegistrationInputs(null, firstName, lastName, email, password)
    }
    
    fun validateLoginInputs(
        context: Context?,
        email: String,
        password: String
    ): ValidationResult {
        return when {
            email.isBlank() -> ValidationResult.Error(
                context?.getString(R.string.validation_email_required) ?: "Email is required"
            )
            !isValidEmail(email) -> ValidationResult.Error(
                context?.getString(R.string.validation_email_invalid) ?: "Please enter a valid email address"
            )
            password.isBlank() -> ValidationResult.Error(
                context?.getString(R.string.validation_password_required) ?: "Password is required"
            )
            else -> ValidationResult.Success
        }
    }
    
    fun validateLoginInputs(
        email: String,
        password: String
    ): ValidationResult {
        return validateLoginInputs(null, email, password)
    }
    
    sealed class ValidationResult {
        object Success : ValidationResult()
        data class Error(val message: String) : ValidationResult()
    }
}


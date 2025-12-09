package ca.edung.nearbuddy.utils

import com.google.firebase.auth.FirebaseAuthException

object FirebaseErrorMapper {
    
    fun getRegistrationErrorMessage(errorCode: String, defaultMessage: String? = null): String {
        return when (errorCode) {
            "ERROR_INVALID_EMAIL" -> "Invalid email address"
            "ERROR_WEAK_PASSWORD" -> "Password is too weak"
            "ERROR_EMAIL_ALREADY_IN_USE" -> "An account already exists with this email"
            else -> defaultMessage ?: "Registration failed"
        }
    }
    
    fun getLoginErrorMessage(errorCode: String, defaultMessage: String? = null): String {
        return when (errorCode) {
            "ERROR_INVALID_EMAIL" -> "Invalid email address"
            "ERROR_WRONG_PASSWORD" -> "Incorrect password"
            "ERROR_USER_NOT_FOUND" -> "No account found with this email"
            "ERROR_USER_DISABLED" -> "This account has been disabled"
            else -> defaultMessage ?: "Login failed"
        }
    }
    
    fun getPasswordResetErrorMessage(errorCode: String, defaultMessage: String? = null): String {
        return when (errorCode) {
            "ERROR_INVALID_EMAIL" -> "Invalid email address"
            "ERROR_USER_NOT_FOUND" -> "No account found with this email"
            else -> defaultMessage ?: "Failed to send password reset email"
        }
    }
    
    fun FirebaseAuthException.toRegistrationMessage(): String {
        return getRegistrationErrorMessage(errorCode, message)
    }
    
    fun FirebaseAuthException.toLoginMessage(): String {
        return getLoginErrorMessage(errorCode, message)
    }
    
    fun FirebaseAuthException.toPasswordResetMessage(): String {
        return getPasswordResetErrorMessage(errorCode, message)
    }
}


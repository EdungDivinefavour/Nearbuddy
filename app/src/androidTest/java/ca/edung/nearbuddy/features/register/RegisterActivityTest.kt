package ca.edung.nearbuddy.features.register

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.edung.nearbuddy.R
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RegisterActivityTest {

    @Test
    fun `register screen displays all input fields`() {
        ActivityScenario.launch(RegisterActivity::class.java).use {
            onView(withId(R.id.firstNameInputField))
                .check(matches(isDisplayed()))
            
            onView(withId(R.id.lastNameInputField))
                .check(matches(isDisplayed()))
            
            onView(withId(R.id.emailInputField))
                .check(matches(isDisplayed()))
            
            onView(withId(R.id.passwordInputField))
                .check(matches(isDisplayed()))
            
            onView(withId(R.id.registerButton))
                .check(matches(isDisplayed()))
                .check(matches(withText(R.string.register)))
        }
    }

    @Test
    fun `clicking already have account navigates to login screen`() {
        ActivityScenario.launch(RegisterActivity::class.java).use {
            onView(withId(R.id.registerLoginRedirectTV))
                .perform(click())
            
            // Verify LoginActivity is displayed
            onView(withText(R.string.login))
                .check(matches(isDisplayed()))
        }
    }
}


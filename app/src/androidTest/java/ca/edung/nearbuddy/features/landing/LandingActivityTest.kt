package ca.edung.nearbuddy.features.landing

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.edung.nearbuddy.R
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LandingActivityTest {

    @Test
    fun `landing screen displays app name and get started button`() {
        ActivityScenario.launch(LandingActivity::class.java).use {
            onView(withText(R.string.app_name))
                .check(matches(isDisplayed()))
            
            onView(withId(R.id.getStartedBtn))
                .check(matches(isDisplayed()))
                .check(matches(withText(R.string.get_started)))
        }
    }

    @Test
    fun `clicking get started navigates to register screen`() {
        ActivityScenario.launch(LandingActivity::class.java).use {
            onView(withId(R.id.getStartedBtn))
                .perform(click())
            
            // Verify RegisterActivity is displayed
            onView(withText(R.string.register))
                .check(matches(isDisplayed()))
        }
    }

    @Test
    fun `clicking already have account navigates to login screen`() {
        ActivityScenario.launch(LandingActivity::class.java).use {
            onView(withId(R.id.haveAnAccountTv))
                .perform(click())
            
            // Verify LoginActivity is displayed
            onView(withText(R.string.login))
                .check(matches(isDisplayed()))
        }
    }
}


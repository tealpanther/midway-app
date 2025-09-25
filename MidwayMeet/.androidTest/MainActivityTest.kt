package com.example.midwaymeet

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso
import androidx.test.espresso.action.ViewActions
import androidx.test.espresso.matcher.ViewMatchers
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {
    
    @Test
    fun testAppLaunch() {
        ActivityScenario.launch(MainActivity::class.java)
        
        // Verify UI elements are present
        Espresso.onView(ViewMatchers.withId(R.id.btnSetTarget))
            .perform(ViewActions.click())
    }
}
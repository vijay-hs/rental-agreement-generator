package com.example.rentalagreementgenerator.ui.main

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** UI tests for Rental Agreement MainScreen */
class MainScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun setup() {
        composeTestRule.setContent {
            MainScreen()
        }
    }

    @Test
    fun titleAndPartiesSection_exists() {
        composeTestRule.onNodeWithText("Rental Agreement Maker").assertIsDisplayed()
        composeTestRule.onNodeWithText("Parties Information").assertIsDisplayed()
    }
}

package com.photoorganizer.ui.screens.camera

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.util.concurrent.atomic.AtomicReference
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlaceTagRecommendationTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun manualPlaceTagCanBeAddedWhenNoLandmarkIsFound() {
        val addedTag = AtomicReference<String>()

        composeRule.setContent {
            MaterialTheme {
                PlaceTagRecommendation(
                    suggestion = null,
                    onAddTag = { addedTag.set(it) },
                    onDismissSuggestion = {}
                )
            }
        }

        composeRule.onNodeWithText("No nearby landmark found").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Add place tag").performClick()
        composeRule.onNodeWithText("Place name").performTextInput("Bratislava Castle")
        composeRule.onNodeWithText("Add").performClick()

        assertEquals("Bratislava Castle", addedTag.get())
    }
}

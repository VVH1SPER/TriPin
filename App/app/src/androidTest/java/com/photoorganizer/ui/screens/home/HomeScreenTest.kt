package com.photoorganizer.ui.screens.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.photoorganizer.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun createFolderOpenItAndReturnToParent() {
        val folderName = "UI-${System.currentTimeMillis()}"

        composeRule.onNodeWithContentDescription("Add").performClick()
        composeRule.onNodeWithText("Create folder").performClick()
        composeRule.onNodeWithText("Folder name").performTextInput(folderName)
        composeRule.onNodeWithText("Create").performClick()

        composeRule.onNodeWithText(folderName).assertIsDisplayed()
        composeRule.onNodeWithText(folderName).performClick()
        composeRule.onNodeWithText("Folders / $folderName").assertIsDisplayed()

        composeRule.onNodeWithText("Back").performClick()
        composeRule.onNodeWithText("Folders").assertIsDisplayed()
    }
}

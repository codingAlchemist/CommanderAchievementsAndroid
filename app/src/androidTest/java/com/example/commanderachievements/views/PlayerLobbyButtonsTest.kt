package com.example.commanderachievements.views

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PlayerLobbyButtonsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun startViewButtonsInvokeTheirCallbacks() {
        var startClicks = 0
        var replaceClicks = 0

        composeRule.setContent {
            StartView(
                click = { startClicks++ },
                onReplaceSavedAchievementsClick = { replaceClicks++ }
            )
        }

        composeRule.onNodeWithText("Start Game").performClick()
        composeRule.onNodeWithText("Replace Saved Achievements").performClick()

        assertEquals(1, startClicks)
        assertEquals(1, replaceClicks)
    }
}

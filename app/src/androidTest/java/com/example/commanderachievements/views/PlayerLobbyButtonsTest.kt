package com.example.commanderachievements.views

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.commanderachievements.models.Player
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlayerLobbyButtonsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun hostAndJoinButtonsInvokeTheirOwnCallbacks() {
        var hostClicks = 0
        var joinClicks = 0
        composeRule.setContent {
            PlayerProfileContent(
                player = Player(playerName = "Player"),
                onHostGameClick = { hostClicks++ },
                onJoinGameClick = { joinClicks++ }
            )
        }
        composeRule.onNodeWithText("Host Game").performScrollTo().performClick()
        composeRule.onNodeWithText("Join Game").performScrollTo().performClick()
        assertEquals(1, hostClicks)
        assertEquals(1, joinClicks)
    }
}

package com.example.commanderachievements.viewmodels

import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LobbyProtocolTest {
    @Test
    fun rosterRoundTripsNamesWithNonAsciiCharacters() {
        val players = listOf("Host", "Player \"Two\"", "José")
        assertEquals(players, LobbyProtocol.decodeRoster(LobbyProtocol.encodeRoster(players)))
    }

    @Test
    fun rejectsInvalidNames() {
        assertFalse(LobbyProtocol.validName(""))
        assertFalse(LobbyProtocol.validName("  "))
        assertFalse(LobbyProtocol.validName("a".repeat(41)))
        assertFalse(LobbyProtocol.validName("one\ntwo"))
        assertTrue(LobbyProtocol.validName("a".repeat(40)))
    }

    @Test
    fun rejectsMalformedOrInvalidRosters() {
        val invalid = listOf(
            "not json",
            "[]",
            "[\"\"]",
            LobbyProtocol.encodeRoster(List(17) { "Player" })
        )
        invalid.forEach { message ->
            try {
                LobbyProtocol.decodeRoster(message)
                throw AssertionError("Invalid roster was accepted: $message")
            } catch (_: IOException) {
            }
        }
    }
}

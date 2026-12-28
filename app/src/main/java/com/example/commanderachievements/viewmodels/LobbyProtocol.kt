package com.example.commanderachievements.viewmodels

import java.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

internal object LobbyProtocol {
    const val maxPlayers = 16

    fun validName(name: String): Boolean =
        name.isNotBlank() && name.length <= 40 && name.none { it.isISOControl() }

    fun encodeRoster(players: List<String>): String = Json.encodeToString(players)

    fun decodeRoster(message: String): List<String> {
        val players = try {
            Json.decodeFromString<List<String>>(message)
        } catch (e: SerializationException) {
            throw IOException("The host sent an invalid player list.", e)
        } catch (e: IllegalArgumentException) {
            throw IOException("The host sent an invalid player list.", e)
        }
        if (players.size !in 1..maxPlayers || players.any { !validName(it) }) {
            throw IOException("The host sent an invalid player list.")
        }
        return players
    }
}

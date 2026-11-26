package com.example.baismcw3

import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class Character(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val gender: String,
    val origin: String,
    val location: String,
    val episodeCount: Int
)

/** Minimalny klient REST, bez dodatkowej biblioteki sieciowej. */
class RickAndMortyApi {
    suspend fun getAllCharacters(): List<Character> = withContext(Dispatchers.IO) {
        val characters = mutableListOf<Character>()
        var page = 1
        do {
            if (page > 1) delay(1_000)
            ensureActive()
            val response = request("https://rickandmortyapi.com/api/character?page=$page")
            val results = response.getJSONArray("results")
            for (index in 0 until results.length()) {
                characters += parseCharacter(results.getJSONObject(index))
            }
            page++
        } while (!response.getJSONObject("info").isNull("next"))
        characters
    }

    suspend fun getCharacter(id: Int): Character = withContext(Dispatchers.IO) {
        require(id > 0) { "ID musi być liczbą większą od zera." }
        parseCharacter(request("https://rickandmortyapi.com/api/character/$id"))
    }

    private fun request(url: String): JSONObject {
        val connection = URL(url).openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 15_000
            connection.readTimeout = 15_000
            connection.setRequestProperty("Accept", "application/json")
            when (val code = connection.responseCode) {
                200 -> connection.inputStream.bufferedReader().use { JSONObject(it.readText()) }
                429 -> throw IOException("Przekroczono limit zapytań API. Odczekaj chwilę i spróbuj ponownie.")
                404 -> throw IOException("Nie znaleziono postaci o podanym ID.")
                else -> throw IOException("Błąd serwera (HTTP $code). Spróbuj ponownie.")
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun parseCharacter(json: JSONObject) = Character(
        id = json.getInt("id"),
        name = json.getString("name"),
        status = json.getString("status"),
        species = json.getString("species"),
        gender = json.getString("gender"),
        origin = json.getJSONObject("origin").getString("name"),
        location = json.getJSONObject("location").getString("name"),
        episodeCount = json.getJSONArray("episode").length()
    )
}

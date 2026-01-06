package com.example.badsuggestions

import android.content.Context
import androidx.compose.material3.SuggestionChip
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class ReadSuggestions(private val context: Context) {
    @Serializable
    data class Suggestion(
        val title: String,
        val suggestion: String,
    )

    var suggestions = mutableListOf<Suggestion>()

    init {
        suggestions = mutableListOf(
            Suggestion("Android System", "Walk into the kitchen and open the fridge. Don't take anything. Just look."),
            Suggestion("Whatsapp", "Text your mom 'The eagle has landed' and don't reply for an hour."),
            Suggestion("100","Quick! Name three types of cheese before this notification disappears!"),
            Suggestion("Youtube Kids", "You’ve been productive for 12 minutes. Consider staring at a wall for 5.")
        )
    }

    suspend fun readSuggestions(): MutableList<Suggestion>{
        return try {
            val content = context.assets.open("data.json").bufferedReader().use { it.readText() }

            Json.decodeFromString<MutableList<Suggestion>>(content)
        } catch (ioException: Exception) {
            suggestions
        }
    }
}
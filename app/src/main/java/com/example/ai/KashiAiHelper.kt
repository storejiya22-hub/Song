package com.example.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class OriginalSongResult(
    val title: String,
    val styles: String,
    val lyrics: String
)

class KashiAiHelper {
    private val songSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Catchy and poetic song title in Bengali or English"),
            "styles" to Schema.string(description = "Musical style, instruments, tempo, and mood e.g. Bengali romantic pop, warm synth, 90s melody"),
            "lyrics" to Schema.string(description = "Complete song lyrics with [Verse], [Chorus], and [Bridge] sections in Bengali or English")
        )
    )

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = songSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    suspend fun generateOriginalSong(promptTopic: String, userMood: String): OriginalSongResult = withContext(Dispatchers.IO) {
        try {
            val prompt = "Create an original hit song based on theme/topic '$promptTopic' and requested mood/style '$userMood'. Return JSON with title, styles, and full lyrics."
            val response = model.generateContent(prompt)
            val jsonText = response.text ?: throw Exception("Empty response")
            val json = JSONObject(jsonText)
            OriginalSongResult(
                title = json.optString("title", promptTopic.ifBlank { "Original AI Song" }),
                styles = json.optString("styles", userMood.ifBlank { "Bengali romantic pop, synth" }),
                lyrics = json.optString("lyrics", "[Verse]\nঅরিজিনাল গান...\n\n[Chorus]\nস্বপ্ন ছোঁয়া গান...")
            )
        } catch (e: Exception) {
            Log.e("KashiAiHelper", "Original AI Song generation failed", e)
            OriginalSongResult(
                title = promptTopic.ifBlank { "আমার স্বপ্ন" },
                styles = userMood.ifBlank { "Bengali acoustic, melodic" },
                lyrics = "[Verse]\nচোখের আলোয় দেখলাম তোমায়...\n\n[Chorus]\nতুমি আমার চিরদিনের গান..."
            )
        }
    }

    suspend fun generateLyrics(topic: String, mood: String): String = withContext(Dispatchers.IO) {
        val res = generateOriginalSong(topic, mood)
        res.lyrics
    }
}

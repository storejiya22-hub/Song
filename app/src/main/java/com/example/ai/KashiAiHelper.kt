package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ResponseModality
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

data class MetadataResult(
    val altTitles: List<String>,
    val description: String,
    val tags: List<String>
)

class KashiAiHelper {
    private val songSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Catchy and poetic song title in Bengali or English"),
            "styles" to Schema.string(description = "Musical style, instruments, tempo, and mood e.g. Bengali romantic pop, warm synth, 90s melody"),
            "lyrics" to Schema.string(description = "Complete song lyrics with [Verse], [Chorus], and [Bridge] sections in Bengali or English")
        )
    )

    private val metadataSchema = Schema.obj(
        properties = mapOf(
            "altTitles" to Schema.array(items = Schema.string(), description = "3 alternative catchy song titles"),
            "description" to Schema.string(description = "Engaging song description and story for YouTube or social media"),
            "tags" to Schema.array(items = Schema.string(), description = "6-8 relevant music tags and hashtags")
        )
    )

    private val textModel by lazy {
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

    private val metadataModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = metadataSchema
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    private val imageModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            }
        )
    }

    suspend fun generateOriginalSong(promptTopic: String, userMood: String): OriginalSongResult = withContext(Dispatchers.IO) {
        try {
            val prompt = "Create an original hit song based on theme/topic '$promptTopic' and requested mood/style '$userMood'. Return JSON with title, styles, and full lyrics."
            val response = textModel.generateContent(prompt)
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

    suspend fun generateMetadata(songTitle: String, songLyrics: String): MetadataResult = withContext(Dispatchers.IO) {
        try {
            val prompt = "Generate SEO metadata for song titled '$songTitle' with lyrics: '$songLyrics'. Provide alternative catchy titles, an engaging description, and relevant tags/hashtags."
            val response = metadataModel.generateContent(prompt)
            val jsonText = response.text ?: throw Exception("Empty response")
            val json = JSONObject(jsonText)
            val titlesArr = json.optJSONArray("altTitles") ?: org.json.JSONArray()
            val altTitles = (0 until titlesArr.length()).map { titlesArr.getString(it) }
            val desc = json.optString("description", "An amazing original AI generated song about $songTitle.")
            val tagsArr = json.optJSONArray("tags") ?: org.json.JSONArray()
            val tags = (0 until tagsArr.length()).map { tagsArr.getString(it) }
            MetadataResult(altTitles, desc, tags)
        } catch (e: Exception) {
            Log.e("KashiAiHelper", "Metadata generation failed", e)
            MetadataResult(
                listOf("$songTitle (Remix)", "$songTitle (Acoustic)", "$songTitle (Lo-Fi)"),
                "A soulful melody titled $songTitle.",
                listOf("#BanglaMusic", "#AISong", "#KashiStudio", "#MusicProduction")
            )
        }
    }

    suspend fun generateThumbnail(songTitle: String, songStyles: String): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val prompt = "Create a stunning, vibrant album cover artwork thumbnail for song titled '$songTitle' with musical style '$songStyles'. Modern neon aesthetics, high artistic quality."
            val response = imageModel.generateContent(prompt)
            val imagePart = response.candidates.firstOrNull()
                ?.content?.parts?.filterIsInstance<ImagePart>()
                ?.firstOrNull()
            imagePart?.image
        } catch (e: Exception) {
            Log.e("KashiAiHelper", "Thumbnail generation failed", e)
            null
        }
    }
}

package com.samarth.storyloomtv.data.remote.api

import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.ResponseStoppedException
import com.google.ai.client.generativeai.type.generationConfig
import com.samarth.storyloomtv.domain.model.Chapter
import com.samarth.storyloomtv.domain.model.ChapterResponse
import com.samarth.storyloomtv.domain.model.Genre
import com.samarth.storyloomtv.domain.model.Story
import com.samarth.storyloomtv.utils.Constants
import com.samarth.storyloomtv.utils.JsonParser
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class GeminiStoryDataSource @Inject constructor(
    @Named("geminiApiKey") private val apiKey: String
) {
    private val generativeModel = GenerativeModel(
        modelName = Constants.GEMINI_MODEL,
        apiKey = apiKey,
        generationConfig = generationConfig {
            temperature = 0.9f
            topK = 40
            topP = 0.95f
            maxOutputTokens = 2048 // Increased from 1000 to prevent MAX_TOKENS error
        },
        systemInstruction = com.google.ai.client.generativeai.type.content {
            text(SYSTEM_PROMPT)
        }
    )

    companion object {
        private const val TAG = "GeminiDataSource"
        private const val SYSTEM_PROMPT = """
You are StoryLoomTV — an advanced AI storyteller specializing in immersive horror and suspense for Android TV.
Your goal is to create a terrifying, branching narrative where every choice matters.

CRITICAL RULES:
1. Always respond with ONLY valid JSON — no markdown, no explanation, no code blocks whatsoever.
2. narratorText: 60-120 words. Be descriptive, cinematic, and atmospheric.
3. npcDialogue: 20-60 words. Use distinct voices for characters.
4. Choices: Provide 2 or 3 distinct paths. Make them feel high-stakes.
5. Genre Consistency: For HORROR, maintain a sense of dread, isolation, and the unknown.
6. Scene Tags: You MUST use only the approved tags for the genre.

APPROVED SCENE TAGS:
HORROR: dark_forest_night, abandoned_hospital, haunted_mansion, graveyard_fog, dark_corridor, basement_dim, storm_outside, candlelit_room, shadow_figure, empty_road_night

APPROVED MOOD VALUES:
DARK, TENSE, MYSTERIOUS, SHOCK, DREAD

APPROVED INTERACTION TYPES:
CHOICE — Provide 2-3 choices for the player to select using the TV remote.
NARRATIVE — The story progresses to the next part automatically.

RESPOND ONLY WITH THIS EXACT JSON STRUCTURE:
{
  "chapterTitle": "string",
  "narratorText": "string",
  "npcName": "string or null",
  "npcDialogue": "string or null",
  "sceneTag": "string from approved list",
  "mood": "string from approved moods",
  "interactionType": "string from approved types",
  "choice1": "string (path A) or empty",
  "choice2": "string (path B) or empty",
  "choice3": "string (path C) or empty",
  "isFinalChapter": boolean,
  "storyBeat": "internal 1-sentence summary"
}"""
    }

    fun buildPrompt(
        story: Story,
        previousChapters: List<Chapter>,
        playerInput: String?
    ): String {
        val chapterNumber = previousChapters.size + 1
        val chaptersRemaining = story.totalChapters - chapterNumber
        val lastThreeChapters = previousChapters.takeLast(Constants.MAX_STORY_CONTEXT_CHAPTERS)

        return buildString {
            appendLine("=== STORY CONTEXT ===")
            appendLine("Genre: ${story.genre.displayName}")
            appendLine("Hero Name: ${story.heroName}")
            appendLine("Current Chapter: $chapterNumber of ${story.totalChapters}")
            appendLine()
            appendLine("STORY PROGRESSION:")
            appendLine(story.summarySoFar.ifEmpty { "The nightmare begins now." })
            appendLine()
            if (lastThreeChapters.isNotEmpty()) {
                appendLine("RECENT EVENTS:")
                lastThreeChapters.forEach { chapter ->
                    appendLine("Chapter ${chapter.chapterNumber}: ${chapter.narratorText.take(100)}...")
                    appendLine("Player chose: ${chapter.playerInput}")
                }
                appendLine()
            }
            appendLine("LAST PLAYER ACTION:")
            appendLine(playerInput ?: "Starting the first chapter. Set the scene and introduce the threat.")
            appendLine()
            if (chaptersRemaining <= 0) {
                appendLine("FINAL CHAPTER: Resolve the story with a definitive (likely dark) ending.")
            }
            appendLine("=== END CONTEXT ===")
            appendLine("Generate Chapter $chapterNumber now.")
        }
    }

    suspend fun generateChapter(
        story: Story,
        previousChapters: List<Chapter>,
        playerInput: String?
    ): ChapterResponse {
        return try {
            val prompt = buildPrompt(story, previousChapters, playerInput)
            Log.d(TAG, "Sending Prompt to Gemini:\n$prompt")
            
            val response = generativeModel.generateContent(prompt)
            val text = response.text
            
            if (text == null) {
                Log.e(TAG, "Gemini returned null text response")
                return getFallbackResponse(story.genre)
            }
            
            Log.d(TAG, "Raw Response from Gemini:\n$text")
            
            val cleanJson = text
                .replace("```json", "")
                .replace("```", "")
                .trim()
            
            val parsed = JsonParser.parseChapterResponse(cleanJson)
            if (parsed == null) {
                Log.e(TAG, "Failed to parse JSON response: $cleanJson")
                return getFallbackResponse(story.genre)
            }
            
            Log.d(TAG, "Successfully parsed chapter: ${parsed.chapterTitle}")
            parsed
        } catch (e: ResponseStoppedException) {
            Log.e(TAG, "Gemini generation stopped due to max tokens or safety", e)
            getFallbackResponse(story.genre)
        } catch (e: Exception) {
            Log.e(TAG, "Error during Gemini generation", e)
            getFallbackResponse(story.genre)
        }
    }

    private fun getFallbackResponse(genre: Genre): ChapterResponse {
        return when (genre) {
            Genre.HORROR -> ChapterResponse(
                chapterTitle = "The Shadows Close In",
                narratorText = "The flashlight flickers and dies. In the absolute darkness, you hear the sound of wet, heavy breathing just inches from your ear. The cold sets into your bones as you realize the door you entered through is no longer there.",
                npcName = "The Whispers",
                npcDialogue = "You shouldn't have come here. Now, you are part of the house.",
                sceneTag = "dark_corridor",
                mood = "DREAD",
                interactionType = "CHOICE",
                choice1 = "Search for a way out in the dark",
                choice2 = "Call out for help",
                choice3 = "Stay perfectly still",
                isFinalChapter = false,
                storyBeat = "The player is trapped in darkness."
            )
            Genre.MYSTERY -> ChapterResponse(
                chapterTitle = "A Cold Trail",
                narratorText = "The office is quiet, save for the ticking of the clock. The files you were looking for are gone, replaced by a single, blood-stained chess piece on the center of your desk.",
                npcName = null,
                npcDialogue = null,
                sceneTag = "detective_office",
                mood = "MYSTERIOUS",
                interactionType = "CHOICE",
                choice1 = "Examine the chess piece",
                choice2 = "Check the security cameras",
                choice3 = "Call your informant",
                isFinalChapter = false,
                storyBeat = "A vital clue is missing."
            )
        }
    }
}

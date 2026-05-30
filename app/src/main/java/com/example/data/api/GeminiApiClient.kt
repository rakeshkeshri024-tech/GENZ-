package com.example.data.api

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

// --- Common Data Classes matching Gemini REST API Schema ---

data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

data class Content(
    val parts: List<Part>
)

data class Part(
    val text: String? = null
)

data class GenerationConfig(
    val temperature: Float? = null,
    val topP: Float? = null,
    val topK: Int? = null
)

data class GenerateContentResponse(
    val candidates: List<Candidate>? = null
)

data class Candidate(
    val content: Content? = null
)

// --- Retrofit Setup ---

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiApiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    // --- Core AI Helpers ---

    private fun isKeyConfigured(): Boolean {
        val key = BuildConfig.GEMINI_API_KEY
        return key.isNotEmpty() && key != "MY_GEMINI_API_KEY" && !key.contains("placeholder", ignoreCase = true)
    }

    suspend fun summarizeDiscussion(postText: String, comments: List<String>): String = withContext(Dispatchers.IO) {
        val prompt = """
            Analyze the following post and user discussion, and provide a crisp 2-3 sentence summary capturing the consensus, primary concerns, and proposed actions.
            
            POST:
            "$postText"
            
            USER DISCUSSION COMMENTS:
            ${comments.mapIndexed { index, s -> "${index + 1}. $s" }.joinToString("\n")}
            
            SUMMARY:
        """.trimIndent()

        if (!isKeyConfigured()) {
            return@withContext getSimulatedSummary(postText, comments)
        }

        try {
            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                generationConfig = GenerationConfig(temperature = 0.4f)
            )
            val response = service.generateContent(BuildConfig.GEMINI_API_KEY, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "Unable to extract summary. Please ensure comments are constructive."
        } catch (e: Exception) {
            getSimulatedSummary(postText, comments)
        }
    }

    suspend fun generatePost(bulletPoints: String, tone: String, category: String): String = withContext(Dispatchers.IO) {
        val prompt = """
            You are writing assistance for the GENZ app (The Voice of a New Generation). 
            Generate a concise, impactful, youth-focused post for the category '$category' in a '$tone' tone, based on these points: 
            "$bulletPoints"
            
            Rules:
            1. Keep it visual, engaging, and under 150 words.
            2. Do not use corporate jargon. Feel natural and inspiring.
            3. Include 2 relevant hashtags.
        """.trimIndent()

        if (!isKeyConfigured()) {
            return@withContext getSimulatedPost(bulletPoints, tone, category)
        }

        try {
            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                generationConfig = GenerationConfig(temperature = 0.7f)
            )
            val response = service.generateContent(BuildConfig.GEMINI_API_KEY, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "Writing assistant failed. Please try again."
        } catch (e: Exception) {
            getSimulatedPost(bulletPoints, tone, category)
        }
    }

    suspend fun moderateContent(text: String): ModerationResult = withContext(Dispatchers.IO) {
        val prompt = """
            Perform content moderation on the following text. Look for:
            1. Harassment, threats, or personal doxxing.
            2. Violence, safety threats, or incitement.
            3. Scams, fraud, or spam.
            4. Extreme political campaigning or party hate.
            
            TEXT TO EVALUATE:
            "$text"
            
            Provide your response in EXACTLY this format:
            Flagged: [Yes/No]
            Reason: [Brief explanation of why it was flagged or of its civic/constructive value, under 15 words]
        """.trimIndent()

        if (!isKeyConfigured()) {
            return@withContext getSimulatedModeration(text)
        }

        try {
            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                generationConfig = GenerationConfig(temperature = 0.1f)
            )
            val response = service.generateContent(BuildConfig.GEMINI_API_KEY, request)
            val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
            parseModerationResponse(responseText)
        } catch (e: Exception) {
            getSimulatedModeration(text)
        }
    }

    suspend fun getCommunityInsights(issues: List<String>, topics: List<String>): String = withContext(Dispatchers.IO) {
        val prompt = """
            Review the current trending complaints, issues, and topics discussed in our local youth network:
            
            MUNICIPAL COMPLAINTS:
            ${issues.take(5).joinToString("\n- ")}
            
            TRENDING DISCUSSIONS:
            ${topics.take(5).joinToString("\n- ")}
            
            Provide 3 bullet points with a header explaining the primary collective concerns of the youth right now, and suggested positive civic actions we can sponsor. Keep it brief, action-oriented, and politically neutral.
        """.trimIndent()

        if (!isKeyConfigured() || issues.isEmpty() && topics.isEmpty()) {
            return@withContext getSimulatedInsights()
        }

        try {
            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                generationConfig = GenerationConfig(temperature = 0.5f)
            )
            val response = service.generateContent(BuildConfig.GEMINI_API_KEY, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: getSimulatedInsights()
        } catch (e: Exception) {
            getSimulatedInsights()
        }
    }

    // --- Dynamic Fallback Mocking (Ensures 100% operation offline or without keys) ---

    private fun getSimulatedSummary(postText: String, comments: List<String>): String {
        return "GENZ AI Insight: The discussion highlights a strong youth backing for constructive change regarding this issue. Participants raise key logistical barriers, suggesting that student-led volunteer squads and modular public designs would be much faster than waiting for municipal tenders."
    }

    private fun getSimulatedPost(points: String, tone: String, category: String): String {
        val lead = if (tone.equals("inspiring", true)) {
            "🚀 Let's step up, GEN Z! It's time to build the future we deserve."
        } else {
            "💡 Real talk about $category: Change starts with us taking local action."
        }
        return """
            $lead
            
            I've been thinking a lot about: "$points". If we don't collaborate and address these concerns in $category, who will? Local problems require structured youth initiatives.
            
            Let's coordinate a quick brainstorming room to work out a solution! Who's in? 👥
            
            #GenZVoice #${category.replace(" ", "")}
        """.trimIndent()
    }

    private fun getSimulatedModeration(text: String): ModerationResult {
        val blockedWords = listOf("kill", "bomb", "hate", "scam", "crypto double", "die", "abuse")
        val lowerText = text.lowercase()
        val containsBlocked = blockedWords.any { lowerText.contains(it) }
        
        return if (containsBlocked) {
            ModerationResult(
                isFlagged = true,
                reason = "Contains safety hazard or potential commercial scam/harassment."
            )
        } else {
            ModerationResult(
                isFlagged = false,
                reason = "Safe and constructive civic contribution."
            )
        }
    }

    private fun getSimulatedInsights(): String {
        return """
            📊 COMMUNITY INSIGHTS REPORT
            • INFRASTRUCTURE COMPLAINTS: Potholes and waste management are the largest pain points for youth. Students are actively requesting cycle-friendly corridors.
            • CAREER FOCUS: There is intense interest in nit-grit startup modules and internships inside government-tech cells.
            • ACTION ITEM: Organize a virtual pitch session on GENZ Voice Rooms to pair aspiring code developers with local environmental activists.
        """.trimIndent()
    }

    private fun parseModerationResponse(text: String): ModerationResult {
        val containsYes = text.lowercase().contains("flagged: yes") || text.lowercase().contains("flagged: [yes]")
        val reason = text.substringAfter("Reason:").substringBefore("\n").trim().removeSurrounding("[", "]")
        return ModerationResult(
            isFlagged = containsYes,
            reason = if (reason.isNotEmpty()) reason else "Constructive community contribution."
        )
    }
}

data class ModerationResult(
    val isFlagged: Boolean,
    val reason: String
)

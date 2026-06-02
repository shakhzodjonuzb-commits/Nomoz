package com.example.data.gemini

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "generationConfig") val generationConfig: GeminiGenerationConfig? = null,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @Json(name = "parts") val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @Json(name = "text") val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    @Json(name = "temperature") val temperature: Float? = null,
    @Json(name = "maxOutputTokens") val maxOutputTokens: Int? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>?
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent?
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiApiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(GeminiApiService::class.java)
    }

    suspend fun askScholar(prompt: String, isLatin: Boolean): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return if (isLatin) {
                "Xatolik: Gemini API kaliti kiritilmagan. Iltimos, AI Studio Sozlamalarida ulashni amalga oshiring."
            } else {
                "Хатолик: Gemini API калити киритилмаган. Илтимос, AI Studio Созламаларида улашни амалга оширинг."
            }
        }

        val systemPrompt = """
            You are "Nomoz AI Scholar", an expert assistant explaining Islamic worship, prayers, rules of purification (Taharah/Ghusl/Tayammum), and salah practices in Uzbekistan. 
            The user wants answers strictly in Uzbek.
            Your answers must be in the requested script: ${if (isLatin) "Uzbek Latin (O'zbek o'zbekcha)" else "Uzbek Cyrillic (Ўзбек кириллча)"}.
            Format your answers concisely using bullet points and markdown. Be helpful, gentle, and adhere to traditional Hanafi school (Maslak) jurisprudence which is standard in Uzbekistan.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemPrompt))),
            generationConfig = GeminiGenerationConfig(temperature = 0.4f, maxOutputTokens = 1024)
        )

        return try {
            val response = service.generateContent(apiKey, request)
            val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            text ?: (if (isLatin) "Javob topilmadi." else "Жавоб топилмади.")
        } catch (e: Exception) {
            val errMessage = e.localizedMessage ?: "Unknown error"
            if (isLatin) "Aloqa xatosi: $errMessage" else "Алоқа хатоси: $errMessage"
        }
    }
}

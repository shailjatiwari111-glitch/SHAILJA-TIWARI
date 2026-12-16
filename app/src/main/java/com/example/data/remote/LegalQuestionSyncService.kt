package com.example.data.remote

import com.example.BuildConfig
import com.example.data.local.UrlSecurityValidator
import com.example.data.model.Difficulty
import com.example.data.model.LegalCategory
import com.example.data.model.LegalQuestion
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class RemoteQuestionManifest(
  val version: Int = 1,
  val updatedDate: String = "",
  val questions: List<RemoteQuestionDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class RemoteQuestionDto(
  val id: String = "",
  val category: String = "",
  val questionText: String = "",
  val options: List<String> = emptyList(),
  val correctAnswerIndex: Int = 0,
  val explanation: String = "",
  val legalSource: String = "",
  val difficulty: String = "MEDIUM",
  val hint: String = "",
  val verifiedDate: String = "2026-10-15"
)

interface LegalQuestionApi {
  @GET
  suspend fun fetchManifest(@Url url: String): RemoteQuestionManifest
}

class LegalQuestionSyncService {
  private val moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val client = OkHttpClient.Builder()
    .connectTimeout(10, TimeUnit.SECONDS)
    .readTimeout(15, TimeUnit.SECONDS)
    .build()

  private val api = Retrofit.Builder()
    .baseUrl("https://localhost/")
    .client(client)
    .addConverterFactory(MoshiConverterFactory.create(moshi))
    .build()
    .create(LegalQuestionApi::class.java)

  suspend fun fetchVerifiedUpdatesIfConfigured(): Result<List<LegalQuestion>> = withContext(Dispatchers.IO) {
    val endpoint = BuildConfig.LEGAL_BANK_MANIFEST_URL.trim()
    if (endpoint.isBlank()) {
      return@withContext Result.success(emptyList())
    }
    if (!UrlSecurityValidator.isValidHttpsUrl(endpoint)) {
      return@withContext Result.failure(IllegalArgumentException("Manifest URL must use HTTPS."))
    }
    try {
      val manifest = api.fetchManifest(endpoint)
      val parsed = manifest.questions.mapNotNull { dto ->
        val cat = runCatching { LegalCategory.valueOf(dto.category) }.getOrNull() ?: return@mapNotNull null
        if (dto.id.isBlank() || dto.questionText.isBlank() || dto.options.size < 2) return@mapNotNull null
        if (dto.correctAnswerIndex !in dto.options.indices) return@mapNotNull null
        LegalQuestion(
          id = dto.id.take(64),
          category = cat,
          questionText = dto.questionText.take(600),
          options = dto.options.map { it.take(240) },
          correctAnswerIndex = dto.correctAnswerIndex,
          explanation = dto.explanation.take(1000),
          legalSource = dto.legalSource.take(240),
          difficulty = runCatching { Difficulty.valueOf(dto.difficulty) }.getOrDefault(Difficulty.MEDIUM),
          hint = dto.hint.take(240),
          verifiedDate = dto.verifiedDate.ifBlank { manifest.updatedDate }.take(32)
        )
      }
      Result.success(parsed)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }
}

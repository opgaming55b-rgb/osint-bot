package com.jarvis.assistant.ai

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.jarvis.assistant.data.ApiKeyManager
import com.jarvis.assistant.data.MemoryManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class AIManager(
    private val context: Context,
    private val apiKeyManager: ApiKeyManager,
    private val memoryManager: MemoryManager
) {
    suspend fun processCommand(command: String, localResult: String?): String = withContext(Dispatchers.IO) {
        if (!localResult.isNullOrBlank()) return@withContext localResult
        if (!isInternetAvailable()) return@withContext "No internet connection."

        val apiKey = apiKeyManager.getApiKey().orEmpty()
        if (apiKey.isBlank()) return@withContext "API key not set."

        val prompt = "Previous command: ${memoryManager.getLastCommand()} | User command: $command"
        memoryManager.saveLastCommand(command)

        repeat(2) { attempt ->
            try {
                val response = createApi(apiKey).chat(
                    ChatRequest(messages = listOf(Message("user", prompt)))
                )
                val text = response.choices.firstOrNull()?.message?.content
                if (!text.isNullOrBlank()) return@withContext text
            } catch (_: Exception) {
                delay((attempt + 1) * 600L)
            }
        }
        "AI unavailable right now."
    }

    suspend fun testApi(): String = withContext(Dispatchers.IO) {
        val key = apiKeyManager.getApiKey().orEmpty()
        if (key.isBlank()) return@withContext "API key not set"
        return@withContext try {
            createApi(key).chat(ChatRequest(messages = listOf(Message("user", "say ok"))))
            "Connected"
        } catch (e: Exception) {
            "Connection failed: ${e.message}"
        }
    }

    private fun createApi(apiKey: String): OpenAiApi {
        val authInterceptor = Interceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
                .build()
            chain.proceed(request)
        }

        val client = OkHttpClient.Builder()
            .callTimeout(20, TimeUnit.SECONDS)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor(authInterceptor)
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
            .build()

        return Retrofit.Builder()
            .baseUrl("https://api.openai.com/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(OpenAiApi::class.java)
    }

    private fun isInternetAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}

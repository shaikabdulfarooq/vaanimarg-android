package com.example.vaanimarg.network

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.vaanimarg.BuildConfig
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import okhttp3.ConnectionPool
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

val Context.dataStore by preferencesDataStore(name = "vaanimarg_settings")

enum class BackendEnvironment(val baseUrl: String, val displayName: String) {
    AWS_EC2("https://16.178.142.31.sslip.io/api/", "Primary AWS EC2"),
    RENDER("https://vaanimarg-api-latest.onrender.com/api/", "Render Backup"),
    LOCAL_EMULATOR("http://10.0.2.2:8000/api/", "Local Emulator")
}

class ApiConfig(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.IO)

    private val keyBackendEnv = stringPreferencesKey("backend_environment")
    private val keyApiKey = stringPreferencesKey("backend_api_key")

    private val _activeEnvironment = MutableStateFlow(BackendEnvironment.AWS_EC2)
    val activeEnvironment: StateFlow<BackendEnvironment> = _activeEnvironment.asStateFlow()

    private val _activeApiKey = MutableStateFlow(BuildConfig.VAANIMARG_API_KEY)
    val activeApiKey: StateFlow<String> = _activeApiKey.asStateFlow()

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        coerceInputValues = true
        explicitNulls = false
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectionPool(ConnectionPool(5, 5, TimeUnit.MINUTES))
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .addInterceptor { chain ->
                val request = chain.request()
                val apiKey = _activeApiKey.value.ifBlank { BuildConfig.VAANIMARG_API_KEY }
                val authedRequest = if (apiKey.isNotBlank()) {
                    request.newBuilder().header("X-API-Key", apiKey).build()
                } else {
                    request
                }
                try {
                    chain.proceed(authedRequest)
                } catch (e: Exception) {
                    // Automatic fallback from AWS EC2 to Render backup on network failure
                    if (_activeEnvironment.value == BackendEnvironment.AWS_EC2) {
                        val backupBaseUrl = BackendEnvironment.RENDER.baseUrl
                        val newUrl = authedRequest.url.toString().replace(BackendEnvironment.AWS_EC2.baseUrl, backupBaseUrl)
                        val newRequest = authedRequest.newBuilder().url(newUrl).build()
                        chain.proceed(newRequest)
                    } else {
                        throw e
                    }
                }
            }
            .build()
    }

    private var currentApiService: VaaniMargApiService? = null

    init {
        scope.launch {
            val prefs = context.dataStore.data.first()
            val savedEnvName = prefs[keyBackendEnv] ?: BackendEnvironment.AWS_EC2.name
            val savedKey = prefs[keyApiKey] ?: BuildConfig.VAANIMARG_API_KEY
            val savedEnv = try {
                BackendEnvironment.valueOf(savedEnvName)
            } catch (e: Exception) {
                BackendEnvironment.AWS_EC2
            }
            _activeEnvironment.value = savedEnv
            _activeApiKey.value = savedKey
            rebuildApiService(savedEnv.baseUrl)
        }
    }

    fun setEnvironment(environment: BackendEnvironment) {
        _activeEnvironment.value = environment
        rebuildApiService(environment.baseUrl)
        scope.launch {
            context.dataStore.edit { prefs ->
                prefs[keyBackendEnv] = environment.name
            }
        }
    }

    fun setApiKey(apiKey: String) {
        _activeApiKey.value = apiKey
        scope.launch {
            context.dataStore.edit { prefs ->
                prefs[keyApiKey] = apiKey
            }
        }
    }

    @Synchronized
    fun getApiService(): VaaniMargApiService {
        val service = currentApiService
        if (service != null) return service
        return rebuildApiService(_activeEnvironment.value.baseUrl)
    }

    @Synchronized
    private fun rebuildApiService(baseUrl: String): VaaniMargApiService {
        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

        val service = retrofit.create(VaaniMargApiService::class.java)
        currentApiService = service
        return service
    }
}

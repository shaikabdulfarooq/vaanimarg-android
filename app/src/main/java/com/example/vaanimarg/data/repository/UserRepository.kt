package com.example.vaanimarg.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.vaanimarg.data.models.SaveRouteRequest
import com.example.vaanimarg.data.models.SavedRouteDto
import com.example.vaanimarg.data.models.UserProfileDto
import com.example.vaanimarg.network.ApiConfig
import com.example.vaanimarg.network.dataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class UserRepository(
    private val context: Context,
    private val apiConfig: ApiConfig
) {

    private val scope = CoroutineScope(Dispatchers.IO)

    private val keyUserSub = stringPreferencesKey("user_sub")
    private val keyUserEmail = stringPreferencesKey("user_email")
    private val keyUserName = stringPreferencesKey("user_name")
    private val keyUserPicture = stringPreferencesKey("user_picture")
    private val keySavedRoutesJson = stringPreferencesKey("user_saved_routes_json")

    private val _userProfile = MutableStateFlow<UserProfileDto?>(null)
    val userProfile: StateFlow<UserProfileDto?> = _userProfile.asStateFlow()

    private val json = Json { ignoreUnknownKeys = true }

    init {
        scope.launch {
            loadUserFromDataStore()
        }
    }

    private suspend fun loadUserFromDataStore() {
        val prefs = context.dataStore.data.first()
        val email = prefs[keyUserEmail]
        if (!email.isNullOrEmpty()) {
            val sub = prefs[keyUserSub] ?: ""
            val name = prefs[keyUserName] ?: ""
            val picture = prefs[keyUserPicture]
            val routesJson = prefs[keySavedRoutesJson]
            val routes = if (!routesJson.isNullOrEmpty()) {
                val nonNullJson: String = routesJson
                runCatching { json.decodeFromString<List<SavedRouteDto>>(nonNullJson) }.getOrDefault(emptyList())
            } else {
                emptyList()
            }
            _userProfile.value = UserProfileDto(
                sub = sub,
                email = email,
                name = name,
                picture = picture,
                savedRoutes = routes
            )
        } else {
            _userProfile.value = null
        }
    }

    suspend fun saveUser(user: UserProfileDto) {
        _userProfile.value = user
        context.dataStore.edit { prefs ->
            prefs[keyUserSub] = user.sub
            prefs[keyUserEmail] = user.email
            prefs[keyUserName] = user.name
            if (user.picture != null) prefs[keyUserPicture] = user.picture
            prefs[keySavedRoutesJson] = json.encodeToString(user.savedRoutes)
        }
    }

    suspend fun saveRoute(
        routeId: String,
        title: String,
        originName: String,
        destinationName: String,
        fare: Double
    ): Result<UserProfileDto> = withContext(Dispatchers.IO) {
        val current = _userProfile.value
            ?: return@withContext Result.failure(IllegalStateException("User not logged in"))

        val req = SaveRouteRequest(
            email = current.email,
            routeId = routeId,
            title = title,
            originName = originName,
            destinationName = destinationName,
            fare = fare
        )

        runCatching {
            val response = apiConfig.getApiService().saveUserRoute(req)
            val updatedUser = response.user ?: current.copy(
                savedRoutes = current.savedRoutes + SavedRouteDto(
                    id = routeId,
                    title = title,
                    originName = originName,
                    destinationName = destinationName,
                    fare = fare
                )
            )
            saveUser(updatedUser)
            updatedUser
        }
    }

    suspend fun clearUser() {
        _userProfile.value = null
        context.dataStore.edit { prefs ->
            prefs.remove(keyUserSub)
            prefs.remove(keyUserEmail)
            prefs.remove(keyUserName)
            prefs.remove(keyUserPicture)
            prefs.remove(keySavedRoutesJson)
        }
    }
}

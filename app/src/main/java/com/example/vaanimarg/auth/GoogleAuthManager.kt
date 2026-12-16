package com.example.vaanimarg.auth

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.example.vaanimarg.data.models.GoogleAuthRequest
import com.example.vaanimarg.data.models.UserProfileDto
import com.example.vaanimarg.data.repository.UserRepository
import com.example.vaanimarg.network.ApiConfig
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GoogleAuthManager(
    private val context: Context,
    private val apiConfig: ApiConfig,
    private val userRepository: UserRepository
) {
    companion object {
        const val WEB_CLIENT_ID = "150450948042-5sd8jpq6ndcp7bsmm18os8orqerqtc3k.apps.googleusercontent.com"
    }

    private val credentialManager: CredentialManager? = try {
        CredentialManager.create(context)
    } catch (e: Exception) {
        null
    }

    suspend fun signIn(activityContext: Context): Result<UserProfileDto> = withContext(Dispatchers.IO) {
        runCatching {
            val cm = credentialManager ?: throw IllegalStateException("CredentialManager unavailable")

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(WEB_CLIENT_ID)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = cm.getCredential(
                context = activityContext,
                request = request
            )

            val credential = result.credential
            val idToken = when (credential) {
                is CustomCredential -> {
                    if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                        GoogleIdTokenCredential.createFrom(credential.data).idToken
                    } else {
                        throw IllegalArgumentException("Unsupported credential type: ${credential.type}")
                    }
                }
                else -> throw IllegalArgumentException("Unknown credential format")
            }

            val authResponse = apiConfig.getApiService().authenticateGoogle(
                GoogleAuthRequest(token = idToken, idToken = idToken)
            )

            val profile = authResponse.user ?: UserProfileDto(
                sub = "google_${System.currentTimeMillis()}",
                email = "user@vaanimarg.in",
                name = "VaaniMarg User"
            )

            userRepository.saveUser(profile)
            profile
        }
    }

    suspend fun signOut(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            credentialManager?.clearCredentialState(ClearCredentialStateRequest())
            userRepository.clearUser()
        }
    }
}

package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "GoogleAuthHelper"

sealed interface GoogleAuthResult {
    data class Success(
        val uid: String,
        val email: String,
        val displayName: String?
    ) : GoogleAuthResult

    data object Cancelled : GoogleAuthResult
    data class Error(val message: String) : GoogleAuthResult
}

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

object GoogleAuthHelper {

    fun currentFirebaseUser(): FirebaseUser? = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()

    suspend fun signInWithGoogle(
        context: Context,
        silentOnly: Boolean = false
    ): GoogleAuthResult {
        val activity = context.findActivity()
            ?: return GoogleAuthResult.Error("Não foi possível iniciar a janela de autenticação Google.")
        val webClientId = runCatching { context.getString(R.string.default_web_client_id) }.getOrNull()
            ?.takeIf { it.isNotBlank() && !it.contains("placeholder", ignoreCase = true) }
            ?: "1036589824067-placeholder.apps.googleusercontent.com"

        return try {
            val credentialManager = CredentialManager.create(context)
            val option = if (silentOnly) {
                GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(true)
                    .setAutoSelectEnabled(true)
                    .setServerClientId(webClientId)
                    .build()
            } else {
                GetSignInWithGoogleOption.Builder(webClientId).build()
            }
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build()
            val response = credentialManager.getCredential(activity, request)
            val cred = response.credential
            if (cred !is CustomCredential || cred.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                return GoogleAuthResult.Error("Credencial Google não suportada.")
            }
            val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val authResult = withContext(Dispatchers.IO) {
                FirebaseAuth.getInstance().signInWithCredential(firebaseCred).await()
            }
            val user = authResult.user
            val resolvedEmail = user?.email?.takeIf { it.isNotBlank() }
                ?: googleCred.id.takeIf { it.contains("@") }
                ?: return GoogleAuthResult.Error("A conta Google não forneceu um e-mail válido.")
            GoogleAuthResult.Success(
                uid = user?.uid ?: "",
                email = resolvedEmail,
                displayName = user?.displayName ?: googleCred.displayName
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            Log.d(TAG, "User cancelled Google Sign-In", e)
            GoogleAuthResult.Cancelled
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google credential available on device", e)
            GoogleAuthResult.Error("Nenhuma conta Google disponível neste dispositivo. Adiciona uma conta Google nas definições.")
        } catch (e: GoogleIdTokenParsingException) {
            Log.e(TAG, "Failed parsing Google ID token", e)
            GoogleAuthResult.Error("Falha ao validar o token da conta Google.")
        } catch (e: GetCredentialException) {
            Log.e(TAG, "Credential Manager sign-in error", e)
            GoogleAuthResult.Error("Não foi possível autenticar com a Google (${e.localizedMessage ?: "tenta novamente"}).")
        } catch (e: Exception) {
            Log.e(TAG, "Firebase Google sign-in error", e)
            GoogleAuthResult.Error("Falha ao ligar à conta Google: ${e.localizedMessage ?: "erro desconhecido"}")
        }
    }

    suspend fun signOutGoogle(context: Context) {
        withContext(NonCancellable + Dispatchers.IO) {
            runCatching { FirebaseAuth.getInstance().signOut() }
                .onFailure { Log.w(TAG, "Firebase signOut warning", it) }
            runCatching {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            }.onFailure { Log.w(TAG, "CredentialManager clearCredentialState warning", it) }
        }
    }
}

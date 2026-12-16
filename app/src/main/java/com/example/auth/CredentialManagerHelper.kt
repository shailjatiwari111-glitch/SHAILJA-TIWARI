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
import androidx.credentials.exceptions.GetCredentialInterruptedException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.ui.theme.AppStrings
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

sealed class GoogleSignInResult {
  data class Success(val user: FirebaseUser) : GoogleSignInResult()
  data object Cancelled : GoogleSignInResult()
  data class NoCredential(val message: String) : GoogleSignInResult()
  data class Error(val message: String) : GoogleSignInResult()
}

sealed interface AuthSessionState {
  data object Restoring : AuthSessionState
  data class Authenticated(val user: FirebaseUser) : AuthSessionState
  data object Unauthenticated : AuthSessionState
}

tailrec fun Context.findActivity(): Activity? = when (this) {
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}

object CredentialManagerHelper {

  private const val TAG = "CredentialManagerHelper"
  private const val AUTH_PREFS_NAME = "ms_attorney_auth_prefs"
  private const val KEY_EXPLICITLY_SIGNED_OUT = "explicitly_signed_out"
  private const val KEY_HAS_SIGNED_IN_BEFORE = "has_signed_in_before"
  private const val AUTO_SIGN_IN_TIMEOUT_MS = 12_000L

  private fun authPrefs(context: Context) =
    context.applicationContext.getSharedPreferences(AUTH_PREFS_NAME, Context.MODE_PRIVATE)

  internal fun markSignedIn(context: Context) {
    authPrefs(context).edit()
      .putBoolean(KEY_EXPLICITLY_SIGNED_OUT, false)
      .putBoolean(KEY_HAS_SIGNED_IN_BEFORE, true)
      .commit()
  }

  internal fun markExplicitSignOut(context: Context) {
    authPrefs(context).edit()
      .putBoolean(KEY_EXPLICITLY_SIGNED_OUT, true)
      .commit()
  }

  internal fun isExplicitlySignedOut(context: Context): Boolean =
    authPrefs(context).getBoolean(KEY_EXPLICITLY_SIGNED_OUT, false)

  internal fun hasSignedInBefore(context: Context): Boolean =
    authPrefs(context).getBoolean(KEY_HAS_SIGNED_IN_BEFORE, false)

  fun authSessionStateFlow(
    context: Context,
    auth: FirebaseAuth? = null
  ): Flow<AuthSessionState> = callbackFlow {
    val appCtx = context.applicationContext
    if (FirebaseApp.getApps(appCtx).isEmpty()) {
      runCatching { FirebaseApp.initializeApp(appCtx) }
    }
    val firebaseAuth = auth ?: FirebaseAuth.getInstance()
    val initialUser = firebaseAuth.currentUser
    if (initialUser != null) {
      markSignedIn(appCtx)
      trySend(AuthSessionState.Authenticated(initialUser))
    }

    val listener = FirebaseAuth.AuthStateListener { fa ->
      val user = fa.currentUser
      if (user != null) {
        markSignedIn(appCtx)
        trySend(AuthSessionState.Authenticated(user))
      } else {
        trySend(AuthSessionState.Unauthenticated)
      }
    }
    firebaseAuth.addAuthStateListener(listener)
    awaitClose { firebaseAuth.removeAuthStateListener(listener) }
  }

  fun authStateFlow(auth: FirebaseAuth = FirebaseAuth.getInstance()): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
      trySend(firebaseAuth.currentUser)
    }
    auth.addAuthStateListener(listener)
    trySend(auth.currentUser)
    awaitClose { auth.removeAuthStateListener(listener) }
  }

  suspend fun attemptAutoSignIn(context: Context): GoogleSignInResult {
    val appCtx = context.applicationContext
    if (FirebaseApp.getApps(appCtx).isEmpty()) {
      runCatching { FirebaseApp.initializeApp(appCtx) }
    }
    val existingUser = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
    if (existingUser != null) {
      markSignedIn(appCtx)
      return GoogleSignInResult.Success(existingUser)
    }

    // Respect intentional user Sign Out instead of immediately re-prompting or burning One-Tap quota.
    if (isExplicitlySignedOut(appCtx)) {
      return GoogleSignInResult.Cancelled
    }

    val serverClientId = runCatching { context.getString(R.string.default_web_client_id) }.getOrNull()
    if (serverClientId.isNullOrBlank()) {
      return GoogleSignInResult.Error(AppStrings.get(appCtx, R.string.auth_error_missing_config_short))
    }

    val uiContext = context.findActivity() ?: context
    val credentialManager = CredentialManager.create(uiContext)

    return withTimeoutOrNull(AUTO_SIGN_IN_TIMEOUT_MS) {
      // 1. Try silent sign-in with previously authorized Google accounts first (one option per request).
      val authorizedOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(serverClientId)
        .setAutoSelectEnabled(true)
        .build()
      val authorizedRequest = GetCredentialRequest.Builder()
        .addCredentialOption(authorizedOption)
        .build()

      val firstAttempt = executeCredentialRequest(uiContext, appCtx, credentialManager, authorizedRequest)
      if (firstAttempt !is GoogleSignInResult.NoCredential) {
        return@withTimeoutOrNull firstAttempt
      }

      // 2. When no previously authorized account is cached (fresh install / app update / cleared state),
      // prompt with Credential Manager's broader Google ID "Sign in with ease" One-Tap flow.
      val broaderOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false)
        .setServerClientId(serverClientId)
        .setAutoSelectEnabled(true)
        .build()
      val broaderRequest = GetCredentialRequest.Builder()
        .addCredentialOption(broaderOption)
        .build()

      executeCredentialRequest(uiContext, appCtx, credentialManager, broaderRequest)
    } ?: run {
      Log.w(TAG, "Auto Sign in with ease timed out after ${AUTO_SIGN_IN_TIMEOUT_MS}ms")
      GoogleSignInResult.Cancelled
    }
  }

  suspend fun signInWithGoogle(context: Context): GoogleSignInResult {
    val appCtx = context.applicationContext
    if (FirebaseApp.getApps(appCtx).isEmpty()) {
      runCatching { FirebaseApp.initializeApp(appCtx) }
    }
    val existingUser = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
    if (existingUser != null) {
      markSignedIn(appCtx)
      return GoogleSignInResult.Success(existingUser)
    }

    val serverClientId = runCatching { context.getString(R.string.default_web_client_id) }.getOrNull()
    if (serverClientId.isNullOrBlank()) {
      return GoogleSignInResult.Error(AppStrings.get(appCtx, R.string.auth_error_missing_config_short))
    }

    val uiContext = context.findActivity() ?: context
    if (uiContext !is Activity) {
      Log.w(TAG, "signInWithGoogle invoked without an Activity context; bottom sheet may fail to attach.")
    }
    val credentialManager = CredentialManager.create(uiContext)
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = serverClientId).build()

    val request = GetCredentialRequest.Builder()
      .addCredentialOption(signInOption)
      .build()

    return executeCredentialRequest(uiContext, appCtx, credentialManager, request)
  }

  private suspend fun executeCredentialRequest(
    uiContext: Context,
    appContext: Context,
    credentialManager: CredentialManager,
    request: GetCredentialRequest
  ): GoogleSignInResult {
    return try {
      val result = credentialManager.getCredential(context = uiContext, request = request)
      val credential = result.credential
      if (credential is CustomCredential &&
        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
      ) {
        val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
        val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
        val authResult = FirebaseAuth.getInstance().signInWithCredential(firebaseCredential).await()
        val user = authResult.user
        if (user != null) {
          markSignedIn(appContext)
          GoogleSignInResult.Success(user)
        } else {
          GoogleSignInResult.Error(AppStrings.get(appContext, R.string.auth_error_firebase_no_account))
        }
      } else {
        GoogleSignInResult.Error(AppStrings.get(appContext, R.string.auth_error_unexpected_cred))
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: GetCredentialCancellationException) {
      Log.w(TAG, "Google Sign-In cancelled or dismissed: ${e.message}", e)
      GoogleSignInResult.Cancelled
    } catch (e: NoCredentialException) {
      Log.w(TAG, "No Google credential available: ${e.message}", e)
      GoogleSignInResult.NoCredential(
        AppStrings.get(appContext, R.string.auth_error_no_cred_device)
      )
    } catch (e: GetCredentialUnsupportedException) {
      Log.w(TAG, "Credential Manager unsupported: ${e.message}", e)
      GoogleSignInResult.Error(
        AppStrings.get(appContext, R.string.auth_error_unsupported)
      )
    } catch (e: GetCredentialProviderConfigurationException) {
      Log.w(TAG, "Credential provider misconfigured: ${e.message}", e)
      GoogleSignInResult.Error(
        AppStrings.get(appContext, R.string.auth_error_provider_unavail)
      )
    } catch (e: GetCredentialInterruptedException) {
      Log.w(TAG, "Credential Manager interrupted: ${e.message}", e)
      GoogleSignInResult.Error(AppStrings.get(appContext, R.string.auth_error_interrupted))
    } catch (e: GetCredentialException) {
      Log.w(TAG, "Credential Manager error [${e.type}]: ${e.errorMessage}", e)
      val detail = e.errorMessage?.toString()?.takeIf { it.isNotBlank() }
        ?: e.localizedMessage
        ?: AppStrings.get(appContext, R.string.auth_error_generic_retry)
      GoogleSignInResult.Error(detail)
    } catch (e: GoogleIdTokenParsingException) {
      Log.e(TAG, "Failed to parse Google ID token", e)
      GoogleSignInResult.Error(AppStrings.get(appContext, R.string.auth_error_invalid_token))
    } catch (e: FirebaseAuthException) {
      Log.e(TAG, "Firebase Google sign-in failed [${e.errorCode}]", e)
      GoogleSignInResult.Error(
        e.localizedMessage ?: AppStrings.get(appContext, R.string.auth_error_firebase_code, e.errorCode)
      )
    } catch (e: Exception) {
      Log.e(TAG, "Google sign-in failed", e)
      GoogleSignInResult.Error(e.localizedMessage ?: AppStrings.get(appContext, R.string.auth_error_generic_retry))
    }
  }

  suspend fun signOut(context: Context) {
    val appCtx = context.applicationContext
    withContext(NonCancellable) {
      markExplicitSignOut(appCtx)
      runCatching { FirebaseAuth.getInstance().signOut() }
      runCatching {
        CredentialManager.create(appCtx).clearCredentialState(ClearCredentialStateRequest())
      }
    }
  }
}

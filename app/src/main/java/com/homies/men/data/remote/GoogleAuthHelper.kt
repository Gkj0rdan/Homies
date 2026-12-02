package com.homies.men.data.remote

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.homies.men.data.model.GoogleProfileCache

object GoogleAuthHelper {

    private const val WEB_CLIENT_ID =
        "511277179417-avfupmlk5pjb2qjgc1fhmp89n905a10f.apps.googleusercontent.com"

    suspend fun signIn(context: Context): Result<GoogleProfileCache> = runCatching {
        val credentialManager = CredentialManager.create(context)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(WEB_CLIENT_ID)
            .setAutoSelectEnabled(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val result = credentialManager.getCredential(
            context = context,
            request = request
        )

        val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
        val email = googleCred.id
        val firstName = googleCred.givenName
            ?: googleCred.displayName?.split(" ")?.firstOrNull()
            ?: "Homie"

        GoogleProfileCache(
            email = email,
            firstName = firstName,
            idToken = googleCred.idToken
        )
    }
}

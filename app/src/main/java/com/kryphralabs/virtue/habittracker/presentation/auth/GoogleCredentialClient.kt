package com.kryphralabs.virtue.habittracker.presentation.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.kryphralabs.virtue.habittracker.BuildConfig
import kotlinx.coroutines.CancellationException

class GoogleCredentialClient(private val context: Context) : GoogleCredentialProvider {
    private val credentialManager = CredentialManager.create(context)

    override suspend fun getIdToken(): String {
        val option = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(BuildConfig.GOOGLE_WEB_CLIENT_ID)
            .setAutoSelectEnabled(false)
            .build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        try {
            val credential = credentialManager.getCredential(context, request).credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                return GoogleIdTokenCredential.createFrom(credential.data).idToken
            }
            throw IllegalStateException("Google did not return a supported credential.")
        } catch (error: NoCredentialException) {
            throw IllegalStateException(
                "No Google account was found on this device. Add a Google account in device Settings or sign in with email.",
                error
            )
        } catch (error: GetCredentialCancellationException) {
            throw CancellationException("Google sign-in was cancelled.", error)
        } catch (error: GetCredentialException) {
            throw IllegalStateException("Google sign-in could not be completed. Please try again.", error)
        } catch (error: GoogleIdTokenParsingException) {
            throw IllegalStateException("Could not read the Google sign-in credential.", error)
        } catch (error: CancellationException) {
            throw error
        }
    }
}

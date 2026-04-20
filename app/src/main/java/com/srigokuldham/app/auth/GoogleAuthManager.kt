package com.srigokuldham.app.auth

import android.content.Context

interface GoogleAuthManager {
    suspend fun signIn(context: Context): AuthenticatedUser
    suspend fun signOut()
}

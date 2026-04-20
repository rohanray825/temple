package com.srigokuldham.app.auth

import com.srigokuldham.app.core.data.model.UserProfile

data class AuthenticatedUser(
    val uid: String,
    val email: String,
    val displayName: String,
    val photoUrl: String?,
)

sealed interface SessionState {
    data object Loading : SessionState
    data object SignedOut : SessionState
    data class NeedsProfile(val user: AuthenticatedUser) : SessionState
    data class Authenticated(val user: AuthenticatedUser, val profile: UserProfile) : SessionState
}

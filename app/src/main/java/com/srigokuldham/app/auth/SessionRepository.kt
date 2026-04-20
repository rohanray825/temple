package com.srigokuldham.app.auth

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.srigokuldham.app.core.data.model.UserProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

interface SessionRepository {
    val sessionState: StateFlow<SessionState>
    suspend fun signIn(context: Context)
    suspend fun saveProfile(displayName: String, phoneNumber: String, gender: String, age: String)
    suspend fun signOut()
}

class FirebaseSessionRepository(
    private val googleAuthManager: GoogleAuthManager,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) : SessionRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _sessionState = MutableStateFlow<SessionState>(SessionState.Loading)
    override val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    init {
        scope.launch {
            refreshSession()
        }
    }

    override suspend fun signIn(context: Context) {
        _sessionState.value = SessionState.Loading
        val user = googleAuthManager.signIn(context)
        ensureUserShell(user)
        refreshSession()
    }

    override suspend fun saveProfile(
        displayName: String,
        phoneNumber: String,
        gender: String,
        age: String,
    ) {
        val currentUser = auth.currentUser ?: return
        val payload = mapOf(
            "uid" to currentUser.uid,
            "email" to currentUser.email.orEmpty(),
            "displayName" to displayName,
            "photoUrl" to currentUser.photoUrl?.toString(),
            "phoneNumber" to phoneNumber,
            "gender" to gender,
            "age" to age,
            "createdAt" to System.currentTimeMillis(),
            "updatedAt" to System.currentTimeMillis()
        )

        firestore.collection("profiles")
            .document(currentUser.uid)
            .set(payload)
            .await()

        refreshSession()
    }

    override suspend fun signOut() {
        googleAuthManager.signOut()
        _sessionState.value = SessionState.SignedOut
    }

    private suspend fun ensureUserShell(user: AuthenticatedUser) {
        val ref = firestore.collection("profiles").document(user.uid)
        if (!ref.get().await().exists()) {
            ref.set(
                mapOf(
                    "uid" to user.uid,
                    "email" to user.email,
                    "displayName" to user.displayName,
                    "photoUrl" to user.photoUrl,
                    "phoneNumber" to "",
                    "gender" to "",
                    "age" to "",
                    "createdAt" to System.currentTimeMillis(),
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
        }
    }

    private suspend fun refreshSession() {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            _sessionState.value = SessionState.SignedOut
            return
        }

        val authUser = AuthenticatedUser(
            uid = currentUser.uid,
            email = currentUser.email.orEmpty(),
            displayName = currentUser.displayName.orEmpty(),
            photoUrl = currentUser.photoUrl?.toString()
        )

        val profile = firestore.collection("profiles")
            .document(currentUser.uid)
            .get()
            .await()
            .toUserProfile()

        _sessionState.value = if (profile == null || profile.isIncomplete()) {
            SessionState.NeedsProfile(authUser)
        } else {
            SessionState.Authenticated(authUser, profile)
        }
    }
}

private fun DocumentSnapshot.toUserProfile(): UserProfile? {
    if (!exists()) return null
    return UserProfile(
        uid = getString("uid").orEmpty(),
        email = getString("email").orEmpty(),
        displayName = getString("displayName").orEmpty(),
        photoUrl = getString("photoUrl"),
        phoneNumber = getString("phoneNumber").orEmpty(),
        gender = getString("gender").orEmpty(),
        age = getString("age").orEmpty()
    )
}

private fun UserProfile.isIncomplete(): Boolean {
    return displayName.isBlank() || phoneNumber.isBlank() || gender.isBlank() || age.isBlank()
}

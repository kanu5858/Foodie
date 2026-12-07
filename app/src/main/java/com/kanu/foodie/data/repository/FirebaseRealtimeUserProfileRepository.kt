package com.kanu.foodie.data.repository

import androidx.compose.runtime.Immutable
import com.google.firebase.FirebaseApp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.IgnoreExtraProperties
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.getValue

/** Firebase-safe profile payload. Passwords are deliberately excluded from this remote model. */
@Immutable
@IgnoreExtraProperties
data class FirebaseUserProfile(
    val authUid: String = "",
    val userId: String = "",
    val name: String = "",
    val address: String = "",
    val country: String = "",
    val zipCode: String = "",
    val email: String = "",
    val sex: String = "",
    val languages: String = "",
    val about: String = ""
)

/** Port for profile synchronization; callers remain independent of Realtime Database SDK types. */
interface UserProfileSyncRepository {
    suspend fun saveProfile(profile: FirebaseUserProfile)
    fun observeProfile(authUid: String): Flow<FirebaseUserProfile?>
}

/**
 * Stores each profile below /users/{authUid}. The database URL is read from Firebase options
 * generated from google-services.json, so no database URL is embedded in source.
 */
class FirebaseRealtimeUserProfileRepositoryImpl : UserProfileSyncRepository {
    private val usersReference: DatabaseReference by lazy {
        val databaseUrl = requireNotNull(FirebaseApp.getInstance().options.databaseUrl) {
            "Firebase Realtime Database URL is missing from the app configuration."
        }
        FirebaseDatabase.getInstance(databaseUrl).getReference("users")
    }

    override suspend fun saveProfile(profile: FirebaseUserProfile) {
        usersReference.child(profile.authUid).setValueAndAwait(profile)
    }

    override fun observeProfile(authUid: String): Flow<FirebaseUserProfile?> = callbackFlow {
        val profileReference = usersReference.child(authUid)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.getValue(FirebaseUserProfile::class.java))
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        profileReference.addValueEventListener(listener)
        awaitClose { profileReference.removeEventListener(listener) }
    }.distinctUntilChanged()

    private suspend fun DatabaseReference.setValueAndAwait(value: Any) {
        suspendCancellableCoroutine<Unit> { continuation ->
            setValue(value).addOnCompleteListener { task ->
                if (!continuation.isActive) return@addOnCompleteListener
                if (task.isSuccessful) {
                    continuation.resume(Unit)
                } else {
                    continuation.resumeWithException(
                        task.exception ?: IllegalStateException("Realtime Database write failed.")
                    )
                }
            }
        }
    }
}

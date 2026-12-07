package com.kanu.foodie.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/** Identity operations are kept separate from local profile storage. */
interface AuthRepository {
    val currentUserId: String?

    suspend fun createAccount(email: String, password: String): AuthResult
}

/** Safe result returned to the ViewModel without exposing Firebase exception details. */
sealed interface AuthResult {
    data class Success(val uid: String) : AuthResult
    data class Failure(val message: String) : AuthResult
}

/** Firebase Authentication adapter; credentials are sent directly to Firebase and never Room. */
class FirebaseAuthRepositoryImpl(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : AuthRepository {
    override val currentUserId: String?
        get() = auth.currentUser?.uid

    override suspend fun createAccount(email: String, password: String): AuthResult =
        suspendCancellableCoroutine { continuation ->
            auth.createUserWithEmailAndPassword(email.trim(), password)
                .addOnCompleteListener { task ->
                    if (!continuation.isActive) return@addOnCompleteListener

                    val uid = task.result?.user?.uid
                    val result = if (task.isSuccessful && uid != null) {
                        AuthResult.Success(uid)
                    } else {
                        AuthResult.Failure(task.exception.toUserMessage())
                    }
                    continuation.resume(result)
                }
        }

    private fun Exception?.toUserMessage(): String = when (this) {
        is FirebaseAuthUserCollisionException -> "An account already exists for this email."
        is FirebaseAuthWeakPasswordException -> "Choose a stronger password."
        is FirebaseAuthInvalidCredentialsException -> "Enter a valid email address and password."
        else -> if ((this as? com.google.firebase.auth.FirebaseAuthException)?.errorCode ==
            "ERROR_OPERATION_NOT_ALLOWED"
        ) {
            "Email and password sign-up is not enabled for this Firebase project."
        } else {
            "We couldn't create your account. Please try again."
        }
    }
}

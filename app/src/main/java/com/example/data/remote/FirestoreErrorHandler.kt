package com.example.data.remote

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?,
): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = try {
        Firebase.auth.currentUser
    } catch (_: Exception) {
        null
    }

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    try {
        Log.e("FirestoreError", "Firestore Error: $jsonString")
    } catch (_: RuntimeException) {
        // Ignore android.util.Log not mocked in pure JVM unit tests
    }
    return jsonString
}

fun friendlyFirestoreErrorMessage(
    exception: Throwable?,
    fallback: String = "Something went wrong while saving your details. Please try again.",
): String {
    if (exception == null) return fallback
    val firestoreException = generateSequence(exception) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()

    return when (firestoreException?.code) {
        FirebaseFirestoreException.Code.UNAVAILABLE,
        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED,
        -> "You appear to be offline or the connection timed out. Check your internet and try again."

        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "We couldn't update your profile right now due to an account permission issue. Please sign out, sign back in, and try again."

        FirebaseFirestoreException.Code.UNAUTHENTICATED ->
            "Your session has expired. Please sign in again to continue."

        FirebaseFirestoreException.Code.INVALID_ARGUMENT ->
            "Some of your profile details didn't look right. Please review your selections and try again."

        FirebaseFirestoreException.Code.ABORTED,
        FirebaseFirestoreException.Code.RESOURCE_EXHAUSTED,
        -> "The service is temporarily busy. Please wait a moment and try again."

        null -> if (exception is IllegalArgumentException && !exception.message.isNullOrBlank()) {
            exception.message!!
        } else if (exception is IllegalStateException && exception.message?.contains("signed in", ignoreCase = true) == true) {
            "Your session has expired. Please sign in again to continue."
        } else {
            fallback
        }

        else -> fallback
    }
}

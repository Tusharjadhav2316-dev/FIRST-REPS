package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.UserAccount
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreDataSource(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id),
        ),
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in before accessing Firestore.")
        }
        return uid
    }

    fun observeUserAccount(userId: String): Flow<UserAccount?> = flow {
        val path = "$USERS_COLLECTION/$userId"
        emitAll(
            db.collection(USERS_COLLECTION)
                .document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        UserAccount::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                },
        )
    }

    suspend fun ensureUserAccountExists(
        fullNameHint: String?,
        emailHint: String?,
    ): Result<UserAccount> {
        var docPath = "$USERS_COLLECTION/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection(USERS_COLLECTION).document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                val account = existing.toObject(
                    UserAccount::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                ) ?: UserAccount(
                    uid = uid,
                    fullName = sanitizeName(fullNameHint),
                    email = sanitizeEmail(emailHint),
                    accountStatus = UserAccount.ACCOUNT_STATUS_ACTIVE,
                )
                return Result.success(account)
            }

            val cleanName = sanitizeName(fullNameHint)
            val cleanEmail = sanitizeEmail(emailHint)
            val createPayload = mapOf(
                "uid" to uid,
                "fullName" to cleanName,
                "email" to cleanEmail,
                "accountStatus" to UserAccount.ACCOUNT_STATUS_ACTIVE,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(createPayload).await()

            Result.success(
                UserAccount(
                    uid = uid,
                    fullName = cleanName,
                    email = cleanEmail,
                    accountStatus = UserAccount.ACCOUNT_STATUS_ACTIVE,
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateFullName(userId: String, newFullName: String): Result<Unit> {
        var docPath = "$USERS_COLLECTION/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user update." }
            val trimmed = newFullName.trim().take(UserAccount.MAX_FULL_NAME_LENGTH)
            require(trimmed.isNotEmpty()) { "Name cannot be empty." }
            val docRef = db.collection(USERS_COLLECTION).document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "fullName" to trimmed,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    private fun sanitizeName(raw: String?): String {
        val candidate = raw?.trim().orEmpty().take(UserAccount.MAX_FULL_NAME_LENGTH)
        return candidate.ifEmpty { "First Reps Member" }
    }

    private fun sanitizeEmail(raw: String?): String {
        val candidate = raw?.trim().orEmpty().take(254)
        return if (candidate.length >= 3) candidate else "member@firstreps.app"
    }

    companion object {
        const val USERS_COLLECTION = "users"
    }
}

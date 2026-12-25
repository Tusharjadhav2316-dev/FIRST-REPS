package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.OnboardingProfile
import com.example.data.model.OnboardingValidation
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

interface UserAccountRemoteDataSource {
    fun observeUserAccount(userId: String): Flow<UserAccount?>

    suspend fun ensureUserAccountExists(
        fullNameHint: String?,
        emailHint: String?,
    ): Result<UserAccount>

    suspend fun updateFullName(userId: String, newFullName: String): Result<Unit>

    suspend fun completeOnboarding(
        userId: String,
        fullName: String,
        profile: OnboardingProfile,
    ): Result<Unit>

    suspend fun updateProfile(
        userId: String,
        fullName: String,
        profile: OnboardingProfile,
    ): Result<Unit>
}

class FirestoreDataSource(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) : UserAccountRemoteDataSource {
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

    override fun observeUserAccount(userId: String): Flow<UserAccount?> = flow {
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

    override suspend fun ensureUserAccountExists(
        fullNameHint: String?,
        emailHint: String?,
    ): Result<UserAccount> {
        var docPath = "$USERS_COLLECTION/unauthenticated"
        var currentOp = OperationType.CREATE
        return try {
            val uid = requireUserId()
            val docRef = db.collection(USERS_COLLECTION).document(uid)
            docPath = docRef.path
            val cleanName = sanitizeName(fullNameHint)
            val cleanEmail = sanitizeEmail(emailHint)

            val account = db.runTransaction { transaction ->
                currentOp = OperationType.GET
                val existing = transaction.get(docRef)
                if (existing.exists()) {
                    existing.toObject(
                        UserAccount::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ) ?: UserAccount(
                        uid = uid,
                        fullName = cleanName,
                        email = cleanEmail,
                        accountStatus = UserAccount.ACCOUNT_STATUS_ACTIVE,
                        onboardingCompleted = false,
                    )
                } else {
                    currentOp = OperationType.CREATE
                    val createPayload = mapOf(
                        "uid" to uid,
                        "fullName" to cleanName,
                        "email" to cleanEmail,
                        "accountStatus" to UserAccount.ACCOUNT_STATUS_ACTIVE,
                        "onboardingCompleted" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                    transaction.set(docRef, createPayload)
                    UserAccount(
                        uid = uid,
                        fullName = cleanName,
                        email = cleanEmail,
                        accountStatus = UserAccount.ACCOUNT_STATUS_ACTIVE,
                        onboardingCompleted = false,
                    )
                }
            }.await()

            Result.success(account)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, currentOp, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updateFullName(userId: String, newFullName: String): Result<Unit> {
        var docPath = "$USERS_COLLECTION/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user update." }
            val trimmed = newFullName.trim().take(UserAccount.MAX_FULL_NAME_LENGTH)
            val validationError = OnboardingValidation.validateFullName(trimmed)
            require(validationError == null) { validationError ?: "Invalid name." }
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

    override suspend fun completeOnboarding(
        userId: String,
        fullName: String,
        profile: OnboardingProfile,
    ): Result<Unit> {
        var docPath = "$USERS_COLLECTION/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user update." }
            val trimmedName = fullName.trim()
            val validationError = OnboardingValidation.validateProfileForUpdate(trimmedName, profile)
            require(validationError == null) { validationError ?: "Please complete all required fields." }

            val docRef = db.collection(USERS_COLLECTION).document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "fullName" to trimmedName,
                    "onboardingCompleted" to true,
                    "onboardingCompletedAt" to FieldValue.serverTimestamp(),
                    "profile" to profile.toFirestoreMap(),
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

    override suspend fun updateProfile(
        userId: String,
        fullName: String,
        profile: OnboardingProfile,
    ): Result<Unit> {
        var docPath = "$USERS_COLLECTION/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user update." }
            val trimmedName = fullName.trim()
            val validationError = OnboardingValidation.validateProfileForUpdate(trimmedName, profile)
            require(validationError == null) { validationError ?: "Please review your profile details." }

            val docRef = db.collection(USERS_COLLECTION).document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "fullName" to trimmedName,
                    "profile" to profile.toFirestoreMap(),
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

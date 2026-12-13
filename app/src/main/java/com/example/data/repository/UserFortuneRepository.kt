package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.FortuneRecord
import com.example.data.model.GeneratedReading
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class UserFortuneRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("کاربر باید با حساب گوگل وارد شده باشد.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank())
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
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
                }
        )
    }

    fun observeFortunes(userId: String): Flow<List<FortuneRecord>> = flow {
        require(userId.isNotBlank())
        val path = "users/$userId/fortunes"
        emitAll(
            db.collection("users").document(userId).collection("fortunes")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FortuneRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(
        displayName: String,
        email: String?,
        fcmToken: String?,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            val safeName = displayName.trim().ifBlank { "کاربر گلیور" }.take(60)
            val safeEmail = email?.trim()?.take(120)?.takeIf { it.isNotBlank() }
            val safeToken = fcmToken?.trim()?.take(512)?.takeIf { it.isNotBlank() }
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "dailyReminderEnabled" to reminderEnabled,
                    "reminderHour" to reminderHour.coerceIn(0, 23).toLong(),
                    "reminderMinute" to reminderMinute.coerceIn(0, 59).toLong(),
                    "fcmToken" to safeToken,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else if (safeToken != null) {
                docRef.update(
                    mapOf(
                        "fcmToken" to safeToken,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        displayName: String,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int,
        fcmToken: String? = null,
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val safeName = displayName.trim().ifBlank { "کاربر گلیور" }.take(60)
            val updates = mutableMapOf<String, Any>(
                "displayName" to safeName,
                "dailyReminderEnabled" to reminderEnabled,
                "reminderHour" to reminderHour.coerceIn(0, 23).toLong(),
                "reminderMinute" to reminderMinute.coerceIn(0, 59).toLong(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            fcmToken?.trim()?.take(512)?.takeIf { it.isNotBlank() }?.let {
                updates["fcmToken"] = it
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun importGuestFortune(dto: com.example.data.local.GuestFortuneDto): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/fortunes"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("fortunes").document()
            path = docRef.path

            val cardTitles = dto.selectedCards
                .map { it.take(100) }
                .take(10)
                .ifEmpty { listOf("نشان منتخب") }

            val payload = mapOf(
                "userId" to uid,
                "categoryId" to dto.categoryId.ifBlank { "tarot" }.take(40),
                "categoryTitle" to dto.categoryTitle.ifBlank { "فال تاروت" }.take(60),
                "mode" to com.example.data.model.FortuneMode.fromKey(dto.mode).key,
                "question" to dto.question.take(300),
                "selectedCards" to cardTitles,
                "summary" to dto.summary.ifBlank { "پیام گلیور" }.take(2000),
                "individualReadings" to dto.individualReadings.take(4000),
                "favorite" to dto.favorite,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveFortune(reading: GeneratedReading, favorite: Boolean = false): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/fortunes"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("fortunes").document()
            path = docRef.path

            val cardTitles = reading.items
                .map { "${it.symbolEmoji} ${it.titleFa}".take(100) }
                .take(10)
                .ifEmpty { listOf("نشان منتخب") }

            val payload = mapOf(
                "userId" to uid,
                "categoryId" to reading.category.id.take(40),
                "categoryTitle" to reading.category.titleFa.take(60),
                "mode" to reading.mode.key,
                "question" to reading.question.take(300),
                "selectedCards" to cardTitles,
                "summary" to reading.combinedSummaryText.ifBlank { "پیام گلیور" }.take(2000),
                "individualReadings" to reading.individualReadingsText.take(4000),
                "favorite" to favorite,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFavorite(fortuneId: String, currentFavorite: Boolean): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/fortunes/$fortuneId"
        return try {
            val uid = requireUserId()
            require(fortuneId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("fortunes").document(fortuneId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "favorite" to !currentFavorite,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteFortune(fortuneId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/fortunes/$fortuneId"
        return try {
            val uid = requireUserId()
            require(fortuneId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("fortunes").document(fortuneId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}

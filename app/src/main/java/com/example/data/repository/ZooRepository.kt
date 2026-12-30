package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.BookedPass
import com.example.data.model.BookingBagItem
import com.example.data.model.BookingReceipt
import com.example.data.model.TrackedAnimal
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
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
import java.util.Locale
import kotlin.random.Random

class ZooRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun validateId(id: String): Boolean =
        id.isNotBlank() && id.length <= 128 && Regex("^[a-zA-Z0-9_\\-]+$").matches(id)

    private fun <T> Flow<T>.handleSnapshotErrors(uid: String, path: String, op: OperationType): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(exceptionToLog, op, path)
            }
            throw error
        }

    fun observeProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleSnapshotErrors(uid, path, OperationType.GET)
        )
    }

    fun observeBag(): Flow<List<BookingBagItem>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/cart"
        emitAll(
            db.collection("users").document(uid).collection("cart")
                .snapshots()
                .map { snap ->
                    snap.toObjects(BookingBagItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleSnapshotErrors(uid, path, OperationType.LIST)
        )
    }

    fun observePasses(): Flow<List<BookedPass>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/passes"
        emitAll(
            db.collection("users").document(uid).collection("passes")
                .orderBy("bookedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(BookedPass::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleSnapshotErrors(uid, path, OperationType.LIST)
        )
    }

    fun observeReceipts(): Flow<List<BookingReceipt>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/orders"
        emitAll(
            db.collection("users").document(uid).collection("orders")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(BookingReceipt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleSnapshotErrors(uid, path, OperationType.LIST)
        )
    }

    fun observeTrackedAnimals(): Flow<List<TrackedAnimal>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/trackedAnimals"
        emitAll(
            db.collection("users").document(uid).collection("trackedAnimals")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TrackedAnimal::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleSnapshotErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun ensureProfileInitialized(
        displayName: String,
        email: String?,
        photoUrl: String?
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            require(validateId(uid)) { "Invalid user id" }
            val ref = db.collection("users").document(uid)
            path = ref.path
            val existing = ref.get().await()
            val safeName = displayName.trim().ifBlank { "Safari Guest" }.take(100)
            if (!existing.exists()) {
                val payload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to email?.take(160),
                    "photoUrl" to photoUrl?.take(500),
                    "preferredLanguage" to "en",
                    "musicEnabled" to true,
                    "musicVolume" to 0.65,
                    "autoZoneMusic" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any?>(
                    "displayName" to safeName,
                    "email" to email?.take(160),
                    "photoUrl" to photoUrl?.take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateLanguage(languageCode: String): Result<Unit> {
        val supported = setOf("en", "es", "fr", "hi", "ja", "zh", "ar", "de", "pt", "it")
        var path = "users"
        return try {
            val uid = requireUserId()
            require(languageCode in supported) { "Unsupported language code" }
            val ref = db.collection("users").document(uid)
            path = ref.path
            ref.update(
                mapOf(
                    "preferredLanguage" to languageCode,
                    "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun updateMusicPreferences(
        musicEnabled: Boolean? = null,
        musicVolume: Double? = null,
        autoZoneMusic: Boolean? = null
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (musicEnabled != null) updates["musicEnabled"] = musicEnabled
            if (musicVolume != null) updates["musicVolume"] = musicVolume.coerceIn(0.0, 1.0)
            if (autoZoneMusic != null) updates["autoZoneMusic"] = autoZoneMusic
            ref.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertBagItem(
        categoryId: String,
        adultCount: Int,
        childCount: Int,
        familyCount: Int,
        visitDate: String,
        sampleUnitPriceCents: Long
    ): Result<Unit> {
        var path = "users/cart/$categoryId"
        return try {
            val uid = requireUserId()
            require(validateId(categoryId)) { "Invalid categoryId" }
            val a = adultCount.coerceIn(0, 20)
            val c = childCount.coerceIn(0, 20)
            val f = familyCount.coerceIn(0, 10)
            require(a + c + f >= 1) { "At least one ticket is required" }
            val safeDate = visitDate.trim().take(32).ifBlank { "2026-12-30" }
            val ref = db.collection("users").document(uid).collection("cart").document(categoryId)
            path = ref.path
            val existing = ref.get().await()
            if (!existing.exists()) {
                ref.set(
                    mapOf(
                        "categoryId" to categoryId,
                        "adultCount" to a.toLong(),
                        "childCount" to c.toLong(),
                        "familyCount" to f.toLong(),
                        "visitDate" to safeDate,
                        "sampleUnitPriceCents" to sampleUnitPriceCents.coerceIn(0L, 500000L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "adultCount" to a.toLong(),
                        "childCount" to c.toLong(),
                        "familyCount" to f.toLong(),
                        "visitDate" to safeDate,
                        "sampleUnitPriceCents" to sampleUnitPriceCents.coerceIn(0L, 500000L),
                        "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun removeBagItem(categoryId: String): Result<Unit> {
        var path = "users/cart/$categoryId"
        return try {
            val uid = requireUserId()
            require(validateId(categoryId)) { "Invalid categoryId" }
            val ref = db.collection("users").document(uid).collection("cart").document(categoryId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun confirmFreeBooking(
        items: List<BookingBagItem>,
        guestName: String,
        visitDate: String,
        gateNameResolver: (String) -> String,
        categoryTitleResolver: (String) -> String,
        bookedVia: String
    ): Result<BookingReceipt> {
        var path = "users/orders"
        return try {
            val uid = requireUserId()
            require(items.isNotEmpty()) { "Booking bag is empty" }
            val safeGuest = guestName.trim().ifBlank { "Safari Guest" }.take(100)
            val safeDate = visitDate.trim().take(32).ifBlank { "2026-12-30" }
            val safeVia = if (bookedVia == "voice") "voice" else "touch"

            val userDoc = db.collection("users").document(uid)
            val batch = db.batch()
            val receiptRef = userDoc.collection("orders").document()
            path = receiptRef.path

            val suffix = Random.nextInt(1000, 9999)
            val receiptCode = "WP-REC-${safeDate.takeLast(5).replace("-", "")}-$suffix"

            var sampleSubtotal = 0L
            var totalTickets = 0L
            val summaryParts = mutableListOf<String>()
            val categoryIds = mutableListOf<String>()

            items.forEach { item ->
                val catId = item.categoryId
                require(validateId(catId)) { "Invalid categoryId" }
                val valueCents = item.sampleTotalCents.coerceIn(0L, 1000000L)
                val count = item.totalTickets.coerceAtLeast(1)
                sampleSubtotal += valueCents
                totalTickets += count
                categoryIds.add(catId)
                summaryParts.add("${categoryTitleResolver(catId)} x$count")

                val passRef = userDoc.collection("passes").document()
                val shortCode = catId.take(4).uppercase(Locale.US)
                val passSuffix = Random.nextInt(1000, 9999)
                val passCode = "WP-$shortCode-${safeDate.takeLast(2)}-$passSuffix"
                batch.set(
                    passRef,
                    mapOf(
                        "categoryId" to catId,
                        "passCode" to passCode,
                        "visitDate" to safeDate,
                        "adultCount" to item.adultCount.coerceIn(0L, 20L),
                        "childCount" to item.childCount.coerceIn(0L, 20L),
                        "familyCount" to item.familyCount.coerceIn(0L, 10L),
                        "gateName" to gateNameResolver(catId).take(80),
                        "sampleValueCents" to valueCents,
                        "guestName" to safeGuest,
                        "bookedVia" to safeVia,
                        "status" to "ACTIVE",
                        "bookedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val bagRef = userDoc.collection("cart").document(catId)
                batch.delete(bagRef)
            }

            val summary = summaryParts.joinToString(", ").take(400)
            val safeIds = categoryIds.take(20)
            val clampedSubtotal = sampleSubtotal.coerceIn(0L, 5000000L)
            val clampedTickets = totalTickets.coerceIn(1L, 200L)

            batch.set(
                receiptRef,
                mapOf(
                    "receiptCode" to receiptCode,
                    "guestName" to safeGuest,
                    "visitDate" to safeDate,
                    "categorySummary" to summary,
                    "categoryIds" to safeIds,
                    "totalTickets" to clampedTickets,
                    "sampleSubtotalCents" to clampedSubtotal,
                    "amountDueCents" to 0L,
                    "bookingMode" to "complimentary_demo",
                    "bookedVia" to safeVia,
                    "status" to "CONFIRMED",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()

            Result.success(
                BookingReceipt(
                    id = receiptRef.id,
                    receiptCode = receiptCode,
                    guestName = safeGuest,
                    visitDate = safeDate,
                    categorySummary = summary,
                    categoryIds = safeIds,
                    totalTickets = clampedTickets,
                    sampleSubtotalCents = clampedSubtotal,
                    amountDueCents = 0L,
                    bookingMode = "complimentary_demo",
                    bookedVia = safeVia,
                    status = "CONFIRMED"
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelPass(passId: String): Result<Unit> {
        var path = "users/passes/$passId"
        return try {
            val uid = requireUserId()
            require(validateId(passId)) { "Invalid passId" }
            val ref = db.collection("users").document(uid).collection("passes").document(passId)
            path = ref.path
            ref.update(
                mapOf(
                    "status" to "CANCELLED",
                    "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun toggleTrackedAnimal(
        animalId: String,
        zoneId: String,
        categoryId: String,
        currentlyPinned: Boolean
    ): Result<Unit> {
        var path = "users/trackedAnimals/$animalId"
        return try {
            val uid = requireUserId()
            require(validateId(animalId)) { "Invalid animalId" }
            val ref = db.collection("users").document(uid).collection("trackedAnimals").document(animalId)
            path = ref.path
            if (currentlyPinned) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "animalId" to animalId,
                        "zoneId" to zoneId.take(64),
                        "categoryId" to categoryId.take(64),
                        "pinnedAt" to FieldValue.serverTimestamp()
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
}

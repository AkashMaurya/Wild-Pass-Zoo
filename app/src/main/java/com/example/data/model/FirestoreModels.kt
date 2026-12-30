package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val preferredLanguage: String = "en",
    val musicEnabled: Boolean = true,
    val musicVolume: Double = 0.65,
    val autoZoneMusic: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BookingBagItem(
    @DocumentId val id: String = "",
    val categoryId: String = "",
    val adultCount: Long = 1L,
    val childCount: Long = 0L,
    val familyCount: Long = 0L,
    val visitDate: String = "",
    val sampleUnitPriceCents: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val totalTickets: Int
        get() = (adultCount + childCount + familyCount).toInt()

    val sampleTotalCents: Long
        get() = adultCount * sampleUnitPriceCents +
            childCount * (sampleUnitPriceCents / 2L) +
            familyCount * (sampleUnitPriceCents * 3L)
}

@Keep
@IgnoreExtraProperties
data class BookedPass(
    @DocumentId val id: String = "",
    val categoryId: String = "",
    val passCode: String = "",
    val visitDate: String = "",
    val adultCount: Long = 1L,
    val childCount: Long = 0L,
    val familyCount: Long = 0L,
    val gateName: String = "",
    val sampleValueCents: Long = 0L,
    val guestName: String = "",
    val bookedVia: String = "touch",
    val status: String = "ACTIVE",
    @ServerTimestamp val bookedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val totalTickets: Int
        get() = (adultCount + childCount + familyCount).toInt()
}

@Keep
@IgnoreExtraProperties
data class BookingReceipt(
    @DocumentId val id: String = "",
    val receiptCode: String = "",
    val guestName: String = "",
    val visitDate: String = "",
    val categorySummary: String = "",
    val categoryIds: List<String> = emptyList(),
    val totalTickets: Long = 1L,
    val sampleSubtotalCents: Long = 0L,
    val amountDueCents: Long = 0L,
    val bookingMode: String = "complimentary_demo",
    val bookedVia: String = "touch",
    val status: String = "CONFIRMED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TrackedAnimal(
    @DocumentId val id: String = "",
    val animalId: String = "",
    val zoneId: String = "",
    val categoryId: String = "",
    @ServerTimestamp val pinnedAt: Timestamp? = null
)

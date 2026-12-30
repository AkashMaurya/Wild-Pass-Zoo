package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.ZoneMusicEngine
import com.example.data.catalog.AppLanguage
import com.example.data.catalog.SpeciesCategory
import com.example.data.catalog.ZooAnimal
import com.example.data.catalog.ZooCatalog
import com.example.data.catalog.localizedTitle
import com.example.data.model.BookedPass
import com.example.data.model.BookingBagItem
import com.example.data.model.BookingReceipt
import com.example.data.model.TrackedAnimal
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.ZooRepository
import com.example.map.LiveAnimalPosition
import com.example.map.ParkTelemetryEngine
import com.example.voice.VoiceAssistantManager
import com.example.voice.VoiceCommandParser
import com.example.voice.VoiceIntent
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class VisitDateOption(
    val isoDate: String,
    val dayShort: String,
    val dateShort: String
)

sealed interface BookingFlowState {
    data object Idle : BookingFlowState
    data object Processing : BookingFlowState
    data class Confirmed(val receipt: BookingReceipt) : BookingFlowState
    data class Error(val message: String) : BookingFlowState
}

data class VoiceUiState(
    val isListening: Boolean = false,
    val transcript: String = "",
    val lastIntentLabel: String? = null,
    val errorMessage: String? = null,
    val isSpeaking: Boolean = false
)

class ZooViewModel(
    private val repository: ZooRepository,
    private val musicEngine: ZoneMusicEngine,
    private val voiceManager: VoiceAssistantManager,
    private val currentUserId: String,
    private val guestDisplayName: String,
    private val guestEmail: String?,
    private val guestPhotoUrl: String?
) : ViewModel() {

    val visitDateOptions: List<VisitDateOption> = buildVisitDateOptions()

    private val _activeTab = MutableStateFlow(0)
    val activeTab: StateFlow<Int> = _activeTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedZoneFilter = MutableStateFlow<String?>(null)
    val selectedZoneFilter: StateFlow<String?> = _selectedZoneFilter.asStateFlow()

    private val _activeMusicZoneId = MutableStateFlow("dino_valley")
    val activeMusicZoneId: StateFlow<String> = _activeMusicZoneId.asStateFlow()

    private val _isMusicPlaying = MutableStateFlow(false)
    val isMusicPlaying: StateFlow<Boolean> = _isMusicPlaying.asStateFlow()

    private val _musicVolume = MutableStateFlow(0.65f)
    val musicVolume: StateFlow<Float> = _musicVolume.asStateFlow()

    private val _autoZoneMusic = MutableStateFlow(true)
    val autoZoneMusic: StateFlow<Boolean> = _autoZoneMusic.asStateFlow()

    private val _language = MutableStateFlow(AppLanguage.ENGLISH)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _selectedVisitDate = MutableStateFlow(visitDateOptions.first().isoDate)
    val selectedVisitDate: StateFlow<String> = _selectedVisitDate.asStateFlow()

    private val _bookingFlowState = MutableStateFlow<BookingFlowState>(BookingFlowState.Idle)
    val bookingFlowState: StateFlow<BookingFlowState> = _bookingFlowState.asStateFlow()

    private val _voiceState = MutableStateFlow(VoiceUiState())
    val voiceState: StateFlow<VoiceUiState> = _voiceState.asStateFlow()

    private val _selectedMapAnimalId = MutableStateFlow<String?>(null)
    val selectedMapAnimalId: StateFlow<String?> = _selectedMapAnimalId.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    // Reactive Firestore streams with two-tier CancellationException unwrapping
    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile()
        .map<UserProfile?, UiState<UserProfile?>> { profile ->
            if (profile != null) {
                val lang = AppLanguage.fromCode(profile.preferredLanguage)
                if (_language.value != lang) {
                    _language.value = lang
                    voiceManager.setLanguage(lang)
                }
                _musicVolume.value = profile.musicVolume.toFloat().coerceIn(0f, 1f)
                musicEngine.setVolume(_musicVolume.value)
                _autoZoneMusic.value = profile.autoZoneMusic
            }
            UiState.Success(profile)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Unable to load profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val bagState: StateFlow<UiState<List<BookingBagItem>>> = repository.observeBag()
        .map<List<BookingBagItem>, UiState<List<BookingBagItem>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Unable to load booking bag"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val passesState: StateFlow<UiState<List<BookedPass>>> = repository.observePasses()
        .map<List<BookedPass>, UiState<List<BookedPass>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Unable to load passes"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val receiptsState: StateFlow<UiState<List<BookingReceipt>>> = repository.observeReceipts()
        .map<List<BookingReceipt>, UiState<List<BookingReceipt>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Unable to load receipts"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val trackedAnimalsState: StateFlow<UiState<List<TrackedAnimal>>> = repository.observeTrackedAnimals()
        .map<List<TrackedAnimal>, UiState<List<TrackedAnimal>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Unable to load tracked animals"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val liveAnimalPositions: StateFlow<List<LiveAnimalPosition>> = ParkTelemetryEngine
        .observeLivePositions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        if (currentUserId.isNotBlank()) {
            viewModelScope.launch {
                repository.ensureProfileInitialized(
                    displayName = guestDisplayName,
                    email = guestEmail,
                    photoUrl = guestPhotoUrl
                )
            }
        }
        musicEngine.setTheme(ZooCatalog.zoneById(_activeMusicZoneId.value).musicTheme)
        musicEngine.setVolume(_musicVolume.value)
    }

    fun selectTab(tabIndex: Int) {
        _activeTab.value = tabIndex.coerceIn(0, 3)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setZoneFilter(zoneId: String?, switchMusic: Boolean = true) {
        _selectedZoneFilter.value = zoneId
        if (switchMusic && _autoZoneMusic.value && zoneId != null) {
            selectMusicZone(zoneId, autoStart = _isMusicPlaying.value)
        }
    }

    fun selectMusicZone(zoneId: String, autoStart: Boolean = true) {
        val zone = ZooCatalog.zoneById(zoneId)
        _activeMusicZoneId.value = zone.id
        musicEngine.setTheme(zone.musicTheme)
        if (autoStart) {
            _isMusicPlaying.value = true
            musicEngine.setPlaying(true)
        }
    }

    fun toggleMusicPlayback() {
        val next = !_isMusicPlaying.value
        _isMusicPlaying.value = next
        musicEngine.setPlaying(next)
        viewModelScope.launch {
            repository.updateMusicPreferences(musicEnabled = next)
        }
    }

    fun updateMusicVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _musicVolume.value = clamped
        musicEngine.setVolume(clamped)
        viewModelScope.launch {
            repository.updateMusicPreferences(musicVolume = clamped.toDouble())
        }
    }

    fun setAutoZoneMusic(enabled: Boolean) {
        _autoZoneMusic.value = enabled
        viewModelScope.launch {
            repository.updateMusicPreferences(autoZoneMusic = enabled)
        }
    }

    fun selectLanguage(lang: AppLanguage) {
        _language.value = lang
        voiceManager.setLanguage(lang)
        viewModelScope.launch {
            val result = repository.updateLanguage(lang.code)
            if (result.isFailure) {
                _snackbarMessage.emit("Language updated locally; cloud sync pending.")
            } else {
                _snackbarMessage.emit("${lang.nativeName} (${lang.badge})")
            }
        }
    }

    fun setVisitDate(isoDate: String) {
        _selectedVisitDate.value = isoDate
    }

    fun addOrIncrementCategoryPass(
        category: SpeciesCategory,
        bookedViaVoice: Boolean = false
    ) {
        val currentBag = (bagState.value as? UiState.Success)?.data.orEmpty()
        val existing = currentBag.firstOrNull { it.categoryId == category.id }
        val nextAdults = (existing?.adultCount?.toInt() ?: 0) + 1
        val children = existing?.childCount?.toInt() ?: 0
        val families = existing?.familyCount?.toInt() ?: 0
        viewModelScope.launch {
            val result = repository.upsertBagItem(
                categoryId = category.id,
                adultCount = nextAdults,
                childCount = children,
                familyCount = families,
                visitDate = _selectedVisitDate.value,
                sampleUnitPriceCents = category.sampleAdultPriceCents
            )
            if (result.isSuccess) {
                val title = category.localizedTitle(_language.value)
                _snackbarMessage.emit(
                    if (bookedViaVoice) "Added $title pass by voice (Free)"
                    else "Added $title pass to booking bag"
                )
            } else {
                _snackbarMessage.emit("Could not update booking bag. Please retry.")
            }
        }
    }

    fun updateBagItemCounts(
        item: BookingBagItem,
        adultCount: Int,
        childCount: Int,
        familyCount: Int
    ) {
        viewModelScope.launch {
            if (adultCount + childCount + familyCount <= 0) {
                repository.removeBagItem(item.categoryId)
            } else {
                repository.upsertBagItem(
                    categoryId = item.categoryId,
                    adultCount = adultCount,
                    childCount = childCount,
                    familyCount = familyCount,
                    visitDate = _selectedVisitDate.value,
                    sampleUnitPriceCents = item.sampleUnitPriceCents
                )
            }
        }
    }

    fun removeBagItem(categoryId: String) {
        viewModelScope.launch {
            repository.removeBagItem(categoryId)
        }
    }

    fun confirmFreeBooking(bookedVia: String = "touch") {
        val items = (bagState.value as? UiState.Success)?.data.orEmpty()
        if (items.isEmpty()) {
            _bookingFlowState.value = BookingFlowState.Error("Your booking bag is empty.")
            return
        }
        viewModelScope.launch {
            _bookingFlowState.value = BookingFlowState.Processing
            delay(850L) // Brief realistic ticket-issuing feedback
            val result = repository.confirmFreeBooking(
                items = items,
                guestName = guestDisplayName.ifBlank { "Safari Guest" },
                visitDate = _selectedVisitDate.value,
                gateNameResolver = { ZooCatalog.categoryById(it).gateName },
                categoryTitleResolver = { ZooCatalog.categoryById(it).localizedTitle(_language.value) },
                bookedVia = bookedVia
            )
            result.fold(
                onSuccess = { receipt ->
                    _bookingFlowState.value = BookingFlowState.Confirmed(receipt)
                    voiceManager.speak("Booking confirmed! Your free safari passes are ready.")
                },
                onFailure = {
                    _bookingFlowState.value = BookingFlowState.Error("Could not complete booking right now. Check connection and try again.")
                }
            )
        }
    }

    fun resetBookingFlow() {
        _bookingFlowState.value = BookingFlowState.Idle
    }

    fun cancelPass(passId: String) {
        viewModelScope.launch {
            val result = repository.cancelPass(passId)
            if (result.isSuccess) {
                _snackbarMessage.emit("Pass cancelled")
            } else {
                _snackbarMessage.emit("Unable to cancel pass right now")
            }
        }
    }

    fun toggleTrackedAnimal(animal: ZooAnimal, currentlyPinned: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleTrackedAnimal(
                animalId = animal.id,
                zoneId = animal.zoneId,
                categoryId = animal.categoryId,
                currentlyPinned = currentlyPinned
            )
            if (result.isSuccess) {
                _snackbarMessage.emit(
                    if (currentlyPinned) "Unpinned ${animal.defaultName}"
                    else "Following ${animal.defaultName} live"
                )
            }
        }
    }

    fun focusAnimalOnMap(animal: ZooAnimal) {
        _selectedMapAnimalId.value = animal.id
        _selectedZoneFilter.value = animal.zoneId
        if (_autoZoneMusic.value) {
            selectMusicZone(animal.zoneId, autoStart = _isMusicPlaying.value)
        }
        _activeTab.value = 1
    }

    fun clearSelectedMapAnimal() {
        _selectedMapAnimalId.value = null
    }

    fun selectMapAnimal(animalId: String?) {
        _selectedMapAnimalId.value = animalId
        if (animalId != null && _autoZoneMusic.value) {
            ZooCatalog.animalById(animalId)?.let { animal ->
                selectMusicZone(animal.zoneId, autoStart = _isMusicPlaying.value)
            }
        }
    }

    fun speakText(text: String) {
        _voiceState.value = _voiceState.value.copy(isSpeaking = true)
        voiceManager.speak(text) {
            _voiceState.value = _voiceState.value.copy(isSpeaking = false)
        }
    }

    fun stopSpeaking() {
        voiceManager.stopSpeaking()
        _voiceState.value = _voiceState.value.copy(isSpeaking = false)
    }

    fun startVoiceListening(onOpenBookingBag: () -> Unit) {
        _voiceState.value = VoiceUiState(isListening = true, transcript = "", errorMessage = null)
        voiceManager.startListening(
            onPartial = { partial ->
                _voiceState.value = _voiceState.value.copy(transcript = partial)
            },
            onResult = { finalText ->
                _voiceState.value = _voiceState.value.copy(isListening = false, transcript = finalText)
                executeVoiceCommand(finalText, onOpenBookingBag)
            },
            onError = { err ->
                _voiceState.value = _voiceState.value.copy(isListening = false, errorMessage = err)
            }
        )
    }

    fun stopVoiceListening() {
        voiceManager.stopListening()
        _voiceState.value = _voiceState.value.copy(isListening = false)
    }

    fun executeVoiceCommand(rawCommand: String, onOpenBookingBag: () -> Unit) {
        val intent = VoiceCommandParser.parse(rawCommand, _language.value)
        when (intent) {
            is VoiceIntent.Search -> {
                _searchQuery.value = intent.query
                _activeTab.value = 0
                _voiceState.value = _voiceState.value.copy(
                    transcript = rawCommand,
                    lastIntentLabel = "Search: ${intent.query}",
                    errorMessage = null
                )
                speakText("Showing results for ${intent.query}")
            }
            is VoiceIntent.BookCategory -> {
                val category = ZooCatalog.categoryById(intent.categoryId)
                addOrIncrementCategoryPass(category, bookedViaVoice = true)
                _voiceState.value = _voiceState.value.copy(
                    transcript = rawCommand,
                    lastIntentLabel = "Added ${category.localizedTitle(_language.value)} Pass",
                    errorMessage = null
                )
                speakText("Added ${category.localizedTitle(_language.value)} free pass to your booking bag.")
                onOpenBookingBag()
            }
            VoiceIntent.ConfirmBooking -> {
                _voiceState.value = _voiceState.value.copy(
                    transcript = rawCommand,
                    lastIntentLabel = "Confirming Free Booking",
                    errorMessage = null
                )
                onOpenBookingBag()
                confirmFreeBooking(bookedVia = "voice")
            }
            is VoiceIntent.SwitchZoneMusic -> {
                selectMusicZone(intent.zoneId, autoStart = true)
                val zone = ZooCatalog.zoneById(intent.zoneId)
                _voiceState.value = _voiceState.value.copy(
                    transcript = rawCommand,
                    lastIntentLabel = "Playing ${zone.musicTheme.displayTitle}",
                    errorMessage = null
                )
            }
            is VoiceIntent.SetMusicPlaying -> {
                if (_isMusicPlaying.value != intent.playing) toggleMusicPlayback()
                _voiceState.value = _voiceState.value.copy(
                    transcript = rawCommand,
                    lastIntentLabel = if (intent.playing) "Music resumed" else "Music paused",
                    errorMessage = null
                )
            }
            is VoiceIntent.NavigateTab -> {
                _activeTab.value = intent.tabIndex
                _voiceState.value = _voiceState.value.copy(
                    transcript = rawCommand,
                    lastIntentLabel = "Opened tab",
                    errorMessage = null
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        musicEngine.release()
        voiceManager.release()
    }

    private fun buildVisitDateOptions(): List<VisitDateOption> {
        val cal = Calendar.getInstance()
        val isoFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayFmt = SimpleDateFormat("EEE", Locale.US)
        val dateFmt = SimpleDateFormat("MMM d", Locale.US)
        return (0..6).map { offset ->
            val c = cal.clone() as Calendar
            c.add(Calendar.DAY_OF_YEAR, offset)
            VisitDateOption(
                isoDate = isoFmt.format(c.time),
                dayShort = if (offset == 0) "Today" else dayFmt.format(c.time),
                dateShort = dateFmt.format(c.time)
            )
        }
    }
}

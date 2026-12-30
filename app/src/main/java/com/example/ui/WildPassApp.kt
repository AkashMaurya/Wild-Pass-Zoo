package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.ZoneMusicEngine
import com.example.auth.performSignOut
import com.example.data.catalog.ZooCatalog
import com.example.data.catalog.uiStringsFor
import com.example.data.model.UiState
import com.example.data.repository.ZooRepository
import com.example.ui.components.LanguagePickerSheet
import com.example.ui.components.MiniMusicPlayer
import com.example.ui.components.VoiceCommandSheet
import com.example.ui.screens.BookingBagSheet
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.MyPassesScreen
import com.example.ui.screens.ParkMapScreen
import com.example.ui.screens.SettingsScreen
import com.example.viewmodel.ZooViewModel
import com.example.voice.VoiceAssistantManager
import com.google.firebase.auth.FirebaseUser

@Composable
fun WildPassApp(
    user: FirebaseUser,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: ZooViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                ZooViewModel(
                    repository = ZooRepository(context),
                    musicEngine = ZoneMusicEngine(),
                    voiceManager = VoiceAssistantManager(context),
                    currentUserId = user.uid,
                    guestDisplayName = user.displayName ?: "Safari Explorer",
                    guestEmail = user.email,
                    guestPhotoUrl = user.photoUrl?.toString()
                )
            }
        }
    )

    val language by vm.language.collectAsStateWithLifecycle()
    val strings = remember(language) { uiStringsFor(language) }
    val activeTab by vm.activeTab.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val selectedZoneFilter by vm.selectedZoneFilter.collectAsStateWithLifecycle()
    val activeMusicZoneId by vm.activeMusicZoneId.collectAsStateWithLifecycle()
    val isMusicPlaying by vm.isMusicPlaying.collectAsStateWithLifecycle()
    val musicVolume by vm.musicVolume.collectAsStateWithLifecycle()
    val autoZoneMusic by vm.autoZoneMusic.collectAsStateWithLifecycle()
    val bagState by vm.bagState.collectAsStateWithLifecycle()
    val passesState by vm.passesState.collectAsStateWithLifecycle()
    val receiptsState by vm.receiptsState.collectAsStateWithLifecycle()
    val trackedState by vm.trackedAnimalsState.collectAsStateWithLifecycle()
    val livePositions by vm.liveAnimalPositions.collectAsStateWithLifecycle()
    val selectedMapAnimalId by vm.selectedMapAnimalId.collectAsStateWithLifecycle()
    val selectedVisitDate by vm.selectedVisitDate.collectAsStateWithLifecycle()
    val bookingFlowState by vm.bookingFlowState.collectAsStateWithLifecycle()
    val voiceState by vm.voiceState.collectAsStateWithLifecycle()

    var showLanguageSheet by remember { mutableStateOf(false) }
    var showVoiceSheet by remember { mutableStateOf(false) }
    var showBookingSheet by remember { mutableStateOf(false) }

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted) {
            vm.startVoiceListening(onOpenBookingBag = { showBookingSheet = true })
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(vm) {
        vm.snackbarMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Back handler returns from secondary tabs to Explore
    BackHandler(enabled = activeTab != 0) {
        vm.selectTab(0)
    }

    val bagItems = (bagState as? UiState.Success)?.data.orEmpty()
    val bagCount = bagItems.sumOf { it.totalTickets }
    val bookedCategoryIds = remember(passesState) {
        (passesState as? UiState.Success)?.data
            ?.filter { it.status == "ACTIVE" }
            ?.map { it.categoryId }
            ?.toSet()
            .orEmpty()
    }
    val pinnedAnimalIds = remember(trackedState) {
        (trackedState as? UiState.Success)?.data?.map { it.animalId }?.toSet().orEmpty()
    }

    val navLabels = listOf(strings.navExplore, strings.navMap, strings.navPasses, strings.navSettings)
    val navIconsSelected = listOf(Icons.Rounded.Explore, Icons.Rounded.Map, Icons.Rounded.ConfirmationNumber, Icons.Rounded.Settings)
    val navIconsUnselected = listOf(Icons.Outlined.Explore, Icons.Outlined.Map, Icons.Outlined.ConfirmationNumber, Icons.Outlined.Settings)

    val layoutDir = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 600.dp

            val nextMusicZoneAction: () -> Unit = {
                val idx = ZooCatalog.zones.indexOfFirst { it.id == activeMusicZoneId }
                val next = ZooCatalog.zones[(idx + 1) % ZooCatalog.zones.size]
                vm.selectMusicZone(next.id, autoStart = true)
            }

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!isExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            MiniMusicPlayer(
                                zoneId = activeMusicZoneId,
                                isPlaying = isMusicPlaying,
                                strings = strings,
                                language = language,
                                onTogglePlay = vm::toggleMusicPlayback,
                                onNextZone = nextMusicZoneAction,
                                onOpenSettings = { vm.selectTab(3) }
                            )
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                            ) {
                                navLabels.forEachIndexed { idx, label ->
                                    val selected = activeTab == idx
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { vm.selectTab(idx) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) navIconsSelected[idx] else navIconsUnselected[idx],
                                                contentDescription = label
                                            )
                                        },
                                        label = { Text(label, maxLines = 1) },
                                        modifier = Modifier.testTag("nav_tab_$idx")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isExpanded) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ) {
                            navLabels.forEachIndexed { idx, label ->
                                val selected = activeTab == idx
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { vm.selectTab(idx) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) navIconsSelected[idx] else navIconsUnselected[idx],
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier.testTag("rail_tab_$idx")
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            when (activeTab) {
                                0 -> ExploreScreen(
                                    language = language,
                                    strings = strings,
                                    searchQuery = searchQuery,
                                    selectedZoneFilter = selectedZoneFilter,
                                    activeMusicZoneId = activeMusicZoneId,
                                    isMusicPlaying = isMusicPlaying,
                                    bookedCategoryIds = bookedCategoryIds,
                                    bagCount = bagCount,
                                    onSearchChange = vm::setSearchQuery,
                                    onZoneFilterChange = vm::setZoneFilter,
                                    onOpenVoice = { showVoiceSheet = true },
                                    onOpenLanguage = { showLanguageSheet = true },
                                    onOpenBag = {
                                        vm.resetBookingFlow()
                                        showBookingSheet = true
                                    },
                                    onBookCategory = { cat -> vm.addOrIncrementCategoryPass(cat) },
                                    onReadAloud = vm::speakText,
                                    onPlayZoneTheme = { vm.selectMusicZone(it, autoStart = true) },
                                    onTrackAnimalOnMap = vm::focusAnimalOnMap
                                )
                                1 -> ParkMapScreen(
                                    livePositions = livePositions,
                                    selectedZoneFilter = selectedZoneFilter,
                                    selectedAnimalId = selectedMapAnimalId,
                                    pinnedAnimalIds = pinnedAnimalIds,
                                    language = language,
                                    strings = strings,
                                    onSelectZone = { vm.setZoneFilter(it, switchMusic = false) },
                                    onSelectAnimal = vm::selectMapAnimal,
                                    onTogglePinAnimal = vm::toggleTrackedAnimal,
                                    onReadAloud = vm::speakText,
                                    onBookCategory = { cat ->
                                        vm.addOrIncrementCategoryPass(cat)
                                        vm.resetBookingFlow()
                                        showBookingSheet = true
                                    },
                                    onPlayZoneMusic = { vm.selectMusicZone(it, autoStart = true) }
                                )
                                2 -> MyPassesScreen(
                                    passesState = passesState,
                                    receiptsState = receiptsState,
                                    trackedState = trackedState,
                                    language = language,
                                    strings = strings,
                                    onCancelPass = vm::cancelPass,
                                    onTrackAnimalOnMap = vm::focusAnimalOnMap,
                                    onUnpinAnimal = { vm.toggleTrackedAnimal(it, currentlyPinned = true) }
                                )
                                else -> SettingsScreen(
                                    guestName = user.displayName ?: "Safari Explorer",
                                    guestEmail = user.email,
                                    language = language,
                                    strings = strings,
                                    activeMusicZoneId = activeMusicZoneId,
                                    isMusicPlaying = isMusicPlaying,
                                    musicVolume = musicVolume,
                                    autoZoneMusic = autoZoneMusic,
                                    onOpenLanguagePicker = { showLanguageSheet = true },
                                    onSelectMusicZone = { vm.selectMusicZone(it, autoStart = true) },
                                    onToggleMusic = vm::toggleMusicPlayback,
                                    onVolumeChange = vm::updateMusicVolume,
                                    onAutoZoneMusicChange = vm::setAutoZoneMusic,
                                    onSignOut = {
                                        performSignOut(
                                            credentialManager = credentialManager,
                                            scope = scope,
                                            onComplete = onSignedOut
                                        )
                                    }
                                )
                            }
                        }

                        if (isExpanded) {
                            MiniMusicPlayer(
                                zoneId = activeMusicZoneId,
                                isPlaying = isMusicPlaying,
                                strings = strings,
                                language = language,
                                onTogglePlay = vm::toggleMusicPlayback,
                                onNextZone = nextMusicZoneAction,
                                onOpenSettings = { vm.selectTab(3) }
                            )
                        }
                    }
                }
            }

            if (showLanguageSheet) {
                LanguagePickerSheet(
                    currentLanguage = language,
                    title = strings.settingsLanguage,
                    onSelect = vm::selectLanguage,
                    onDismiss = { showLanguageSheet = false }
                )
            }

            if (showVoiceSheet) {
                VoiceCommandSheet(
                    state = voiceState,
                    strings = strings,
                    hasMicPermission = hasMicPermission,
                    onRequestMicPermission = {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    onStartListening = {
                        vm.startVoiceListening(onOpenBookingBag = {
                            showVoiceSheet = false
                            vm.resetBookingFlow()
                            showBookingSheet = true
                        })
                    },
                    onStopListening = vm::stopVoiceListening,
                    onQuickCommand = { cmd ->
                        vm.executeVoiceCommand(cmd, onOpenBookingBag = {
                            showVoiceSheet = false
                            showBookingSheet = true
                        })
                    },
                    onDismiss = { showVoiceSheet = false }
                )
            }

            if (showBookingSheet) {
                BookingBagSheet(
                    items = bagItems,
                    visitDateOptions = vm.visitDateOptions,
                    selectedVisitDate = selectedVisitDate,
                    guestName = user.displayName ?: "Safari Explorer",
                    language = language,
                    strings = strings,
                    bookingState = bookingFlowState,
                    onSelectDate = vm::setVisitDate,
                    onUpdateCounts = vm::updateBagItemCounts,
                    onRemove = vm::removeBagItem,
                    onConfirmBooking = { vm.confirmFreeBooking(bookedVia = "touch") },
                    onViewPasses = {
                        showBookingSheet = false
                        vm.resetBookingFlow()
                        vm.selectTab(2)
                    },
                    onDismiss = {
                        showBookingSheet = false
                        vm.resetBookingFlow()
                    }
                )
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.AppLanguage
import com.example.data.catalog.SpeciesCategory
import com.example.data.catalog.UiStrings
import com.example.data.catalog.ZooAnimal
import com.example.data.catalog.ZooCatalog
import com.example.data.catalog.formatSampleFare
import com.example.data.catalog.localizedName
import com.example.data.catalog.localizedSubtitle
import com.example.data.catalog.localizedSummary
import com.example.data.catalog.localizedTitle
import com.example.ui.components.ZoneArtwork
import com.example.ui.theme.CanopyDeep
import com.example.ui.theme.SavannahGold
import com.example.ui.theme.StatusLiveGreen
import com.example.ui.theme.TabularNumericStyle
import java.util.Locale

@Composable
fun ExploreScreen(
    language: AppLanguage,
    strings: UiStrings,
    searchQuery: String,
    selectedZoneFilter: String?,
    activeMusicZoneId: String,
    isMusicPlaying: Boolean,
    bookedCategoryIds: Set<String>,
    bagCount: Int,
    onSearchChange: (String) -> Unit,
    onZoneFilterChange: (String?) -> Unit,
    onOpenVoice: () -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenBag: () -> Unit,
    onBookCategory: (SpeciesCategory) -> Unit,
    onReadAloud: (String) -> Unit,
    onPlayZoneTheme: (String) -> Unit,
    onTrackAnimalOnMap: (ZooAnimal) -> Unit,
    modifier: Modifier = Modifier
) {
    var detailCategory by remember { mutableStateOf<SpeciesCategory?>(null) }

    val filteredCategories = remember(searchQuery, selectedZoneFilter, language) {
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        ZooCatalog.categories.filter { cat ->
            val matchesZone = selectedZoneFilter == null || cat.zoneId == selectedZoneFilter
            if (!matchesZone) return@filter false
            if (q.isBlank()) return@filter true
            val animalsInCat = ZooCatalog.animalsInCategory(cat.id)
            cat.defaultTitle.lowercase(Locale.ROOT).contains(q) ||
                cat.localizedTitle(language).lowercase(Locale.ROOT).contains(q) ||
                cat.defaultSubtitle.lowercase(Locale.ROOT).contains(q) ||
                cat.keywords.any { it.lowercase(Locale.ROOT).contains(q) } ||
                animalsInCat.any { a ->
                    a.defaultName.lowercase(Locale.ROOT).contains(q) ||
                        a.scientificName.lowercase(Locale.ROOT).contains(q) ||
                        a.keywords.any { it.lowercase(Locale.ROOT).contains(q) }
                }
        }
    }

    val matchingAnimals = remember(searchQuery, language) {
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        if (q.length < 2) emptyList()
        else ZooCatalog.animals.filter { a ->
            a.defaultName.lowercase(Locale.ROOT).contains(q) ||
                a.scientificName.lowercase(Locale.ROOT).contains(q) ||
                a.keywords.any { it.lowercase(Locale.ROOT).contains(q) }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "WildPass Zoo",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = strings.heroSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = onOpenLanguage,
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.testTag("explore_language_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Language,
                                contentDescription = strings.settingsLanguage,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                language.badge,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.width(4.dp))
                    IconButton(
                        onClick = onOpenBag,
                        modifier = Modifier.testTag("explore_bag_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (bagCount > 0) {
                                    Badge(containerColor = MaterialTheme.colorScheme.tertiary) {
                                        Text(bagCount.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(
                                Icons.Rounded.ShoppingBag,
                                contentDescription = strings.bagTitle,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        // Search Bar with Voice Search & Booking Mic Button
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        strings.searchPlaceholder,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (searchQuery.isNotBlank()) {
                            IconButton(
                                onClick = { onSearchChange("") },
                                modifier = Modifier.testTag("search_clear_button")
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = strings.clearSearch, modifier = Modifier.size(20.dp))
                            }
                        }
                        IconButton(
                            onClick = onOpenVoice,
                            modifier = Modifier.testTag("search_voice_mic_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Mic,
                                    contentDescription = strings.voiceTitle,
                                    tint = SavannahGold,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("animal_search_input")
            )
        }

        // Quick matching animals strip when searching
        item {
            AnimatedVisibility(visible = matchingAnimals.isNotEmpty()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "${matchingAnimals.size} matching animals",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(matchingAnimals, key = { it.id }) { animal ->
                            Surface(
                                onClick = { onTrackAnimalOnMap(animal) },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.testTag("search_animal_chip_${animal.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(animal.emoji, style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.width(6.dp))
                                    Text(animal.defaultName, style = MaterialTheme.typography.labelLarge)
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Featured Dino Valley Hero Banner
        item {
            val dinoZone = ZooCatalog.zoneById("dino_valley")
            val dinoCategory = ZooCatalog.categoryById("dinosaurs")
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { detailCategory = dinoCategory }
                    .testTag("hero_dino_banner"),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9.2f)
                ) {
                    ZoneArtwork(
                        zoneId = dinoZone.id,
                        imageRes = dinoZone.imageRes,
                        contentDescription = dinoZone.localizedName(language),
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0x220E1D15), Color(0x660E1D15), Color(0xDD0C1A12))
                                )
                            )
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color(0xBB1B3B2B),
                        border = BorderStroke(1.dp, SavannahGold.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = strings.freeForAllBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = SavannahGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        onClick = { onPlayZoneTheme(dinoZone.id) },
                        shape = CircleShape,
                        color = Color(0xCC1B3B2B),
                        border = BorderStroke(1.dp, SavannahGold),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .testTag("hero_play_dino_music")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = SavannahGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isMusicPlaying && activeMusicZoneId == dinoZone.id) "Playing" else "Dino Theme",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = dinoZone.localizedName(language),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color(0xFFFAF6EE)
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = dinoZone.musicTheme.displayTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = SavannahGold
                            )
                            Spacer(Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(StatusLiveGreen)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "3 Live Exhibits",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFEAE5D9)
                            )
                        }
                    }
                }
            }
        }

        // Zone Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedZoneFilter == null,
                        onClick = { onZoneFilterChange(null) },
                        label = { Text(strings.allZones) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("zone_chip_all")
                    )
                }
                items(ZooCatalog.zones, key = { it.id }) { zone ->
                    FilterChip(
                        selected = selectedZoneFilter == zone.id,
                        onClick = { onZoneFilterChange(zone.id) },
                        label = { Text(zone.localizedName(language), maxLines = 1) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(zone.accentColor)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = zone.accentColor,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("zone_chip_${zone.id}")
                    )
                }
            }
        }

        // Category Cards
        if (filteredCategories.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("No matching species or zones", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Try \"lion\", \"dino\", \"ocean\", or tap the mic to search by voice.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredCategories, key = { it.id }) { category ->
                SpeciesCategoryCard(
                    category = category,
                    language = language,
                    strings = strings,
                    isBooked = category.id in bookedCategoryIds,
                    onOpenDetails = {
                        detailCategory = category
                        onPlayZoneTheme(category.zoneId)
                    },
                    onBook = { onBookCategory(category) },
                    onListen = {
                        onReadAloud("${category.localizedTitle(language)}. ${category.localizedSubtitle(language)}")
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }

    detailCategory?.let { category ->
        CategoryDetailSheet(
            category = category,
            language = language,
            strings = strings,
            isBooked = category.id in bookedCategoryIds,
            onBook = { onBookCategory(category) },
            onReadAloud = onReadAloud,
            onTrackAnimal = { animal ->
                detailCategory = null
                onTrackAnimalOnMap(animal)
            },
            onPlayTheme = { onPlayZoneTheme(category.zoneId) },
            onDismiss = { detailCategory = null }
        )
    }
}

@Composable
private fun SpeciesCategoryCard(
    category: SpeciesCategory,
    language: AppLanguage,
    strings: UiStrings,
    isBooked: Boolean,
    onOpenDetails: () -> Unit,
    onBook: () -> Unit,
    onListen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val zone = ZooCatalog.zoneById(category.zoneId)
    val animalCount = ZooCatalog.animalsInCategory(category.id).size

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpenDetails() }
            .testTag("category_card_${category.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                ZoneArtwork(
                    zoneId = zone.id,
                    imageRes = category.imageRes,
                    contentDescription = category.localizedTitle(language),
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, Color(0xAA0C1A12)))
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = category.accentColor.copy(alpha = 0.92f)
                    ) {
                        Text(
                            text = strings.speciesCountFmt.format(animalCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (isBooked) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SavannahGold
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CanopyDeep, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = strings.bookedBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CanopyDeep,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                IconButton(
                    onClick = onListen,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .testTag("listen_category_${category.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xBB1B3B2B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.VolumeUp,
                            contentDescription = strings.listenLabel,
                            tint = SavannahGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = zone.localizedName(language),
                    style = MaterialTheme.typography.labelMedium,
                    color = SavannahGold,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = category.localizedTitle(language),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = category.localizedSubtitle(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = formatSampleFare(category.sampleAdultPriceCents),
                            style = TabularNumericStyle.copy(
                                fontSize = MaterialTheme.typography.bodySmall.fontSize,
                                textDecoration = TextDecoration.LineThrough
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = strings.freePassLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = onBook,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("book_category_${category.id}")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.bookPass, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryDetailSheet(
    category: SpeciesCategory,
    language: AppLanguage,
    strings: UiStrings,
    isBooked: Boolean,
    onBook: () -> Unit,
    onReadAloud: (String) -> Unit,
    onTrackAnimal: (ZooAnimal) -> Unit,
    onPlayTheme: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val zone = ZooCatalog.zoneById(category.zoneId)
    val animals = ZooCatalog.animalsInCategory(category.id)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(zone.localizedName(language), style = MaterialTheme.typography.labelMedium, color = zone.accentColor)
                    Text(category.localizedTitle(language), style = MaterialTheme.typography.headlineMedium)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.closeLabel)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                category.localizedSubtitle(language),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onPlayTheme,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(zone.musicTheme.moodTag, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = { onReadAloud("${category.localizedTitle(language)}. ${category.localizedSubtitle(language)}") },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.listenLabel)
                }
            }
            Spacer(Modifier.height(14.dp))
            animals.forEach { animal ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(zone.accentColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(animal.emoji, style = MaterialTheme.typography.headlineSmall)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(animal.defaultName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${animal.habitatLabel} • ${animal.conservationStatus}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onReadAloud(animal.localizedSummary(language)) }) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = strings.listenLabel, tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onTrackAnimal(animal) }) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = strings.trackOnMap, tint = MaterialTheme.colorScheme.tertiary)
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = {
                    onBook()
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("detail_book_pass_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (isBooked) "Book Another Free Pass" else "${strings.bookPass} (${strings.freePassLabel})")
            }
        }
    }
}

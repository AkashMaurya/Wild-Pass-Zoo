package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.catalog.AppLanguage
import com.example.data.catalog.SpeciesCategory
import com.example.data.catalog.UiStrings
import com.example.data.catalog.ZooAnimal
import com.example.data.catalog.ZooCatalog
import com.example.data.catalog.localizedName
import com.example.data.catalog.localizedSummary
import com.example.map.AnimalActivity
import com.example.map.LiveAnimalPosition
import com.example.ui.components.ZoneArtwork
import com.example.ui.theme.CanopyDeep
import com.example.ui.theme.SavannahGold
import com.example.ui.theme.StatusFeedingCoral
import com.example.ui.theme.StatusLiveGreen
import com.example.ui.theme.StatusRestingAmber
import com.example.ui.theme.TabularNumericStyle
import kotlin.math.roundToInt

@Composable
fun ParkMapScreen(
    livePositions: List<LiveAnimalPosition>,
    selectedZoneFilter: String?,
    selectedAnimalId: String?,
    pinnedAnimalIds: Set<String>,
    language: AppLanguage,
    strings: UiStrings,
    onSelectZone: (String?) -> Unit,
    onSelectAnimal: (String?) -> Unit,
    onTogglePinAnimal: (ZooAnimal, Boolean) -> Unit,
    onReadAloud: (String) -> Unit,
    onBookCategory: (SpeciesCategory) -> Unit,
    onPlayZoneMusic: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    val pulse by rememberInfiniteTransition(label = "livePulse").animateFloat(
        initialValue = 0.7f, targetValue = 1.45f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "p"
    )

    val visibleAnimals = remember(livePositions, selectedZoneFilter) {
        if (selectedZoneFilter == null) livePositions
        else livePositions.filter { it.animal.zoneId == selectedZoneFilter }
    }

    val selectedLive = remember(livePositions, selectedAnimalId) {
        livePositions.firstOrNull { it.animal.id == selectedAnimalId }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Header + Live Telemetry Badge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.navMap, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(StatusLiveGreen)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${strings.liveTelemetryBadge} • ${visibleAnimals.size} animals",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CanopyDeep
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = SavannahGold, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "Tap zone for music",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFAF6EE)
                    )
                }
            }
        }

        // Zone Filter Strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedZoneFilter == null,
                    onClick = { onSelectZone(null) },
                    label = { Text(strings.allZones) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
            items(ZooCatalog.zones, key = { it.id }) { zone ->
                FilterChip(
                    selected = selectedZoneFilter == zone.id,
                    onClick = {
                        onSelectZone(zone.id)
                        onPlayZoneMusic(zone.id)
                    },
                    label = { Text(zone.localizedName(language), maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = zone.accentColor,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("map_zone_chip_${zone.id}")
                )
            }
        }

        // Interactive Pan & Zoom Park Map
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFDDE7D5))
                .clipToBounds()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val newScale = (scale * zoom).coerceIn(1f, 2.8f)
                        scale = newScale
                        val maxX = size.width * (newScale - 1f) / 2f
                        val maxY = size.height * (newScale - 1f) / 2f
                        offset = Offset(
                            x = (offset.x + pan.x).coerceIn(-maxX, maxX),
                            y = (offset.y + pan.y).coerceIn(-maxY, maxY)
                        )
                    }
                }
                .testTag("interactive_park_map")
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y
                    )
            ) {
                val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
                val heightPx = with(LocalDensity.current) { maxHeight.toPx() }

                // Base Illustrated Safari Park Map Canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Lush parchment-meadow terrain gradient
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFFD9E5CE), Color(0xFFCCE0C1), Color(0xFFC3D9BA))
                        )
                    )

                    // Subtle topographic contour rings
                    drawCircle(
                        color = Color(0x285E7D54),
                        radius = w * 0.45f,
                        center = Offset(w * 0.15f, h * 0.15f),
                        style = Stroke(width = 3f)
                    )
                    drawCircle(
                        color = Color(0x285E7D54),
                        radius = w * 0.55f,
                        center = Offset(w * 0.85f, h * 0.80f),
                        style = Stroke(width = 3f)
                    )

                    // Winding main expedition pathways
                    val pathStroke = Stroke(
                        width = w * 0.042f,
                        cap = StrokeCap.Round,
                        join = androidx.compose.ui.graphics.StrokeJoin.Round
                    )
                    val mainTrail = Path().apply {
                        moveTo(w * 0.50f, h * 0.96f)
                        lineTo(w * 0.50f, h * 0.09f)
                        moveTo(w * 0.08f, h * 0.41f)
                        cubicTo(w * 0.35f, h * 0.44f, w * 0.65f, h * 0.39f, w * 0.92f, h * 0.42f)
                        moveTo(w * 0.08f, h * 0.70f)
                        cubicTo(w * 0.36f, h * 0.68f, w * 0.64f, h * 0.73f, w * 0.92f, h * 0.70f)
                    }
                    drawPath(mainTrail, color = Color(0xFFEFE6CE), style = pathStroke)
                    drawPath(
                        mainTrail,
                        color = Color(0x558B7355),
                        style = Stroke(width = 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f)))
                    )

                    // Draw the 6 themed zone habitats
                    ZooCatalog.zones.forEach { zone ->
                        val isSelected = selectedZoneFilter == null || selectedZoneFilter == zone.id
                        val alpha = if (isSelected) 0.36f else 0.14f
                        val left = (zone.center.x - zone.width / 2f) * w
                        val top = (zone.center.y - zone.height / 2f) * h
                        val zw = zone.width * w
                        val zh = zone.height * h

                        drawRoundRect(
                            color = zone.accentColor.copy(alpha = alpha),
                            topLeft = Offset(left, top),
                            size = Size(zw, zh),
                            cornerRadius = CornerRadius(32f, 32f)
                        )
                        drawRoundRect(
                            color = zone.accentColor.copy(alpha = if (isSelected) 0.9f else 0.4f),
                            topLeft = Offset(left, top),
                            size = Size(zw, zh),
                            cornerRadius = CornerRadius(32f, 32f),
                            style = Stroke(width = if (selectedZoneFilter == zone.id) 6f else 3f)
                        )
                    }

                    // Central Oasis Lagoon
                    drawOval(
                        color = Color(0xAA2997B3),
                        topLeft = Offset(w * 0.43f, h * 0.38f),
                        size = Size(w * 0.14f, h * 0.08f)
                    )
                    drawOval(
                        color = Color(0x55FFFFFF),
                        topLeft = Offset(w * 0.45f, h * 0.395f),
                        size = Size(w * 0.07f, h * 0.025f)
                    )
                }

                // Tappable Zone Labels
                ZooCatalog.zones.forEach { zone ->
                    val labelX = (zone.center.x * widthPx - with(LocalDensity.current) { 58.dp.toPx() }).roundToInt()
                    val labelY = ((zone.center.y - zone.height / 2f) * heightPx + with(LocalDensity.current) { 6.dp.toPx() }).roundToInt()
                    Surface(
                        onClick = {
                            onSelectZone(if (selectedZoneFilter == zone.id) null else zone.id)
                            onPlayZoneMusic(zone.id)
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = zone.accentColor.copy(alpha = 0.90f),
                        modifier = Modifier
                            .offset { IntOffset(labelX.coerceAtLeast(8), labelY.coerceAtLeast(8)) }
                            .testTag("map_zone_label_${zone.id}")
                    ) {
                        Text(
                            text = zone.localizedName(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Live Animal Tracking Markers
                visibleAnimals.forEach { live ->
                    val isPinned = live.animal.id in pinnedAnimalIds
                    val isSelected = live.animal.id == selectedAnimalId
                    val activityColor = when (live.activity) {
                        AnimalActivity.ACTIVE -> StatusLiveGreen
                        AnimalActivity.GRAZING -> SavannahGold
                        AnimalActivity.FEEDING -> StatusFeedingCoral
                        AnimalActivity.RESTING -> StatusRestingAmber
                    }

                    val markerSizePx = with(LocalDensity.current) { 48.dp.toPx() }
                    val mx = (live.position.x * widthPx - markerSizePx / 2f).roundToInt()
                    val my = (live.position.y * heightPx - markerSizePx / 2f).roundToInt()

                    Box(
                        modifier = Modifier
                            .offset { IntOffset(mx, my) }
                            .size(48.dp)
                            .clickable { onSelectAnimal(live.animal.id) }
                            .testTag("map_animal_${live.animal.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        // Pulsing live ring
                        Box(
                            modifier = Modifier
                                .size((if (isSelected || isPinned) 38f * pulse else 28f * pulse).dp)
                                .clip(CircleShape)
                                .background(activityColor.copy(alpha = if (isSelected || isPinned) 0.35f else 0.18f))
                        )
                        // Marker Pill
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) CanopyDeep else Color(0xFFFDFBF6),
                            border = BorderStroke(
                                width = if (isPinned || isSelected) 2.5.dp else 1.5.dp,
                                color = if (isPinned) SavannahGold else activityColor
                            ),
                            shadowElevation = 4.dp,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(live.animal.emoji, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }

                // Main Park Entrance Gate pill at bottom center
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CanopyDeep,
                    border = BorderStroke(1.dp, SavannahGold),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                ) {
                    Text(
                        text = "Main Safari Entrance",
                        style = MaterialTheme.typography.labelSmall,
                        color = SavannahGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Reset Map FAB
            FloatingActionButton(
                onClick = {
                    scale = 1f
                    offset = Offset.Zero
                },
                containerColor = CanopyDeep,
                contentColor = SavannahGold,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(14.dp)
                    .testTag("map_reset_button")
            ) {
                Icon(Icons.Rounded.MyLocation, contentDescription = strings.resetMap)
            }
        }
    }

    selectedLive?.let { live ->
        AnimalTelemetrySheet(
            live = live,
            isPinned = live.animal.id in pinnedAnimalIds,
            language = language,
            strings = strings,
            onTogglePin = { onTogglePinAnimal(live.animal, live.animal.id in pinnedAnimalIds) },
            onReadAloud = { onReadAloud(live.animal.localizedSummary(language)) },
            onBookCategory = { onBookCategory(ZooCatalog.categoryById(live.animal.categoryId)) },
            onPlayZoneMusic = { onPlayZoneMusic(live.animal.zoneId) },
            onDismiss = { onSelectAnimal(null) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AnimalTelemetrySheet(
    live: LiveAnimalPosition,
    isPinned: Boolean,
    language: AppLanguage,
    strings: UiStrings,
    onTogglePin: () -> Unit,
    onReadAloud: () -> Unit,
    onBookCategory: () -> Unit,
    onPlayZoneMusic: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val zone = ZooCatalog.zoneById(live.animal.zoneId)
    val activityLabel = when (live.activity) {
        AnimalActivity.ACTIVE -> strings.statusActive
        AnimalActivity.GRAZING -> strings.statusGrazing
        AnimalActivity.RESTING -> strings.statusResting
        AnimalActivity.FEEDING -> strings.statusFeeding
    }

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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 7.5f)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                ZoneArtwork(
                    zoneId = zone.id,
                    imageRes = zone.imageRes,
                    contentDescription = zone.localizedName(language),
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xBB0C1A12))))
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(live.animal.emoji, style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(live.animal.defaultName, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                        Text(live.animal.scientificName, style = MaterialTheme.typography.bodySmall, color = SavannahGold)
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.closeLabel, tint = Color.White)
                }
            }
            Spacer(Modifier.height(12.dp))

            // Live telemetry stats strip
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Status", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(activityLabel, style = MaterialTheme.typography.titleSmall, color = StatusLiveGreen)
                    }
                    Column {
                        Text("Coords", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "${live.latLabel.take(8)}, ${live.lngLabel.take(9)}",
                            style = TabularNumericStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize, fontWeight = FontWeight.SemiBold)
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Zone", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(live.animal.habitatLabel, style = MaterialTheme.typography.titleSmall)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(live.animal.defaultDescription, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onTogglePin,
                    modifier = Modifier.weight(1f).testTag("map_pin_animal_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        if (isPinned) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (isPinned) strings.pinnedAnimal else strings.pinAnimal, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onReadAloud,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("map_listen_animal_button")
                ) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = strings.listenLabel, modifier = Modifier.size(18.dp))
                }
                OutlinedButton(
                    onClick = onPlayZoneMusic,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = "Play zone theme", modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    onBookCategory()
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("map_book_zone_pass"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("${strings.bookPass} (${strings.freePassLabel})")
            }
        }
    }
}

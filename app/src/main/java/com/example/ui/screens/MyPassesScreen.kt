package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.catalog.AppLanguage
import com.example.data.catalog.UiStrings
import com.example.data.catalog.ZooAnimal
import com.example.data.catalog.ZooCatalog
import com.example.data.catalog.formatSampleFare
import com.example.data.catalog.localizedName
import com.example.data.catalog.localizedTitle
import com.example.data.model.BookedPass
import com.example.data.model.BookingReceipt
import com.example.data.model.TrackedAnimal
import com.example.data.model.UiState
import com.example.ui.components.QrMatrixView
import com.example.ui.theme.CanopyDeep
import com.example.ui.theme.SavannahGold
import com.example.ui.theme.StatusLiveGreen
import com.example.ui.theme.TabularNumericStyle

@Composable
fun MyPassesScreen(
    passesState: UiState<List<BookedPass>>,
    receiptsState: UiState<List<BookingReceipt>>,
    trackedState: UiState<List<TrackedAnimal>>,
    language: AppLanguage,
    strings: UiStrings,
    onCancelPass: (String) -> Unit,
    onTrackAnimalOnMap: (ZooAnimal) -> Unit,
    onUnpinAnimal: (ZooAnimal) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(strings.passesTabActive, strings.passesTabReceipts, strings.passesTabTracked)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = strings.navPasses,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 12.dp, bottom = 10.dp)
        )

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            tabs.forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = selectedSubTab == idx,
                    onClick = { selectedSubTab = idx },
                    shape = SegmentedButtonDefaults.itemShape(idx, tabs.size),
                    label = { Text(label, maxLines = 1) },
                    modifier = Modifier.testTag("passes_subtab_$idx")
                )
            }
        }
        Spacer(Modifier.height(14.dp))

        when (selectedSubTab) {
            0 -> PassesListContent(passesState, language, strings, onCancelPass)
            1 -> ReceiptsListContent(receiptsState, strings)
            else -> TrackedAnimalsContent(trackedState, language, strings, onTrackAnimalOnMap, onUnpinAnimal)
        }
    }
}

@Composable
private fun PassesListContent(
    state: UiState<List<BookedPass>>,
    language: AppLanguage,
    strings: UiStrings,
    onCancelPass: (String) -> Unit
) {
    when (state) {
        UiState.Loading -> LoadingPlaceholder()
        is UiState.Error -> EmptyNotice(Icons.Rounded.ConfirmationNumber, state.message)
        is UiState.Success -> {
            if (state.data.isEmpty()) {
                EmptyNotice(Icons.Rounded.ConfirmationNumber, strings.noPassesYet)
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(state.data, key = { it.id.ifBlank { it.passCode } }) { pass ->
                        ETicketCard(pass, language, strings, onCancelPass)
                    }
                }
            }
        }
    }
}

@Composable
private fun ETicketCard(
    pass: BookedPass,
    language: AppLanguage,
    strings: UiStrings,
    onCancelPass: (String) -> Unit
) {
    val cat = ZooCatalog.categoryById(pass.categoryId)
    val isActive = pass.status == "ACTIVE"

    Card(
        modifier = Modifier.fillMaxWidth().testTag("eticket_card_${pass.passCode}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) CanopyDeep else MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        border = BorderStroke(1.dp, if (isActive) SavannahGold.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QrMatrixView(
                    code = pass.passCode,
                    modifier = Modifier.size(86.dp)
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isActive) StatusLiveGreen else MaterialTheme.colorScheme.error
                        ) {
                            Text(
                                text = if (isActive) strings.activeLabel else strings.cancelledLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (pass.bookedVia == "voice") Icons.Rounded.Mic else Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = if (isActive) SavannahGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = if (pass.bookedVia == "voice") strings.voiceBookedTag else strings.touchBookedTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isActive) SavannahGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = cat.localizedTitle(language),
                        style = MaterialTheme.typography.titleLarge,
                        color = if (isActive) Color(0xFFFAF6EE) else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = pass.passCode,
                        style = TabularNumericStyle.copy(
                            fontSize = MaterialTheme.typography.labelMedium.fontSize,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (isActive) SavannahGold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${pass.visitDate} • ${pass.gateName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isActive) Color(0xFFD5E0D8) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = if (isActive) Color(0x33D4A24C) else MaterialTheme.colorScheme.outlineVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${strings.adultLabel} ${pass.adultCount} • ${strings.childLabel} ${pass.childCount} • ${strings.familyLabel} ${pass.familyCount}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isActive) Color(0xFFEAE5D9) else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (isActive && pass.id.isNotBlank()) {
                    TextButton(
                        onClick = { onCancelPass(pass.id) },
                        modifier = Modifier.testTag("cancel_pass_${pass.passCode}")
                    ) {
                        Text(strings.cancelPass, color = SavannahGold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptsListContent(
    state: UiState<List<BookingReceipt>>,
    strings: UiStrings
) {
    when (state) {
        UiState.Loading -> LoadingPlaceholder()
        is UiState.Error -> EmptyNotice(Icons.Rounded.ReceiptLong, state.message)
        is UiState.Success -> {
            if (state.data.isEmpty()) {
                EmptyNotice(Icons.Rounded.ReceiptLong, strings.noReceiptsYet)
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(state.data, key = { it.id.ifBlank { it.receiptCode } }) { rec ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(rec.receiptCode, style = TabularNumericStyle.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                                    Text(rec.visitDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(rec.categorySummary, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${strings.guestLabel}: ${rec.guestName} • ${rec.totalTickets} ticket(s)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${strings.sampleValueLabel}: ${formatSampleFare(rec.sampleSubtotalCents)}",
                                        style = TabularNumericStyle.copy(
                                            fontSize = MaterialTheme.typography.bodySmall.fontSize,
                                            textDecoration = TextDecoration.LineThrough
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        "$0.00 FREE",
                                        style = TabularNumericStyle.copy(fontWeight = FontWeight.Bold),
                                        color = StatusLiveGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackedAnimalsContent(
    state: UiState<List<TrackedAnimal>>,
    language: AppLanguage,
    strings: UiStrings,
    onTrackAnimalOnMap: (ZooAnimal) -> Unit,
    onUnpinAnimal: (ZooAnimal) -> Unit
) {
    when (state) {
        UiState.Loading -> LoadingPlaceholder()
        is UiState.Error -> EmptyNotice(Icons.Rounded.Bookmark, state.message)
        is UiState.Success -> {
            if (state.data.isEmpty()) {
                EmptyNotice(Icons.Rounded.Bookmark, strings.noTrackedYet)
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(state.data, key = { it.animalId }) { tracked ->
                        val animal = ZooCatalog.animalById(tracked.animalId) ?: return@items
                        val zone = ZooCatalog.zoneById(tracked.zoneId)
                        Surface(
                            onClick = { onTrackAnimalOnMap(animal) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(zone.accentColor.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(animal.emoji, style = MaterialTheme.typography.headlineSmall)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(animal.defaultName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${zone.localizedName(language)} • ${animal.habitatLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onTrackAnimalOnMap(animal) }) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = strings.trackOnMap, tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onUnpinAnimal(animal) }) {
                                    Icon(Icons.Rounded.Bookmark, contentDescription = "Unpin", tint = SavannahGold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingPlaceholder() {
    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun EmptyNotice(icon: androidx.compose.ui.graphics.vector.ImageVector, message: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

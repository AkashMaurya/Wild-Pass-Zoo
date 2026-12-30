package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.catalog.AppLanguage
import com.example.data.catalog.UiStrings
import com.example.data.catalog.ZooCatalog
import com.example.data.catalog.localizedName
import com.example.ui.theme.CanopyDeep
import com.example.ui.theme.SavannahGold
import com.example.ui.theme.ZoneArcticColor
import com.example.ui.theme.ZoneReptileColor
import com.example.viewmodel.VoiceUiState
import kotlin.math.abs

@Composable
fun ZoneArtwork(
    zoneId: String,
    @DrawableRes imageRes: Int?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    if (imageRes != null) {
        val previewPainter = if (LocalInspectionMode.current) painterResource(imageRes) else null
        AsyncImage(
            model = imageRes,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        // Rich bespoke vector habitat illustration for Arctic Tundra & Nocturnal Reptile House
        val isArctic = zoneId == "arctic_tundra"
        Canvas(modifier = modifier) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.linearGradient(
                    colors = if (isArctic) {
                        listOf(Color(0xFF1D3E55), Color(0xFF3E7B9C), Color(0xFF9CD3E6))
                    } else {
                        listOf(Color(0xFF1F2B1D), Color(0xFF474927), Color(0xFF9B7A36))
                    },
                    start = Offset.Zero,
                    end = Offset(w, h)
                )
            )
            // Soft atmospheric moon/aurora/sun orb
            drawCircle(
                color = if (isArctic) Color(0x44E1F7FF) else Color(0x33E8BE62),
                radius = h * 0.42f,
                center = Offset(w * 0.78f, h * 0.25f)
            )
            // Layered habitat silhouettes
            val hill1 = Path().apply {
                moveTo(0f, h * 0.75f)
                cubicTo(w * 0.25f, h * 0.42f, w * 0.55f, h * 0.85f, w, h * 0.58f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                hill1,
                color = if (isArctic) Color(0xAA234C66) else Color(0xAA24301E)
            )
            val hill2 = Path().apply {
                moveTo(0f, h * 0.84f)
                cubicTo(w * 0.35f, h * 0.65f, w * 0.65f, h * 0.92f, w, h * 0.72f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                hill2,
                color = if (isArctic) Color(0xCCEEF8FC) else Color(0xDD1A2216)
            )
            if (isArctic) {
                // Shimmering snow flecks
                for (i in 0..14) {
                    val sx = ((i * 73) % 97) / 100f * w
                    val sy = ((i * 41) % 68) / 100f * h
                    drawCircle(Color(0xBBFFFFFF), radius = (i % 3 + 2).toFloat(), center = Offset(sx, sy))
                }
            } else {
                // Hanging jungle vine silhouette
                val vine = Path().apply {
                    moveTo(w * 0.16f, 0f)
                    quadraticTo(w * 0.22f, h * 0.30f, w * 0.14f, h * 0.55f)
                }
                drawPath(vine, color = Color(0x99384F2A), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f, cap = StrokeCap.Round))
            }
        }
    }
}

@Composable
fun MiniMusicPlayer(
    zoneId: String,
    isPlaying: Boolean,
    strings: UiStrings,
    language: AppLanguage,
    onTogglePlay: () -> Unit,
    onNextZone: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val zone = ZooCatalog.zoneById(zoneId)
    val transition = rememberInfiniteTransition(label = "eq")
    val bar1 by transition.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "b1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.9f, targetValue = 0.2f,
        animationSpec = infiniteRepeatable(tween(510), RepeatMode.Reverse), label = "b2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.4f, targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(360), RepeatMode.Reverse), label = "b3"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clickable { onOpenSettings() }
            .testTag("mini_music_player"),
        shape = RoundedCornerShape(18.dp),
        color = CanopyDeep,
        contentColor = Color(0xFFFAF6EE),
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, SavannahGold.copy(alpha = 0.38f))
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(zone.accentColor.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                if (isPlaying) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.height(18.dp)
                    ) {
                        listOf(bar1, bar2, bar3).forEach { frac ->
                            Box(
                                modifier = Modifier
                                    .width(3.5.dp)
                                    .height((16 * frac).dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(SavannahGold)
                            )
                        }
                    }
                } else {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${if (isPlaying) strings.nowPlaying else strings.pausedLabel} • ${zone.localizedName(language)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SavannahGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = zone.musicTheme.displayTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color(0xFFFAF6EE),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onNextZone,
                modifier = Modifier.testTag("music_next_zone_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Next zone theme",
                    tint = Color(0xFFFAF6EE),
                    modifier = Modifier.size(22.dp)
                )
            }
            IconButton(
                onClick = onTogglePlay,
                modifier = Modifier.testTag("music_play_pause_button")
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause zone music" else "Play zone music",
                    tint = SavannahGold,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagePickerSheet(
    currentLanguage: AppLanguage,
    title: String,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Text(title, style = MaterialTheme.typography.headlineSmall)
            }
            Spacer(Modifier.height(14.dp))
            AppLanguage.entries.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { lang ->
                        val selected = lang == currentLanguage
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    onSelect(lang)
                                    onDismiss()
                                }
                                .testTag("lang_option_${lang.code}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                if (selected) 1.5.dp else 1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = lang.badge,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = lang.nativeName,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (lang.isRtl) "${lang.englishName} (RTL)" else lang.englishName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VoiceCommandSheet(
    state: VoiceUiState,
    strings: UiStrings,
    hasMicPermission: Boolean,
    onRequestMicPermission: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onQuickCommand: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val pulse by rememberInfiniteTransition(label = "micPulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "pulse"
    )

    ModalBottomSheet(
        onDismissRequest = {
            onStopListening()
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(strings.voiceTitle, style = MaterialTheme.typography.headlineSmall)
                IconButton(onClick = {
                    onStopListening()
                    onDismiss()
                }) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.closeLabel)
                }
            }
            Text(
                text = strings.voiceHint,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(22.dp))

            if (!hasMicPermission) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(strings.voiceMicNeeded, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = onRequestMicPermission,
                            modifier = Modifier.testTag("voice_grant_mic_button")
                        ) {
                            Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.voiceGrantButton)
                        }
                    }
                }
            } else {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(104.dp)) {
                    if (state.isListening) {
                        Box(
                            modifier = Modifier
                                .size((84 * pulse).dp)
                                .clip(CircleShape)
                                .background(SavannahGold.copy(alpha = 0.25f))
                        )
                    }
                    Surface(
                        onClick = {
                            if (state.isListening) onStopListening() else onStartListening()
                        },
                        shape = CircleShape,
                        color = if (state.isListening) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(72.dp)
                            .testTag("voice_record_toggle_button"),
                        shadowElevation = 6.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (state.isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = if (state.isListening) strings.stopListening else strings.voiceTitle,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = when {
                        state.isListening -> strings.voiceListening
                        state.transcript.isNotBlank() -> "\"${state.transcript}\""
                        else -> "Tap mic to speak"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = if (state.isListening) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                )
            }

            state.lastIntentLabel?.let { label ->
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(6.dp))
                        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }

            state.errorMessage?.let { err ->
                Spacer(Modifier.height(8.dp))
                Text(err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(20.dp))
            Text(
                strings.voiceTryExample,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    "Book dinosaurs pass",
                    "Find lion",
                    "Book ocean pass",
                    "Play dino music",
                    "Open map",
                    "Confirm booking"
                ).forEach { cmd ->
                    FilterChip(
                        selected = false,
                        onClick = { onQuickCommand(cmd) },
                        label = { Text(cmd, style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier.testTag("voice_quick_${cmd.lowercase().replace(" ", "_")}")
                    )
                }
            }
        }
    }
}

/**
 * Deterministic visual QR-style pass pattern drawn on Canvas for authentic digital E-Tickets.
 */
@Composable
fun QrMatrixView(
    code: String,
    modifier: Modifier = Modifier,
    foreground: Color = CanopyDeep,
    background: Color = Color.White
) {
    val gridSize = 15
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(background)
            .padding(6.dp)
    ) {
        val cell = size.width / gridSize
        val hash = code.hashCode()

        fun drawFinder(gx: Int, gy: Int) {
            drawRoundRect(
                color = foreground,
                topLeft = Offset(gx * cell, gy * cell),
                size = Size(cell * 4, cell * 4),
                cornerRadius = CornerRadius(cell * 0.4f, cell * 0.4f)
            )
            drawRect(
                color = background,
                topLeft = Offset((gx + 0.8f) * cell, (gy + 0.8f) * cell),
                size = Size(cell * 2.4f, cell * 2.4f)
            )
            drawRect(
                color = foreground,
                topLeft = Offset((gx + 1.4f) * cell, (gy + 1.4f) * cell),
                size = Size(cell * 1.2f, cell * 1.2f)
            )
        }

        drawFinder(0, 0)
        drawFinder(gridSize - 4, 0)
        drawFinder(0, gridSize - 4)

        for (y in 0 until gridSize) {
            for (x in 0 until gridSize) {
                val inTopLeft = x < 5 && y < 5
                val inTopRight = x >= gridSize - 5 && y < 5
                val inBottomLeft = x < 5 && y >= gridSize - 5
                if (inTopLeft || inTopRight || inBottomLeft) continue
                val seed = abs((hash xor (x * 37 + y * 91) + (code.getOrNull((x + y) % code.length)?.code ?: 7)))
                if (seed % 3 != 0) {
                    drawRoundRect(
                        color = foreground,
                        topLeft = Offset(x * cell + 0.5f, y * cell + 0.5f),
                        size = Size(cell - 1f, cell - 1f),
                        cornerRadius = CornerRadius(cell * 0.18f, cell * 0.18f)
                    )
                }
            }
        }
    }
}

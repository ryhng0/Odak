package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Fireplace
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Piano
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AmbientTrack
import com.example.model.AmbientTrackType
import com.example.model.MusicPreset
import com.example.model.OdakAmbientTracks
import com.example.model.OdakMusicPresets
import com.example.ui.AudioUiState
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun MusicScreen(
    audioState: AudioUiState,
    onToggleTrack: (String) -> Unit,
    onTrackVolumeChange: (String, Float) -> Unit,
    onApplyPreset: (MusicPreset) -> Unit,
    onTogglePause: () -> Unit,
    onStopAll: () -> Unit,
    onMasterVolumeChange: (Float) -> Unit,
    onSetSleepTimer: (Int?) -> Unit
) {
    val s = LocalAppStrings.current
    val categories = remember { listOf("Tümü", "Doğa", "Ortam", "Müzik", "Odak") }
    var selectedCategory by remember { mutableStateOf("Tümü") }
    val filteredTracks = remember(selectedCategory) {
        if (selectedCategory == "Tümü") OdakAmbientTracks
        else OdakAmbientTracks.filter { it.category == selectedCategory }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Free & Ad-free banner + Master controls
            item {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.penguin_music_sketch_1797684883715),
                                contentDescription = s.titleMusic,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(18.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MusicNote,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = s.musicBannerTag(OdakAmbientTracks.size),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (audioState.activeTrackCount == 0) s.musicEmptySubtitle
                                    else s.musicActiveSubtitle(audioState.activeTrackCount, audioState.isPaused),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            if (audioState.activeTrackCount > 0) {
                                Row {
                                    FilledTonalIconButton(
                                        onClick = onTogglePause,
                                        modifier = Modifier.testTag("music_master_toggle")
                                    ) {
                                        Icon(
                                            imageVector = if (audioState.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                            contentDescription = "Tüm sesleri duraklat veya başlat"
                                        )
                                    }
                                    IconButton(
                                        onClick = onStopAll,
                                        modifier = Modifier.testTag("music_master_stop")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Stop,
                                            contentDescription = "Tüm sesleri durdur",
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }

                        // Master Volume Slider
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = "Ana ses seviyesi",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                            Slider(
                                value = audioState.masterVolume,
                                onValueChange = onMasterVolumeChange,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "%${(audioState.masterVolume * 100).toInt()}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.width(38.dp)
                            )
                        }

                        // Sleep Timer Chips
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bedtime,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            val rem = audioState.sleepRemainingSeconds
                            Text(
                                text = if (rem != null) "${rem / 60}:${"%02d".format(rem % 60)}" else s.musicTimerLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            val minUnit = if (s.language == AppLanguage.TR) "dk" else "m"
                            listOf(null to s.musicTimerOff, 15 to "15 $minUnit", 30 to "30 $minUnit", 60 to "60 $minUnit").forEach { (mins, label) ->
                                FilterChip(
                                    selected = audioState.sleepTimerMinutes == mins,
                                    onClick = { onSetSleepTimer(mins) },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                }
            }

            // Quick Preset Mixes
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = s.musicPresetsTitle,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OdakMusicPresets.forEach { preset ->
                            val active = audioState.activePresetId == preset.id
                            Surface(
                                color = if (active) MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(18.dp),
                                tonalElevation = 1.dp,
                                onClick = { onApplyPreset(preset) },
                                modifier = Modifier
                                    .width(168.dp)
                                    .testTag("music_preset_${preset.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = preset.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (active) MaterialTheme.colorScheme.onSecondaryContainer
                                        else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = preset.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (active) MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.musicLayersTitle,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = s.musicCount(filteredTracks.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { category ->
                            val displayLabel = when (category) {
                                "Tümü" -> s.catAll
                                "Doğa" -> s.catNature
                                "Ortam" -> s.catAmbience
                                "Müzik" -> s.catMusic
                                "Odak" -> s.catFocus
                                else -> category
                            }
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category },
                                label = { Text(displayLabel) },
                                modifier = Modifier.testTag("music_filter_${category.lowercase()}")
                            )
                        }
                    }
                }
            }

            items(filteredTracks, key = { it.id }) { track ->
                val level = audioState.trackLevels[track.id] ?: 0f
                val isActive = level > 0.01f
                AmbientTrackCard(
                    track = track,
                    volume = level,
                    isActive = isActive,
                    isPlaying = isActive && !audioState.isPaused,
                    onToggle = { onToggleTrack(track.id) },
                    onVolumeChange = { onTrackVolumeChange(track.id, it) }
                )
            }
        }
    }
}

@Composable
private fun AmbientTrackCard(
    track: AmbientTrack,
    volume: Float,
    isActive: Boolean,
    isPlaying: Boolean,
    onToggle: () -> Unit,
    onVolumeChange: (Float) -> Unit
) {
    val icon = when (track.type) {
        AmbientTrackType.RAIN -> Icons.Rounded.WaterDrop
        AmbientTrackType.OCEAN_WAVES -> Icons.Rounded.Waves
        AmbientTrackType.WINTER_WIND -> Icons.Rounded.AcUnit
        AmbientTrackType.NIGHT_CRICKETS -> Icons.Rounded.NightsStay
        AmbientTrackType.FOREST_BIRDS -> Icons.Rounded.Forest
        AmbientTrackType.THUNDER_RAIN -> Icons.Rounded.Thunderstorm
        AmbientTrackType.MOUNTAIN_STREAM -> Icons.Rounded.Water
        AmbientTrackType.LIBRARY -> Icons.Rounded.LibraryMusic
        AmbientTrackType.CAFE_MURMUR -> Icons.Rounded.LocalCafe
        AmbientTrackType.FIREPLACE -> Icons.Rounded.Fireplace
        AmbientTrackType.TRAIN_JOURNEY -> Icons.Rounded.Train
        AmbientTrackType.LOFI_PAD -> Icons.Rounded.GraphicEq
        AmbientTrackType.SOFT_PIANO -> Icons.Rounded.Piano
        AmbientTrackType.SINGING_BOWL -> Icons.Rounded.SelfImprovement
        AmbientTrackType.WIND_CHIMES -> Icons.Rounded.NotificationsActive
        AmbientTrackType.CELTIC_HARP -> Icons.Rounded.QueueMusic
        AmbientTrackType.AMBIENT_FLUTE -> Icons.Rounded.MusicNote
        AmbientTrackType.CELLO_DRONE -> Icons.Rounded.MusicNote
        AmbientTrackType.MUSIC_BOX -> Icons.Rounded.AutoAwesome
        AmbientTrackType.ACOUSTIC_GUITAR -> Icons.Rounded.QueueMusic
        AmbientTrackType.ELECTRIC_PIANO -> Icons.Rounded.Piano
        AmbientTrackType.KALIMBA -> Icons.Rounded.LibraryMusic
        AmbientTrackType.WARM_SYNTH -> Icons.Rounded.GraphicEq
        AmbientTrackType.SNOW_CRUNCH -> Icons.Rounded.AcUnit
        AmbientTrackType.VINYL_LOFI -> Icons.Rounded.Album
        AmbientTrackType.WHITE_FOCUS -> Icons.Rounded.Air
        AmbientTrackType.ALPHA_WAVE -> Icons.Rounded.Equalizer
        AmbientTrackType.CLOCK_TICK -> Icons.Rounded.Schedule
        AmbientTrackType.PINK_NOISE -> Icons.Rounded.GraphicEq
        AmbientTrackType.DEEP_BROWN -> Icons.Rounded.VolumeUp
    }

    Surface(
        color = if (isActive) MaterialTheme.colorScheme.surfaceContainerHigh
        else MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(22.dp),
        tonalElevation = if (isActive) 3.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("music_track_${track.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (track.coverRes != null) {
                    Image(
                        painter = painterResource(id = track.coverRes),
                        contentDescription = "${track.title} kapak görseli",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isActive) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainer
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isActive) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isPlaying) {
                            AnimatedEqualizerBars(modifier = Modifier.size(width = 20.dp, height = 14.dp))
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = track.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = CircleShape,
                    onClick = onToggle,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "${track.title} durdur" else "${track.title} oynat",
                            tint = if (isActive) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (isActive) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Text(
                        text = if (LocalAppStrings.current.language == AppLanguage.TR) "Ses" else "Vol",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = volume,
                        onValueChange = onVolumeChange,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "%${(volume * 100).toInt()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.width(36.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedEqualizerBars(modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "eq")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "eq_phase"
    )
    val barColor = MaterialTheme.colorScheme.primary
    Canvas(modifier = modifier) {
        val barCount = 4
        val barW = size.width / (barCount * 1.8f)
        val gap = (size.width - barCount * barW) / (barCount - 1)
        for (i in 0 until barCount) {
            val hRatio = 0.25f + 0.75f * abs(sin(phase + i * 1.15f))
            val bh = size.height * hRatio
            val x = i * (barW + gap)
            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, size.height - bh),
                size = Size(barW, bh),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
        }
    }
}

package com.sancasite.pneumotrack.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sancasite.pneumotrack.R
import com.sancasite.pneumotrack.data.db.RecordingWithResult
import com.sancasite.pneumotrack.ui.appContainer
import com.sancasite.pneumotrack.ui.components.WaveformView
import com.sancasite.pneumotrack.ui.components.formatDuration
import com.sancasite.pneumotrack.ui.components.paletteForStatus
import com.sancasite.pneumotrack.ui.components.rememberFormattedTime
import com.sancasite.pneumotrack.ui.components.rememberWaveform
import com.sancasite.pneumotrack.ui.components.statusText
import com.sancasite.pneumotrack.ui.theme.BlueAccent
import com.sancasite.pneumotrack.ui.theme.PneumoPalette
import com.sancasite.pneumotrack.ui.theme.TextMuted

@Composable
fun HomeScreen(
    onNewRecording: () -> Unit,
    onSeeAll: () -> Unit,
    onOpenResult: (String) -> Unit
) {
    val container = appContainer()
    val vm: HomeViewModel = viewModel(
        factory = HomeViewModel.Factory(container.recordingRepository, container.userPreferences)
    )
    val state by vm.state.collectAsStateWithLifecycle()
    val player = container.audioPlayer
    val playingId by player.playingId.collectAsStateWithLifecycle()

    HomeContent(
        state = state,
        playingId = playingId,
        onPlayToggle = { item -> player.toggle(item.recording.id, item.recording.filePath) },
        onNewRecording = onNewRecording,
        onSeeAll = onSeeAll,
        onOpenResult = onOpenResult
    )
}

@Composable
private fun HomeContent(
    state: HomeUiState,
    playingId: String?,
    onPlayToggle: (RecordingWithResult) -> Unit,
    onNewRecording: () -> Unit,
    onSeeAll: () -> Unit,
    onOpenResult: (String) -> Unit
) {
    val latest = state.latest
    val palette = latest.paletteForStatus()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.home_greeting, state.childName),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1A1A)
                    )
                    Text(
                        text = stringResource(R.string.home_status_line),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1A1A)
                    )
                }
                Icon(Icons.Filled.Notifications, contentDescription = null, tint = Color(0xFF1A1A1A))
            }
        }

        // Child status card (blue/red by result)
        item {
            ChildStatusCard(
                childName = state.childName,
                statusText = latest?.statusText() ?: stringResource(R.string.status_empty),
                palette = palette,
                enabled = latest != null,
                onClick = { latest?.let { onOpenResult(it.recording.id) } }
            )
        }

        // Last cough analysis waveform + recommendation
        if (latest != null) {
            item {
                val bars by rememberWaveform(latest.recording.filePath)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.accentBg)
                        .padding(16.dp)
                ) {
                    Text(
                        stringResource(R.string.home_last_analysis),
                        color = palette.accent,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .padding(12.dp)
                    ) {
                        WaveformView(amplitudes = bars, color = palette.accentBg.darken(), height = 90.dp)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        stringResource(R.string.home_recommendation),
                        color = palette.accent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        stringResource(R.string.home_recommendation_body),
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        NewRecordingButton(palette.accent, onNewRecording)
                    }
                }
            }
        } else {
            item { NewRecordingButton(BlueAccent, onNewRecording) }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.home_recordings),
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1A1A)
                )
                Text(
                    stringResource(R.string.home_see_all),
                    color = BlueAccent,
                    modifier = Modifier.clickable { onSeeAll() }
                )
            }
        }

        items(state.recent, key = { it.recording.id }) { item ->
            RecordingRow(
                item = item,
                onClick = { onOpenResult(item.recording.id) },
                isPlaying = playingId == item.recording.id,
                onPlayToggle = { onPlayToggle(item) }
            )
        }
    }
}

@Composable
private fun ChildStatusCard(
    childName: String,
    statusText: String,
    palette: PneumoPalette,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.accentBg)
            .clickable(enabled = enabled) { onClick() }
    ) {
        // Child photo bleeds to the right edge of the card.
        Image(
            painter = painterResource(R.drawable.img_child),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp)
                .size(130.dp)
        )
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(palette.accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.size(8.dp))
                Text(
                    text = childName,
                    color = palette.accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    text = statusText,
                    color = palette.accent,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    modifier = Modifier.fillMaxWidth(0.62f)
                )
            }
        }
    }
}

@Composable
private fun NewRecordingButton(color: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(color)
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Mic, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        Spacer(Modifier.size(8.dp))
        Text(
            stringResource(R.string.home_new_recording),
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun RecordingRow(
    item: RecordingWithResult,
    onClick: () -> Unit,
    isPlaying: Boolean = false,
    onPlayToggle: (() -> Unit)? = null
) {
    val name = com.sancasite.pneumotrack.data.audio.RecordingFiles.displayName(item.recording.createdAt)
    val time = rememberFormattedTime(item.recording.createdAt)
    val duration = formatDuration(item.recording.durationMs)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(name, color = BlueAccent, fontWeight = FontWeight.SemiBold)
            Text(time, color = TextMuted, fontSize = 12.sp)
        }
        Text(duration, color = TextMuted, fontSize = 12.sp, modifier = Modifier.padding(end = 12.dp))
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color.White)
                .then(if (onPlayToggle != null) Modifier.clickable { onPlayToggle() } else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = BlueAccent
            )
        }
    }
}

private fun Color.darken(): Color =
    Color(red = red * 0.7f, green = green * 0.7f, blue = blue * 0.7f, alpha = 1f)

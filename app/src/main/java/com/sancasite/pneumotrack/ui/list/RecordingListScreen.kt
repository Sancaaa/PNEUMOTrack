package com.sancasite.pneumotrack.ui.list

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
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
import com.sancasite.pneumotrack.ui.appContainer
import com.sancasite.pneumotrack.ui.home.RecordingRow
import com.sancasite.pneumotrack.ui.theme.BlueAccent
import com.sancasite.pneumotrack.ui.theme.BlueBg

@Composable
fun RecordingListScreen(
    onOpenResult: (String) -> Unit,
    onBack: () -> Unit
) {
    val container = appContainer()
    val vm: RecordingListViewModel = viewModel(
        factory = RecordingListViewModel.Factory(container.recordingRepository)
    )
    val items by vm.items.collectAsStateWithLifecycle()
    val player = container.audioPlayer
    val playingId by player.playingId.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = Color(0xFF1A1A1A),
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onBack() }
            )
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    stringResource(R.string.list_title),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xFF1A1A1A)
                )
                Text(
                    stringResource(R.string.list_count, items.size),
                    color = Color(0xFF8A8A8E),
                    fontSize = 12.sp
                )
            }
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.size(24.dp))
        }

        // Decorative banner with the child photo.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(BlueBg)
                .height(120.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.img_child),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 16.dp)
                    .fillMaxHeight()
            )
        }

        Spacer(Modifier.size(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(items, key = { it.recording.id }) { item ->
                RecordingRow(
                    item = item,
                    onClick = { onOpenResult(item.recording.id) },
                    isPlaying = playingId == item.recording.id,
                    onPlayToggle = { player.toggle(item.recording.id, item.recording.filePath) }
                )
                HorizontalDivider(color = BlueAccent.copy(alpha = 0.3f))
            }
        }
    }
}

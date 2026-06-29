package com.sancasite.pneumotrack.ui.recording

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sancasite.pneumotrack.R
import com.sancasite.pneumotrack.data.audio.AudioRecorder
import com.sancasite.pneumotrack.ui.appContainer
import com.sancasite.pneumotrack.ui.components.LiveWaveformView
import com.sancasite.pneumotrack.ui.components.formatTimerWithTenths
import com.sancasite.pneumotrack.ui.theme.BlueAccent
import com.sancasite.pneumotrack.ui.theme.BlueBg

@Composable
fun RecordingScreen(
    onFinished: (recordingId: String) -> Unit,
    onTooShort: () -> Unit,
    onBack: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val container = appContainer()
    val app = context.applicationContext as android.app.Application
    val vm: RecordingViewModel = viewModel(
        factory = RecordingViewModel.Factory(app, container.recordingRepository)
    )

    val state by vm.state.collectAsStateWithLifecycle()
    val amplitudes by vm.amplitudes.collectAsStateWithLifecycle()
    val elapsed by vm.elapsedMs.collectAsStateWithLifecycle()

    // Auto-start once when entering the screen.
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (state == AudioRecorder.State.IDLE) vm.start()
    }

    BackHandler {
        vm.cancel()
        onBack()
    }

    val stop = {
        vm.stopAndSubmit { id -> if (id != null) onFinished(id) else onTooShort() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(
                stringResource(R.string.recording_title),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = BlueAccent
            )
        }

        Spacer(Modifier.height(48.dp))

        Text(
            text = formatTimerWithTenths(elapsed),
            fontSize = 44.sp,
            fontWeight = FontWeight.Bold,
            color = BlueAccent
        )

        Spacer(Modifier.height(40.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(BlueBg)
        ) {
            LiveWaveformView(
                amplitudes = amplitudes,
                barColor = Color.White,
                playheadColor = BlueAccent,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(R.string.recording_hint),
            color = BlueAccent,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Pause / resume
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .border(2.dp, BlueBg, CircleShape)
                    .clickable { vm.togglePause() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (state == AudioRecorder.State.PAUSED) Icons.Filled.Mic else Icons.Filled.Pause,
                    contentDescription = null,
                    tint = BlueAccent,
                    modifier = Modifier.size(28.dp)
                )
            }
            // Stop
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(BlueAccent)
                    .clickable { stop() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Stop, contentDescription = null, tint = Color.White)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

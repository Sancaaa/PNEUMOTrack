package com.sancasite.pneumotrack.ui.result

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material3.CircularProgressIndicator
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
import com.sancasite.pneumotrack.data.db.RecordingStatus
import com.sancasite.pneumotrack.data.db.RecordingWithResult
import com.sancasite.pneumotrack.ui.appContainer
import com.sancasite.pneumotrack.ui.components.WaveformView
import com.sancasite.pneumotrack.ui.components.rememberWaveform
import com.sancasite.pneumotrack.ui.theme.PneumoPalette
import com.sancasite.pneumotrack.ui.theme.TextMuted

@Composable
fun ResultScreen(
    recordingId: String,
    onRecordNew: () -> Unit,
    onBack: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val container = appContainer()
    val app = context.applicationContext as android.app.Application
    val vm: ResultViewModel = viewModel(
        factory = ResultViewModel.Factory(app, container.recordingRepository, recordingId)
    )
    val item by vm.recording.collectAsStateWithLifecycle()

    val isPneumonia = item?.result?.isPneumonia == true
    val palette = PneumoPalette.forResult(isPneumonia)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = Color(0xFF1A1A1A),
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onBack() }
            )
            Spacer(Modifier.weight(1f))
            Text(
                stringResource(R.string.result_title),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color(0xFF1A1A1A)
            )
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.size(24.dp))
        }

        Spacer(Modifier.height(20.dp))

        when (item?.recording?.status) {
            null, RecordingStatus.PENDING, RecordingStatus.UPLOADING -> ProcessingState()
            RecordingStatus.FAILED -> FailedState(palette = PneumoPalette.Blue, onRetry = vm::retry)
            RecordingStatus.SUCCESS -> SuccessState(item!!, palette, isPneumonia)
        }

        Spacer(Modifier.weight(1f))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(palette.accent)
                .clickable { onRecordNew() }
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Mic, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                Spacer(Modifier.size(8.dp))
                Text(
                    stringResource(R.string.result_record_new),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
private fun ProcessingState() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        CircularProgressIndicator(color = PneumoPalette.Blue.accent)
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.loading_analyzing), color = PneumoPalette.Blue.accent)
    }
}

@Composable
private fun FailedState(palette: PneumoPalette, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.accentBg)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.status_failed),
            color = palette.accent,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(palette.accent)
                .clickable { onRetry() }
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Text(stringResource(R.string.result_failed_retry), color = Color.White)
        }
    }
}

@Composable
private fun SuccessState(
    item: RecordingWithResult,
    palette: PneumoPalette,
    isPneumonia: Boolean
) {
    val bars by rememberWaveform(item.recording.filePath)

    // Headline card with child photo bleeding to the right
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.accentBg)
    ) {
        Image(
            painter = painterResource(R.drawable.img_child),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp)
                .size(120.dp)
        )
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isPneumonia) Icons.Filled.PriorityHigh else Icons.Filled.Check,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.size(12.dp))
            Text(
                text = stringResource(
                    if (isPneumonia) R.string.result_pneumonia_headline else R.string.result_clear_headline
                ),
                color = palette.accent,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(0.62f)
            )
        }
    }

    Spacer(Modifier.height(16.dp))

    // Waveform card
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.accentBg)
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .padding(12.dp)
        ) {
            WaveformView(amplitudes = bars, color = palette.accent, height = 110.dp)
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            )
            Spacer(Modifier.size(8.dp))
            Text(
                stringResource(
                    if (isPneumonia) R.string.result_pneumonia_pattern else R.string.result_clear_pattern
                ),
                color = palette.accent,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    Spacer(Modifier.height(16.dp))

    // Recommendation card with doctor illustration
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.accentBg)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.img_doctor),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(120.dp)
            )
            Spacer(Modifier.size(12.dp))
            Column {
                Text(
                    stringResource(R.string.home_recommendation),
                    color = palette.accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.home_recommendation_body),
                    color = palette.accent.copy(alpha = 0.75f),
                    fontSize = 13.sp
                )
            }
        }
    }
}

package com.sancasite.pneumotrack.ui.loading

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sancasite.pneumotrack.R
import com.sancasite.pneumotrack.data.db.RecordingStatus
import com.sancasite.pneumotrack.ui.appContainer
import com.sancasite.pneumotrack.ui.theme.BlueAccent
import com.sancasite.pneumotrack.ui.theme.TextMuted

@Composable
fun LoadingScreen(
    recordingId: String,
    onDone: (recordingId: String) -> Unit
) {
    val container = appContainer()
    val vm: LoadingViewModel = viewModel(
        factory = LoadingViewModel.Factory(container.recordingRepository, recordingId)
    )
    val item by vm.recording.collectAsStateWithLifecycle()

    // Navigate to Result as soon as the worker reaches a terminal state.
    androidx.compose.runtime.LaunchedEffect(item?.recording?.status) {
        when (item?.recording?.status) {
            RecordingStatus.SUCCESS, RecordingStatus.FAILED -> onDone(recordingId)
            else -> Unit
        }
    }

    // Gentle breathing pulse to keep the wait feeling alive but calm.
    val transition = rememberInfiniteTransition(label = "pulse")
    val scale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.img_logo),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(200.dp)
                .scale(scale)
        )
        Spacer(Modifier.height(32.dp))
        Text(
            stringResource(R.string.loading_analyzing),
            color = BlueAccent,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.loading_subtitle),
            color = TextMuted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))
        LoadingDots(transition)
    }
}

@Composable
private fun LoadingDots(transition: androidx.compose.animation.core.InfiniteTransition) {
    androidx.compose.foundation.layout.Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(3) { i ->
            val alpha by transition.animateFloat(
                initialValue = 0.3f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(600, delayMillis = i * 200),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot$i"
            )
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(BlueAccent.copy(alpha = alpha), androidx.compose.foundation.shape.CircleShape)
            )
        }
    }
}

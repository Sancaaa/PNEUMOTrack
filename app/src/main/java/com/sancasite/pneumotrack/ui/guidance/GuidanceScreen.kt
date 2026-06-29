package com.sancasite.pneumotrack.ui.guidance

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.sancasite.pneumotrack.R
import com.sancasite.pneumotrack.data.audio.NoiseChecker
import com.sancasite.pneumotrack.ui.theme.BlueAccent
import com.sancasite.pneumotrack.ui.theme.BlueBg
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun GuidanceScreen(
    onStart: () -> Unit,
    onBack: () -> Unit
) {
    var noise by remember { mutableFloatStateOf(0f) }
    val animatedNoise by animateFloatAsState(targetValue = noise, label = "noise")

    // Continuously sample ambient noise while on this screen (advisory only).
    LaunchedEffect(Unit) {
        while (isActive) {
            noise = NoiseChecker.measure(durationMs = 1000)
            delay(300)
        }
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
                stringResource(R.string.guidance_title),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = BlueAccent
            )
        }

        Spacer(Modifier.height(40.dp))
        Text(
            stringResource(R.string.guidance_hold),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = BlueAccent,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))
        // "Hold the phone as shown" illustration — pure white background, no card.
        Image(
            painter = painterResource(R.drawable.img_loading),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .padding(horizontal = 16.dp)
        )

        Spacer(Modifier.weight(1f))

        Text(
            stringResource(R.string.guidance_noise),
            color = BlueAccent,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(8.dp))
        NoiseBar(level = animatedNoise)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(stringResource(R.string.guidance_okay), color = BlueAccent, fontSize = 12.sp)
            Text(stringResource(R.string.guidance_too_noisy), color = BlueAccent, fontSize = 12.sp)
        }

        Spacer(Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(BlueAccent)
                .clickable { onStart() }
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                stringResource(R.string.guidance_start),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun NoiseBar(level: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(BlueBg)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(level.coerceIn(0.02f, 1f))
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(BlueAccent)
        )
    }
}

package com.sancasite.pneumotrack

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.sancasite.pneumotrack.notification.ResultNotifier
import com.sancasite.pneumotrack.ui.navigation.PneumoNavHost
import com.sancasite.pneumotrack.ui.theme.PNEUMOTrackTheme

class MainActivity : ComponentActivity() {

    private var pendingRecordingId = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingRecordingId.value = intent?.getStringExtra(ResultNotifier.EXTRA_RECORDING_ID)

        setContent {
            PNEUMOTrackTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val deepLink by remember { pendingRecordingId }
                    PneumoNavHost(
                        deepLinkRecordingId = deepLink,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        pendingRecordingId.value = intent.getStringExtra(ResultNotifier.EXTRA_RECORDING_ID)
    }
}

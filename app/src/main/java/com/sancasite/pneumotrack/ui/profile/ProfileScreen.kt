package com.sancasite.pneumotrack.ui.profile

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sancasite.pneumotrack.ui.appContainer
import com.sancasite.pneumotrack.ui.theme.BlueAccent
import com.sancasite.pneumotrack.ui.theme.BlueBg
import com.sancasite.pneumotrack.ui.theme.TextMuted

@Composable
fun ProfileScreen() {
    val container = appContainer()
    val vm: ProfileViewModel = viewModel(
        factory = ProfileViewModel.Factory(
            container.userPreferences,
            container.recordingRepository.observeCount()
        )
    )
    val state by vm.state.collectAsStateWithLifecycle()

    // Local editable name; committed on each change.
    var nameField by remember(state.childName) { mutableStateOf(state.childName) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(20.dp))
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(BlueBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Person, contentDescription = null, tint = BlueAccent, modifier = Modifier.size(48.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(state.childName, color = BlueAccent, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("${state.totalRecordings} recordings", color = TextMuted, fontSize = 13.sp)

        Spacer(Modifier.height(32.dp))

        Text(
            "Child name",
            modifier = Modifier.fillMaxWidth(),
            color = BlueAccent,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = nameField,
            onValueChange = {
                nameField = it
                vm.setChildName(it)
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(BlueBg)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text("Notifications", color = BlueAccent, fontWeight = FontWeight.SemiBold)
                Text(
                    "Notify me when analysis is ready",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }
            Switch(
                checked = state.notificationsEnabled,
                onCheckedChange = { vm.setNotificationsEnabled(it) },
                colors = SwitchDefaults.colors(checkedThumbColor = BlueAccent)
            )
        }
    }
}

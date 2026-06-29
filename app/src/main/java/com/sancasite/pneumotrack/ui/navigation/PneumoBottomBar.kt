package com.sancasite.pneumotrack.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.sancasite.pneumotrack.ui.theme.BlueAccent

/** Bottom navigation shown on the top-level tabs (Home / record / Profile). */
@Composable
fun PneumoBottomBar(
    currentRoute: String?,
    onHome: () -> Unit,
    onRecord: () -> Unit,
    onProfile: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BarItem(Icons.Filled.Home, selected = currentRoute == Routes.HOME, onClick = onHome)

        // Center record action, emphasized like a FAB.
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(BlueAccent)
                .clickable { onRecord() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Mic, contentDescription = "Record", tint = Color.White, modifier = Modifier.size(24.dp))
        }

        BarItem(Icons.Filled.Person, selected = currentRoute == Routes.PROFILE, onClick = onProfile)
    }
}

@Composable
private fun BarItem(icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) BlueAccent else BlueAccent.copy(alpha = 0.4f),
        modifier = Modifier
            .size(28.dp)
            .clickable { onClick() }
    )
}

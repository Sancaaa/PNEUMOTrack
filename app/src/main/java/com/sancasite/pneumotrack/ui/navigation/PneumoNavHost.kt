package com.sancasite.pneumotrack.ui.navigation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sancasite.pneumotrack.R
import com.sancasite.pneumotrack.ui.guidance.GuidanceScreen
import com.sancasite.pneumotrack.ui.home.HomeScreen
import com.sancasite.pneumotrack.ui.list.RecordingListScreen
import com.sancasite.pneumotrack.ui.loading.LoadingScreen
import com.sancasite.pneumotrack.ui.profile.ProfileScreen
import com.sancasite.pneumotrack.ui.recording.RecordingScreen
import com.sancasite.pneumotrack.ui.result.ResultScreen

@Composable
fun PneumoNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    deepLinkRecordingId: String? = null
) {
    val context = LocalContext.current
    val audioPlayer = (context.applicationContext as com.sancasite.pneumotrack.PneumoApp).container.audioPlayer

    // Ask for notification permission once (Android 13+); non-blocking.
    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* result ignored — app works either way */ }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Deep link from a result notification.
    LaunchedEffect(deepLinkRecordingId) {
        if (deepLinkRecordingId != null) {
            navController.navigate(Routes.result(deepLinkRecordingId))
        }
    }

    // Mic permission gate for starting a recording flow.
    val micLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            navController.navigate(Routes.GUIDANCE)
        } else {
            Toast.makeText(context, R.string.perm_mic_denied, Toast.LENGTH_LONG).show()
        }
    }

    val startRecordingFlow: () -> Unit = {
        audioPlayer.stop() // never record over a playing clip
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            navController.navigate(Routes.GUIDANCE)
        } else {
            micLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in setOf(Routes.HOME, Routes.LIST, Routes.PROFILE)

    val navigateTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (showBottomBar) {
                PneumoBottomBar(
                    currentRoute = currentRoute,
                    onHome = { navigateTopLevel(Routes.HOME) },
                    onRecord = startRecordingFlow,
                    onProfile = { navigateTopLevel(Routes.PROFILE) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {

        composable(Routes.HOME) {
            HomeScreen(
                onNewRecording = startRecordingFlow,
                onSeeAll = { navController.navigate(Routes.LIST) },
                onOpenResult = { id -> navController.navigate(Routes.result(id)) }
            )
        }

        composable(Routes.GUIDANCE) {
            GuidanceScreen(
                onStart = {
                    navController.navigate(Routes.RECORDING) {
                        // Replace guidance so Back from recording returns Home.
                        popUpTo(Routes.GUIDANCE) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.RECORDING) {
            RecordingScreen(
                onFinished = { id ->
                    navController.navigate(Routes.loading(id)) {
                        popUpTo(Routes.RECORDING) { inclusive = true }
                    }
                },
                onTooShort = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "${Routes.LOADING}/{${Routes.ARG_RECORDING_ID}}",
            arguments = listOf(navArgument(Routes.ARG_RECORDING_ID) { type = NavType.StringType })
        ) { entry ->
            val id = entry.arguments?.getString(Routes.ARG_RECORDING_ID).orEmpty()
            LoadingScreen(
                recordingId = id,
                onDone = { doneId ->
                    navController.navigate(Routes.result(doneId)) {
                        popUpTo("${Routes.LOADING}/{${Routes.ARG_RECORDING_ID}}") { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "${Routes.RESULT}/{${Routes.ARG_RECORDING_ID}}",
            arguments = listOf(navArgument(Routes.ARG_RECORDING_ID) { type = NavType.StringType })
        ) { entry ->
            val id = entry.arguments?.getString(Routes.ARG_RECORDING_ID).orEmpty()
            ResultScreen(
                recordingId = id,
                onRecordNew = startRecordingFlow,
                onBack = {
                    if (!navController.popBackStack()) navController.navigate(Routes.HOME)
                }
            )
        }

        composable(Routes.LIST) {
            RecordingListScreen(
                onOpenResult = { id -> navController.navigate(Routes.result(id)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen()
        }
        }
    }
}

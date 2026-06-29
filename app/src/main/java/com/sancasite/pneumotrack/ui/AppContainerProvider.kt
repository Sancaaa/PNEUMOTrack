package com.sancasite.pneumotrack.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.sancasite.pneumotrack.AppContainer
import com.sancasite.pneumotrack.PneumoApp

/** Convenience accessor for the manual DI container from within Compose. */
@Composable
fun appContainer(): AppContainer {
    val context = LocalContext.current
    return remember(context) { (context.applicationContext as PneumoApp).container }
}

fun Context.container(): AppContainer = (applicationContext as PneumoApp).container

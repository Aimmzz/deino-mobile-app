package com.deino.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deino.app.navigation.DeinoNavHost
import com.deino.core.datastore.ThemeMode
import com.deino.core.designsystem.theme.DeinoTheme
import org.koin.compose.viewmodel.koinViewModel

/** Root UI bersama untuk Android dan iOS. Koin harus sudah dimulai lewat [com.deino.app.di.initKoin]. */
@Composable
fun App(viewModel: AppViewModel = koinViewModel()) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val startDestination by viewModel.startDestination.collectAsStateWithLifecycle()
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    DeinoTheme(darkTheme = darkTheme) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            startDestination?.let { DeinoNavHost(startDestination = it) }
        }
    }
}

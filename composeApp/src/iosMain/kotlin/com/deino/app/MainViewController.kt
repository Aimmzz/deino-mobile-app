package com.deino.app

import androidx.compose.ui.window.ComposeUIViewController
import com.deino.app.di.initKoin
import platform.UIKit.UIViewController

/** Dipanggil dari Swift (iOSApp.swift) sekali saat aplikasi mulai. */
fun doInitKoin() = initKoin()

fun MainViewController(): UIViewController = ComposeUIViewController { App() }

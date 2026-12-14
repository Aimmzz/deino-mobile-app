package com.deino.core.platform.di

import com.deino.core.platform.audio.AndroidAudioPlayer
import com.deino.core.platform.audio.AudioPlayer
import com.deino.core.platform.connectivity.AndroidConnectivityObserver
import com.deino.core.platform.connectivity.ConnectivityObserver
import com.deino.core.platform.share.AndroidTextSharer
import com.deino.core.platform.share.TextSharer
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<ConnectivityObserver> { AndroidConnectivityObserver(androidContext()) }
    single<TextSharer> { AndroidTextSharer(androidContext()) }
    factory<AudioPlayer> { AndroidAudioPlayer() }
}

package com.deino.core.platform.di

import com.deino.core.platform.audio.AndroidAudioPlayer
import com.deino.core.platform.audio.AudioPlayer
import com.deino.core.platform.connectivity.AndroidConnectivityObserver
import com.deino.core.platform.connectivity.ConnectivityObserver
import com.deino.core.platform.share.AndroidTextSharer
import com.deino.core.platform.share.TextSharer
import org.koin.android.ext.koin.androidContext
import com.deino.core.platform.location.AndroidDeviceLocator
import com.deino.core.platform.location.DeviceLocator
import com.deino.core.platform.compass.Compass
import com.deino.core.platform.compass.AndroidCompass
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<ConnectivityObserver> { AndroidConnectivityObserver(androidContext()) }
    single<TextSharer> { AndroidTextSharer(androidContext()) }
    single<Compass> { AndroidCompass(androidContext()) }
    single<DeviceLocator> { AndroidDeviceLocator(androidContext()) }
    factory<AudioPlayer> { AndroidAudioPlayer() }
}

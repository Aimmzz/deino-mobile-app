package com.deino.core.platform.di

import com.deino.core.platform.audio.AudioPlayer
import com.deino.core.platform.audio.IosAudioPlayer
import com.deino.core.platform.connectivity.ConnectivityObserver
import com.deino.core.platform.connectivity.IosConnectivityObserver
import com.deino.core.platform.share.IosTextSharer
import com.deino.core.platform.share.TextSharer
import com.deino.core.platform.location.IosDeviceLocator
import com.deino.core.platform.location.DeviceLocator
import com.deino.core.platform.compass.Compass
import com.deino.core.platform.compass.IosCompass
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<ConnectivityObserver> { IosConnectivityObserver() }
    single<TextSharer> { IosTextSharer() }
    single<Compass> { IosCompass() }
    single<DeviceLocator> { IosDeviceLocator() }
    factory<AudioPlayer> { IosAudioPlayer() }
}

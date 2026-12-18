package com.deino.app.di

import com.deino.core.common.di.commonModule
import com.deino.core.database.di.databaseModule
import com.deino.core.datastore.di.dataStoreModule
import com.deino.core.network.di.networkModule
import com.deino.core.platform.di.platformModule
import com.deino.core.prayer.di.prayerModule
import com.deino.core.target.di.targetModule
import com.deino.core.quran.di.quranModule
import com.deino.app.AppViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import com.deino.feature.home.di.homeModule
import com.deino.feature.prayer.di.prayerFeatureModule
import com.deino.core.doa.di.doaModule
import com.deino.feature.doa.di.doaFeatureModule
import com.deino.feature.fasting.di.fastingFeatureModule
import com.deino.feature.learn.di.learnFeatureModule
import com.deino.feature.onboarding.di.onboardingFeatureModule
import com.deino.feature.profile.di.profileFeatureModule
import com.deino.feature.qibla.di.qiblaFeatureModule
import com.deino.feature.target.di.targetFeatureModule
import com.deino.feature.quran.di.quranFeatureModule
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

/** Semua modul Koin aplikasi. Modul fitur baru ditambahkan di sini. */
val appModules = listOf(
    commonModule,
    networkModule,
    databaseModule,
    dataStoreModule,
    platformModule,
    quranModule,
    prayerModule,
    targetModule,
    homeModule,
    quranFeatureModule,
    prayerFeatureModule,
    targetFeatureModule,
    profileFeatureModule,
    doaModule,
    doaFeatureModule,
    qiblaFeatureModule,
    fastingFeatureModule,
    learnFeatureModule,
    onboardingFeatureModule,
    module { viewModelOf(::AppViewModel) },
)

fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(appModules)
    }
}

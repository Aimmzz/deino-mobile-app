package com.deino.core.datastore.di

import com.deino.core.datastore.DATASTORE_FILE_NAME
import com.deino.core.datastore.createDataStore
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val platformDataStoreModule: Module = module {
    single {
        val context = androidContext()
        createDataStore { context.filesDir.resolve(DATASTORE_FILE_NAME).absolutePath }
    }
}

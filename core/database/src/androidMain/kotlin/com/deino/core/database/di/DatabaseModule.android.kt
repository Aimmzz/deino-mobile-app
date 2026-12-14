package com.deino.core.database.di

import androidx.room3.Room
import com.deino.core.database.DeinoDatabase
import com.deino.core.database.buildDeinoDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val platformDatabaseModule: Module = module {
    single<DeinoDatabase> {
        val context = androidContext()
        Room.databaseBuilder<DeinoDatabase>(
            context = context,
            name = context.getDatabasePath(DeinoDatabase.NAME).absolutePath,
        ).buildDeinoDatabase()
    }
}

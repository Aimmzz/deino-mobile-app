package com.deino.core.database.di

import androidx.room3.Room
import com.deino.core.database.DeinoDatabase
import com.deino.core.database.buildDeinoDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

internal actual val platformDatabaseModule: Module = module {
    single<DeinoDatabase> {
        Room.databaseBuilder<DeinoDatabase>(
            name = "${documentDirectory()}/${DeinoDatabase.NAME}",
        ).buildDeinoDatabase()
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun documentDirectory(): String {
    val url = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = false,
        error = null,
    )
    return requireNotNull(url?.path)
}

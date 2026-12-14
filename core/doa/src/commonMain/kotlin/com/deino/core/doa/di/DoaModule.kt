package com.deino.core.doa.di

import com.deino.core.doa.data.DoaApi
import com.deino.core.doa.domain.DoaRepository
import org.koin.dsl.module

val doaModule = module {
    single { DoaApi(client = get()) }
    single { DoaRepository(api = get(), dao = get(), quranDao = get()) }
}

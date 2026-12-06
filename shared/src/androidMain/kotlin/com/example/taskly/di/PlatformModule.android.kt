package com.example.taskly.di

import com.example.taskly.data.local.getDatabaseBuilder
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.android.ext.koin.androidApplication
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single { KSafe(androidApplication()) }
    single { getDatabaseBuilder(androidContext()) }
}

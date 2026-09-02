package com.rocky.weaver.app.di

import com.rocky.weaver.app.MainViewModel
import com.rocky.weaver.core.coreModule
import com.rocky.weaver.core.service.DependencyAutoScoringService
import com.rocky.weaver.core.network.networkModule
import com.rocky.weaver.feature.home.HomeViewModel
import com.rocky.weaver.feature.openprojectwizard.OpenProjectWizardViewModel
import com.rocky.weaver.feature.settings.SettingsViewModel
import com.rocky.weaver.feature.workspace.WorkspaceViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    includes(networkModule, coreModule)

    single { CoroutineScope(SupervisorJob() + Dispatchers.IO) }
    single { DependencyAutoScoringService(get(), get(), get()) }

    viewModel { MainViewModel() }
    viewModel { HomeViewModel(get(), get(), get(), get(), get()) }
    viewModel { OpenProjectWizardViewModel(get()) }
    viewModel { SettingsViewModel(get(), get(), get(), get()) }
    viewModel { WorkspaceViewModel(get(), get(), get(), get(), get(), get(), get(), get()) }
}

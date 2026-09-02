package com.rocky.weaver.core

import com.rocky.weaver.core.data.repository.DefaultHomeRepository
import com.rocky.weaver.core.data.repository.DefaultReachabilityConfigRepository
import com.rocky.weaver.core.data.repository.DefaultLibraryHealthRepository
import com.rocky.weaver.core.data.repository.DefaultProjectRepository
import com.rocky.weaver.core.data.repository.DefaultReportRepository
import com.rocky.weaver.core.data.repository.DefaultSettingsRepository
import com.rocky.weaver.core.data.repository.DefaultSystemRepository
import com.rocky.weaver.core.data.repository.DefaultToolConfigRepository
import com.rocky.weaver.core.data.local.ToolConfigLocalDataSource
import com.rocky.weaver.core.data.repository.DefaultWorkspaceRepository
import com.rocky.weaver.core.shell.LocalShellExecutor
import com.rocky.weaver.core.shell.ShellExecutor
import com.rocky.weaver.core.domain.repository.HomeRepository
import com.rocky.weaver.core.domain.repository.ReachabilityConfigRepository
import com.rocky.weaver.core.domain.repository.LibraryHealthRepository
import com.rocky.weaver.core.domain.repository.ProjectRepository
import com.rocky.weaver.core.domain.repository.ReportRepository
import com.rocky.weaver.core.domain.repository.SettingsRepository
import com.rocky.weaver.core.domain.repository.SystemRepository
import com.rocky.weaver.core.domain.repository.ToolConfigRepository
import com.rocky.weaver.core.domain.repository.WorkspaceRepository
import com.rocky.weaver.core.domain.usecase.AnalyzeDependencyUseCase
import com.rocky.weaver.core.domain.usecase.CheckAllReachabilityUseCase
import com.rocky.weaver.core.domain.usecase.DeleteProjectUseCase
import com.rocky.weaver.core.domain.usecase.GenerateDependencyTreeUseCase
import com.rocky.weaver.core.domain.usecase.GetProjectsUseCase
import com.rocky.weaver.core.domain.usecase.GetToolPathUseCase
import com.rocky.weaver.core.domain.usecase.LoadCallGraphUseCase
import com.rocky.weaver.core.domain.usecase.LoadProjectReportsUseCase
import com.rocky.weaver.core.domain.usecase.OpenProjectUseCase
import com.rocky.weaver.core.domain.usecase.PickDirectoryUseCase
import com.rocky.weaver.core.domain.usecase.PickFileUseCase
import com.rocky.weaver.core.domain.usecase.PrepareDatabaseUseCase
import com.rocky.weaver.core.domain.usecase.RecreateDatabaseUseCase
import com.rocky.weaver.core.domain.usecase.RunCallGraphUseCase
import com.rocky.weaver.core.domain.usecase.RunVulnerabilityScanUseCase
import com.rocky.weaver.core.domain.usecase.SetToolPathUseCase
import com.rocky.weaver.core.domain.usecase.ValidateToolUseCase
import org.koin.dsl.module

val coreModule = module {
    single<ShellExecutor> { LocalShellExecutor() }
    single { ToolConfigLocalDataSource() }

    single<SystemRepository> { DefaultSystemRepository() }
    single<ToolConfigRepository> { DefaultToolConfigRepository(get()) }

    single { GetToolPathUseCase(get()) }
    single { SetToolPathUseCase(get()) }

    single { PickDirectoryUseCase(get()) }
    single { PickFileUseCase(get()) }

    single<HomeRepository> { DefaultHomeRepository(get()) }
    single<ProjectRepository> { DefaultProjectRepository(get()) }

    single { GetProjectsUseCase(get()) }
    single { DeleteProjectUseCase(get(), get()) }
    single { PrepareDatabaseUseCase(get(), get(), get()) }
    single { OpenProjectUseCase(get(), get()) }
    single { RecreateDatabaseUseCase(get(), get()) }

    single<SettingsRepository> { DefaultSettingsRepository(get()) }

    single { ValidateToolUseCase(get()) }

    single<WorkspaceRepository> { DefaultWorkspaceRepository(get(), get()) }
    single<ReportRepository> { DefaultReportRepository(get(), get(), get(), get()) }
    single<ReachabilityConfigRepository> { DefaultReachabilityConfigRepository(get()) }
    single<LibraryHealthRepository> {
        DefaultLibraryHealthRepository(
            get(), get(),
            remoteDataClient = get(),
            osvApiClient = get(),
            nvdApiClient = get(),
            mavenCentralApiClient = get()
        )
    }

    single { RunCallGraphUseCase(get(), get()) }
    single { GenerateDependencyTreeUseCase(get(), get()) }
    single { RunVulnerabilityScanUseCase(get(), get(), get()) }
    single { LoadCallGraphUseCase(get()) }
    single { LoadProjectReportsUseCase(get()) }
    single { AnalyzeDependencyUseCase(get(), get()) }
    single { CheckAllReachabilityUseCase(get(), get(), get(), get()) }
}

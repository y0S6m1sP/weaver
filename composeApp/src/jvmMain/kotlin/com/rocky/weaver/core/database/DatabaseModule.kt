package com.rocky.weaver.core.database

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import org.koin.dsl.module

val databaseModule = module {
    single<AppDatabase> {
        val builder = getDatabaseBuilder()
        builder.setDriver(BundledSQLiteDriver())
        builder.build()
    }
    single<ProjectDao> { get<AppDatabase>().projectDao() }
    single<VulnerabilityDao> { get<AppDatabase>().vulnerabilityDao() }
    single<DependencyHealthSummaryDao> { get<AppDatabase>().dependencyHealthSummaryDao() }
}

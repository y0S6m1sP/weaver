package com.rocky.weaver.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [ProjectEntity::class, VulnerabilityEntity::class, DependencyHealthSummaryEntity::class],
    version = 8
)
@TypeConverters(ProjectStatusConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun vulnerabilityDao(): VulnerabilityDao
    abstract fun dependencyHealthSummaryDao(): DependencyHealthSummaryDao
}

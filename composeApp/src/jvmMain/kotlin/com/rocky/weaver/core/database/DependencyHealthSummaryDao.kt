package com.rocky.weaver.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface DependencyHealthSummaryDao {
    @Query("SELECT * FROM dependency_health_summaries WHERE projectPath = :projectPath ORDER BY `group`, name, version")
    fun observeDependencyHealthSummariesByProject(projectPath: String): Flow<List<DependencyHealthSummaryEntity>>

    @Query("SELECT * FROM dependency_health_summaries WHERE projectPath = :projectPath ORDER BY `group`, name, version")
    suspend fun getDependencyHealthSummariesByProject(projectPath: String): List<DependencyHealthSummaryEntity>

    @Query("SELECT * FROM dependency_health_summaries WHERE projectPath = :projectPath AND dependencyKey = :dependencyKey LIMIT 1")
    suspend fun getDependencyHealthSummary(projectPath: String, dependencyKey: String): DependencyHealthSummaryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDependencyHealthSummaries(summaries: List<DependencyHealthSummaryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDependencyHealthSummary(summary: DependencyHealthSummaryEntity)

    @Query("DELETE FROM dependency_health_summaries WHERE projectPath = :projectPath")
    suspend fun deleteDependencyHealthSummariesByProject(projectPath: String)

    @Transaction
    suspend fun replaceAllDependencyHealthSummaries(projectPath: String, summaries: List<DependencyHealthSummaryEntity>) {
        deleteDependencyHealthSummariesByProject(projectPath)
        insertDependencyHealthSummaries(summaries)
    }
}

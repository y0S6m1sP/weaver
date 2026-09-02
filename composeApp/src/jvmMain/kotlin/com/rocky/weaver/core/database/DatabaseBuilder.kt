package com.rocky.weaver.core.database

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.rocky.weaver.core.common.AppConstants
import java.io.File

private val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE dependency_health_summaries ADD COLUMN vector4Score INTEGER")
    }
}

private val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("""
            CREATE TABLE dependency_health_summaries_new (
                projectPath TEXT NOT NULL,
                dependencyKey TEXT NOT NULL,
                `group` TEXT NOT NULL,
                name TEXT NOT NULL,
                version TEXT NOT NULL,
                purl TEXT,
                cpe TEXT,
                ecosystem TEXT,
                bomRef TEXT,
                buildSystem TEXT,
                analysisStatus TEXT NOT NULL DEFAULT 'PENDING',
                analysisError TEXT,
                updatedAt TEXT,
                overallScore INTEGER,
                detailJson TEXT,
                PRIMARY KEY(projectPath, dependencyKey)
            )
        """.trimIndent())
        connection.execSQL("""
            INSERT INTO dependency_health_summaries_new
                (projectPath, dependencyKey, `group`, name, version,
                 purl, cpe, ecosystem, bomRef, buildSystem,
                 analysisStatus, analysisError, updatedAt, overallScore, detailJson)
            SELECT projectPath, dependencyKey, `group`, name, version,
                   purl, cpe, ecosystem, bomRef, buildSystem,
                   analysisStatus, analysisError, updatedAt, overallScore, detailJson
            FROM dependency_health_summaries
        """.trimIndent())
        connection.execSQL("DROP TABLE dependency_health_summaries")
        connection.execSQL("ALTER TABLE dependency_health_summaries_new RENAME TO dependency_health_summaries")

        connection.execSQL("""
            CREATE TABLE vulnerabilities_new (
                id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                projectPath TEXT NOT NULL,
                vulnerabilityId TEXT NOT NULL,
                severity TEXT NOT NULL,
                description TEXT NOT NULL,
                cvssScore REAL NOT NULL DEFAULT 0.0,
                artifactName TEXT NOT NULL,
                artifactVersion TEXT NOT NULL,
                artifactType TEXT NOT NULL,
                reachabilityLevel INTEGER NOT NULL,
                isReachabilityChecked INTEGER NOT NULL,
                isReachabilitySupported INTEGER NOT NULL
            )
        """.trimIndent())
        connection.execSQL("""
            INSERT INTO vulnerabilities_new
                (id, projectPath, vulnerabilityId, severity, description,
                 cvssScore, artifactName, artifactVersion, artifactType,
                 reachabilityLevel, isReachabilityChecked, isReachabilitySupported)
            SELECT id, projectPath, vulnerabilityId, severity, description,
                   cvssScore, artifactName, artifactVersion, artifactType,
                   reachabilityLevel, isReachabilityChecked, isReachabilitySupported
            FROM vulnerabilities
        """.trimIndent())
        connection.execSQL("DROP TABLE vulnerabilities")
        connection.execSQL("ALTER TABLE vulnerabilities_new RENAME TO vulnerabilities")
    }
}

fun getDatabaseBuilder(): RoomDatabase.Builder<AppDatabase> {
    val userHome = System.getProperty("user.home")
    val weaverDir = File(userHome, AppConstants.APP_DIR_NAME)
    if (!weaverDir.exists()) {
        weaverDir.mkdirs()
    }
    val dbFile = File(weaverDir, AppConstants.Database.DB_NAME)
    return Room.databaseBuilder<AppDatabase>(
        name = dbFile.absolutePath,
    )
        .addMigrations(MIGRATION_6_7, MIGRATION_7_8)
        .fallbackToDestructiveMigration(dropAllTables = true)
}

package com.rocky.weaver.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.rocky.weaver.core.model.Project
import com.rocky.weaver.core.model.ProjectStatus

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val sourcePath: String,
    val projectPath: String,
    val javaVersionPath: String? = null,
    val status: ProjectStatus
)

fun ProjectEntity.toDomain() = Project(id, name, sourcePath, projectPath, javaVersionPath, status)
fun Project.toEntity() = ProjectEntity(id, name, sourcePath, projectPath, javaVersionPath, status)

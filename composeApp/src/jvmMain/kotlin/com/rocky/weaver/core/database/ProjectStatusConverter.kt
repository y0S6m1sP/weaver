package com.rocky.weaver.core.database

import androidx.room.TypeConverter
import com.rocky.weaver.core.model.ProjectStatus

class ProjectStatusConverter {
    @TypeConverter
    fun fromProjectStatus(status: ProjectStatus): String = status.name

    @TypeConverter
    fun toProjectStatus(value: String): ProjectStatus = ProjectStatus.fromString(value)
}

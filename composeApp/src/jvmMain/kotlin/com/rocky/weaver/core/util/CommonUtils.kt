package com.rocky.weaver.core.util

object CommonUtils {
    fun getProjectName(path: String): String {
        return java.io.File(path).name
    }
}

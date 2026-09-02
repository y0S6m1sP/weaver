package com.rocky.weaver.core.data.util.command

object PlatformExecutable {
    private val isWindows = System.getProperty("os.name").lowercase().contains("win")

    val gradle: String
        get() = if (isWindows) ".\\gradlew.bat" else "./gradlew"

    val maven: String
        get() = if (isWindows) ".\\mvnw.cmd" else "./mvnw"
}

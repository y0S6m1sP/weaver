package com.rocky.weaver.core.data.util.command

object DependencyCommandBuilder {

    fun buildGradleCycloneDxCommand(
        gradlePath: String,
        initScriptPath: String,
        storagePath: String
    ): List<String> = listOf(gradlePath, "cyclonedxBom", "--init-script", initScriptPath, "-PbomDest=${storagePath}")

    fun buildMavenCycloneDxCommand(
        mavenPath: String,
        storagePath: String
    ): List<String> = listOf(mavenPath, "org.cyclonedx:cyclonedx-maven-plugin:makeAggregateBom", "-DoutputDirectory=${storagePath}", "-DoutputName=bom")
}

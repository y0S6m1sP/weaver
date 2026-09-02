package com.rocky.weaver.core.data.util.command

import java.io.File

object GrypeCommandBuilder {

    fun buildToolVersionCommand(toolPath: String, isGrype: Boolean = false): List<String> =
        if (isGrype) listOf(toolPath, "version") else listOf(toolPath, "--version")

    fun buildGrypeScanCommand(grypePath: String, bomFile: File, outputFile: File): List<String> = listOf(
        grypePath,
        "sbom:${bomFile.absolutePath}",
        "-o", "json",
        "--file", outputFile.absolutePath
    )
}

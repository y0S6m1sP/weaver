package com.rocky.weaver.core.data.util.command

import java.io.File

object CodeQlCommandBuilder {

    fun buildCreateCodeQLDatabaseCommand(
        cliPath: String,
        projectDir: File,
        language: String,
        outputDb: File,
        command: String? = null
    ): List<String> {
        val args = mutableListOf(
            cliPath, "database", "create", outputDb.absolutePath,
            "--language=$language",
            "--source-root=${projectDir.absolutePath}",
            "--overwrite"
        )
        if (!command.isNullOrBlank()) {
            args.add("--command")
            args.add(command)
        }
        return args
    }

    fun buildAnalyzeCodeQLCommand(
        cliPath: String,
        database: File,
        queries: List<String>,
        format: String,
        output: File,
        download: Boolean
    ): List<String> {
        val args = mutableListOf(cliPath, "database", "analyze", database.absolutePath)
        args.addAll(queries)
        args.add("--format=$format")
        args.add("--output=${output.absolutePath}")
        if (download) args.add("--download")
        return args
    }

    fun buildRunCodeQLQueryCommand(
        cliPath: String,
        database: File,
        query: File,
        output: File,
        searchPath: String? = null
    ): List<String> {
        val args = mutableListOf(
            cliPath, "query", "run", query.absolutePath,
            "--database=${database.absolutePath}",
            "--output=${output.absolutePath}"
        )
        if (!searchPath.isNullOrBlank()) {
            args.add("--search-path=$searchPath")
        }
        return args
    }

    fun buildDecodeBqrsCommand(
        cliPath: String,
        bqrsFile: File,
        outputFile: File,
        format: String
    ): List<String> = listOf(
        cliPath, "bqrs", "decode", bqrsFile.absolutePath,
        "--output=${outputFile.absolutePath}",
        "--format=$format"
    )
}

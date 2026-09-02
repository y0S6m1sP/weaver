package com.rocky.weaver.core.shell

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.logging.Logger

interface ShellExecutor {
    suspend fun execute(command: List<String>, workingDir: File? = null, environment: Map<String, String>? = null): CommandResult
}

class LocalShellExecutor : ShellExecutor {
    private val logger = Logger.getLogger("ShellExecutor")

    override suspend fun execute(command: List<String>, workingDir: File?, environment: Map<String, String>?): CommandResult = withContext(Dispatchers.IO) {
        try {
            val executedCommand = command.joinToString(" ")
            logger.info { "Executing command: $executedCommand" }
            
            val processBuilder = ProcessBuilder(command)
            if (workingDir != null) {
                processBuilder.directory(workingDir)
            }
            if (!environment.isNullOrEmpty()) {
                processBuilder.environment().putAll(environment)
            }
            
            val process = processBuilder.start()

            var stdOut = ""
            var stdErr = ""
            
            val outThread = Thread {
                stdOut = process.inputStream.bufferedReader().use { it.readText() }
            }
            val errThread = Thread {
                stdErr = process.errorStream.bufferedReader().use { it.readText() }
            }
            
            outThread.start()
            errThread.start()
            
            val exitCode = process.waitFor()
            outThread.join()
            errThread.join()

            if (exitCode != 0) {
                logger.severe { "Command failed with exit code $exitCode: $stdErr" }
            }

            CommandResult(exitCode, stdOut, stdErr)
        } catch (e: IOException) {
            logger.severe("Failed to execute command: ${command.joinToString(" ")}")
            CommandResult(-1, "", "Failed to execute command: ${command.joinToString(" ")}. Error: ${e.message}")
        } catch (e: InterruptedException) {
            logger.severe( "Command execution interrupted: ${command.joinToString(" ")}")
            CommandResult(-1, "", "Command execution interrupted: ${e.message}")
        }
    }
}

package com.rocky.weaver.core.shell

data class CommandResult(
    val exitCode: Int,
    val stdOut: String,
    val stdErr: String
) {
    fun isSuccess(): Boolean = exitCode == 0
}

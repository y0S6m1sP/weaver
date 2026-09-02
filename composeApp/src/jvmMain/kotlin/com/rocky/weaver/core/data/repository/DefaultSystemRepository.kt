package com.rocky.weaver.core.data.repository

import com.rocky.weaver.core.domain.repository.SystemRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.swing.Swing
import java.awt.Component
import java.awt.KeyboardFocusManager
import java.io.File
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

class DefaultSystemRepository : SystemRepository {

    override suspend fun pickDirectory(title: String, initialDirectory: String?): String? =
        withContext(Dispatchers.Swing) {
            val chooser = JFileChooser().apply {
                fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
                dialogTitle = title
                initialDirectory?.let { currentDirectory = File(it) }
            }

            if (chooser.showOpenDialog(currentParent()) == JFileChooser.APPROVE_OPTION) {
                chooser.selectedFile.absolutePath
            } else {
                null
            }
        }

    override suspend fun pickFile(
        title: String,
        initialDirectory: String?,
        extensions: List<String>?
    ): String? = withContext(Dispatchers.Swing) {
        val chooser = JFileChooser().apply {
            fileSelectionMode = JFileChooser.FILES_ONLY
            dialogTitle = title
            initialDirectory?.let { currentDirectory = File(it) }

            extensions?.let { exts ->
                if (exts.isNotEmpty()) {
                    val description = exts.joinToString(", ") { "*.$it" }
                    val filter = FileNameExtensionFilter("Supported Files ($description)", *exts.toTypedArray())
                    fileFilter = filter
                }
            }
        }

        if (chooser.showOpenDialog(currentParent()) == JFileChooser.APPROVE_OPTION) {
            chooser.selectedFile.absolutePath
        } else {
            null
        }
    }

    private fun currentParent(): Component? {
        val focusManager = KeyboardFocusManager.getCurrentKeyboardFocusManager()
        return focusManager.focusedWindow ?: focusManager.activeWindow
    }
}

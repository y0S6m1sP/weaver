import java.net.URL
import java.io.File
import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.file.FileSystemOperations
import org.gradle.api.file.ArchiveOperations
import org.gradle.api.file.RelativePath
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction

abstract class SetupExternalToolsTask @Inject constructor(
    private val fs: FileSystemOperations,
    private val archives: ArchiveOperations
) : DefaultTask() {

    @get:Input
    abstract val grypeVersion: Property<String>

    @get:Input
    abstract val codeqlVersion: Property<String>

    @get:Input
    abstract val mavenVersion: Property<String>

    @get:Input
    abstract val gradleVersion: Property<String>

    @get:OutputDirectory
    abstract val grypeDir: Property<File>

    @get:OutputDirectory
    abstract val codeqlDir: Property<File>

    @get:OutputDirectory
    abstract val mavenDir: Property<File>

    @get:OutputDirectory
    abstract val gradleDir: Property<File>

    init {
        grypeVersion.convention("0.111.0")
        codeqlVersion.convention("2.25.1")
        mavenVersion.convention("3.9.6")
        gradleVersion.convention("8.5")
    }

    @TaskAction
    fun execute() {
        val os = System.getProperty("os.name").lowercase()
        val arch = System.getProperty("os.arch").lowercase()

        installGrype(os, arch)
        installCodeQL(os)
        installMaven(os)
        installGradle(os)
    }

    private fun installGrype(os: String, arch: String) {
        val target = grypeDir.get()
        if (target.exists() && target.list()?.isNotEmpty() == true) return

        val version = grypeVersion.get()
        val (fileName, url) = when {
            os.contains("windows") -> "grype_${version}_windows_amd64.zip" to "https://github.com/anchore/grype/releases/download/v$version/grype_${version}_windows_amd64.zip"
            os.contains("mac") -> {
                val suffix = if (arch.contains("aarch64") || arch.contains("arm64")) "arm64" else "amd64"
                "grype_${version}_darwin_$suffix.tar.gz" to "https://github.com/anchore/grype/releases/download/v$version/grype_${version}_darwin_$suffix.tar.gz"
            }
            else -> "grype_${version}_linux_amd64.tar.gz" to "https://github.com/anchore/grype/releases/download/v$version/grype_${version}_linux_amd64.tar.gz"
        }

        downloadAndExtract(url, fileName, target, os, "grype", stripFirstDir = false)
    }

    private fun installCodeQL(os: String) {
        val target = codeqlDir.get()
        if (target.exists() && target.list()?.isNotEmpty() == true) return

        val version = codeqlVersion.get()
        val fileName = when {
            os.contains("windows") -> "codeql-win64.zip"
            os.contains("mac") -> "codeql-osx64.zip"
            else -> "codeql-linux64.zip"
        }
        val url = "https://github.com/github/codeql-cli-binaries/releases/download/v$version/$fileName"

        downloadAndExtract(url, fileName, target, os, "codeql", stripFirstDir = true)
    }

    private fun installMaven(os: String) {
        val target = mavenDir.get()
        if (target.exists() && target.list()?.isNotEmpty() == true) return

        val version = mavenVersion.get()
        val fileName = if (os.contains("windows")) "apache-maven-$version-bin.zip" else "apache-maven-$version-bin.tar.gz"
        val url = "https://archive.apache.org/dist/maven/maven-3/$version/binaries/$fileName"

        downloadAndExtract(url, fileName, target, os, "mvn", stripFirstDir = true)
    }

    private fun installGradle(os: String) {
        val target = gradleDir.get()
        if (target.exists() && target.list()?.isNotEmpty() == true) return

        val version = gradleVersion.get()
        val fileName = "gradle-$version-bin.zip"
        val url = "https://services.gradle.org/distributions/$fileName"

        downloadAndExtract(url, fileName, target, os, "gradle", stripFirstDir = true)
    }

    private fun downloadAndExtract(
        url: String,
        fileName: String,
        finalDestDir: File,
        os: String,
        exeName: String,
        stripFirstDir: Boolean = false
    ) {
        val parentDir = finalDestDir.parentFile ?: error("No parent directory for $finalDestDir")
        if (!parentDir.exists()) parentDir.mkdirs()

        val tmpDir = File(parentDir, "${finalDestDir.name}_tmp")
        if (tmpDir.exists()) tmpDir.deleteRecursively()
        tmpDir.mkdirs()

        val archiveFile = File(tmpDir, fileName)
        println("Downloading: $url")

        URL(url).openStream().use { input ->
            archiveFile.outputStream().use { output -> input.copyTo(output) }
        }

        println("Extracting $fileName to ${finalDestDir.name}...")
        fs.copy {
            val tree = if (fileName.endsWith(".zip")) archives.zipTree(archiveFile) else archives.tarTree(archives.gzip(archiveFile))
            from(tree) {
                if (stripFirstDir) {
                    eachFile {
                        relativePath = RelativePath(true, *relativePath.segments.drop(1).toTypedArray())
                    }
                    includeEmptyDirs = false
                }
            }
            into(tmpDir)
        }

        archiveFile.delete()

        if (finalDestDir.exists()) finalDestDir.deleteRecursively()
        tmpDir.renameTo(finalDestDir)

        if (!os.contains("windows")) {
            finalDestDir.walkTopDown().forEach { file ->
                if (file.isFile && (file.name == exeName || file.parentFile?.name == "bin")) {
                    file.setExecutable(true, false)
                }
            }
        }

        println("Installation complete: $exeName at ${finalDestDir.absolutePath}")
    }
}

val toolsDirectory = file("tools")

tasks.register<SetupExternalToolsTask>("setupExternalTools") {
    grypeDir.set(File(toolsDirectory, "grype"))
    codeqlDir.set(File(toolsDirectory, "codeql"))
    mavenDir.set(File(toolsDirectory, "maven"))
    gradleDir.set(File(toolsDirectory, "gradle"))
}
package com.rocky.weaver.core.data.util.workspace

object WorkspaceScriptTemplates {

    val gradleInitScript = """
        initscript {
            repositories {
                maven { url "https://plugins.gradle.org/m2/" }
                mavenCentral()
            }
            dependencies {
                classpath 'org.cyclonedx:cyclonedx-gradle-plugin:1.7.4'
            }
        }

        allprojects {
            apply plugin: org.cyclonedx.gradle.CycloneDxPlugin

            if (project.hasProperty("bomDest")) {
                cyclonedxBom {
                    destination = file(project.property("bomDest"))
                }
            }
        }
    """.trimIndent()

    val qlPackYaml = """
        name: weaver/scripts
        version: 1.0.0
        dependencies:
          codeql/java-all: "*"
    """.trimIndent()
}

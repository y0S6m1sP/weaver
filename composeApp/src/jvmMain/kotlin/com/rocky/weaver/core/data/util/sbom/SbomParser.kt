package com.rocky.weaver.core.data.util.sbom

import com.rocky.weaver.core.common.AppConstants
import com.rocky.weaver.core.domain.error.AnalysisError
import com.rocky.weaver.core.domain.result.Result
import com.rocky.weaver.core.model.DependencyInfo
import com.rocky.weaver.core.model.PackageEcosystem
import com.rocky.weaver.core.model.SbomDocument
import com.rocky.weaver.core.model.SbomFormat
import com.rocky.weaver.core.network.util.jsonArray
import com.rocky.weaver.core.network.util.string
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

object SbomParser {
    private val supportedNames = listOf(
        AppConstants.Files.BOM_JSON,
        AppConstants.Files.BOM_XML,
        "sbom.json",
        "sbom.xml",
        "sbom.spdx.json",
        "spdx.json",
        "spdx.spdx.json"
    )

    fun findSupportedSbom(projectDir: File): File? {
        val directMatch = supportedNames
            .asSequence()
            .map { File(projectDir, it) }
            .firstOrNull(File::exists)
        if (directMatch != null) return directMatch

        return projectDir.listFiles()
            ?.filter(File::isFile)
            ?.sortedBy { it.name }
            ?.firstOrNull { candidate ->
                val name = candidate.name.lowercase()
                name.endsWith(".spdx.json") ||
                        name.endsWith(".cdx.json") ||
                        name.endsWith(".cdx.xml") ||
                        name.endsWith(".cyclonedx.json") ||
                        name.endsWith(".cyclonedx.xml")
            }
    }

    fun parse(file: File, json: Json): Result<SbomDocument, AnalysisError> {
        return try {
            val content = file.readText()
            when (file.extension.lowercase()) {
                "json" -> parseJson(content, json)
                "xml" -> parseXml(file)
                else -> detectByContent(content, json, file)
            }
        } catch (e: Exception) {
            Result.Failure(AnalysisError.ExecutionFailed("SBOM Parse", e.message))
        }
    }

    private fun detectByContent(
        content: String,
        json: Json,
        file: File
    ): Result<SbomDocument, AnalysisError> {
        val trimmed = content.trimStart()
        return when {
            trimmed.startsWith("{") -> parseJson(content, json)
            trimmed.startsWith("<") -> parseXml(file)
            else -> Result.Failure(AnalysisError.ExecutionFailed("SBOM Parse", "Unsupported SBOM format"))
        }
    }

    private fun parseJson(content: String, json: Json): Result<SbomDocument, AnalysisError> {
        val root = json.parseToJsonElement(content).jsonObject
        return when {
            root.string("bomFormat") == "CycloneDX" -> Result.Success(
                SbomDocument(
                    format = SbomFormat.CYCLONEDX,
                    dependencies = parseCycloneDxJson(root)
                )
            )

            root.containsKey("spdxVersion") || root.containsKey("packages") -> Result.Success(
                SbomDocument(
                    format = SbomFormat.SPDX,
                    dependencies = parseSpdxJson(root)
                )
            )

            else -> Result.Failure(AnalysisError.ExecutionFailed("SBOM Parse", "Unsupported SBOM JSON schema"))
        }
    }

    private fun parseXml(file: File): Result<SbomDocument, AnalysisError> {
        val doc = DocumentBuilderFactory.newInstance()
            .apply { isNamespaceAware = true }
            .newDocumentBuilder()
            .parse(file)
        doc.documentElement.normalize()

        val root = doc.documentElement
        val rootName = root.localName ?: root.nodeName

        return when {
            rootName.equals("bom", ignoreCase = true) -> Result.Success(
                SbomDocument(
                    format = SbomFormat.CYCLONEDX,
                    dependencies = parseCycloneDxXml(doc.getElementsByTagNameNS("*", "component"))
                )
            )

            rootName.contains("SpdxDocument", ignoreCase = true) -> Result.Failure(
                AnalysisError.ExecutionFailed("SBOM Parse", "SPDX XML is not supported yet")
            )

            else -> Result.Failure(AnalysisError.ExecutionFailed("SBOM Parse", "Unsupported SBOM XML schema"))
        }
    }

    private fun parseCycloneDxJson(root: JsonObject): List<DependencyInfo> {
        return root.jsonArray("components")
            .mapNotNull { component ->
                val item = component as? JsonObject ?: return@mapNotNull null
                if (item.string("type") != "library") return@mapNotNull null

                val purl = item.string("purl")
                val inferred = PurlParser.parse(purl)
                val references = parseCycloneDxReferences(item.jsonArray("externalReferences"))

                DependencyInfo(
                    group = item.string("group").ifBlank { inferred?.namespace.orEmpty() },
                    name = item.string("name").ifBlank { inferred?.name.orEmpty() },
                    version = item.string("version").ifBlank { inferred?.version ?: "Unknown" },
                    purl = purl,
                    cpe = item.string("cpe").ifBlank { null },
                    ecosystem = inferred?.ecosystem ?: inferEcosystem(item.string("group"), item.string("name"), purl),
                    bomRef = item.string("bom-ref").ifBlank { null }
                ).takeIf { it.name.isNotBlank() && it.ecosystem == PackageEcosystem.MAVEN }
            }
            .sortedWith(compareBy({ it.group }, { it.name }, { it.version }))
    }

    private fun parseSpdxJson(root: JsonObject): List<DependencyInfo> {
        return root.jsonArray("packages")
            .mapNotNull { pkg ->
                val item = pkg as? JsonObject ?: return@mapNotNull null
                val name = item.string("name")
                if (name.isBlank()) return@mapNotNull null
                if (name == "SPDXRef-DOCUMENT" || item.string("SPDXID") == "SPDXRef-DOCUMENT") return@mapNotNull null

                val version = item.string("versionInfo").ifBlank { "Unknown" }
                val externalRefs = item.jsonArray("externalRefs")
                val purl = externalRefs
                    .firstValue("referenceType", "purl", "referenceLocator")
                    ?.removePrefix("pkg:")
                    ?.let { "pkg:$it" }
                val cpe = externalRefs.firstValue("referenceType", "cpe23Type", "referenceLocator")
                val inferred = PurlParser.parse(purl)

                DependencyInfo(
                    group = inferred?.namespace.orEmpty(),
                    name = name,
                    version = version,
                    purl = purl,
                    cpe = cpe,
                    ecosystem = inferred?.ecosystem ?: inferEcosystem("", name, purl),
                    bomRef = item.string("SPDXID").ifBlank { null }
                ).takeIf { it.ecosystem == PackageEcosystem.MAVEN }
            }
            .sortedWith(compareBy({ it.group }, { it.name }, { it.version }))
    }

    private fun parseCycloneDxXml(componentsNodeList: org.w3c.dom.NodeList): List<DependencyInfo> {
        val nodes = (0 until componentsNodeList.length).mapNotNull { componentsNodeList.item(it) as? Element }
        return nodes
            .filter { it.getAttribute("type") == "library" }
            .mapNotNull { element ->
                val purl = element.firstChildText("purl")
                val inferred = PurlParser.parse(purl)
                val references = element.childElements("externalReferences")
                    .flatMap { it.childElements("reference") }
                    .mapNotNull { ref ->
                        val type = ref.getAttribute("type").ifBlank { null } ?: return@mapNotNull null
                        val url = ref.firstChildText("url").ifBlank { null } ?: return@mapNotNull null
                        type to url
                    }.toMap()

                DependencyInfo(
                    group = element.firstChildText("group").ifBlank { inferred?.namespace.orEmpty() },
                    name = element.firstChildText("name").ifBlank { inferred?.name.orEmpty() },
                    version = element.firstChildText("version").ifBlank { inferred?.version ?: "Unknown" },
                    purl = purl.ifBlank { null },
                    cpe = element.firstChildText("cpe").ifBlank { null },
                    ecosystem = inferred?.ecosystem ?: inferEcosystem(
                        element.firstChildText("group"),
                        element.firstChildText("name"),
                        purl
                    ),
                    bomRef = element.getAttribute("bom-ref").ifBlank { null }
                ).takeIf { it.name.isNotBlank() && it.ecosystem == PackageEcosystem.MAVEN }
            }
            .sortedWith(compareBy({ it.group }, { it.name }, { it.version }))
    }

    private fun parseCycloneDxReferences(references: List<JsonElement>): Map<String, String> {
        return references.mapNotNull { reference ->
            val item = reference as? JsonObject ?: return@mapNotNull null
            val type = item.string("type").ifBlank { return@mapNotNull null }
            val url = item.string("url").ifBlank { return@mapNotNull null }
            type to url
        }.toMap()
    }

    private fun inferEcosystem(group: String, @Suppress("UNUSED_PARAMETER") name: String, purl: String?): PackageEcosystem? {
        val inferredByPurl = PurlParser.parse(purl)?.ecosystem
        if (inferredByPurl != null) return inferredByPurl

        return when {
            group.contains(".") -> PackageEcosystem.MAVEN
            else -> null
        }
    }
}

data class ParsedPurl(
    val ecosystem: PackageEcosystem,
    val namespace: String?,
    val name: String,
    val version: String?
)

object PurlParser {
    fun parse(purl: String?): ParsedPurl? {
        if (purl.isNullOrBlank() || !purl.startsWith("pkg:")) return null

        val payload = purl.removePrefix("pkg:")
        val mainSection = payload.substringBefore('?').substringBefore('#')
        val type = mainSection.substringBefore('/')
        val coordinates = mainSection.substringAfter('/', "")
        if (type.isBlank() || coordinates.isBlank()) return null

        val versionSplit = coordinates.substringBefore('@')
        val version = coordinates.substringAfter('@', "").ifBlank { null }
        val parts = versionSplit.split('/').filter { it.isNotBlank() }
        if (parts.isEmpty()) return null

        val namespace = parts.dropLast(1).joinToString("/").ifBlank { null }
        val name = parts.last()

        val ecosystem = when (type.lowercase()) {
            "maven" -> PackageEcosystem.MAVEN
            else -> return null
        }

        return ParsedPurl(
            ecosystem = ecosystem,
            namespace = namespace,
            name = name,
            version = version
        )
    }
}

private fun List<JsonElement>.firstValue(
    matchKey: String,
    matchValue: String,
    targetKey: String
): String? {
    return firstNotNullOfOrNull { element ->
        val item = element as? JsonObject ?: return@firstNotNullOfOrNull null
        if (!item.string(matchKey).equals(matchValue, ignoreCase = true)) return@firstNotNullOfOrNull null
        item.string(targetKey).ifBlank { null }
    }
}


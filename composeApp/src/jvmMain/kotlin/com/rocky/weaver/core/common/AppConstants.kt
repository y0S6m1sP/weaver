package com.rocky.weaver.core.common

object AppConstants {
    const val APP_DIR_NAME = ".weaver"
    const val APP_NAME = "Weaver"

    object Database {
        const val DB_NAME = "weaver.db"
        const val CODEQL_DB_DIR = "codeql_db"
    }

    object Files {
        const val CALL_GRAPH = "call-graph.json"
        const val BOM_XML = "bom.xml"
        const val BOM_JSON = "bom.json"
        const val SARIF = "analysis_result.sarif"
        const val VULNERABILITY = "vulnerability.json"
        const val INIT_SCRIPT = "cyclonedx-init.gradle"
        const val BQRS_OUTPUT = "call-graph.bqrs"
        const val JSON_OUTPUT = "call-graph.json"
    }

    object Network {
        const val USER_AGENT = "Weaver/1.0"
        const val NVD_PAGE_SIZE = 200
        val HTTP_SUCCESS = 200..299
    }

    object Scripts {
        const val CODEQL_SCRIPTS_DIR = "scripts"
        const val QL_PACK_FILE = "qlpack.yml"
        const val QUERY_FILE = "call-graph.ql"
        val RESOURCE_FILES = listOf(QUERY_FILE)
        const val REACHABILITY_SCRIPTS_RESOURCE_DIR = "scripts/reachability"
        const val REACHABILITY_MANIFEST_FILE = "manifest.txt"
    }
}

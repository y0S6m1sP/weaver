package com.rocky.weaver.core.domain.error

sealed class ProjectError : DomainError {
    abstract override val message: String
    
    data object DirectoryNotFound : ProjectError() {
        override val message = "Project directory not found"
    }
    
    data object UnsupportedType : ProjectError() {
        override val message = "Only Gradle and Maven projects are supported"
    }
    
    data object DatabaseCreationFailed : ProjectError() {
        override val message = "Failed to create CodeQL database"
    }
}

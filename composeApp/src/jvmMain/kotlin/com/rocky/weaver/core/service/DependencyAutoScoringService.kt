package com.rocky.weaver.core.service

import com.rocky.weaver.core.domain.repository.ReportRepository
import com.rocky.weaver.core.domain.result.getOrNull
import com.rocky.weaver.core.domain.result.onFailure
import com.rocky.weaver.core.domain.result.onSuccess
import com.rocky.weaver.core.domain.usecase.AnalyzeDependencyUseCase
import com.rocky.weaver.core.model.DependencyAnalysisStatus
import com.rocky.weaver.core.model.DependencyHealthSummary
import com.rocky.weaver.core.model.toDependencyInfo
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.apache.maven.artifact.versioning.ComparableVersion

data class ScoringProgress(val completed: Int, val total: Int)

class DependencyAutoScoringService(
    private val applicationScope: CoroutineScope,
    private val analyzeDependencyUseCase: AnalyzeDependencyUseCase,
    private val reportRepository: ReportRepository
) {
    private val _progress = MutableStateFlow<ScoringProgress?>(null)
    val progress: StateFlow<ScoringProgress?> = _progress.asStateFlow()

    private var job: Job? = null

    fun start(projectPath: String) {
        job?.cancel()
        job = applicationScope.launch { runLoop(projectPath) }
    }

    fun cancel() {
        job?.cancel()
        _progress.value = null
    }

    private fun latestPerCoordinate(all: List<DependencyHealthSummary>): List<DependencyHealthSummary> =
        all.groupBy { "${it.group}:${it.name}" }
            .values
            .mapNotNull { group ->
                group.maxWithOrNull { a, b ->
                    ComparableVersion(a.version).compareTo(ComparableVersion(b.version))
                }
            }

    private suspend fun runLoop(projectPath: String) {
        val retryCount = mutableMapOf<String, Int>()

        while (true) {
            val all = reportRepository.getDependencyHealthSummaries(projectPath).getOrNull() ?: break
            val representatives = latestPerCoordinate(all)

            val pending = representatives.filter {
                it.analysisStatus == DependencyAnalysisStatus.PENDING ||
                    it.analysisStatus == DependencyAnalysisStatus.LOADING
            }
            val retryable = representatives.filter {
                it.analysisStatus == DependencyAnalysisStatus.FAILED &&
                    (retryCount[it.dependencyKey] ?: 0) < MAX_RETRIES
            }
            val toProcess = pending + retryable
            if (toProcess.isEmpty()) break

            var doneCount = representatives.count { it.analysisStatus == DependencyAnalysisStatus.ANALYZED }
            val total = representatives.size

            toProcess.forEachIndexed { index, dep ->
                if (index > 0) delay(DELAY)
                _progress.value = ScoringProgress(completed = doneCount, total = total)
                analyzeDependencyUseCase(projectPath, dep.dependencyKey, dep.toDependencyInfo())
                    .onSuccess { doneCount++ }
                    .onFailure { retryCount[dep.dependencyKey] = (retryCount[dep.dependencyKey] ?: 0) + 1 }
                _progress.value = ScoringProgress(completed = doneCount, total = total)
            }
        }

        _progress.value = null
    }

    companion object {
        private const val MAX_RETRIES = 3
        private val DELAY = 3.seconds
    }
}

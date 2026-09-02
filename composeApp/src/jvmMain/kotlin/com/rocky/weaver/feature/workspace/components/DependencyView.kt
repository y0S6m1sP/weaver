package com.rocky.weaver.feature.workspace.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.rocky.weaver.core.data.util.libraryhealth.LibraryHealthScoring
import com.rocky.weaver.core.designsystem.components.LinearBadge
import com.rocky.weaver.core.designsystem.components.LinearSurface
import com.rocky.weaver.core.designsystem.components.LinearText
import com.rocky.weaver.core.designsystem.components.LinearTextField
import com.rocky.weaver.core.designsystem.theme.LinearTheme
import com.rocky.weaver.core.model.*
import com.rocky.weaver.feature.workspace.DependencySortOrder
import java.time.Instant
import java.time.temporal.ChronoUnit

private data class InfoSection(val header: String, val lines: List<String>)

@Composable
fun DependencyView(
    groupedDependencies: List<GroupedDependency>,
    expandedDependencyKey: String?,
    searchQuery: String,
    sortOrder: DependencySortOrder,
    isScoringInProgress: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSortOrderChange: (DependencySortOrder) -> Unit,
    onToggleDependency: (String) -> Unit,
    onReanalyzeDependency: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(expandedDependencyKey) {
        val expandedIndex =
            groupedDependencies.indexOfFirst { it.representative.dependencyKey == expandedDependencyKey }
        if (expandedIndex >= 0) listState.animateScrollToItem(index = expandedIndex)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LinearTheme.colors.MarketingBlack),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinearText(
                    text = "Dependencies",
                    style = LinearTheme.typography.heading2,
                    color = LinearTheme.colors.TextPrimary
                )
                LinearBadge(
                    text = "${groupedDependencies.size} Packages",
                    backgroundColor = LinearTheme.colors.SurfaceSecondary,
                    textColor = LinearTheme.colors.TextPrimary
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinearTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = "Search dependency...",
                    modifier = Modifier.width(200.dp)
                )
                listOf(
                    DependencySortOrder.ScoreHighToLow to "Score ↓",
                    DependencySortOrder.ScoreLowToHigh to "Score ↑",
                    DependencySortOrder.Alphabetical to "A-Z"
                ).forEach { (order, label) ->
                    val selected = sortOrder == order
                    val disabled = order != DependencySortOrder.Alphabetical && isScoringInProgress
                    LinearBadge(
                        text = label,
                        backgroundColor = if (selected) LinearTheme.colors.AccentViolet.copy(alpha = 0.2f)
                                          else LinearTheme.colors.SurfaceSecondary,
                        textColor = if (disabled) LinearTheme.colors.TextQuaternary
                                    else if (selected) LinearTheme.colors.AccentViolet
                                    else LinearTheme.colors.TextSecondary,
                        borderColor = if (selected) LinearTheme.colors.AccentViolet
                                      else LinearTheme.colors.BorderStandard,
                        modifier = Modifier.clickable(enabled = !disabled) { onSortOrderChange(order) }
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = groupedDependencies,
                key = { it.coordinateKey }
            ) { groupedDependency ->
                DependencyItem(
                    dependency = groupedDependency.representative,
                    usedVersions = groupedDependency.usedVersions,
                    isExpanded = expandedDependencyKey == groupedDependency.representative.dependencyKey,
                    onToggle = { onToggleDependency(groupedDependency.representative.dependencyKey) },
                    onReanalyze = { onReanalyzeDependency(groupedDependency.representative.dependencyKey) }
                )
            }
        }
    }
}

@Composable
private fun DependencyItem(
    dependency: DependencyHealthSummary,
    usedVersions: List<String>,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onReanalyze: () -> Unit
) {
    val isLoading = dependency.analysisStatus == DependencyAnalysisStatus.LOADING
    val canReanalyze = dependency.analysisStatus == DependencyAnalysisStatus.ANALYZED ||
            dependency.analysisStatus == DependencyAnalysisStatus.FAILED ||
            !dependency.analysisError.isNullOrBlank()

    var dragOffsetPx by remember { mutableStateOf(0f) }
    val triggerPx = with(LocalDensity.current) { 80.dp.toPx() }
    val displayOffsetDp = with(LocalDensity.current) { (dragOffsetPx / 4f).toDp() }

    Box(modifier = Modifier.fillMaxWidth()) {
        if (canReanalyze && dragOffsetPx > 4f) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 20.dp)
                    .alpha((dragOffsetPx / triggerPx).coerceIn(0f, 1f))
            ) {
                LinearText(
                    text = "↺  Reanalyze",
                    style = LinearTheme.typography.caption,
                    color = LinearTheme.colors.AccentViolet
                )
            }
        }

        DependencyItemFrame(
            isLoading = isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = displayOffsetDp)
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        if (canReanalyze) {
                            dragOffsetPx = (dragOffsetPx + delta).coerceAtLeast(0f)
                        }
                    },
                    onDragStopped = {
                        if (canReanalyze && dragOffsetPx >= triggerPx) onReanalyze()
                        dragOffsetPx = 0f
                    }
                )
        ) {
            LinearSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle),
                color = LinearTheme.colors.Surface,
                shape = RoundedCornerShape(8.dp),
                border = if (isLoading) LinearTheme.colors.AccentViolet.copy(alpha = 0.4f) else LinearTheme.colors.BorderStandard,
                elevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            LinearText(
                                text = dependency.name,
                                style = LinearTheme.typography.body.copy(fontWeight = FontWeight.Medium),
                                color = LinearTheme.colors.TextPrimary
                            )
                            LinearText(
                                text = dependency.coordinateText(),
                                style = LinearTheme.typography.caption,
                                color = LinearTheme.colors.TextTertiary
                            )
                        }
                        DependencyStatusBadge(dependency)
                    }

                    DependencyVersionBadges(
                        versions = usedVersions,
                        currentVersion = dependency.version
                    )

                    if (isExpanded && shouldRenderDependencyDetail(
                            dependency.detail != null,
                            isLoading,
                            !dependency.analysisError.isNullOrBlank()
                        )
                    ) {
                        DependencyDetail(
                            detail = dependency.detail,
                            errorMessage = dependency.analysisError
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DependencyStatusBadge(dependency: DependencyHealthSummary) {
    val isLoading = dependency.analysisStatus == DependencyAnalysisStatus.LOADING
    val hasDetail = dependency.detail != null || dependency.analysisStatus == DependencyAnalysisStatus.ANALYZED
    val hasError = !dependency.analysisError.isNullOrBlank()
    val score = dependency.overallScore

    if (!isLoading && hasDetail && score != null) {
        val badge = dependencyScoreBadge(score)
        LinearBadge(
            text = badge.label,
            backgroundColor = badge.color.copy(alpha = 0.16f),
            textColor = badge.color,
            borderColor = badge.color.copy(alpha = 0.28f)
        )
        return
    }

    LinearBadge(
        text = dependencyStatusLabel(dependency),
        backgroundColor = when {
            isLoading -> LinearTheme.colors.AccentViolet.copy(alpha = 0.12f)
            hasDetail -> LinearTheme.colors.SuccessGreen.copy(alpha = 0.12f)
            hasError -> LinearTheme.colors.BrandIndigo.copy(alpha = 0.12f)
            else -> LinearTheme.colors.SurfaceSecondary
        },
        textColor = when {
            isLoading -> LinearTheme.colors.AccentViolet
            hasDetail -> LinearTheme.colors.SuccessGreen
            hasError -> LinearTheme.colors.BrandIndigo
            else -> LinearTheme.colors.TextSecondary
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DependencyVersionBadges(
    versions: List<String>,
    currentVersion: String
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        versions.forEach { version ->
            LinearBadge(
                text = "v$version",
                backgroundColor = if (version == currentVersion) LinearTheme.colors.SurfaceSecondary else LinearTheme.colors.PanelDark,
                textColor = if (version == currentVersion) LinearTheme.colors.TextPrimary else LinearTheme.colors.TextSecondary,
                borderColor = LinearTheme.colors.BorderStandard
            )
        }
    }
}

private fun v1CalcSection(v1: Vector1SecurityResponse): InfoSection =
    InfoSection("Calculation", LibraryHealthScoring.explainVector1(v1.averageTtfDays))

private fun v2CalcSection(v2: Vector2ActivityStatus): InfoSection {
    val monthsSince: Long? = try {
        v2.lastUpdateTimestamp?.let { ChronoUnit.DAYS.between(Instant.parse(it), Instant.now()) / 30L }
    } catch (_: Exception) {
        null
    }
    return InfoSection(
        "Calculation",
        LibraryHealthScoring.explainVector2(monthsSince, v2.lastUpdateTimestamp)
    )
}

private fun v3CalcSection(v3: Vector3VulnerabilityPrediction): InfoSection =
    InfoSection("Calculation", LibraryHealthScoring.explainVector3(
        forecastNextMonth = v3.forecastNextMonth,
        knownVulnerabilities = v3.knownVulnerabilities,
        smoothedDemand = v3.smoothedDemand,
        smoothedIntervalMonths = v3.smoothedIntervalMonths,
        observedEventCount = v3.observedEventCount,
        historyMonths = v3.historyMonths
    ))

private fun v4CalcSection(v4: Vector4ExposureRisk): InfoSection =
    InfoSection(
        "Calculation",
        LibraryHealthScoring.explainVector4(
            worstRisk = v4.worstEffectiveRisk,
            worstCvssScore = v4.worstCvssScore,
            highestReachabilityLevel = v4.highestReachabilityLevel,
            worstVulnId = v4.worstVulnId
        )
    )

@Composable
private fun DependencyDetail(
    detail: DependencyHealthReport?,
    errorMessage: String?
) {
    when {
        !errorMessage.isNullOrBlank() -> DetailPlaceholder(message = errorMessage)
        detail == null -> DetailPlaceholder(message = dependencyDetailEmptyMessage())
        else -> {
            val v1 = detail.vector1SecurityResponse
            val v2 = detail.vector2ActivityStatus
            val v3 = detail.vector3VulnerabilityPrediction
            val v4 = detail.vector4ExposureRisk
            val lagText = "v${detail.packageIdentity.version}"
            val reachabilityLabel = when (v4.highestReachabilityLevel) {
                3 -> "L3 (CodeQL confirmed)"; 2 -> "L2 (call graph)"; 1 -> "L1 (no check)"; else -> "N/A"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactVectorCard(
                    title = "Time to Fix",
                    score = v1.responseScore,
                    infoTitle = "Security Response (25%)",
                    infoDescription = "Scores how quickly known CVEs are patched. Based on the average days from CVE publication to a fixed version being released.",
                    sections = listOf(
                        InfoSection(
                            "Data", listOf(
                                "Sources: ${v1.vulnerabilitySources.joinToString(", ").ifBlank { "N/A" }}",
                                "Known CVEs: ${v1.totalKnownVulnerabilities}",
                                "Avg time to fix: ${v1.averageTtfDays?.let { "%.1f days".format(it) } ?: "No data"}"
                            )),
                        v1CalcSection(v1)
                    ),
                    modifier = Modifier.weight(1f)
                )
                CompactVectorCard(
                    title = "Project Activity",
                    score = v2.activityScore,
                    infoTitle = "Project Activity (15%)",
                    infoDescription = "Scores how recently the project was last updated, based on months since the latest release.",
                    sections = listOf(
                        InfoSection(
                            "Data", listOf(
                                "Last update: ${v2.lastUpdateTimestamp?.take(10) ?: "N/A"}",
                                "Version: $lagText"
                            )),
                        v2CalcSection(v2)
                    ),
                    modifier = Modifier.weight(1f)
                )
                CompactVectorCard(
                    title = "Potential Risk",
                    score = v3.predictionScore,
                    infoTitle = "Vulnerability Forecast (10%)",
                    infoDescription = "Uses Croston SBA time-series to forecast next-month CVE count. More predicted CVEs → lower score.",
                    sections = listOf(v3CalcSection(v3)),
                    modifier = Modifier.weight(1f)
                )
                CompactVectorCard(
                    title = "Exposure Risk",
                    score = v4.exposureScore,
                    infoTitle = "Exposure Risk (50%)",
                    infoDescription = "Worst-case effective risk = (CVSS/10) × reachability weight. Measures how dangerous the most severe reachable CVE is in this project.",
                    sections = listOf(
                        InfoSection(
                            "Data", listOf(
                                "Worst CVE: ${v4.worstVulnId ?: "None"}",
                                "CVSS: ${v4.worstCvssScore?.let { "%.1f".format(it) } ?: "N/A"}",
                                "Reachability: $reachabilityLabel",
                                "Effective risk: ${v4.worstEffectiveRisk?.let { "%.4f".format(it) } ?: "N/A"}"
                            )
                        ),
                        v4CalcSection(v4)
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CompactVectorCard(
    title: String,
    score: Int,
    infoTitle: String,
    infoDescription: String,
    sections: List<InfoSection>,
    modifier: Modifier = Modifier
) {
    var showInfo by remember { mutableStateOf(false) }
    val scoreColor = scoreBadgeColor(score)

    LinearSurface(
        modifier = modifier.aspectRatio(16f / 9f),
        color = scoreColor.copy(alpha = 0.07f),
        border = scoreColor.copy(alpha = 0.30f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinearText(
                    text = title,
                    style = LinearTheme.typography.body,
                    color = LinearTheme.colors.TextSecondary
                )
                Box {
                    val interactionSource = remember { MutableInteractionSource() }
                    val isHovered by interactionSource.collectIsHoveredAsState()
                    LinearText(
                        text = "ⓘ",
                        style = LinearTheme.typography.label,
                        color = if (isHovered) LinearTheme.colors.TextTertiary else LinearTheme.colors.TextQuaternary,
                        modifier = Modifier
                            .hoverable(interactionSource)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null
                            ) { showInfo = !showInfo }
                    )
                    if (showInfo) {
                        Popup(
                            alignment = Alignment.BottomEnd,
                            onDismissRequest = { showInfo = false },
                            properties = PopupProperties(focusable = true)
                        ) {
                            VectorInfoPanel(
                                title = infoTitle,
                                description = infoDescription,
                                sections = sections
                            )
                        }
                    }
                }
            }

            LinearText(
                text = score.toString(),
                style = LinearTheme.typography.heading2,
                color = scoreColor
            )
        }
    }
}

@Composable
private fun VectorInfoPanel(
    title: String,
    description: String,
    sections: List<InfoSection>
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = Modifier
            .shadow(
                8.dp,
                shape,
                ambientColor = Color.Black.copy(alpha = 0.4f),
                spotColor = Color.Black.copy(alpha = 0.4f)
            )
            .width(300.dp)
            .heightIn(max = 400.dp)
            .clip(shape)
            .background(LinearTheme.colors.Surface)
            .border(1.dp, LinearTheme.colors.BorderStandard, shape)
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LinearText(
                text = title,
                style = LinearTheme.typography.bodyEmphasis,
                color = LinearTheme.colors.TextPrimary
            )
            LinearText(
                text = description,
                style = LinearTheme.typography.caption,
                color = LinearTheme.colors.TextSecondary
            )
            sections.forEach { section ->
                Spacer(Modifier.height(4.dp))
                LinearText(
                    text = section.header,
                    style = LinearTheme.typography.label,
                    color = LinearTheme.colors.TextTertiary
                )
                section.lines.forEach { line ->
                    if (line.isBlank()) {
                        Spacer(Modifier.height(2.dp))
                    } else {
                        LinearText(
                            text = line,
                            style = LinearTheme.typography.caption,
                            color = LinearTheme.colors.TextQuaternary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailPlaceholder(message: String) {
    LinearSurface(
        modifier = Modifier.fillMaxWidth(),
        color = LinearTheme.colors.PanelDark,
        border = LinearTheme.colors.BorderStandard.copy(alpha = 0.35f),
        shape = RoundedCornerShape(8.dp)
    ) {
        LinearText(
            text = message,
            style = LinearTheme.typography.body,
            color = LinearTheme.colors.TextSecondary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
    }
}

@Composable
private fun DependencyItemFrame(
    isLoading: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "dependency-item-progress")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dependency-item-progress-phase"
    )

    Box(
        modifier = modifier
            .then(
                if (!isLoading) Modifier else Modifier.drawWithContent {
                    drawContent()
                    val strokeWidth = 2.dp.toPx()
                    val inset = strokeWidth / 2
                    val size = Size(size.width - strokeWidth, size.height - strokeWidth)
                    val corner = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    val perimeter = (size.width * 2f) + (size.height * 2f)
                    val dashLength = perimeter * 0.22f
                    val gapLength = (perimeter - dashLength).coerceAtLeast(1f)
                    drawRoundRect(
                        color = LinearTheme.colors.AccentViolet.copy(alpha = 0.12f),
                        topLeft = Offset(inset, inset),
                        size = size,
                        cornerRadius = corner,
                        style = Stroke(width = strokeWidth)
                    )
                    drawRoundRect(
                        color = LinearTheme.colors.AccentViolet,
                        topLeft = Offset(inset, inset),
                        size = size,
                        cornerRadius = corner,
                        style = Stroke(
                            width = strokeWidth,
                            pathEffect = PathEffect.dashPathEffect(
                                intervals = floatArrayOf(dashLength, gapLength),
                                phase = -perimeter * phase
                            )
                        )
                    )
                }
            )
    ) {
        content()
    }
}

data class RiskBadgePresentation(val label: String, val color: Color)

fun dependencyScoreBadge(score: Int): RiskBadgePresentation = RiskBadgePresentation(
    label = "Score $score",
    color = scoreBadgeColor(score)
)

private fun scoreBadgeColor(score: Int): Color = when {
    score >= 80 -> LinearTheme.colors.SuccessGreen
    score >= 60 -> LinearTheme.colors.WarnYellow
    score >= 40 -> LinearTheme.colors.WarnOrange
    else -> LinearTheme.colors.ErrorRedDark
}

fun shouldRenderDependencyDetail(
    detailAvailable: Boolean,
    isLoading: Boolean,
    hasError: Boolean
): Boolean = hasError || detailAvailable || !isLoading

fun dependencyDetailEmptyMessage(): String = "Open the dependency to start analysis."

private fun dependencyStatusLabel(summary: DependencyHealthSummary): String = when {
    summary.analysisStatus == DependencyAnalysisStatus.LOADING -> "Analyzing"
    summary.analysisStatus == DependencyAnalysisStatus.ANALYZED || summary.detail != null -> "Ready"
    !summary.analysisError.isNullOrBlank() || summary.analysisStatus == DependencyAnalysisStatus.FAILED -> "Retry"
    else -> "Analyze"
}


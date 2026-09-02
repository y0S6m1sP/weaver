package com.rocky.weaver.feature.workspace.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.rocky.weaver.core.designsystem.components.LinearBadge
import com.rocky.weaver.core.designsystem.components.LinearSurface
import com.rocky.weaver.core.designsystem.components.LinearText
import com.rocky.weaver.core.designsystem.theme.LinearTheme
import com.rocky.weaver.core.model.CallGraphRelation
import com.rocky.weaver.core.model.CallGraphReport
import com.rocky.weaver.resources.Res
import com.rocky.weaver.resources.call_graph_callee
import com.rocky.weaver.resources.call_graph_caller
import com.rocky.weaver.resources.call_graph_relation
import org.jetbrains.compose.resources.stringResource

@Composable
fun CallGraphView(
    report: CallGraphReport,
    modifier: Modifier = Modifier
) {
    val directCount = report.relationships.count { it.relation == CallGraphRelation.Direct }
    val polyCount = report.relationships.count { it.relation == CallGraphRelation.Poly }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LinearText(
                text = "Call Graph",
                style = LinearTheme.typography.heading2,
                color = LinearTheme.colors.TextPrimary
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                LinearBadge(
                    text = "${report.relationships.size} Edges",
                    backgroundColor = LinearTheme.colors.SurfaceSecondary,
                    textColor = LinearTheme.colors.TextPrimary
                )
                LinearBadge(
                    text = "$directCount Direct",
                    backgroundColor = LinearTheme.colors.SurfaceSecondary,
                    textColor = LinearTheme.colors.TextPrimary
                )
                LinearBadge(
                    text = "$polyCount Polymorphic",
                    backgroundColor = LinearTheme.colors.SurfaceSecondary,
                    textColor = LinearTheme.colors.TextPrimary
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    LinearText(
                        text = stringResource(Res.string.call_graph_caller),
                        modifier = Modifier.weight(1f),
                        style = LinearTheme.typography.label,
                        color = LinearTheme.colors.TextTertiary
                    )
                    LinearText(
                        text = stringResource(Res.string.call_graph_relation),
                        modifier = Modifier.width(120.dp),
                        style = LinearTheme.typography.label,
                        color = LinearTheme.colors.TextTertiary
                    )
                    LinearText(
                        text = stringResource(Res.string.call_graph_callee),
                        modifier = Modifier.weight(1f),
                        style = LinearTheme.typography.label,
                        color = LinearTheme.colors.TextTertiary
                    )
                }
                LinearSurface(
                    modifier = Modifier.fillMaxWidth().height(1.dp),
                    color = LinearTheme.colors.BorderStandard,
                    border = Color.Transparent
                ) {}
            }

            items(report.relationships) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LinearText(
                        text = item.caller,
                        modifier = Modifier.weight(1f),
                        style = LinearTheme.typography.monoCaption,
                        color = LinearTheme.colors.TextSecondary
                    )
                    LinearText(
                        text = item.relation.displayName,
                        modifier = Modifier.width(120.dp),
                        style = LinearTheme.typography.monoCaption,
                        color = LinearTheme.colors.TextTertiary
                    )
                    LinearText(
                        text = item.callee,
                        modifier = Modifier.weight(1f),
                        style = LinearTheme.typography.monoCaption,
                        color = LinearTheme.colors.TextSecondary
                    )
                }
                LinearSurface(
                    modifier = Modifier.fillMaxWidth().height(1.dp),
                    color = LinearTheme.colors.BorderStandard,
                    border = Color.Transparent
                ) {}
            }
        }
    }
}

package com.example.pw14.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw14.model.GridStationNode
import com.example.pw14.model.NodeCategory
import com.example.pw14.viewmodel.SubstationNodesViewModel
import kotlin.math.roundToInt

/**
 * Просунутий рівень: двостороння інтерактивність між мапою вузлів підстанції та LazyColumn,
 * плюс фільтрація за типом, сортування за потужністю й обробка порожнього списку.
 */
@Composable
fun MapLevel3(vm: SubstationNodesViewModel = viewModel()) {
    val nodes by vm.visibleNodes.collectAsState()
    val selectedCategory by vm.selectedCategory.collectAsState()
    val sortDesc by vm.sortByPowerDesc.collectAsState()
    val selectedId by vm.selectedNodeId.collectAsState()

    val listState = rememberLazyListState()

    // Автоматичне прокручування LazyColumn до картки, вибраної на мапі
    LaunchedEffect(selectedId, nodes) {
        val index = nodes.indexOfFirst { it.id == selectedId }
        if (index >= 0) {
            listState.animateScrollToItem(index)
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Просунутий: інтерактивна мапа ↔ LazyColumn", style = MaterialTheme.typography.titleMedium)

        // Панель фільтрації за типом і сортування
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { vm.setCategoryFilter(null) },
                label = { Text("Усі") }
            )
            NodeCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { vm.setCategoryFilter(cat) },
                    label = { Text(cat.label) }
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            OutlinedButton(onClick = { vm.toggleSortOrder() }) {
                Text(if (sortDesc) "Сортування: ↓ МВт" else "Сортування: ↑ МВт")
            }
            TextButton(
                onClick = { if (nodes.isEmpty()) vm.restoreDefaultNodes() else vm.clearListForEmptyState() }
            ) {
                Text(if (nodes.isEmpty()) "Відновити дані" else "Тест порожніх даних")
            }
        }

        // Інтерактивна мапа об'єктів підстанції з анімацією фокусування
        SubstationGeoMap(
            nodes = nodes,
            selectedId = selectedId,
            onMarkerClick = { vm.selectNode(it.id) }
        )

        if (nodes.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Дані відсутні або не відповідають обраному фільтру.",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.error
                )
            }
        } else {
            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(nodes, key = { it.id }) { node ->
                    val isSelected = node.id == selectedId
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { vm.selectNode(node.id) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(node.name, style = MaterialTheme.typography.titleSmall)
                                Text("${node.capacityMw} МВт", style = MaterialTheme.typography.titleSmall)
                            }
                            Text("${node.category.label} • ${node.status}", style = MaterialTheme.typography.bodySmall)
                            Text(node.shortDescription, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubstationGeoMap(
    nodes: List<GridStationNode>,
    selectedId: Int?,
    onMarkerClick: (GridStationNode) -> Unit
) {
    val activeNode = nodes.find { it.id == selectedId }
    // Зміщення фокусу мапи в бік обраного маркера (імітація камери)
    val focusShiftX by animateFloatAsState(
        targetValue = if (activeNode != null) (0.5f - activeNode.mapX) * 60f else 0f,
        label = "focusX"
    )
    val focusShiftY by animateFloatAsState(
        targetValue = if (activeNode != null) (0.5f - activeNode.mapY) * 40f else 0f,
        label = "focusY"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFE8F1F5))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()

        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 48.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(Color(0xFFD0E2EB), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(Color(0xFFD0E2EB), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += step
            }
        }

        nodes.forEach { node ->
            val isSelected = node.id == selectedId
            val markerX = (node.mapX * widthPx + focusShiftX).coerceIn(28f, widthPx - 28f)
            val markerY = (node.mapY * heightPx + focusShiftY).coerceIn(28f, heightPx - 28f)

            Box(
                modifier = Modifier
                    .offset { IntOffset((markerX - 18).roundToInt(), (markerY - 18).roundToInt()) }
                    .size(if (isSelected) 34.dp else 26.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color(0xFFD84315) else Color(0xFF1565C0))
                    .border(2.dp, Color.White, CircleShape)
                    .clickable { onMarkerClick(node) },
                contentAlignment = Alignment.Center
            ) {
                Text("${node.id}", color = Color.White, style = MaterialTheme.typography.labelSmall)
            }
        }

        activeNode?.let {
            Text(
                text = "Фокус: ${it.name} (${it.lat}, ${it.lon})",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(6.dp)
                    .background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}
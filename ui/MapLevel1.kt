package com.example.pw14.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw14.viewmodel.SubstationNodesViewModel

@Composable
fun MapLevel1(vm: SubstationNodesViewModel = viewModel()) {
    val nodes by vm.visibleNodes.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Базовий LazyColumn: вузли підстанції", style = MaterialTheme.typography.titleMedium)
        Button(onClick = { vm.addExtraFeeder() }, modifier = Modifier.fillMaxWidth()) {
            Text("Додати фідер до колекції")
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(nodes, key = { it.id }) { node ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(node.name, style = MaterialTheme.typography.bodyLarge)
                    Text(node.category.label, color = MaterialTheme.colorScheme.primary)
                }
                HorizontalDivider()
            }
        }
    }
}
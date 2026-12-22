package com.example.pw14.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pw14.viewmodel.SubstationNodesViewModel

@Composable
fun MapLevel2(vm: SubstationNodesViewModel = viewModel()) {
    val navController = rememberNavController()
    val nodes by vm.visibleNodes.collectAsState()

    NavHost(navController = navController, startDestination = "nodes_list") {
        composable("nodes_list") {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Середній: картки Card + перехід до деталей", style = MaterialTheme.typography.titleMedium)
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(nodes, key = { it.id }) { node ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { navController.navigate("node_detail/${node.id}") }
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(node.name, style = MaterialTheme.typography.titleSmall)
                                Text("Тип: ${node.category.label}", color = MaterialTheme.colorScheme.primary)
                                Text(node.shortDescription, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }

        composable(
            route = "node_detail/{nodeId}",
            arguments = listOf(navArgument("nodeId") { type = NavType.IntType })
        ) { backStack ->
            val id = backStack.arguments?.getInt("nodeId") ?: -1
            val node = vm.findNodeById(id)
            Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (node == null) {
                    Text("Об'єкт не знайдено", color = MaterialTheme.colorScheme.error)
                } else {
                    Text(node.name, style = MaterialTheme.typography.titleLarge)
                    Text("Тип: ${node.category.label}")
                    Text("Потужність: ${node.capacityMw} МВт")
                    Text("Стан: ${node.status}")
                    Text("Координати: ${node.lat}, ${node.lon}")
                    Text(node.shortDescription)
                }
                Button(onClick = { navController.popBackStack() }) {
                    Text("Назад до списку")
                }
            }
        }
    }
}
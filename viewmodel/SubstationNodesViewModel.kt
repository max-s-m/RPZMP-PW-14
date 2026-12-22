package com.example.pw14.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pw14.model.GridStationNode
import com.example.pw14.model.NodeCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class SubstationNodesViewModel : ViewModel() {

    private val defaultNodes = listOf(
        GridStationNode(
            id = 1,
            name = "Силовий трансформатор Т1",
            category = NodeCategory.TRANSFORMER,
            shortDescription = "Основний автотрансформатор 110/10 кВ з охолодженням ОДЦ.",
            capacityMw = 40.0,
            status = "В роботі",
            mapX = 0.28f,
            mapY = 0.30f,
            lat = 50.4512,
            lon = 30.5214
        ),
        GridStationNode(
            id = 2,
            name = "Фідер 10 кВ Північний",
            category = NodeCategory.FEEDER,
            shortDescription = "Живлення житлового масиву з автоматичним повторним увімкненням.",
            capacityMw = 14.5,
            status = "В роботі",
            mapX = 0.72f,
            mapY = 0.25f,
            lat = 50.4540,
            lon = 30.5280
        ),
        GridStationNode(
            id = 3,
            name = "Ввідна комірка КРУЕ-110",
            category = NodeCategory.SWITCHGEAR,
            shortDescription = "Елегазовий вимикач магістральної лінії 110 кВ.",
            capacityMw = 63.0,
            status = "Штатний режим",
            mapX = 0.52f,
            mapY = 0.55f,
            lat = 50.4495,
            lon = 30.5245
        ),
        GridStationNode(
            id = 4,
            name = "Дизель-генератор АВР-2",
            category = NodeCategory.BACKUP,
            shortDescription = "Автоматичне резервне живлення власних потреб підстанції.",
            capacityMw = 4.2,
            status = "Чергування",
            mapX = 0.25f,
            mapY = 0.75f,
            lat = 50.4470,
            lon = 30.5190
        ),
        GridStationNode(
            id = 5,
            name = "Фідер 10 кВ Промисловий",
            category = NodeCategory.FEEDER,
            shortDescription = "Кабельна лінія до насосної станції та цеху.",
            capacityMw = 19.8,
            status = "Підвищене навантаження",
            mapX = 0.78f,
            mapY = 0.72f,
            lat = 50.4478,
            lon = 30.5305
        )
    )

    private val _sourceNodes = MutableStateFlow(defaultNodes)

    private val _selectedCategory = MutableStateFlow<NodeCategory?>(null)
    val selectedCategory: StateFlow<NodeCategory?> = _selectedCategory.asStateFlow()

    private val _sortByPowerDesc = MutableStateFlow(true)
    val sortByPowerDesc: StateFlow<Boolean> = _sortByPowerDesc.asStateFlow()

    private val _selectedNodeId = MutableStateFlow<Int?>(1)
    val selectedNodeId: StateFlow<Int?> = _selectedNodeId.asStateFlow()

    /**
     * Реактивний список вузлів із застосуванням фільтрації за типом та сортування за потужністю.
     */
    val visibleNodes: StateFlow<List<GridStationNode>> =
        combine(_sourceNodes, _selectedCategory, _sortByPowerDesc) { list, category, desc ->
            val filtered = if (category == null) list else list.filter { it.category == category }
            if (desc) filtered.sortedByDescending { it.capacityMw } else filtered.sortedBy { it.capacityMw }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), defaultNodes)

    fun selectNode(id: Int) {
        _selectedNodeId.value = id
    }

    fun setCategoryFilter(category: NodeCategory?) {
        _selectedCategory.value = category
    }

    fun toggleSortOrder() {
        _sortByPowerDesc.value = !_sortByPowerDesc.value
    }

    fun addExtraFeeder() {
        val nextId = (_sourceNodes.value.maxOfOrNull { it.id } ?: 0) + 1
        val newNode = GridStationNode(
            id = nextId,
            name = "Резервний фідер #$nextId",
            category = NodeCategory.FEEDER,
            shortDescription = "Додаткова лінія автоматичного розвантаження.",
            capacityMw = 11.0,
            status = "Включено",
            mapX = 0.50f,
            mapY = 0.20f,
            lat = 50.4550,
            lon = 30.5250
        )
        _sourceNodes.value = _sourceNodes.value + newNode
    }

    fun clearListForEmptyState() {
        _sourceNodes.value = emptyList()
        _selectedNodeId.value = null
    }

    fun restoreDefaultNodes() {
        _sourceNodes.value = defaultNodes
        _selectedNodeId.value = defaultNodes.firstOrNull()?.id
    }

    fun findNodeById(id: Int): GridStationNode? = _sourceNodes.value.find { it.id == id }
}
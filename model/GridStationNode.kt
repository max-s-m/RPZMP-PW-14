package com.example.pw14.model

enum class NodeCategory(val label: String) {
    TRANSFORMER("Трансформатор"),
    FEEDER("Фідер 10 кВ"),
    SWITCHGEAR("Комірка 110 кВ"),
    BACKUP("Резервне живлення")
}

/**
 * Модель енергетичного об'єкта підстанції з нормалізованими координатами на мапі (mapX, mapY)
 * та географічними координатами для інформаційного відображення.
 */
data class GridStationNode(
    val id: Int,
    val name: String,
    val category: NodeCategory,
    val shortDescription: String,
    val capacityMw: Double,
    val status: String,
    val mapX: Float,
    val mapY: Float,
    val lat: Double,
    val lon: Double
)
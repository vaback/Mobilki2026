package com.example.techstore.data

import com.example.techstore.model.Product

object ProductCatalog {
    val products = listOf(
        Product(
            id = 1,
            name = "Ноутбук",
            price = 50_000,
            description = "Для работы и учёбы"
        ),
        Product(
            id = 2,
            name = "Смартфон",
            price = 30_000,
            description = "Для повседневных задач"
        ),
        Product(
            id = 3,
            name = "Наушники",
            price = 5_000,
            description = "Для прослушивания музыки"
        )
    )

    fun findById(id: Int): Product? {
        return products.find { it.id == id }
    }
}
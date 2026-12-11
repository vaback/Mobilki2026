package com.example.techstore.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.techstore.model.Product
import com.example.techstore.ui.components.ProductCard

@Composable
fun HomeScreen(
    products: List<Product>,
    onProductClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Каталог электроники",
                style = MaterialTheme.typography.headlineSmall
            )
        }
        item {
            Text(
                text = "Каталог товаров",
                style = MaterialTheme.typography.titleLarge
            )
        }
        items(products, key = { it.id }) { product ->
            ProductCard(
                product = product,
                onClick = { onProductClick(product.id) }
            )
        }
        item {
            Button(onClick = onFavoritesClick) {
                Text("Избранное")
            }
        }
    }
}
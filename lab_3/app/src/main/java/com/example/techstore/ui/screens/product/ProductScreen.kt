package com.example.techstore.ui.screens.product

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.techstore.model.Product

@Composable
fun ProductScreen(
    product: Product?,
    quantity: Int,
    totalPrice: Long,
    isFavorite: Boolean,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onFavoriteClick: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.safeDrawingPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (product == null) {
            Text("Товар не найден")
        } else {
            Text(product.name, style = MaterialTheme.typography.headlineSmall)
            Text("Цена за единицу: ${product.price} ₽")
            Text(product.description)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(onClick = onDecrease, enabled = quantity > 1) {
                    Text("−")
                }

                Text("Количество: $quantity")

                Button(onClick = onIncrease) {
                    Text("+")
                }
            }

            Text("Итого: $totalPrice ₽")

            Button(onClick = onFavoriteClick) {
                Text(if (isFavorite) "В избранном" else "В избранное")
            }
        }

        Button(onClick = onBack) {
            Text("Назад")
        }
    }
}
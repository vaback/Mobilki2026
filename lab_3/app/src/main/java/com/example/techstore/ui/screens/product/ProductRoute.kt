package com.example.techstore.ui.screens.product

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ProductRoute(onBack: () -> Unit) {
    val productViewModel: ProductViewModel = viewModel()

    ProductScreen(
        product = productViewModel.product,
        quantity = productViewModel.quantity,
        totalPrice = productViewModel.totalPrice,
        isFavorite = productViewModel.isFavorite,
        onIncrease = productViewModel::increaseQuantity,
        onDecrease = productViewModel::decreaseQuantity,
        onFavoriteClick = productViewModel::toggleFavorite,
        onBack = onBack
    )
}
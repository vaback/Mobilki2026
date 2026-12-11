package com.example.techstore.ui.screens.product

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import com.example.techstore.data.ProductCatalog
import com.example.techstore.model.Product
import com.example.techstore.navigation.ProductDetails

class ProductViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    private val productId = savedStateHandle.toRoute<ProductDetails>().productId

    val product: Product? = ProductCatalog.findById(productId)

    var quantity by mutableIntStateOf(1)
        private set

    var isFavorite by mutableStateOf(false)
        private set

    val totalPrice: Long
        get() = (product?.price ?: 0).toLong() * quantity

    fun increaseQuantity() {
        quantity++
    }

    fun decreaseQuantity() {
        if (quantity > 1) {
            quantity--
        }
    }

    fun toggleFavorite() {
        isFavorite = !isFavorite
    }
}
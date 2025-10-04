package com.example.tiendaproductos.viewmodel

import androidx.lifecycle.ViewModel
import com.example.tiendaproductos.data.Producto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Data class to hold items in the cart with their quantities
data class CartItem(val producto: Producto, var quantity: Double, val descripcion_corta: String)

// State for the VentaScreen UI
data class VentaUiState(
    val cartItems: List<CartItem> = emptyList(),
    val total: Double = 0.0
)

class VentaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(VentaUiState())
    val uiState: StateFlow<VentaUiState> = _uiState.asStateFlow()

    fun addProductToCart(producto: Producto) {
        _uiState.update { currentState ->
            val existingCartItem = currentState.cartItems.find { it.producto.documentId == producto.documentId }

            val updatedCartItems = if (existingCartItem != null) {
                // If item already exists, increase its quantity
                currentState.cartItems.map {
                    if (it.producto.documentId == producto.documentId) {
                        it.copy(quantity = it.quantity + 1)
                    } else {
                        it
                    }
                }
            } else {
                // If item is new, add it to the cart
                currentState.cartItems + CartItem(producto = producto, quantity = 1.0, descripcion_corta = producto.descripcion_corta)
            }

            val newTotal = updatedCartItems.sumOf { it.producto.precio_venta * it.quantity }
            currentState.copy(cartItems = updatedCartItems, total = newTotal)
        }
    }

    fun removeProductFromCart(cartItem: CartItem) {
        _uiState.update { currentState ->
            val updatedCartItems = currentState.cartItems.filter { it.producto.documentId != cartItem.producto.documentId }
            val newTotal = updatedCartItems.sumOf { it.producto.precio_venta * it.quantity }
            currentState.copy(cartItems = updatedCartItems, total = newTotal)
        }
    }

    fun updateQuantity(cartItem: CartItem, newQuantity: Double) {
        _uiState.update { currentState ->
            val updatedCartItems = currentState.cartItems.map {
                if (it.producto.documentId == cartItem.producto.documentId) {
                    it.copy(quantity = newQuantity)
                } else {
                    it
                }
            }
            val newTotal = updatedCartItems.sumOf { it.producto.precio_venta * it.quantity }
            currentState.copy(cartItems = updatedCartItems, total = newTotal)
        }
    }

    fun clearCart() {
        _uiState.value = VentaUiState()
    }
}

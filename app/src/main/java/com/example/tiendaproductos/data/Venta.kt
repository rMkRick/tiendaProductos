package com.example.tiendaproductos.data

import com.google.firebase.firestore.DocumentId


import java.util.Date

data class Venta(
    @DocumentId val id: String = "",
    val productoId: Int = 0, // Mantenemos el ID original del producto por referencia
    val nombreProducto: String = "",
    val cantidad: Double = 0.0,
    val precio_venta: Double = 0.0,
    val precio_compra: Double = 0.0,
    val fecha: Date? = null
)

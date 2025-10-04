package com.example.tiendaproductos.data

import com.google.firebase.firestore.DocumentId

data class Producto(
    val id: Int = 0,
    val nombre: String = "",
    val codigo_barras: String = "",
    val documentId: String = "",
    val cantidad: Double = 0.0,
    val descripcion_corta: String = "",
    val unidad: String = "",
    val precio_compra: Double = 0.0,
    val precio_venta: Double = 0.0,
    val minStock: Int = 0,
    val categoria: String = "",
    val imageUrl: String? = null
)
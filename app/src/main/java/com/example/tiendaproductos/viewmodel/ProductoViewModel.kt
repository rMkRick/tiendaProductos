package com.example.tiendaproductos.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.tiendaproductos.data.Producto
import com.example.tiendaproductos.data.Venta
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObject
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import com.google.firebase.firestore.DocumentSnapshot
import java.util.Calendar
import java.util.Date






class ProductoViewModel(private val context: Context) : ViewModel() {

    private val db = Firebase.firestore
    private val productosCollection = db.collection("productos")
    private val ventasCollection = db.collection("ventas")

    private val metadataCollection = db.collection("metadata")

    init {
        viewModelScope.launch {
            val prepopulateFlag = metadataCollection.document("prepopulate_status").get().await()
            if (!prepopulateFlag.exists()) {
                prepopulateDatabase()
                metadataCollection.document("prepopulate_status").set(mapOf("done" to true)).await()
            }
        }
    }

    val todosLosProductos: StateFlow<List<Producto>> = callbackFlow {
        val listener = productosCollection.addSnapshotListener { snapshots, e ->
            if (e != null) {
                close(e)
                return@addSnapshotListener
            }
            val productList = snapshots?.documents?.mapNotNull { 
                val producto = it.toObject<Producto>()
                producto?.copy(documentId = it.id)
            } ?: emptyList()
            trySend(productList)
        }
        awaitClose { listener.remove() }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val productosAgotados: StateFlow<List<Producto>> = todosLosProductos.map { productos ->
        productos.filter { it.cantidad < it.minStock }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

        val ventasDelDia: StateFlow<Double> = callbackFlow {
        val startOfDay: Date = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time

        val listener = ventasCollection.whereGreaterThanOrEqualTo("fecha", startOfDay).addSnapshotListener { snapshots, e ->
            if (e != null) {
                close(e)
                return@addSnapshotListener
            }
            val total = snapshots?.sumOf { documentSnapshot: DocumentSnapshot -> documentSnapshot.toObject<Venta>()?.precio_venta ?: 0.0 } ?: 0.0
            Log.d("ProductoViewModel", "Ventas del Dia updated: $total")
            trySend(total)
        }
        awaitClose { listener.remove() }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0.0
    )

    fun insertarProducto(producto: Producto) {
        viewModelScope.launch {
            productosCollection.add(producto).await()
        }
    }

    fun actualizarProducto(producto: Producto) {
        viewModelScope.launch {
            if (producto.documentId.isNotEmpty()) {
                productosCollection.document(producto.documentId).set(producto).await()
            }
        }
    }

    fun eliminarProducto(producto: Producto) {
        viewModelScope.launch {
            if (producto.documentId.isNotEmpty()) {
                productosCollection.document(producto.documentId).delete().await()
            }
        }
    }

    fun marcarProductosComoAgotados(productos: List<Producto>) {
        viewModelScope.launch {
            productos.forEach { producto ->
                actualizarProducto(producto.copy(cantidad = 0.0))
            }
        }
    }

    suspend fun venderProductos(cartItems: List<CartItem>): Pair<Boolean, String?> {
        return try {
            db.runTransaction { transaction ->
                val productSnapshots = cartItems.map { transaction.get(productosCollection.document(it.producto.documentId)) }

                val newQuantities = productSnapshots.mapIndexed { index, snapshot ->
                    val currentProduct = snapshot.toObject<Producto>()
                    if (currentProduct != null) {
                        val newQuantity = currentProduct.cantidad - cartItems[index].quantity
                        if (newQuantity < 0) {
                            throw Exception("Stock insuficiente para el producto: ${currentProduct.nombre}")
                        }
                        newQuantity
                    } else {
                        throw Exception("Producto no encontrado en la base de datos: ${cartItems[index].producto.nombre}")
                    }
                }

                productSnapshots.forEachIndexed { index, snapshot ->
                    transaction.update(snapshot.reference, "cantidad", newQuantities[index])

                    val cartItem = cartItems[index]
                    val venta = Venta(
                        productoId = cartItem.producto.id,
                        nombreProducto = cartItem.producto.nombre,
                        cantidad = cartItem.quantity,
                        precio_venta = cartItem.producto.precio_venta * cartItem.quantity,
                        precio_compra = cartItem.producto.precio_compra * cartItem.quantity,
                        fecha = Date()
                    )
                    val ventaRef = ventasCollection.document()
                    transaction.set(ventaRef, venta)
                }
            }.await()
            Pair(true, null)
        } catch (e: Exception) {
            Log.e("ProductoViewModel", "Error en la transacción de venta.", e)
            Pair(false, e.message)
        }
    }

    fun reiniciarVentasDelDia(contrasena: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            if (contrasena == "1234") { // Dummy password check
                        val startOfDay: Date = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.time

                val ventasDeHoy = ventasCollection.whereGreaterThanOrEqualTo("fecha", startOfDay).get().await()
                for (document in ventasDeHoy.documents) {
                    ventasCollection.document(document.id).delete().await()
                }
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    fun buscarProductosPorNombre(nombre: String): Flow<List<Producto>> {
        return todosLosProductos.map { productos ->
            if (nombre.isBlank()) {
                emptyList()
            } else {
                productos.filter {
                    it.nombre.contains(nombre, ignoreCase = true) ||
                    it.codigo_barras.contains(nombre, ignoreCase = true)
                }
            }
        }
    }

    suspend fun obtenerProductoPorCodigoBarras(codigoBarras: String): Producto? {
        val querySnapshot = productosCollection.whereEqualTo("codigo_barras", codigoBarras).get().await()
        return querySnapshot.documents.firstOrNull()?.let { 
            val producto = it.toObject<Producto>()
            producto?.copy(documentId = it.id)
        }
    }

    suspend fun reabastecerProductos(productos: List<Producto>) {
        val batch = db.batch()
        productos.forEach { producto ->
            val docRef = productosCollection.document(producto.documentId)
            batch.update(docRef, "cantidad", 20.0)
        }
        batch.commit().await()
    }

    private suspend fun prepopulateDatabase() {
        try {
            val inputStream = context.assets.open("productos.csv")
            val buffer = BufferedReader(InputStreamReader(inputStream, StandardCharsets.ISO_8859_1))
            buffer.readLine() // Skip header
            var line: String?
            while (buffer.readLine().also { line = it } != null) {
                val tokens = line!!.split(',').map { it.trim() }
                if (tokens.size >= 10) { // Ensure there are enough tokens for categoria and imageUrl
                    val nombre = tokens.getOrElse(1) { "" }
                    val precioVenta = tokens.getOrElse(3) { "0.0" }.toDoubleOrNull()
                    val categoria = tokens.getOrElse(8) { "" }
                    val imageUrl = tokens.getOrElse(9) { "" }.takeIf { it.isNotBlank() }

                    if (nombre.isNotBlank() && precioVenta != null && precioVenta > 0.0) {
                        val producto = Producto(
                            codigo_barras = tokens.getOrElse(0) { "" },
                            nombre = nombre,
                            precio_compra = tokens.getOrElse(2) { "0.0" }.toDoubleOrNull() ?: 0.0,
                            precio_venta = precioVenta,
                            cantidad = tokens.getOrElse(4) { "0" }.toDoubleOrNull() ?: 0.0,
                            descripcion_corta = tokens.getOrElse(5) { "" },
                            unidad = tokens.getOrElse(6) { "" },
                            minStock = tokens.getOrElse(7) { "0" }.toIntOrNull() ?: 0,
                            categoria = categoria,
                            imageUrl = imageUrl
                        )
                        insertarProducto(producto)
                    } else {
                        android.util.Log.w("ProductoViewModel", "Skipping invalid product line: $line")
                    }
                } else {
                    android.util.Log.w("ProductoViewModel", "Skipping malformed product line (not enough tokens for category or image URL): $line")
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("ProductoViewModel", "Error prepopulating database", e)
        }
    }
}

class ProductoViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProductoViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
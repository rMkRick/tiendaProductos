package com.example.tiendaproductos.ui.screens

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import com.example.tiendaproductos.data.Producto
import com.example.tiendaproductos.viewmodel.ProductoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MostrarProductosScreen(
    viewModel: ProductoViewModel,
    onBack: () -> Unit,
    onProductoClick: (Producto) -> Unit // Callback para manejar el clic en un producto
) {
    val productos by viewModel.todosLosProductos.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📦 Productos en stock") },
                navigationIcon = {
                    IconButton(onClick = { 
                        Log.d("MostrarProductosScreen", "Back button clicked")
                        onBack()
                    }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Log.d("MostrarProductosScreen", "Productos count: ${productos.size}")
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (productos.isEmpty()) {
                item {
                    Log.d("MostrarProductosScreen", "No products registered")
                    Text("⚠️ No hay productos registrados", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                items(productos) { producto ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Barcode: ${producto.codigo_barras}")
                                Text("📦 Nombre: ${producto.nombre}")
                                Text("💲 Precio Compra: S/. ${producto.precio_compra}")
                                Text("💲 Precio Venta: S/. ${producto.precio_venta}")
                                Text("📊 Stock: ${producto.cantidad}")
                            }
                            IconButton(onClick = { 
                                Log.d("MostrarProductosScreen", "Edit icon clicked for product: ${producto.id}")
                                onProductoClick(producto) 
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "Editar")
                            }
                            IconButton(onClick = { 
                                viewModel.eliminarProducto(producto)
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }
}
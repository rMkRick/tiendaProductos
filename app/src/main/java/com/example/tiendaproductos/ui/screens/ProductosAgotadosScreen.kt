package com.example.tiendaproductos.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tiendaproductos.data.Producto
import com.example.tiendaproductos.viewmodel.ProductoViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductosAgotadosScreen(
    viewModel: ProductoViewModel,
    onBack: () -> Unit,
    onEditarProducto: (Producto) -> Unit
) {
    val productosAgotados by viewModel.productosAgotados.collectAsState()
    val selectedProducts = remember { mutableStateListOf<Producto>() }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📉 Productos Agotados") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            if (productosAgotados.isEmpty()) {
                Text("✅ No hay productos agotados", style = MaterialTheme.typography.bodyLarge)
            } else {
                Button(
                    onClick = {
                        scope.launch {
                            viewModel.reabastecerProductos(selectedProducts)
                            snackbarHostState.showSnackbar("Productos reabastecidos correctamente")
                            selectedProducts.clear()
                        }
                    },
                    enabled = selectedProducts.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Eliminar seleccionados")
                }
                Spacer(modifier = Modifier.height(16.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(productosAgotados) { producto ->
                        val isSelected = selectedProducts.any { it.documentId == producto.documentId }
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (isSelected) {
                                        selectedProducts.removeAll { it.documentId == producto.documentId }
                                    } else {
                                        selectedProducts.add(producto)
                                    }
                                },
                            colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { checked ->
                                        if (checked) {
                                            selectedProducts.add(producto)
                                        } else {
                                            selectedProducts.removeAll { it.documentId == producto.documentId }
                                        }
                                    }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("📦 ${producto.nombre}", style = MaterialTheme.typography.titleMedium)
                                    Text("💲 Precio: S/. ${producto.precio_venta}")
                                    Text("📊 Stock actual: ${producto.cantidad} ${producto.unidad}")
                                    Text("📉 Stock mínimo: ${producto.minStock}")
                                }
                                IconButton(onClick = { onEditarProducto(producto) }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar producto")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
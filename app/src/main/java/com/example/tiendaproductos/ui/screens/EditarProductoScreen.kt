package com.example.tiendaproductos.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tiendaproductos.data.Producto
import com.example.tiendaproductos.viewmodel.ProductoViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarProductoScreen(
    producto: Producto,
    viewModel: ProductoViewModel,
    onBack: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var nombre by remember { mutableStateOf(producto.nombre) }
    var codigoBarras by remember { mutableStateOf(producto.codigo_barras) }
    var unidad by remember { mutableStateOf(producto.unidad) }
    var cantidad by remember { mutableStateOf(producto.cantidad.toString()) }
    var precioCompra by remember { mutableStateOf(producto.precio_compra.toString()) }
    var precioVenta by remember { mutableStateOf(producto.precio_venta.toString()) }
    var minStock by remember { mutableStateOf(producto.minStock.toString()) }

    var mostrarDialogoEliminar by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("✏️ Editar Producto") }) },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") })
            OutlinedTextField(value = codigoBarras, onValueChange = { codigoBarras = it }, label = { Text("Código de Barras") })
            OutlinedTextField(value = unidad, onValueChange = { unidad = it }, label = { Text("Unidad") })
            OutlinedTextField(value = cantidad, onValueChange = { cantidad = it }, label = { Text("Cantidad") })
            OutlinedTextField(value = precioCompra, onValueChange = { precioCompra = it }, label = { Text("Precio Compra") })
            OutlinedTextField(value = precioVenta, onValueChange = { precioVenta = it }, label = { Text("Precio Venta") })
            OutlinedTextField(value = minStock, onValueChange = { minStock = it }, label = { Text("Stock mínimo") })

            Button(
                onClick = {
                    val cantidadDouble = cantidad.toDoubleOrNull()
                    val precioCompraDouble = precioCompra.toDoubleOrNull()
                    val precioVentaDouble = precioVenta.toDoubleOrNull()
                    val minStockInt = minStock.toIntOrNull()

                    if (nombre.isBlank() || unidad.isBlank() || cantidadDouble == null || precioCompraDouble == null || precioVentaDouble == null || minStockInt == null) {
                        scope.launch { snackbarHostState.showSnackbar("❌ Verifica que todos los campos estén completos") }
                    } else {
                        val actualizado = producto.copy(
                            nombre = nombre,
                            codigo_barras = codigoBarras,
                            unidad = unidad,
                            cantidad = cantidadDouble,
                            precio_compra = precioCompraDouble,
                            precio_venta = precioVentaDouble,
                            minStock = minStockInt
                        )
                        viewModel.actualizarProducto(actualizado)
                        scope.launch { snackbarHostState.showSnackbar("✅ Producto actualizado") }
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(55.dp)
            ) {
                Text("💾 Guardar cambios", fontSize = 18.sp)
            }

            OutlinedButton(
                onClick = { mostrarDialogoEliminar = true },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
            ) {
                Text("🗑️ Eliminar producto", fontSize = 16.sp)
            }
        }

        if (mostrarDialogoEliminar) {
            AlertDialog(
                onDismissRequest = { mostrarDialogoEliminar = false },
                title = { Text("Confirmar eliminación") },
                text = { Text("¿Estás seguro de que deseas eliminar este producto?") },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.eliminarProducto(producto)
                        mostrarDialogoEliminar = false
                        scope.launch { snackbarHostState.showSnackbar("🗑️ Producto eliminado") }
                        onBack()
                    }) {
                        Text("Eliminar", color = Color.Red)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { mostrarDialogoEliminar = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}
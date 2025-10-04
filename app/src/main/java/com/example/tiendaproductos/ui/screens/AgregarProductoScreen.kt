package com.example.tiendaproductos.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tiendaproductos.data.Producto
import com.example.tiendaproductos.viewmodel.ProductoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarProductoScreen(
    viewModel: ProductoViewModel,
    onBack: () -> Unit,
    producto: Producto? = null // Se puede pasar un producto para editar
) {
    var nombre by remember { mutableStateOf(producto?.nombre ?: "") }
    var codigoBarras by remember { mutableStateOf(producto?.codigo_barras ?: "") }
    var descripcionCorta by remember { mutableStateOf(producto?.descripcion_corta ?: "") }
    var precioCompra by remember { mutableStateOf(producto?.precio_compra?.toString() ?: "") }
    var precioVenta by remember { mutableStateOf(producto?.precio_venta?.toString() ?: "") }
    var stock by remember { mutableStateOf(producto?.cantidad?.toString() ?: "") }
    var unidad by remember { mutableStateOf(producto?.unidad ?: "") }
    var minStock by remember { mutableStateOf(producto?.minStock?.toString() ?: "") }

    var errorMensaje by remember { mutableStateOf<String?>(null) }

    val isEditing = producto != null
    val screenTitle = if (isEditing) "✏️ Editar Producto" else "➕ Agregar Producto"

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(screenTitle) })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") })
            OutlinedTextField(value = codigoBarras, onValueChange = { codigoBarras = it }, label = { Text("Código de Barras") })
            OutlinedTextField(value = descripcionCorta, onValueChange = { descripcionCorta = it }, label = { Text("Descripción Corta") })
            OutlinedTextField(value = precioCompra, onValueChange = { precioCompra = it }, label = { Text("Precio Compra") })
            OutlinedTextField(value = precioVenta, onValueChange = { precioVenta = it }, label = { Text("Precio Venta") })
            OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Stock") })
            OutlinedTextField(value = unidad, onValueChange = { unidad = it }, label = { Text("Unidad") })
            OutlinedTextField(value = minStock, onValueChange = { minStock = it }, label = { Text("Stock Mínimo") })

            if (errorMensaje != null) {
                Text(text = errorMensaje!!, color = MaterialTheme.colorScheme.error)
            }

            Button(onClick = {
                val precioCompraDouble = precioCompra.toDoubleOrNull()
                val precioVentaDouble = precioVenta.toDoubleOrNull()
                val stockDouble = stock.toDoubleOrNull()
                val minStockInt = minStock.toIntOrNull()

                if (nombre.isBlank() || codigoBarras.isBlank() || descripcionCorta.isBlank() || precioCompraDouble == null || precioVentaDouble == null || stockDouble == null || unidad.isBlank() || minStockInt == null) {
                    errorMensaje = "❌ Por favor llena todos los campos correctamente"
                } else {
                    val productoActualizado = Producto(
                        documentId = producto?.documentId ?: "",
                        id = producto?.id ?: 0, // Mantener el ID si se edita
                        nombre = nombre,
                        codigo_barras = codigoBarras,
                        descripcion_corta = descripcionCorta,
                        precio_compra = precioCompraDouble,
                        precio_venta = precioVentaDouble,
                        cantidad = stockDouble,
                        unidad = unidad,
                        minStock = minStockInt
                    )

                    if (isEditing) {
                        viewModel.actualizarProducto(productoActualizado)
                    } else {
                        viewModel.insertarProducto(productoActualizado)
                    }
                    onBack() // Volver a la pantalla anterior después de guardar
                }
            }) {
                Text(if (isEditing) "Guardar Cambios" else "Agregar Producto")
            }

            OutlinedButton(onClick = onBack) {
                Text("⬅️ Cancelar")
            }
        }
    }
}
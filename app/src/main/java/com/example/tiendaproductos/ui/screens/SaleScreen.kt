package com.example.tiendaproductos.ui.screens

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tiendaproductos.viewmodel.ProductoViewModel
import com.example.tiendaproductos.viewmodel.VentaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaleScreen(
    productoViewModel: ProductoViewModel,
    ventaViewModel: VentaViewModel = viewModel(),
    onNavigateToPrincipal: () -> Unit,
    onScanProduct: () -> Unit,
    onCancelVenta: () -> Unit
) {
    val uiState by ventaViewModel.uiState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    val searchResults by productoViewModel.buscarProductosPorNombre(searchQuery).collectAsState(initial = emptyList())
    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registrar Venta") },
                actions = {
                    IconButton(onClick = onScanProduct) {
                        Icon(Icons.Default.CameraAlt, contentDescription = "Escanear producto")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        content = {
            Column(modifier = Modifier
                .padding(it)
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        focusManager.clearFocus()
                        searchQuery = ""
                    })
                }) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Buscar producto por nombre") },
                    modifier = Modifier.fillMaxWidth().padding(8.dp).focusRequester(focusRequester)
                )

                if (searchQuery.isNotEmpty()) {
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(searchResults) { producto ->
                            ListItem(
                                headlineContent = { Text(producto.nombre) },
                                supportingContent = { Text(producto.descripcion_corta) },
                                trailingContent = {
                                    Button(onClick = { 
                                        ventaViewModel.addProductToCart(producto)
                                        searchQuery = ""
                                        focusManager.clearFocus()
                                    }) {
                                        Text("Agregar")
                                    }
                                }
                            )
                        }
                    }
                }

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(uiState.cartItems) { cartItem ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(cartItem.descripcion_corta, modifier = Modifier.weight(1f))

                            if (cartItem.producto.unidad == "Kilos") {
                                OutlinedTextField(
                                    value = cartItem.quantity.toString(),
                                    onValueChange = { newValue ->
                                        val quantity = newValue.toDoubleOrNull() ?: 0.0
                                        ventaViewModel.updateQuantity(cartItem, quantity)
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.width(100.dp)
                                )
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { ventaViewModel.updateQuantity(cartItem, cartItem.quantity - 1) }) {
                                        Icon(Icons.Default.Remove, contentDescription = "Restar")
                                    }
                                    Text(cartItem.quantity.toInt().toString())
                                    IconButton(onClick = { ventaViewModel.updateQuantity(cartItem, cartItem.quantity + 1) }) {
                                        Icon(Icons.Default.Add, contentDescription = "Sumar")
                                    }
                                }
                            }

                            Text(String.format("S/%.2f", cartItem.producto.precio_venta * cartItem.quantity))

                            IconButton(onClick = { ventaViewModel.removeProductFromCart(cartItem) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = String.format("Total: S/%.2f", uiState.total),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row {
                        Button(onClick = {
                            scope.launch {
                                val (success, errorMessage) = productoViewModel.venderProductos(uiState.cartItems)
                                if (success) {
                                    ventaViewModel.clearCart()
                                    onNavigateToPrincipal()
                                } else {
                                    snackbarHostState.showSnackbar(errorMessage ?: "Error desconocido")
                                }
                            }
                        }, modifier = Modifier.weight(1f)) {
                            Text("Confirmar Venta")
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Button(onClick = onCancelVenta) {
                            Text("Cancelar")
                        }
                    }
                }
            }
        }
    )
}
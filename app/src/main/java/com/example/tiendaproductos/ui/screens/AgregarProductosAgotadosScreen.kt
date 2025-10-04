package com.example.tiendaproductos.ui.screens

import android.app.Activity
import android.content.Intent
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.journeyapps.barcodescanner.CaptureActivity
import com.example.tiendaproductos.viewmodel.ProductoViewModel
import kotlinx.coroutines.launch
import com.example.tiendaproductos.data.Producto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarProductosAgotadosScreen(
    productoViewModel: ProductoViewModel,
    onBack: () -> Unit,
    startScan: Boolean = false
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val productosAgotar = remember { mutableStateListOf<Producto>() }
    var showSearchDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val searchResults by productoViewModel.buscarProductosPorNombre(searchQuery).collectAsState(initial = emptyList())
    val focusRequester = remember { FocusRequester() }

    val scannerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val contenido = result.data?.getStringExtra("SCAN_RESULT")
            if (contenido != null) {
                scope.launch {
                    val producto = productoViewModel.obtenerProductoPorCodigoBarras(contenido)
                    if (producto != null) {
                        if (!productosAgotar.any { it.documentId == producto.documentId }) {
                            if (producto.cantidad >= producto.minStock) {
                                productosAgotar.add(producto)
                            } else {
                                snackbarHostState.showSnackbar("El producto ya está agotado (stock menor al mínimo).")
                            }
                        } else {
                            snackbarHostState.showSnackbar("Producto ya agregado a la lista.")
                        }
                    } else {
                        snackbarHostState.showSnackbar("Producto no encontrado")
                    }
                }
            } else {
                scope.launch { snackbarHostState.showSnackbar("QR inválido") }
            }
        } else {
            onBack()
        }
    }

    LaunchedEffect(key1 = startScan) {
        if (startScan) {
            val intent = Intent(context, com.example.tiendaproductos.QrScannerActivity::class.java)
            scannerLauncher.launch(intent)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agregar Productos Agotados") },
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
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = { showSearchDialog = true }) {
                    Icon(Icons.Default.Search, contentDescription = "Buscar Producto")
                    Spacer(Modifier.width(8.dp))
                    Text("Buscar")
                }
                Button(onClick = {
                    val intent = Intent(context, com.example.tiendaproductos.QrScannerActivity::class.java)
                    scannerLauncher.launch(intent)
                }) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = "Escanear Producto")
                    Spacer(Modifier.width(8.dp))
                    Text("Escanear")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Productos a Agotar:", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            if (productosAgotar.isEmpty()) {
                Text("No hay productos seleccionados para agotar.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    itemsIndexed(productosAgotar) { index, producto ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("📦 ${producto.nombre}", style = MaterialTheme.typography.bodyLarge)
                                    Text("Código: ${producto.codigo_barras}", style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { productosAgotar.removeAt(index) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Button(
                    onClick = {
                        productoViewModel.marcarProductosComoAgotados(productosAgotar.toList())
                        onBack()
                    },
                    enabled = productosAgotar.isNotEmpty()
                ) {
                    Text("Confirmar")
                }
                Button(
                    onClick = { onBack() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Cancelar")
                }
            }
        }
    }

    if (showSearchDialog) {
        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }
        Dialog(onDismissRequest = { showSearchDialog = false }) {
            Card {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Buscar producto por nombre") },
                        modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                        items(searchResults) { producto ->
                            ListItem(
                                headlineContent = { Text(producto.nombre) },
                                supportingContent = { Text("Código: ${producto.codigo_barras}") },
                                modifier = Modifier.clickable {
                                    if (!productosAgotar.any { it.documentId == producto.documentId }) {
                                        if (producto.cantidad >= producto.minStock) {
                                            productosAgotar.add(producto)
                                        } else {
                                            scope.launch { snackbarHostState.showSnackbar("El producto ya está agotado (stock menor al mínimo).") }
                                        }
                                    } else {
                                        scope.launch { snackbarHostState.showSnackbar("Producto ya agregado a la lista.") }
                                    }
                                    showSearchDialog = false
                                    searchQuery = ""
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { showSearchDialog = false }) {
                        Text("Cerrar")
                    }
                }
            }
        }
    }
}
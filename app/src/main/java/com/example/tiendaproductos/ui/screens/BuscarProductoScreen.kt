package com.example.tiendaproductos.ui.screens

import android.app.Activity
import android.content.Intent
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.ui.Alignment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tiendaproductos.QrScannerActivity
import com.example.tiendaproductos.data.Producto
import com.example.tiendaproductos.viewmodel.ProductoViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuscarProductoScreen(
    viewModel: ProductoViewModel,
    onBack: () -> Unit,
    onEditarProducto: (String) -> Unit,
    startScan: Boolean = false
) {
    val context = LocalContext.current
    var busqueda by remember { mutableStateOf("") }
    var productoSeleccionado by remember { mutableStateOf<Producto?>(null) }
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }

    val resultados by viewModel.buscarProductosPorNombre(busqueda).collectAsState(initial = emptyList())

    LaunchedEffect(busqueda) {
        productoSeleccionado = null
    }

    val scannerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        Log.d("BuscarProductoScreen", "Scanner result received: ${result.resultCode}")
        if (result.resultCode == Activity.RESULT_OK) {
            val contenido = result.data?.getStringExtra("SCAN_RESULT")
            if (contenido != null) {
                scope.launch {
                    productoSeleccionado = viewModel.obtenerProductoPorCodigoBarras(contenido)
                }
            }
        }
    }

    LaunchedEffect(key1 = startScan) {
        if (startScan) {
            Log.d("BuscarProductoScreen", "LaunchedEffect: Starting scanner automatically")
            val intent = Intent(context, QrScannerActivity::class.java)
            scannerLauncher.launch(intent)
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🔍 Buscar Productos") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = {
                        busqueda = it
                    },
                    label = { Text("Buscar por nombre") },
                    modifier = Modifier.weight(1f).focusRequester(focusRequester)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        val intent = Intent(context, QrScannerActivity::class.java)
                        scannerLauncher.launch(intent)
                    },
                    modifier = Modifier.size(56.dp) // Ajusta el tamaño según sea necesario
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = "Escanear producto")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (productoSeleccionado != null) {
                productoSeleccionado?.let { producto ->
                    Text("🔍 Producto encontrado:", style = MaterialTheme.typography.titleMedium)
                    Text("📦 ${producto.nombre}")
                    Text("💲 Precio: S/. ${producto.precio_venta}")
                    Text("📊 Stock: ${producto.cantidad} ${producto.unidad ?: ""}")
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { onEditarProducto(producto.documentId) }) {
                        Text("✏️ Editar producto")
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(resultados) { producto ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("📦 ${producto.nombre}", style = MaterialTheme.typography.titleMedium)
                                Text("💲 Precio: S/. ${producto.precio_venta}")
                                Text("📊 Stock: ${producto.cantidad} ${producto.unidad ?: ""}")
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { onEditarProducto(producto.documentId) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("✏️ Editar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
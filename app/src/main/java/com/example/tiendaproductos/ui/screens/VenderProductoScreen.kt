package com.example.tiendaproductos.ui.screens

import android.app.Activity
import android.content.Intent
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.journeyapps.barcodescanner.CaptureActivity
import com.example.tiendaproductos.viewmodel.ProductoViewModel
import com.example.tiendaproductos.viewmodel.VentaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VenderProductoScreen(
    productoViewModel: ProductoViewModel,
    ventaViewModel: VentaViewModel,
    onBack: () -> Unit,
    navigateToVenta: () -> Unit,
    startScan: Boolean = false
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val scannerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val contenido = result.data?.getStringExtra("SCAN_RESULT")
            if (contenido != null) {
                scope.launch {
                    val producto = productoViewModel.obtenerProductoPorCodigoBarras(contenido)
                    if (producto != null) {
                        ventaViewModel.addProductToCart(producto)
                        navigateToVenta()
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
        topBar = { TopAppBar(title = { Text("Escanear Producto") }) },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Iniciando escaner...")
        }
    }
}

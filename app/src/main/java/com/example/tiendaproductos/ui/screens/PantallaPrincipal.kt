package com.example.tiendaproductos.ui.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RemoveShoppingCart
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tiendaproductos.viewmodel.ProductoViewModel
import java.util.*


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPrincipal(navegar: (String) -> Unit, viewModel: ProductoViewModel) {
    val ventasDia by viewModel.ventasDelDia.collectAsState()

    var mostrarDialogo by remember { mutableStateOf(false) }
    var contraseña by remember { mutableStateOf("") }
    var nuevoMonto by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Mi Tienda",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp, horizontal = 0.dp),
                shape = MaterialTheme.shapes.medium,
                elevation = CardDefaults.cardElevation(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Ventas del Día",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "S/ ${String.format(Locale.US, "%.2f", ventasDia ?: 0.0)}",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            @Composable
            fun filaBotones(primero: @Composable () -> Unit, segundo: @Composable () -> Unit) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) { primero() }
                    Box(modifier = Modifier.weight(1f)) { segundo() }
                }
            }


            filaBotones(
                {
                    BotonPrincipal(
                        texto = "Venta",
                        icono = Icons.Default.ShoppingCart,
                        onClick = { navegar("venta") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    )
                },
                {
                    BotonPrincipal(
                        texto = "Escanear",
                        icono = Icons.Default.CameraAlt,
                        onClick = { navegar("vender?startScan=true") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    )
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            filaBotones(
                {
                    BotonPrincipal(
                        texto = "Buscar",
                        icono = Icons.Default.Search,
                        onClick = { navegar("buscar") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    )
                },
                {
                    BotonPrincipal(
                        texto = "QR",
                        icono = Icons.Default.QrCodeScanner,
                        onClick = { navegar("buscar?startScan=true") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    )
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            listOf(
                Triple("Agotados", Icons.Default.Warning, "productosAgotados"),
                Triple("Agregar Productos Agotados", Icons.Default.RemoveShoppingCart, "agregarAgotados"),
                Triple("Agregar Productos", Icons.Default.Add, "agregar"),
                Triple("Reiniciar", Icons.Default.Refresh, "")
            ).forEach { (texto, icono, ruta) ->
                BotonPrincipal(
                    texto = texto,
                    icono = icono,
                    onClick = {
                        if (texto == "Reiniciar") mostrarDialogo = true else navegar(ruta)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .padding(vertical = 8.dp)
                )
            }
        }

        if (mostrarDialogo) {
            AlertDialog(
                onDismissRequest = { mostrarDialogo = false },
                title = { Text("Reiniciar ventas del día") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = contraseña,
                            onValueChange = { contraseña = it },
                            label = { Text("Contraseña") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = nuevoMonto,
                            onValueChange = { nuevoMonto = it },
                            label = { Text("Nuevo monto inicial (S/.)") },
                            singleLine = true
                        )
                        if (mensajeError.isNotEmpty()) {
                            Text(text = mensajeError, color = MaterialTheme.colorScheme.error)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.reiniciarVentasDelDia(contraseña) { ok ->
                            if (ok) {
                                mostrarDialogo = false
                                contraseña = ""
                                nuevoMonto = ""
                            } else {
                                mensajeError = "Contraseña incorrecta"
                            }
                        }
                    }) {
                        Text("Aceptar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { mostrarDialogo = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
fun BotonPrincipal(texto: String, icono: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    ElevatedButton(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.elevatedButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = icono, contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = texto, fontWeight = FontWeight.Bold)
        }
    }
}

package com.example.tiendaproductos.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tiendaproductos.viewmodel.ProductoViewModel

@Composable
fun ReiniciarVentasScreen(viewModel: ProductoViewModel, onVolver: () -> Unit) {
    var contraseña by remember { mutableStateOf("") }
    var nuevoMonto by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }

    val ventasActuales by viewModel.ventasDelDia.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("💰 Monto actual de ventas: S/. %.2f".format(ventasActuales ?: 0.0))

        OutlinedTextField(
            value = contraseña,
            onValueChange = { contraseña = it },
            label = { Text("Contraseña") },
            singleLine = true
        )

        OutlinedTextField(
            value = nuevoMonto,
            onValueChange = { nuevoMonto = it },
            label = { Text("Nuevo monto de caja") },
            singleLine = true
        )

        Button(onClick = {
            viewModel.reiniciarVentasDelDia(contraseña) { exitoso ->
                if (exitoso) {
                    mensaje = "✅ Ventas reiniciadas"
                    onVolver()
                } else {
                    mensaje = "❌ Contraseña incorrecta"
                }
            }
        }) {
            Text("Reiniciar ventas del día")
        }

        if (mensaje.isNotEmpty()) {
            Text(mensaje, color = MaterialTheme.colorScheme.primary)
        }

        OutlinedButton(onClick = onVolver) {
            Text("Volver")
        }
    }
}
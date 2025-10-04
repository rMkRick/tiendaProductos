
package com.example.tiendaproductos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.tiendaproductos.ui.theme.TiendaProductosTheme
import com.example.tiendaproductos.viewmodel.ProductoViewModel
import com.example.tiendaproductos.viewmodel.ProductoViewModelFactory
import com.example.tiendaproductos.viewmodel.VentaViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: ProductoViewModel by viewModels {
        ProductoViewModelFactory(this.applicationContext)
    }
    private val ventaViewModel: VentaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TiendaProductosTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    AppNavigation(viewModel, ventaViewModel)
                }
            }
        }
    }
}

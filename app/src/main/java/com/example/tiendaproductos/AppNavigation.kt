package com.example.tiendaproductos

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.tiendaproductos.ui.screens.BuscarProductoScreen
import com.example.tiendaproductos.ui.screens.VenderProductoScreen
import com.example.tiendaproductos.ui.screens.AgregarProductoScreen
import com.example.tiendaproductos.ui.screens.EditarProductoScreen
import com.example.tiendaproductos.ui.screens.MostrarProductosScreen
import com.example.tiendaproductos.ui.screens.PantallaPrincipal
import com.example.tiendaproductos.ui.screens.ProductosAgotadosScreen
import com.example.tiendaproductos.ui.screens.AgregarProductosAgotadosScreen
import com.example.tiendaproductos.ui.screens.SaleScreen
import com.example.tiendaproductos.viewmodel.ProductoViewModel
import com.example.tiendaproductos.viewmodel.VentaViewModel

@Composable
fun AppNavigation(viewModel: ProductoViewModel, ventaViewModel: VentaViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "principal") {
        composable("principal") {
            PantallaPrincipal(navegar = { ruta -> navController.navigate(ruta) }, viewModel = viewModel)
        }
        composable(
            route = "vender?startScan={startScan}",
            arguments = listOf(navArgument("startScan") { defaultValue = false })
        ) { backStackEntry ->
            val startScan = backStackEntry.arguments?.getBoolean("startScan") ?: false
            VenderProductoScreen(
                productoViewModel = viewModel,
                ventaViewModel = ventaViewModel,
                onBack = { navController.popBackStack() },
                navigateToVenta = { navController.navigate("venta") },
                startScan = startScan
            )
        }
        composable(
            route = "buscar?startScan={startScan}",
            arguments = listOf(navArgument("startScan") { defaultValue = false })
        ) { backStackEntry ->
            val startScan = backStackEntry.arguments?.getBoolean("startScan") ?: false
            BuscarProductoScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onEditarProducto = { productoId -> navController.navigate("editar/$productoId") },
                startScan = startScan
            )
        }
        composable("venta") {
            SaleScreen(
                productoViewModel = viewModel,
                ventaViewModel = ventaViewModel,
                onNavigateToPrincipal = {
                    navController.navigate("principal") {
                        popUpTo("principal") { inclusive = true }
                    }
                },
                onScanProduct = { navController.navigate("vender?startScan=true") },
                onCancelVenta = {
                    ventaViewModel.clearCart()
                    navController.navigate("principal") {
                        popUpTo("principal") { inclusive = true }
                    }
                }
            )
        }
        composable("productosAgotados") {
            ProductosAgotadosScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onEditarProducto = { producto -> navController.navigate("editar/${producto.documentId}") }
            )
        }
        composable("mostrar") {
            MostrarProductosScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onProductoClick = { producto ->
                    navController.navigate("editar/${producto.id}")
                }
            )
        }
        composable("agregar") {
            AgregarProductoScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("agregarAgotados") {
            AgregarProductosAgotadosScreen(
                productoViewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "editar/{productoId}",
            arguments = listOf(navArgument("productoId") { defaultValue = "" })
        ) { backStackEntry ->
            val productoId = backStackEntry.arguments?.getString("productoId") ?: ""
            val todosLosProductos by viewModel.todosLosProductos.collectAsState()
            val producto = todosLosProductos.find { it.documentId == productoId }

            if (producto != null) {
                EditarProductoScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    producto = producto
                )
            } else {
                // Handle case where product is not found (e.g., show error or navigate back)
                navController.popBackStack()
            }
        }
    }
}
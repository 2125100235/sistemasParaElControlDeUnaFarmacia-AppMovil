package com.logimedtech.farmacia.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.logimedtech.farmacia.model.UserSession
import com.logimedtech.farmacia.screens.admin.perfil.PerfilRoute
import com.logimedtech.farmacia.screens.admin.personal.PersonalRoute
import com.logimedtech.farmacia.screens.admin.reportes.ReportesRoute
import com.logimedtech.farmacia.screens.almacen.inventario.InventarioRoute
import com.logimedtech.farmacia.screens.cajero.ventas.VentasRoute
import com.logimedtech.farmacia.screens.clientes.ClientesRoute
import com.logimedtech.farmacia.screens.login.LoginRoute

@Composable
fun AppNavigation() {
    var userRole by rememberSaveable { mutableStateOf<String?>(null) }

    val loginBackStack = rememberNavBackStack(AppDestination.Login)
    val adminBackStack = rememberNavBackStack(AppDestination.AdminReportes)
    val almacenBackStack = rememberNavBackStack(AppDestination.InventarioAlmacen)
    val cajeroBackStack = rememberNavBackStack(AppDestination.Ventas)

    val appEntryProvider = entryProvider<NavKey> {
        // --- LOGIN ---
        entry<AppDestination.Login> {
            LoginRoute(
                onLoginSuccess = { usuario ->
                    UserSession.guardarSesion(usuario)
                    userRole = usuario.rol
                }
            )
        }

        // --- RUTAS ADMINISTRADOR ---
        entry<AppDestination.AdminReportes> {
            ReportesRoute()
        }

        entry<AppDestination.AdminPersonal> {
            PersonalRoute()
        }

        // --- RUTAS ALMACEN / INVENTARIO ---
        entry<AppDestination.InventarioAlmacen> {
            val isReadOnly = userRole?.equals("cajero", ignoreCase = true) == true
            InventarioRoute(isReadOnly = isReadOnly)
        }

        // --- RUTAS CAJERO ---
        entry<AppDestination.Ventas> {
            VentasRoute()
        }

        // --- RUTAS CLIENTES (Admin y Cajero) ---
        entry<AppDestination.Clientes> {
            ClientesRoute()
        }

        // --- RUTA COMPARTIDA PERFIL ---
        entry<AppDestination.Perfil> {
            PerfilRoute(
                onLogout = {
                    UserSession.cerrarSesion()
                    adminBackStack.clear()
                    adminBackStack.add(AppDestination.AdminReportes)
                    almacenBackStack.clear()
                    almacenBackStack.add(AppDestination.InventarioAlmacen)
                    cajeroBackStack.clear()
                    cajeroBackStack.add(AppDestination.Ventas)
                    loginBackStack.clear()
                    loginBackStack.add(AppDestination.Login)
                    userRole = null
                }
            )
        }
    }

    val loginEntries = rememberDecoratedNavEntries(
        backStack = loginBackStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = appEntryProvider
    )

    val adminEntries = rememberDecoratedNavEntries(
        backStack = adminBackStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = appEntryProvider
    )

    val almacenEntries = rememberDecoratedNavEntries(
        backStack = almacenBackStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = appEntryProvider
    )

    val cajeroEntries = rememberDecoratedNavEntries(
        backStack = cajeroBackStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = appEntryProvider
    )

    val roleLower = userRole?.lowercase()

    val currentBackStack = when (roleLower) {
        "administrador" -> adminBackStack
        "almacenista" -> almacenBackStack
        "cajero" -> cajeroBackStack
        else -> loginBackStack
    }

    Scaffold(
        bottomBar = {
            when (roleLower) {
                "administrador" -> {
                    val currentDestination = adminBackStack.lastOrNull()
                    NavigationBar {
                        NavigationBarItem(
                            selected = currentDestination == AppDestination.AdminReportes,
                            onClick = {
                                adminBackStack.clear()
                                adminBackStack.add(AppDestination.AdminReportes)
                            },
                            icon = { Icon(Icons.Default.BarChart, contentDescription = "Reportes") },
                            label = { Text("Reportes", fontSize = 9.sp, maxLines = 1, softWrap = false) }
                        )
                        NavigationBarItem(
                            selected = currentDestination == AppDestination.AdminPersonal,
                            onClick = {
                                adminBackStack.clear()
                                adminBackStack.add(AppDestination.AdminPersonal)
                            },
                            icon = { Icon(Icons.Default.Group, contentDescription = "Personal") },
                            label = { Text("Personal", fontSize = 9.sp, maxLines = 1, softWrap = false) }
                        )
                        NavigationBarItem(
                            selected = currentDestination == AppDestination.Clientes,
                            onClick = {
                                adminBackStack.clear()
                                adminBackStack.add(AppDestination.Clientes)
                            },
                            icon = { Icon(Icons.Default.People, contentDescription = "Clientes") },
                            label = { Text("Clientes", fontSize = 9.sp, maxLines = 1, softWrap = false) }
                        )
                        NavigationBarItem(
                            selected = currentDestination == AppDestination.InventarioAlmacen,
                            onClick = {
                                adminBackStack.clear()
                                adminBackStack.add(AppDestination.InventarioAlmacen)
                            },
                            icon = { Icon(Icons.Default.Inventory, contentDescription = "Inventario") },
                            label = { Text("Inventario", fontSize = 9.sp, maxLines = 1, softWrap = false) }
                        )
                        NavigationBarItem(
                            selected = currentDestination == AppDestination.Ventas,
                            onClick = {
                                adminBackStack.clear()
                                adminBackStack.add(AppDestination.Ventas)
                            },
                            icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Ventas") },
                            label = { Text("Ventas", fontSize = 9.sp, maxLines = 1, softWrap = false) }
                        )
                        NavigationBarItem(
                            selected = currentDestination == AppDestination.Perfil,
                            onClick = {
                                adminBackStack.clear()
                                adminBackStack.add(AppDestination.Perfil)
                            },
                            icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                            label = { Text("Perfil", fontSize = 9.sp, maxLines = 1, softWrap = false) }
                        )
                    }
                }

                "almacenista" -> {
                    val currentDestination = almacenBackStack.lastOrNull()
                    NavigationBar {
                        NavigationBarItem(
                            selected = currentDestination == AppDestination.InventarioAlmacen,
                            onClick = {
                                almacenBackStack.clear()
                                almacenBackStack.add(AppDestination.InventarioAlmacen)
                            },
                            icon = { Icon(Icons.Default.Inventory, contentDescription = "Inventario") },
                            label = { Text("Inventario", fontSize = 10.sp, maxLines = 1, softWrap = false) }
                        )
                        NavigationBarItem(
                            selected = currentDestination == AppDestination.Perfil,
                            onClick = {
                                almacenBackStack.clear()
                                almacenBackStack.add(AppDestination.Perfil)
                            },
                            icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                            label = { Text("Perfil", fontSize = 10.sp, maxLines = 1, softWrap = false) }
                        )
                    }
                }

                "cajero" -> {
                    val currentDestination = cajeroBackStack.lastOrNull()
                    NavigationBar {
                        NavigationBarItem(
                            selected = currentDestination == AppDestination.Ventas,
                            onClick = {
                                cajeroBackStack.clear()
                                cajeroBackStack.add(AppDestination.Ventas)
                            },
                            icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Ventas") },
                            label = { Text("Ventas", fontSize = 9.sp, maxLines = 1, softWrap = false) }
                        )
                        NavigationBarItem(
                            selected = currentDestination == AppDestination.AdminReportes,
                            onClick = {
                                cajeroBackStack.clear()
                                cajeroBackStack.add(AppDestination.AdminReportes)
                            },
                            icon = { Icon(Icons.Default.BarChart, contentDescription = "Reportes") },
                            label = { Text("Reportes", fontSize = 9.sp, maxLines = 1, softWrap = false) }
                        )
                        NavigationBarItem(
                            selected = currentDestination == AppDestination.Clientes,
                            onClick = {
                                cajeroBackStack.clear()
                                cajeroBackStack.add(AppDestination.Clientes)
                            },
                            icon = { Icon(Icons.Default.People, contentDescription = "Clientes") },
                            label = { Text("Clientes", fontSize = 9.sp, maxLines = 1, softWrap = false) }
                        )
                        NavigationBarItem(
                            selected = currentDestination == AppDestination.InventarioAlmacen,
                            onClick = {
                                cajeroBackStack.clear()
                                cajeroBackStack.add(AppDestination.InventarioAlmacen)
                            },
                            icon = { Icon(Icons.Default.Inventory, contentDescription = "Inventario") },
                            label = { Text("Inventario", fontSize = 9.sp, maxLines = 1, softWrap = false) }
                        )
                        NavigationBarItem(
                            selected = currentDestination == AppDestination.Perfil,
                            onClick = {
                                cajeroBackStack.clear()
                                cajeroBackStack.add(AppDestination.Perfil)
                            },
                            icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                            label = { Text("Perfil", fontSize = 9.sp, maxLines = 1, softWrap = false) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        val currentEntries = when (roleLower) {
            "administrador" -> adminEntries
            "almacenista" -> almacenEntries
            "cajero" -> cajeroEntries
            else -> loginEntries
        }

        NavDisplay(
            entries = currentEntries,
            onBack = {
                if (userRole == null) {
                    if (loginBackStack.size > 1) loginBackStack.removeLastOrNull()
                } else {
                    if (currentBackStack.size > 1) {
                        currentBackStack.removeLastOrNull()
                    }
                }
            },
            modifier = Modifier.padding(innerPadding)
        )
    }
}

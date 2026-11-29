package com.logimedtech.farmacia.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface AppDestination : NavKey {
    @Serializable
    data object Login : AppDestination

    @Serializable
    data object AdminReportes : AppDestination

    @Serializable
    data object AdminPersonal : AppDestination

    @Serializable
    data object InventarioAlmacen : AppDestination

    @Serializable
    data object Ventas : AppDestination

    @Serializable
    data object Clientes : AppDestination

    @Serializable
    data object Perfil : AppDestination
}

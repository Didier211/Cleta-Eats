package com.una.cletaeats.utils

/**
 * Rutas centralizadas para la navegación de la app.
 */
sealed class NavRoutes(val route: String) {
    object Login : NavRoutes("login")
    object Register : NavRoutes("register")
    object HomeCliente : NavRoutes("home_cliente")
    object HomeRepartidor : NavRoutes("home_repartidor")
    object PerfilCliente : NavRoutes("perfil_cliente")
    object PerfilRepartidor : NavRoutes("perfil_repartidor")

    object Combos : NavRoutes("combos/{restauranteId}/{restauranteNombre}") {
        fun createRoute(restauranteId: Int, restauranteNombre: String): String {
            return "combos/$restauranteId/$restauranteNombre"
        }
    }

    object Carrito : NavRoutes("carrito")

    object SolicitudesRepartidor : NavRoutes("solicitudes_repartidor")

    object MisEntregas : NavRoutes("mis_entregas")

    object Queja : NavRoutes("queja/{idPedido}/{idCliente}/{idRepartidor}") {
        fun createRoute(idPedido: Int, idCliente: Int, idRepartidor: Int): String {
            return "queja/$idPedido/$idCliente/$idRepartidor"
        }
    }

    object SelectorModo : NavRoutes("selector_modo")

    object PedidosLocal : NavRoutes("pedidos_local")

}

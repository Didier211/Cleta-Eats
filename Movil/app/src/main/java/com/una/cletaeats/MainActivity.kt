package com.una.cletaeats

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.una.cletaeats.ViewModel.AuthViewModel
import com.una.cletaeats.ViewModel.MisEntregasViewModel
import com.una.cletaeats.ViewModel.MisPedidosViewModel
import com.una.cletaeats.ViewModel.QuejaViewModel
import com.una.cletaeats.ui.fragments.ClientePerfilFragment
import com.una.cletaeats.ui.fragments.RepartidorPerfilFragment
import com.una.cletaeats.ui.screens.CarritoScreen
import com.una.cletaeats.ui.screens.DetalleEntregaScreen
import com.una.cletaeats.ui.screens.FacturaPedidoScreen
import com.una.cletaeats.ui.screens.FragmentContainerScreen
import com.una.cletaeats.ui.screens.HomeScreen
import com.una.cletaeats.ui.screens.LoginScreen
import com.una.cletaeats.ui.screens.MapaEntregaScreen
import com.una.cletaeats.ui.screens.MisEntregasScreen
import com.una.cletaeats.ui.screens.MisPedidosScreen
import com.una.cletaeats.ui.screens.PedidosLocalScreen
import com.una.cletaeats.ui.screens.QuejaScreen
import com.una.cletaeats.ui.screens.RegisterScreen
import com.una.cletaeats.ui.screens.RestauranteCombosScreen
import com.una.cletaeats.ui.screens.SelectorModoScreen
import com.una.cletaeats.ui.theme.CletaEatsTheme
import com.una.cletaeats.utils.NavRoutes
import com.una.cletaeats.utils.UserSession
import androidx.appcompat.app.AppCompatDelegate

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        enableEdgeToEdge()
        setContent {
            CletaEatsTheme {
                CletaEatsApp()
            }
        }
    }
}

@Composable
fun CletaEatsApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val misPedidosViewModel: MisPedidosViewModel = viewModel()
    val misEntregasViewModel: MisEntregasViewModel = viewModel()

    NavHost(navController = navController, startDestination = NavRoutes.Login.route) {
        // Pantalla de Login
        composable(NavRoutes.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = { rol ->
                    val loginState = authViewModel.loginState.value
                    if (loginState is com.una.cletaeats.ViewModel.UiState.Success) {
                        val user = loginState.data.usuario
                        user?.let {
                            UserSession.saveSession(context, it)
                        }
                    }

                    navController.navigate(NavRoutes.SelectorModo.route) {
                        popUpTo(NavRoutes.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(NavRoutes.Register.route)
                }
            )
        }

        // Selector de modo de almacenamiento (post-login)
        composable(NavRoutes.SelectorModo.route) {
            val role = UserSession.getUserRole(context) ?: "cliente"
            SelectorModoScreen(
                onContinue = {
                    val destino = if (role == "cliente") NavRoutes.HomeCliente.route
                                 else NavRoutes.HomeRepartidor.route
                    navController.navigate(destino) {
                        popUpTo(NavRoutes.SelectorModo.route) { inclusive = true }
                    }
                }
            )
        }

        // Pantalla de Registro
        composable(NavRoutes.Register.route) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate(NavRoutes.Login.route) {
                        popUpTo(NavRoutes.Register.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // Home Cliente
        composable(NavRoutes.HomeCliente.route) {
            HomeScreen(
                role = "cliente",
                userName = UserSession.getUserName(context) ?: "Cliente",
                onNavigate = { route -> navController.navigate(route) },
                onLogout = {
                    UserSession.clear(context)
                    authViewModel.cerrarSesion()
                    navController.navigate(NavRoutes.Login.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        // Home Repartidor
        composable(NavRoutes.HomeRepartidor.route) {
            HomeScreen(
                role = "repartidor",
                userName = UserSession.getUserName(context) ?: "Repartidor",
                onNavigate = { route -> navController.navigate(route) },
                onLogout = {
                    UserSession.clear(context)
                    authViewModel.cerrarSesion()
                    navController.navigate(NavRoutes.Login.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        // Perfil Cliente (Fragment) - AQUÍ ESTÁ EL PUENTE AGREGADO
        composable(NavRoutes.PerfilCliente.route) {
            val perfilFragment = ClientePerfilFragment().apply {
                onNavigateToPedidos = {
                    navController.navigate("historial")
                }
            }
            FragmentContainerScreen(fragment = perfilFragment)
        }

        // Perfil Repartidor (Fragment)
        composable(NavRoutes.PerfilRepartidor.route) {
            FragmentContainerScreen(fragment = RepartidorPerfilFragment())
        }

        // Combos Screen
        composable(
            route = NavRoutes.Combos.route,
            arguments = listOf(
                navArgument("restauranteId") { type = NavType.IntType },
                navArgument("restauranteNombre") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val restauranteId = backStackEntry.arguments?.getInt("restauranteId") ?: 0
            val restauranteNombre = backStackEntry.arguments?.getString("restauranteNombre") ?: ""
            val role = UserSession.getUserRole(context) ?: "cliente"

            RestauranteCombosScreen(
                restauranteId = restauranteId,
                restauranteNombre = restauranteNombre,
                role = role,
                onBack = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        // Carrito Screen
        composable(NavRoutes.Carrito.route) {
            val role = UserSession.getUserRole(context) ?: "cliente"
            CarritoScreen(
                role = role,
                onBack = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        // Pedidos Locales — CRUD SQLite sin internet (modo LOCAL)
        composable(NavRoutes.PedidosLocal.route) {
            val role = UserSession.getUserRole(context) ?: "cliente"
            PedidosLocalScreen(
                role = role,
                onBack = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        // Mis Pedidos — misma pantalla para todos los modos, la fuente de datos cambia internamente
        composable("historial") {
            val role = UserSession.getUserRole(context) ?: "cliente"
            MisPedidosScreen(
                viewModel = misPedidosViewModel,
                role = role,
                onBack = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) },
                onNavigateToFactura = { navController.navigate("factura_pedido") }
            )
        }

        // Factura Pedido
        composable("factura_pedido") {
            val role = UserSession.getUserRole(context) ?: "cliente"
            FacturaPedidoScreen(
                viewModel = misPedidosViewModel,
                role = role,
                onBack = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }
        composable("mis_entregas") {
            val role = UserSession.getUserRole(context) ?: "repartidor"
            MisEntregasScreen(
                viewModel = misEntregasViewModel,
                role = role,
                onBack = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) },
                onNavigateToDetalle = { navController.navigate("detalle_entrega") },
                onNavigateToMapa = { latRes, lonRes, latCli, lonCli ->
                    navController.navigate("mapa_entrega/$latRes/$lonRes/$latCli/$lonCli")
                }
            )
        }

        composable(
            route = "mapa_entrega/{latRes}/{lonRes}/{latCli}/{lonCli}",
            arguments = listOf(
                navArgument("latRes") { type = NavType.FloatType },
                navArgument("lonRes") { type = NavType.FloatType },
                navArgument("latCli") { type = NavType.FloatType },
                navArgument("lonCli") { type = NavType.FloatType }
            )
        ) { backStackEntry ->
            // Se leen como Float pero los convertimos a Double que es lo que ocupa el mapa
            val latRes = backStackEntry.arguments?.getFloat("latRes")?.toDouble() ?: 0.0
            val lonRes = backStackEntry.arguments?.getFloat("lonRes")?.toDouble() ?: 0.0
            val latCli = backStackEntry.arguments?.getFloat("latCli")?.toDouble() ?: 0.0
            val lonCli = backStackEntry.arguments?.getFloat("lonCli")?.toDouble() ?: 0.0

            MapaEntregaScreen(
                latRestaurante = latRes,
                lonRestaurante = lonRes,
                latCliente = latCli,
                lonCliente = lonCli,
                onBack = { navController.popBackStack() }
            )
        }
        composable("detalle_entrega") {
            val role = UserSession.getUserRole(context) ?: "repartidor"
            DetalleEntregaScreen(
                viewModel = misEntregasViewModel,
                role = role,
                onBack = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(
            route = NavRoutes.Queja.route,
            arguments = listOf(
                navArgument("idPedido")     { type = NavType.IntType },
                navArgument("idCliente")    { type = NavType.IntType },
                navArgument("idRepartidor") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val idPedido     = backStackEntry.arguments?.getInt("idPedido") ?: 0
            val idCliente    = backStackEntry.arguments?.getInt("idCliente") ?: 0
            val idRepartidor = backStackEntry.arguments?.getInt("idRepartidor") ?: 0
            val role         = UserSession.getUserRole(context) ?: "cliente"
            val quejaViewModel: QuejaViewModel = viewModel()

            QuejaScreen(
                idPedido     = idPedido,
                idCliente    = idCliente,
                idRepartidor = idRepartidor,
                role         = role,
                onBack       = { navController.popBackStack() },
                onNavigate   = { route -> navController.navigate(route) },
                viewModel    = quejaViewModel
            )
        }

    }
}

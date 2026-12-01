package com.una.cletaeats.ui.screens

import androidx.compose.runtime.collectAsState
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.una.cletaeats.ViewModel.PedidoViewModel
import com.una.cletaeats.ViewModel.UiState
import com.una.cletaeats.model.ComboPedido
import com.una.cletaeats.model.EstadoRepartidorResponse
import com.una.cletaeats.model.PedidoAsignadoResponse
import com.una.cletaeats.model.Restaurante
import com.una.cletaeats.network.RetrofitClient
import com.una.cletaeats.utils.CartManager
import com.una.cletaeats.utils.ConectividadHelper
import com.una.cletaeats.utils.NavRoutes
import com.una.cletaeats.utils.PedidoSincronizador
import com.una.cletaeats.utils.StorageMode
import com.una.cletaeats.utils.UserSession
import kotlinx.coroutines.launch

// ==========================================
// COLORES GLOBALES
// ==========================================
val LimeGreen = Color(0xFFB5C431)
val DarkGray = Color(0xFF333333)
val OliveGreen = Color(0xFF4A4B38)
val LightBg = Color(0xFFF8F8F8)

// ==========================================
// HOME SCREEN PRINCIPAL
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    role: String,
    userName: String,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val profileRoute = if (role == "cliente") NavRoutes.PerfilCliente.route else NavRoutes.PerfilRepartidor.route
    val direccionCliente = UserSession.getUserAddress(context)
    val displayAddress = if (direccionCliente.isNullOrBlank()) "Agrega tu dirección en Perfil" else direccionCliente


    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            CletaDrawer(
                userName = userName,
                role = role,
                profileRoute = profileRoute,
                onNavigate = onNavigate,
                onLogout = onLogout,
                onClose = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        Scaffold(
            modifier = Modifier.systemBarsPadding(),
            bottomBar = { CletaFooter(activeRole = role, onNavigate = onNavigate) }
        ) { padding ->
            if (role == "cliente") {
                ClienteFeedScreen(
                    paddingValues = padding,
                    direccion = displayAddress,
                    onOpenMenu = { scope.launch { drawerState.open() } },
                    onNavigateToCombos = { id, nombre -> onNavigate("combos/$id/$nombre") },
                    onNavigate = onNavigate
                )
            } else {
                RepartidorHomeScreen(
                    padding = padding,
                    userName = userName,
                    onNavigate = onNavigate,
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onLogout = onLogout
                )
            }
        }
    }
}

// ==========================================
// DRAWER LATERAL (Menú deslizable)
// ==========================================

@Composable
fun CletaDrawer(
    userName: String,
    role: String,
    profileRoute: String,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val modoActivo = UserSession.getStorageMode(context)
    ModalDrawerSheet(
        drawerContainerColor = Color.White,
        modifier = Modifier.width(300.dp)
    ) { Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(LimeGreen, OliveGreen))
                )
                .padding(24.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.AccountCircle,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    userName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White
                )
                Text(
                    if (role == "cliente") "Cliente" else "Repartidor",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (role == "repartidor") {
            DrawerItem(Icons.Default.DeliveryDining, "Solicitudes", "Verde") {
                onClose(); onNavigate(NavRoutes.SolicitudesRepartidor.route)
            }
            DrawerItem(Icons.Default.CheckCircle, "Mis Entregas", "") {
                onClose(); onNavigate(NavRoutes.MisEntregas.route)
            }
        } else {
            DrawerItem(Icons.Default.Home, "Inicio", "") { onClose() }
            DrawerItem(Icons.Default.History, "Mis Pedidos", "") {
                onClose()
                if (modoActivo == StorageMode.LOCAL || modoActivo == StorageMode.CLOUD) {
                    onNavigate(NavRoutes.PedidosLocal.route)
                } else {
                    onNavigate("historial")
                }
            }
        }

        DrawerItem(Icons.Default.Person, "Mi Perfil", "") {
            onClose(); onNavigate(profileRoute)
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp))

        DrawerItem(Icons.Default.Logout, "Cerrar Sesión", "Rojo") {
            onLogout()
        }
    }
}

@Composable
fun DrawerItem(icon: ImageVector, label: String, tipo: String, onClick: () -> Unit) {
    val tint = when (tipo) {
        "Rojo" -> Color(0xFFE53935)
        "Verde" -> LimeGreen
        else -> DarkGray
    }

    NavigationDrawerItem(
        icon = { Icon(icon, null, tint = tint) },
        label = {
            Text(
                label,
                color = tint,
                fontWeight = FontWeight.Medium
            )
        },
        selected = false,
        onClick = onClick,
        modifier = Modifier.padding(horizontal = 12.dp)
    )
}
// ==========================================
// HOME REPARTIDOR — PANTALLA PRINCIPAL
// Lista de pedidos pendientes con animaciones
// ==========================================

@Composable
fun RepartidorHomeScreen(
    padding: PaddingValues,
    userName: String,
    onNavigate: (String) -> Unit,
    onOpenDrawer: () -> Unit,
    onLogout: () -> Unit,
    viewModel: PedidoViewModel = viewModel()
) {
    val context = LocalContext.current
    val idRepartidor = UserSession.getUserId(context)
    val pedidoState by viewModel.pedidoState.collectAsState()
    val accionState by viewModel.accionState.collectAsState()

    // NUEVO: Escuchamos el estado del repartidor desde la DB
    val estadoRepartidorState by viewModel.estadoRepartidor.collectAsState()

    // LÓGICA DINÁMICA CONECTADA A LA API
    // Por defecto es Disponible (falso), pero si la API dice "ocupado", cambiamos todo.
    var isOcupado by remember { mutableStateOf(false) }

    // Evaluamos lo que devolvió la API
    if (estadoRepartidorState is UiState.Success) {
        val estadoReal = (estadoRepartidorState as UiState.Success<EstadoRepartidorResponse>).data.estado
        // Comparamos ignorando mayúsculas, si dice "ocupado" se pone true.
        isOcupado = estadoReal.equals("ocupado", ignoreCase = true)
    }

    val colorEstado = if (isOcupado) Color(0xFFE53935) else Color(0xFF00E676) // Rojo vs Verde
    val textoEstado = if (isOcupado) "Ocupado" else "Disponible"

    val headerAlpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(600),
        label = "headerAlpha"
    )

    LaunchedEffect(Unit) {
        viewModel.cargarPedidoAsignado(idRepartidor)
        viewModel.consultarEstadoRepartidor(idRepartidor)
    }

    LaunchedEffect(accionState) {
        if (accionState is UiState.Success<*>) {
            val mensaje = (accionState as UiState.Success<String>).data
            when {
                mensaje.contains("camino", ignoreCase = true) -> {
                    viewModel.resetStates()
                    onNavigate("mis_entregas")
                }
                mensaje.contains("rechazado", ignoreCase = true) -> {
                    viewModel.resetStates()
                    viewModel.cargarPedidoAsignado(idRepartidor)
                    viewModel.consultarEstadoRepartidor(idRepartidor)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .background(Color.White)
    ) {

        // ==========================================
        // HEADER ANIMADO CON BOTÓN DE MENÚ
        // ==========================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(listOf(LimeGreen, OliveGreen))
                )
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Nombre del repartidor + saludo
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hola, ",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        text = userName,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))


                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(colorEstado)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = textoEstado,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }

                // Botón menú hamburguesa
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.15f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menú",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        // ==========================================
        // TÍTULO DE SECCIÓN CON BADGE
        // ==========================================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Solicitudes de Entrega",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGray
            )

            var isRefreshing by remember { mutableStateOf(false) }
            val rotationAngle by animateFloatAsState(
                targetValue = if (isRefreshing) 360f else 0f,
                animationSpec = tween(500),
                finishedListener = { isRefreshing = false },
                label = "rotation"
            )

            IconButton(
                onClick = {
                    isRefreshing = true
                    viewModel.cargarPedidoAsignado(idRepartidor)
                    viewModel.consultarEstadoRepartidor(idRepartidor)
                },
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(LightBg)
            ) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Actualizar",
                    tint = LimeGreen,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer { rotationZ = rotationAngle }
                )
            }
        }

        // ==========================================
        // CONTENIDO SEGÚN ESTADO (Oculta si ya está ocupado)
        // ==========================================

        if (isOcupado) {
            RepartidorSinPedidos(
                mensaje = "Tienes una entrega en curso. Complétala desde el apartado 'Mis Entregas' para recibir nuevas solicitudes.",
                onRecargar = {
                    viewModel.cargarPedidoAsignado(idRepartidor)
                    viewModel.consultarEstadoRepartidor(idRepartidor)
                }
            )
        } else {
            AnimatedContent(
                targetState = pedidoState,
                transitionSpec = {
                    fadeIn(tween(300)) togetherWith fadeOut(tween(200))
                },
                label = "pedidoContent"
            ) { state ->
                when (state) {
                    is UiState.Loading -> {
                        RepartidorCargando()
                    }

                    is UiState.Error -> {
                        RepartidorSinPedidos(
                            mensaje = state.message,
                            onRecargar = {
                                viewModel.cargarPedidoAsignado(idRepartidor)
                                viewModel.consultarEstadoRepartidor(idRepartidor)
                            }
                        )
                    }

                    is UiState.Idle -> {
                        RepartidorSinPedidos(
                            mensaje = "No tienes solicitudes pendientes en este momento.",
                            onRecargar = {
                                viewModel.cargarPedidoAsignado(idRepartidor)
                                viewModel.consultarEstadoRepartidor(idRepartidor)
                            }
                        )
                    }

                    is UiState.Success -> {
                        val isAccionLoading = accionState is UiState.Loading
                        PedidoCardAnimada(
                            pedido = state.data,
                            isLoading = isAccionLoading,
                            onAceptar = {
                                viewModel.aceptarPedido(state.data.id)
                            },
                            onRechazar = {
                                viewModel.rechazarPedido(state.data.id, idRepartidor)
                            }
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// ESTADO: CARGANDO (con shimmer)
// ==========================================

@Composable
fun RepartidorCargando() {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmerAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(LimeGreen.copy(alpha = alpha))
            )
        }
    }
}

// ==========================================
// ESTADO: SIN PEDIDOS
// ==========================================

@Composable
fun RepartidorSinPedidos(mensaje: String, onRecargar: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "bounce")
    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounceY"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(LightBg)
                .graphicsLayer { translationY = offsetY },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.DeliveryDining,
                contentDescription = null,
                tint = LimeGreen.copy(alpha = 0.5f),
                modifier = Modifier.size(56.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Sin pedidos por ahora",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGray
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = mensaje,
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onRecargar,
            colors = ButtonDefaults.buttonColors(containerColor = LimeGreen),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.height(50.dp).fillMaxWidth(0.6f)
        ) {
            Icon(Icons.Default.Refresh, null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Actualizar", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

// ==========================================
// CARD DEL PEDIDO CON ANIMACIONES
// ==========================================

@Composable
fun PedidoCardAnimada(
    pedido: PedidoAsignadoResponse,
    isLoading: Boolean,
    onAceptar: () -> Unit,
    onRechazar: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(pedido.id) { visible = true }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            initialOffsetY = { it / 2 },
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
        ) + fadeIn(tween(400))
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Badge + id pedido
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pedido #${pedido.id}",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkGray
                    )
                    // Badge pulsante
                    PulseBadge()
                }
            }

            // Restaurante
            item {
                InfoCard(
                    icon = Icons.Default.Restaurant,
                    iconTint = Color(0xFFFF7043),
                    titulo = "Restaurante",
                    contenido = pedido.restaurante?.nombre ?: "Sin nombre",
                    subtitulo = pedido.restaurante?.direccion ?: "Sin dirección",
                    limeGreen = LimeGreen
                )
            }

            // Cliente
            item {
                InfoCard(
                    icon = Icons.Default.Person,
                    iconTint = Color(0xFF42A5F5),
                    titulo = "Entregar a",
                    contenido = pedido.cliente?.nombre ?: "Sin nombre",
                    subtitulo = pedido.cliente?.numeroCelular ?: "Sin teléfono",
                    limeGreen = LimeGreen
                )
            }

            // Dirección
            item {
                InfoCard(
                    icon = Icons.Default.LocationOn,
                    iconTint = LimeGreen,
                    titulo = "Dirección",
                    contenido = pedido.cliente?.direccionExacta ?: "Sin dirección",
                    subtitulo = null,
                    limeGreen = LimeGreen
                )
            }

            // Combos
            if (!pedido.detallePedidos.isNullOrEmpty()) {
                item {
                    TarjetaCombos(
                        detalles = pedido.detallePedidos
                            .mapNotNull { it.combo }
                            .zip(pedido.detallePedidos.map { it.cantidad }),
                        limeGreen = LimeGreen,
                        darkGray = DarkGray
                    )
                }
            }

            // Montos
            item {
                TarjetaMontos(pedido = pedido, limeGreen = LimeGreen, darkGray = DarkGray)
            }

            item {
                BotonesAccionAnimados(
                    isLoading = isLoading,
                    onAceptar = onAceptar,
                    onRechazar = onRechazar
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

// ==========================================
// BADGE PULSANTE "En preparación"
// ==========================================

@Composable
fun PulseBadge() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFFFFF3CD),
        modifier = Modifier.scale(scale)
    ) {
        Text(
            text = "⏳ En preparación",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF856404),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

// ==========================================
// BOTONES CON ANIMACIÓN DE ESCALA
// ==========================================

@Composable
fun BotonesAccionAnimados(
    isLoading: Boolean,
    onAceptar: () -> Unit,
    onRechazar: () -> Unit
) {
    var aceptarPressed by remember { mutableStateOf(false) }
    var rechazarPressed by remember { mutableStateOf(false) }

    val scaleAceptar by animateFloatAsState(
        targetValue = if (aceptarPressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "scaleAceptar"
    )
    val scaleRechazar by animateFloatAsState(
        targetValue = if (rechazarPressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "scaleRechazar"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // RECHAZAR
        OutlinedButton(
            onClick = {
                rechazarPressed = true
                onRechazar()
            },
            enabled = !isLoading,
            modifier = Modifier
                .weight(1f)
                .height(54.dp)
                .scale(scaleRechazar),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE53935)),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFE53935))
        ) {
            Icon(Icons.Default.Close, null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Rechazar", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        // ACEPTAR
        Button(
            onClick = {
                aceptarPressed = true
                onAceptar()
            },
            enabled = !isLoading,
            modifier = Modifier
                .weight(1f)
                .height(54.dp)
                .scale(scaleAceptar),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = LimeGreen)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Icon(Icons.Default.CheckCircle, null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Aceptar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

// ==========================================
// CLIENTE FEED (sin cambios)
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClienteFeedScreen(
    paddingValues: PaddingValues,
    direccion: String,
    onOpenMenu: () -> Unit,
    onNavigateToCombos: (Int, String) -> Unit,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val modoActivo = com.una.cletaeats.utils.UserSession.getStorageMode(context)

    if (modoActivo == StorageMode.LOCAL) {
        LocalModeHomeContent(
            paddingValues = paddingValues,
            onOpenMenu = onOpenMenu,
            onNavigate = onNavigate,
            context = context
        )
        return
    }

    if (modoActivo == StorageMode.CLOUD) {
        CloudModeHomeContent(
            paddingValues = paddingValues,
            onOpenMenu = onOpenMenu,
            onNavigate = onNavigate,
            context = context
        )
        return
    }

    var restaurantes by remember { mutableStateOf<List<Restaurante>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    var showAllRestaurants by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    val cargarRestaurantes = {
        scope.launch {
            isLoading = true
            try {
                val response = RetrofitClient.instance.getRestaurantes()
                if (response.isSuccessful) restaurantes = response.body() ?: emptyList()
            } catch (e: Exception) {
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) { cargarRestaurantes() }

    val restaurantesFiltrados = restaurantes.filter {
        it.nombre.contains(searchQuery, ignoreCase = true) &&
                (selectedCategory == null || it.tipoComida.equals(selectedCategory, ignoreCase = true))
    }

    val restaurantesAMostrar = if (showAllRestaurants || searchQuery.isNotEmpty() || selectedCategory != null)
        restaurantesFiltrados else restaurantesFiltrados.take(4)

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(bottom = paddingValues.calculateBottomPadding() + 16.dp),
        modifier = Modifier.fillMaxSize().background(Color.White).statusBarsPadding()
    ) {
        item(span = { GridItemSpan(2) }) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onOpenMenu) {
                            Icon(Icons.Default.Menu, null, tint = DarkGray, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Mi dirección", fontSize = 12.sp, color = Color.Gray)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, null, tint = LimeGreen, modifier = Modifier.size(16.dp))
                                Text(direccion, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkGray, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 200.dp))
                            }
                        }
                    }
                    Row {
                        IconButton(onClick = { cargarRestaurantes() }) {
                            Icon(Icons.Default.Refresh, null, tint = DarkGray, modifier = Modifier.size(26.dp))
                        }
                        IconButton(onClick = { onNavigate("carrito") }) {
                            val cartCount = CartManager.getTotalItemsCount()
                            BadgedBox(badge = { if (cartCount > 0) Badge(containerColor = Color.Red, contentColor = Color.White) { Text("$cartCount") } }) {
                                Icon(Icons.Default.ShoppingCart, null, tint = LimeGreen, modifier = Modifier.size(26.dp))
                            }
                        }
                    }
                }
                // Indicador de modo de almacenamiento activo
                Row(
                    modifier = Modifier.padding(start = 16.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
                        color = LimeGreen.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "● ${modoActivo.label}",
                            fontSize = 11.sp,
                            color = LimeGreen,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        item(span = { GridItemSpan(2) }) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Busca tu restaurante favorito!", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = { if (searchQuery.isNotEmpty()) IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Default.Clear, null) } },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(56.dp),
                shape = RoundedCornerShape(28.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color(0xFFF5F5F5), focusedContainerColor = Color(0xFFF5F5F5), unfocusedBorderColor = Color.Transparent, focusedBorderColor = LimeGreen,focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    cursorColor = Color.Black)
            )
        }

        item(span = { GridItemSpan(2) }) {
            val categorias = listOf(
                CategoriaInfo("Todos", Icons.Default.AllInclusive, null),
                CategoriaInfo("Rápida", Icons.Default.Fastfood, "Rapida"),
                CategoriaInfo("Saludable", Icons.Default.Eco, "Saludable"),
                CategoriaInfo("China", Icons.Default.RamenDining, "China"),
                CategoriaInfo("Otros", Icons.Default.RestaurantMenu, "Otros")
            )
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                this.items(categorias) { cat ->
                    val isSelected = selectedCategory == cat.filtroBD
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier.size(70.dp).clip(CircleShape)
                                .background(if (isSelected) LimeGreen else Color(0xFFF0F0F0))
                                .clickable { selectedCategory = cat.filtroBD },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(cat.icon, cat.nombre, tint = if (isSelected) Color.White else DarkGray, modifier = Modifier.size(32.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(cat.nombre, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, color = DarkGray)
                    }
                }
            }
        }

        item(span = { GridItemSpan(2) }) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Restaurantes cerca de vos", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkGray)
                if (!showAllRestaurants && searchQuery.isEmpty() && selectedCategory == null)
                    Text("ver todos >", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.clickable { showAllRestaurants = true })
                else if (showAllRestaurants)
                    Text("ver menos <", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.clickable { showAllRestaurants = false })
            }
        }

        if (isLoading) {
            item(span = { GridItemSpan(2) }) {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = LimeGreen)
                }
            }
        } else if (restaurantesFiltrados.isEmpty()) {
            item(span = { GridItemSpan(2) }) {
                Text("No se encontraron restaurantes\nPrueba con otra categoría.", color = Color.Gray, textAlign = TextAlign.Center, modifier = Modifier.padding(32.dp).fillMaxWidth())
            }
        } else {
            this.items(restaurantesAMostrar) { restaurante ->
                RestauranteCard(restaurante, onClick = {
                    CartManager.currentRestauranteNombre = restaurante.nombre
                    CartManager.currentRestauranteLat = restaurante.latitud
                    CartManager.currentRestauranteLon = restaurante.longitud
                    onNavigateToCombos(restaurante.id, restaurante.nombre)
                })
            }
        }
    }
}

// ==========================================
// COMPONENTES REUTILIZABLES (sin cambios)
// ==========================================

data class CategoriaInfo(val nombre: String, val icon: ImageVector, val filtroBD: String?)

@Composable
fun RestauranteCard(restaurante: Restaurante, onClick: () -> Unit) {
    val (icon, gradientColors) = when (restaurante.tipoComida.lowercase()) {
        "rapida", "rápida" -> Pair(Icons.Default.Fastfood, listOf(Color(0xFFFFCC80), Color(0xFFFF9800)))
        "china", "asiatica" -> Pair(Icons.Default.RamenDining, listOf(Color(0xFFEF9A9A), Color(0xFFF44336)))
        "saludable" -> Pair(Icons.Default.Eco, listOf(Color(0xFFA5D6A7), Color(0xFF4CAF50)))
        else -> Pair(Icons.Default.Restaurant, listOf(Color(0xFFCE93D8), Color(0xFF9C27B0)))
    }
    Column(modifier = Modifier.padding(8.dp).fillMaxWidth().clickable { onClick() }) {
        Box(modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(gradientColors)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Color.White.copy(alpha = 0.4f), modifier = Modifier.size(90.dp).offset(x = 30.dp, y = 20.dp))
            Text(restaurante.tipoComida.uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(restaurante.nombre, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, color = DarkGray)
        Text(restaurante.direccion, fontSize = 12.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text("₡4000 - ₡12000", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = LimeGreen, modifier = Modifier.padding(top = 2.dp))
        Text("Ver combos", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = LimeGreen, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
fun CletaFooter(activeRole: String, onNavigate: (String) -> Unit) {
    val context = LocalContext.current
    val modoActivo = UserSession.getStorageMode(context)

    Surface(modifier = Modifier.fillMaxWidth().height(80.dp), color = Color.White, shadowElevation = 10.dp) {
        Row(
            modifier = Modifier.fillMaxSize().padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Botón HOME
            FooterButton(Icons.Default.Home, "Inicio", Color(0xFFF2F2F2), LimeGreen) {
                onNavigate(if (activeRole == "cliente") "home_cliente" else "home_repartidor")
            }

            // 2. Botón MIS PEDIDOS / MIS ENTREGAS
            FooterButton(
                icon = if (activeRole == "cliente") Icons.Default.ShoppingBag else Icons.Default.LocalShipping,
                contentDescription = if (activeRole == "cliente") "Mis Pedidos" else "Mis Entregas",
                containerColor = Color(0xFFF2F2F2),
                iconTint = LimeGreen
            ) {
                if (activeRole == "cliente") {
                    // En modos offline/cloud → pantalla local; en modo remoto → historial API
                    if (modoActivo == StorageMode.LOCAL || modoActivo == StorageMode.CLOUD) {
                        onNavigate(NavRoutes.PedidosLocal.route)
                    } else {
                        onNavigate("historial")
                    }
                } else {
                    onNavigate("mis_entregas")
                }
            }

            // 3. Botón PERFIL
            FooterButton(Icons.Default.Settings, "Perfil", Color(0xFFF2F2F2), LimeGreen) {
                onNavigate(if (activeRole == "cliente") "perfil_cliente" else "perfil_repartidor")
            }
        }
    }
}

@Composable
fun FooterButton(icon: ImageVector, contentDescription: String, containerColor: Color, iconTint: Color, onClick: () -> Unit) {
    Box(modifier = Modifier.width(80.dp).height(45.dp).background(color = containerColor, shape = RoundedCornerShape(30.dp)).clickable { onClick() }, contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription, tint = iconTint, modifier = Modifier.size(28.dp))
    }
}

data class HomeOption(val title: String, val icon: ImageVector, val route: String)

@Composable
fun HomeOptionCard(option: HomeOption, limeGreen: Color, oliveGreen: Color, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().height(140.dp).clickable { onClick() }, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(option.icon, option.title, modifier = Modifier.size(48.dp), tint = oliveGreen)
            Spacer(modifier = Modifier.height(12.dp))
            Text(option.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = oliveGreen)
        }
    }
}

@Composable
fun InfoCard(
    icon: ImageVector,
    iconTint: Color,
    titulo: String,
    contenido: String,
    subtitulo: String?,
    limeGreen: Color
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F8F8)),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconTint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = iconTint, modifier = Modifier.size(22.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(titulo, fontSize = 11.sp, color = Color.Gray)
                Text(contenido, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = DarkGray)
                if (subtitulo != null) {
                    Text(subtitulo, fontSize = 12.sp, color = Color.Gray)
                }
            }
        }
    }
}
@Composable
fun TarjetaCombos(
    detalles: List<Pair<ComboPedido, Int>>,
    limeGreen: Color,
    darkGray: Color
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F8F8)),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = limeGreen, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Combos del pedido", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = darkGray)
            }

            Spacer(modifier = Modifier.height(10.dp))

            detalles.forEach { (combo, cantidad) ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(28.dp).clip(CircleShape).background(limeGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${combo.numeroCombo}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Text(
                            text = combo.descripcion,
                            fontSize = 13.sp,
                            color = Color(0xFF444444),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(text = "x$cantidad", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = limeGreen)
                }
            }
        }
    }
}


@Composable
fun TarjetaMontos(
    pedido: PedidoAsignadoResponse,
    limeGreen: Color,
    darkGray: Color
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F7E6)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            FilaMonto("Subtotal", "₡${pedido.subTotal.toInt()}", Color.Gray)
            FilaMonto("Transporte", "₡${pedido.costoTransporte.toInt()}", Color.Gray)
            FilaMonto("IVA", "₡${pedido.iva.toInt()}", Color.Gray)
            HorizontalDivider()
            FilaMonto("Total", "₡${pedido.montoTotal.toInt()}", limeGreen, true)
        }
    }
}

@Composable
fun FilaMonto(
    label: String,
    monto: String,
    color: Color,
    isBold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = DarkGray)
        Text(
            monto,
            color = color,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun EstadoCargando(limeGreen: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 80.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = limeGreen, strokeWidth = 3.dp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Buscando pedido asignado...",
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
    }
}

// ==========================================
// HOME EN MODO CLOUD — SQLite local + sync con API
// ==========================================

@Composable
fun CloudModeHomeContent(
    paddingValues: PaddingValues,
    onOpenMenu: () -> Unit,
    onNavigate: (String) -> Unit,
    context: android.content.Context
) {
    val scope = rememberCoroutineScope()
    var syncMessage by remember { mutableStateOf<String?>(null) }
    var isSyncing by remember { mutableStateOf(false) }
    var pendienteCount by remember { mutableStateOf(0) }

    val idCliente = UserSession.getUserId(context)
    val hayInternet = ConectividadHelper.hayInternet(context)

    LaunchedEffect(Unit) {
        val repo = com.una.cletaeats.repository.datasource.LocalDataSource(context)
        pendienteCount = repo.obtenerPendientesDeSincronizar(idCliente).size
        // Descarga catálogo si hay internet
        com.una.cletaeats.utils.CatalogoSincronizador.sincronizarCatalogo(context)
        // Sincronización automática al entrar: sube pendientes a Firebase sin intervención del usuario
        if (ConectividadHelper.hayInternet(context) && pendienteCount > 0) {
            try {
                com.una.cletaeats.utils.PedidoSincronizador.sincronizar(context, idCliente)
                pendienteCount = repo.obtenerPendientesDeSincronizar(idCliente).size
            } catch (_: Exception) {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(paddingValues)
            .statusBarsPadding()
    ) {
        // HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onOpenMenu) {
                Icon(Icons.Default.Menu, null, tint = DarkGray, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Modo activo", fontSize = 12.sp, color = Color.Gray)
                Text(
                    "Cloud",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1976D2)
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFF1976D2).copy(alpha = 0.12f)
            ) {
                Text(
                    if (hayInternet) "● En línea" else "● Sin conexión",
                    fontSize = 11.sp,
                    color = if (hayInternet) Color(0xFF1976D2) else Color.Gray,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        HorizontalDivider(color = Color(0xFFF0F0F0))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tarjeta estado de sincronización — DIFERENCIA CLAVE vs REMOTE
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (pendienteCount > 0) Color(0xFFFFF3CD) else Color(0xFFE8F5E9)
                    ),
                    elevation = CardDefaults.cardElevation(0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(
                                    if (pendienteCount > 0) Color(0xFFFFB300).copy(alpha = 0.2f)
                                    else Color(0xFF4CAF50).copy(alpha = 0.2f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (pendienteCount > 0) Icons.Default.CloudOff else Icons.Default.Cloud,
                                contentDescription = null,
                                tint = if (pendienteCount > 0) Color(0xFFFFB300) else Color(0xFF4CAF50),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (pendienteCount > 0) "$pendienteCount pedido(s) sin subir a la nube"
                                else "Todo sincronizado con la nube",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (pendienteCount > 0) Color(0xFF856404) else Color(0xFF2E7D32)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                if (pendienteCount > 0)
                                    "Estos pedidos están guardados en el dispositivo y aún no llegaron al servidor."
                                else
                                    "Todos tus pedidos han sido enviados al servidor correctamente.",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            }

            // Botón Sincronizar — DIFERENCIA CLAVE vs LOCAL y REMOTE
            if (pendienteCount > 0) {
                item {
                    Button(
                        onClick = {
                            isSyncing = true
                            syncMessage = null
                            scope.launch {
                                try {
                                    PedidoSincronizador.sincronizar(context, idCliente)
                                    val repo = com.una.cletaeats.repository.datasource.LocalDataSource(context)
                                    pendienteCount = repo.obtenerPendientesDeSincronizar(idCliente).size
                                    syncMessage = if (pendienteCount == 0)
                                        "¡Sincronización completada! Los pedidos ya están en Firebase."
                                    else
                                        "Sincronización parcial. Verifica tu conexión e intenta de nuevo."
                                } catch (e: Exception) {
                                    syncMessage = "Error al sincronizar: ${e.message}"
                                } finally {
                                    isSyncing = false
                                }
                            }
                        },
                        enabled = !isSyncing && hayInternet,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sincronizando...", color = Color.White, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.Sync, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (hayInternet) "Sincronizar con la nube ahora" else "Sin internet para sincronizar",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            syncMessage?.let { msg ->
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFE8F5E9), RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(msg, fontSize = 13.sp, color = Color(0xFF2E7D32))
                    }
                }
            }

            // Botón: Ver mis pedidos (en cloud = SQLite)
            item {
                OutlinedButton(
                    onClick = { onNavigate("historial") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF1976D2)),
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.5.dp,
                        color = Color(0xFF1976D2)
                    )
                ) {
                    Icon(Icons.Default.ShoppingBag, null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ver mis pedidos", fontWeight = FontWeight.SemiBold)
                }
            }

            // Explicación del modo Cloud
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F4FF)),
                    elevation = CardDefaults.cardElevation(0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            "¿Cómo funciona el Modo Cloud?",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF1A237E)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "1. Confirmas un pedido → se guarda en el dispositivo\n" +
                            "2. Aparece como \"sin sincronizar\" hasta subirse\n" +
                            "3. Al presionar Sincronizar → sube a Firebase\n" +
                            "4. Queda registrado en la nube (Firestore)",
                            fontSize = 12.sp,
                            color = Color(0xFF3949AB),
                            lineHeight = 19.sp
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// HOME EN MODO LOCAL — sin API de restaurantes
// ==========================================

@Composable
fun LocalModeHomeContent(
    paddingValues: PaddingValues,
    onOpenMenu: () -> Unit,
    onNavigate: (String) -> Unit,
    context: android.content.Context
) {
    val scope = rememberCoroutineScope()
    var syncMessage by remember { mutableStateOf<String?>(null) }
    var isSyncing by remember { mutableStateOf(false) }

    // Refresca catálogo si hay internet (la carga principal ocurre en SelectorModoScreen tras el login)
    LaunchedEffect(Unit) {
        com.una.cletaeats.utils.CatalogoSincronizador.sincronizarCatalogo(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(paddingValues)
            .statusBarsPadding()
    ) {
        // HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onOpenMenu) {
                Icon(Icons.Default.Menu, null, tint = DarkGray, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Modo activo", fontSize = 12.sp, color = Color.Gray)
                Text(
                    "CletaOffline",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = LimeGreen
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = LimeGreen.copy(alpha = 0.15f)
            ) {
                Text(
                    "● Sin conexión requerida",
                    fontSize = 11.sp,
                    color = LimeGreen,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        HorizontalDivider(color = Color(0xFFF0F0F0))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tarjeta informativa del modo
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = LimeGreen.copy(alpha = 0.08f)),
                    elevation = CardDefaults.cardElevation(0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(LimeGreen.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Storage,
                                contentDescription = null,
                                tint = LimeGreen,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Modo Sin Conexión",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = OliveGreen
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Tus pedidos se guardan en el dispositivo. Puedes crearlos, editarlos y eliminarlos sin internet.",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            }

            // Botón principal: Mis Pedidos Locales
            item {
                Button(
                    onClick = { onNavigate(NavRoutes.PedidosLocal.route) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LimeGreen)
                ) {
                    Icon(
                        Icons.Default.ShoppingBag,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        "Mis Pedidos Locales",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            // Sección de sincronización
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F8F8)),
                    elevation = CardDefaults.cardElevation(0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Cloud,
                                contentDescription = null,
                                tint = if (ConectividadHelper.hayInternet(context)) LimeGreen else Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Sincronización con el servidor",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = DarkGray
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            if (ConectividadHelper.hayInternet(context))
                                "Hay conexión disponible. Puedes sincronizar tus pedidos pendientes con Firebase."
                            else
                                "Sin conexión a internet. Los pedidos se guardarán localmente hasta que haya conexión.",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            lineHeight = 17.sp
                        )
                        if (ConectividadHelper.hayInternet(context)) {
                            Spacer(modifier = Modifier.height(12.dp))
                            syncMessage?.let { msg ->
                                Text(
                                    msg,
                                    fontSize = 12.sp,
                                    color = LimeGreen,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            OutlinedButton(
                                onClick = {
                                    isSyncing = true
                                    syncMessage = null
                                    val idCliente = UserSession.getUserId(context)
                                    scope.launch {
                                        try {
                                            PedidoSincronizador.sincronizar(context, idCliente)
                                            syncMessage = "¡Sincronización completada! Los pedidos ya están en Firebase."
                                        } catch (e: Exception) {
                                            syncMessage = "Error al sincronizar: ${e.message}"
                                        } finally {
                                            isSyncing = false
                                        }
                                    }
                                },
                                enabled = !isSyncing,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = LimeGreen),
                                border = androidx.compose.foundation.BorderStroke(width = 1.5.dp, color = LimeGreen),
                                modifier = Modifier.fillMaxWidth().height(44.dp)
                            ) {
                                if (isSyncing) {
                                    CircularProgressIndicator(
                                        color = LimeGreen,
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(Icons.Default.Sync, null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Sincronizar pedidos pendientes", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Tip informativo
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFF8E1), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(18.dp).padding(top = 1.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Para usar restaurantes y combos en tiempo real, cambia al modo CletaEats desde la pantalla de inicio de sesión.",
                        fontSize = 12.sp,
                        color = Color(0xFF92400E),
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}

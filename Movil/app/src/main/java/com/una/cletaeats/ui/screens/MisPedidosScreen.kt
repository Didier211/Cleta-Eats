package com.una.cletaeats.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.una.cletaeats.ViewModel.MisPedidosViewModel
import com.una.cletaeats.ViewModel.UiState
import com.una.cletaeats.model.PedidoClienteResponse
import com.una.cletaeats.model.PedidoLocal
import com.una.cletaeats.utils.StorageMode
import com.una.cletaeats.utils.UserSession

@Composable
fun MisPedidosScreen(
    viewModel: MisPedidosViewModel,
    role: String,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
    onNavigateToFactura: () -> Unit
) {
    val limeGreen = Color(0xFFB5C431)
    val lightGrayBg = Color(0xFFF5F5F5)
    val darkGray = Color(0xFF333333)
    val context = LocalContext.current
    val idCliente = UserSession.getUserId(context)
    val modoActivo = UserSession.getStorageMode(context)

    // Carga la fuente correcta según el modo activo
    LaunchedEffect(Unit) {
        when (modoActivo) {
            StorageMode.LOCAL  -> viewModel.cargarDesdeLocal(idCliente)
            StorageMode.CLOUD  -> viewModel.cargarDesdeLocal(idCliente)
            StorageMode.REMOTE -> viewModel.cargarMisPedidos(idCliente)
        }
    }

    Scaffold(
        bottomBar = { CletaFooter(activeRole = role, onNavigate = onNavigate) },
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // TOP BAR
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(45.dp)
                        .background(lightGrayBg, RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        Icons.Default.ArrowBackIosNew,
                        contentDescription = "Atrás",
                        tint = darkGray,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Box(
                    modifier = Modifier
                        .height(45.dp)
                        .weight(1f)
                        .background(lightGrayBg, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "MIS PEDIDOS",
                        color = limeGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Badge de modo activo
            val badgeLabel = when (modoActivo) {
                StorageMode.LOCAL  -> "SQLite Local"
                StorageMode.CLOUD  -> "Cloud"
                StorageMode.REMOTE -> "API Remota"
            }
            Row(
                modifier = Modifier
                    .background(limeGreen.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "● Modo: $badgeLabel",
                    fontSize = 11.sp,
                    color = limeGreen,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Contenido según el modo activo
            when (modoActivo) {
                StorageMode.LOCAL  -> ContenidoLocal(viewModel, limeGreen, lightGrayBg)
                StorageMode.CLOUD  -> ContenidoLocal(viewModel, limeGreen, lightGrayBg)
                StorageMode.REMOTE -> ContenidoRemoto(viewModel, limeGreen, lightGrayBg, onNavigateToFactura)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// CONTENIDO MODO REMOTE: lee de la API
// ─────────────────────────────────────────────────────────────
@Composable
private fun ContenidoRemoto(
    viewModel: MisPedidosViewModel,
    limeGreen: Color,
    lightGrayBg: Color,
    onNavigateToFactura: () -> Unit
) {
    val pedidosState by viewModel.pedidosState.collectAsState()

    when (pedidosState) {
        is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = limeGreen)
            }
        }
        is UiState.Error -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text((pedidosState as UiState.Error).message, color = Color.Gray)
            }
        }
        is UiState.Success -> {
            val pedidos = (pedidosState as UiState.Success<List<PedidoClienteResponse>>).data
            if (pedidos.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Aún no tienes pedidos", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(pedidos) { pedido ->
                        TarjetaPedidoItem(
                            pedido = pedido,
                            limeGreen = limeGreen,
                            lightGrayBg = lightGrayBg,
                            onClickFactura = {
                                viewModel.pedidoSeleccionado = pedido
                                onNavigateToFactura()
                            }
                        )
                    }
                }
            }
        }
        else -> {}
    }
}

// ─────────────────────────────────────────────────────────────
// CONTENIDO MODO LOCAL: lee de SQLite
// ─────────────────────────────────────────────────────────────
@Composable
private fun ContenidoLocal(
    viewModel: MisPedidosViewModel,
    limeGreen: Color,
    lightGrayBg: Color
) {
    val pedidosLocalState by viewModel.pedidosLocalState.collectAsState()

    when (pedidosLocalState) {
        is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = limeGreen)
            }
        }
        is UiState.Error -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text((pedidosLocalState as UiState.Error).message, color = Color.Gray)
            }
        }
        is UiState.Success -> {
            val pedidos = (pedidosLocalState as UiState.Success<List<PedidoLocal>>).data
            if (pedidos.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Aún no tienes pedidos", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(pedidos) { pedido ->
                        TarjetaPedidoLocalItem(
                            pedido = pedido,
                            limeGreen = limeGreen,
                            lightGrayBg = lightGrayBg
                        )
                    }
                }
            }
        }
        else -> {}
    }
}

// ─────────────────────────────────────────────────────────────
// TARJETA PEDIDO — MODO REMOTE (igual que antes)
// ─────────────────────────────────────────────────────────────
@Composable
fun TarjetaPedidoItem(
    pedido: PedidoClienteResponse,
    limeGreen: Color,
    lightGrayBg: Color,
    onClickFactura: () -> Unit
) {
    val restauranteNombre = pedido.restaurante.nombre
    val combosTexto = pedido.detallePedidos.joinToString(" y ") { "x${it.cantidad} Combo#${it.combo.numeroCombo}" }
    val tituloCompleto = "$restauranteNombre - $combosTexto"
    val fechaCorta = pedido.fechaHoraRealizacion.substringBefore("T")

    Card(
        colors = CardDefaults.cardColors(containerColor = lightGrayBg),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Icon(
                imageVector = Icons.Outlined.ShoppingBag,
                contentDescription = null,
                tint = limeGreen,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tituloCompleto,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "$fechaCorta - ", fontSize = 12.sp, color = Color.DarkGray)
                    Text(
                        text = pedido.estado,
                        fontSize = 12.sp,
                        color = if (pedido.estado.equals("Entregado", true)) limeGreen else Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "₡${pedido.montoTotal.toInt()}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = limeGreen
                )
            }
            Box(
                modifier = Modifier.align(Alignment.Bottom).clickable { onClickFactura() },
                contentAlignment = Alignment.BottomEnd
            ) {
                Icon(
                    imageVector = Icons.Outlined.ReceiptLong,
                    contentDescription = "Ver Factura",
                    tint = limeGreen,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// TARJETA PEDIDO — MODO LOCAL (mismo diseño, sin factura)
// ─────────────────────────────────────────────────────────────
@Composable
fun TarjetaPedidoLocalItem(
    pedido: PedidoLocal,
    limeGreen: Color,
    lightGrayBg: Color
) {
    val combosTexto = pedido.detalles.joinToString(" y ") { "x${it.cantidad} ${it.comboNombre}" }
    val tituloCompleto = "${pedido.restauranteNombre} - $combosTexto"
    val fechaCorta = pedido.fecha.substringBefore("T")

    Card(
        colors = CardDefaults.cardColors(containerColor = lightGrayBg),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Icon(
                imageVector = Icons.Outlined.ShoppingBag,
                contentDescription = null,
                tint = limeGreen,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tituloCompleto,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "$fechaCorta - ", fontSize = 12.sp, color = Color.DarkGray)
                    Text(
                        text = pedido.estado,
                        fontSize = 12.sp,
                        color = if (pedido.estado.equals("Entregado", true)) limeGreen else Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "₡${pedido.total.toInt()}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = limeGreen
                    )
                    // Badge de sincronización — clave para modo CLOUD
                    if (!pedido.sincronizado) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFFFF3CD), RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(
                                "☁ Sin subir",
                                fontSize = 10.sp,
                                color = Color(0xFF856404),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFE8F5E9), RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(
                                "✓ Sincronizado",
                                fontSize = 10.sp,
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

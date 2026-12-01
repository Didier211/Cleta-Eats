package com.una.cletaeats.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.una.cletaeats.ViewModel.MisEntregasViewModel
import com.una.cletaeats.ViewModel.UiState
import com.una.cletaeats.model.EntregaRepartidorResponse
import com.una.cletaeats.utils.UserSession

@Composable
fun MisEntregasScreen(
    viewModel: MisEntregasViewModel,
    role: String,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
    onNavigateToDetalle: () -> Unit,
    onNavigateToMapa: (Double, Double, Double, Double) -> Unit // <--- ¡AQUÍ ESTÁ EL PARÁMETRO QUE FALTABA!
) {
    val limeGreen = Color(0xFFB5C431)
    val lightGrayBg = Color(0xFFF5F5F5)
    val darkGray = Color(0xFF333333)
    val context = LocalContext.current
    val idRepartidor = UserSession.getUserId(context)

    val entregasState by viewModel.entregasState.collectAsState()
    val accionState by viewModel.accionState.collectAsState()
    val showSuccessPopup by viewModel.showSuccessPopup.collectAsState()

    var showSuspendDialog by remember { mutableStateOf(false) }
    var pedidoToSuspend by remember { mutableStateOf<Int?>(null) }

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.cargarMisEntregas(idRepartidor)
    }

    LaunchedEffect(accionState) {
        if (accionState is UiState.Success) {
            Toast.makeText(context, (accionState as UiState.Success<String>).data, Toast.LENGTH_SHORT).show()
            viewModel.resetAccionState()
        } else if (accionState is UiState.Error) {
            Toast.makeText(context, (accionState as UiState.Error).message, Toast.LENGTH_SHORT).show()
            viewModel.resetAccionState()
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
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // TOP BAR
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(45.dp)
                        .background(lightGrayBg, RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Atrás", tint = darkGray, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Box(
                    modifier = Modifier
                        .height(45.dp)
                        .weight(1f)
                        .background(lightGrayBg, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("MIS ENTREGAS", color = limeGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // PESTAÑAS (Tabs)
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = Color.White,
                contentColor = limeGreen,
                indicator = { tabPositions ->
                    if (selectedTabIndex < tabPositions.size) {
                        TabRowDefaults.Indicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                            color = limeGreen
                        )
                    }
                }
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Activas", fontWeight = FontWeight.Bold, color = if (selectedTabIndex == 0) limeGreen else Color.Gray) }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Completadas", fontWeight = FontWeight.Bold, color = if (selectedTabIndex == 1) limeGreen else Color.Gray) }
                )
            }

            // BARRA DE BÚSQUEDA (Solo en Historial)
            if (selectedTabIndex == 1) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar por N° Pedido", color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = limeGreen) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = null, tint = Color.Gray)
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(54.dp),
                    shape = RoundedCornerShape(24.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = limeGreen,
                        unfocusedBorderColor = Color.LightGray,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
            } else {
                Spacer(modifier = Modifier.height(16.dp))
            }

            // CONTENIDO DE LAS PESTAÑAS
            when (entregasState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = limeGreen)
                    }
                }
                is UiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text((entregasState as UiState.Error).message, color = Color.Gray)
                    }
                }
                is UiState.Success -> {
                    val todasLasEntregas = (entregasState as UiState.Success<List<EntregaRepartidorResponse>>).data

                    if (selectedTabIndex == 0) {
                        // FILTRO ACTIVAS
                        val activas = todasLasEntregas.filter {
                            it.estado.equals("en camino", true) || it.estado.equals("en preparación", true)
                        }
                        if (activas.isEmpty()) {
                            EmptyState("No tienes entregas pendientes")
                        } else {
                            // <--- AQUÍ ESTÁ EL LAZY COLUMN CORREGIDO (Sin duplicar) --->
                            LazyColumn(
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                items(activas) { entrega ->
                                    TarjetaEntregaActivaItem(
                                        entrega = entrega,
                                        limeGreen = limeGreen,
                                        lightGrayBg = lightGrayBg,
                                        onEntregarClick = { viewModel.marcarComoEntregado(entrega.id, idRepartidor) },
                                        onSuspenderClick = { pedidoToSuspend = entrega.id; showSuspendDialog = true },
                                        onVerDetalle = {
                                            viewModel.entregaSeleccionada = entrega
                                            onNavigateToDetalle()
                                        },
                                        onNavigateToMapa = onNavigateToMapa
                                    )
                                }
                            }
                        }
                    } else {
                        // FILTRO COMPLETADAS
                        val completadas = todasLasEntregas.filter {
                            it.estado.equals("entregado", true) &&
                                    (searchQuery.isEmpty() || it.id.toString().contains(searchQuery))
                        }
                        if (completadas.isEmpty()) {
                            EmptyState("No hay historial de entregas")
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                items(completadas) { entrega ->
                                    TarjetaEntregaCompletadaItem(
                                        entrega = entrega,
                                        limeGreen = limeGreen,
                                        lightGrayBg = lightGrayBg,
                                        onVerDetalle = {
                                            viewModel.entregaSeleccionada = entrega
                                            onNavigateToDetalle()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                else -> {}
            }
        }

        // POPUPS Y DIALOGOS...
        if (showSuccessPopup) {
            AlertDialog(
                onDismissRequest = { viewModel.dismissSuccessPopup() },
                containerColor = Color.White,
                icon = {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Éxito",
                        tint = limeGreen,
                        modifier = Modifier.size(64.dp)
                    )
                },
                title = {
                    Text(
                        text = "¡Entrega Exitosa!",
                        fontWeight = FontWeight.Bold,
                        color = darkGray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                text = {
                    Text(
                        text = "Has marcado el pedido como entregado. Podrás verlo reflejado en la pestaña de completadas.",
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.dismissSuccessPopup() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = limeGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Aceptar", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        if (showSuspendDialog && pedidoToSuspend != null) {
            AlertDialog(
                onDismissRequest = { showSuspendDialog = false },
                containerColor = Color.White,
                title = { Text("Suspender Entrega", fontWeight = FontWeight.Bold, color = darkGray) },
                text = { Text("¿Estás seguro que deseas suspender y cancelar esta entrega?", color = Color.Gray) },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.suspenderEntrega(pedidoToSuspend!!, idRepartidor)
                            showSuspendDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)) // Rojo
                    ) {
                        Text("Sí, suspender", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSuspendDialog = false }) {
                        Text("Cancelar", color = darkGray)
                    }
                }
            )
        }
    }
}

@Composable
fun EmptyState(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(message, color = Color.Gray)
    }
}

@Composable
fun TarjetaEntregaActivaItem(
    entrega: EntregaRepartidorResponse,
    limeGreen: Color,
    lightGrayBg: Color,
    onEntregarClick: () -> Unit,
    onSuspenderClick: () -> Unit,
    onVerDetalle: () -> Unit,
    onNavigateToMapa: (Double, Double, Double, Double) -> Unit
){
    val context = LocalContext.current

    val restauranteNombre = entrega.restaurante.nombre
    val combosTexto = entrega.detallePedidos.joinToString(" y ") { "x${it.cantidad} Combo#${it.combo.numeroCombo}" }
    val tituloCompleto = "$restauranteNombre - $combosTexto"
    val fechaCorta = entrega.fechaHoraRealizacion.substringBefore("T")
    val direccionCliente = entrega.cliente.direccionExacta ?: "Sin dirección"

    Card(
        colors = CardDefaults.cardColors(containerColor = lightGrayBg),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Icon(Icons.Outlined.ShoppingBag, null, tint = limeGreen, modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Pedido #${entrega.id} • $tituloCompleto",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("$fechaCorta - $direccionCliente", fontSize = 12.sp, color = Color.DarkGray, maxLines = 2)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text("₡${entrega.montoTotal.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = limeGreen)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

                        Icon(
                            Icons.Outlined.Map, "Ver Ruta", tint = Color(0xFF1976D2),
                            modifier = Modifier.size(28.dp).clickable {
                                val latRes = entrega.restaurante.latitud ?: 0.0
                                val lonRes = entrega.restaurante.longitud ?: 0.0
                                val latCli = entrega.cliente.latitud ?: 0.0
                                val lonCli = entrega.cliente.longitud ?: 0.0
                                onNavigateToMapa(latRes, lonRes, latCli, lonCli)
                            }
                        )

                        Icon(
                            Icons.Outlined.ReceiptLong, "Ver Detalle", tint = limeGreen,
                            modifier = Modifier.size(28.dp).clickable { onVerDetalle() }
                        )
                        Icon(
                            Icons.Outlined.VolunteerActivism, "Entregar", tint = limeGreen,
                            modifier = Modifier.size(28.dp).clickable { onEntregarClick() }
                        )
                        Icon(
                            Icons.Outlined.Close, "Suspender", tint = limeGreen,
                            modifier = Modifier.size(28.dp).clickable { onSuspenderClick() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaEntregaCompletadaItem(
    entrega: EntregaRepartidorResponse,
    limeGreen: Color,
    lightGrayBg: Color,
    onVerDetalle: () -> Unit
) {
    val restauranteNombre = entrega.restaurante.nombre
    val combosTexto = entrega.detallePedidos.joinToString(" y ") { "x${it.cantidad} Combo#${it.combo.numeroCombo}" }
    val tituloCompleto = "$restauranteNombre - $combosTexto"
    val fechaCorta = entrega.fechaHoraRealizacion.substringBefore("T")
    val direccionCliente = entrega.cliente.direccionExacta ?: "Sin dirección"

    val textoEntrega = if (entrega.fechaHoraEntrega != null) {
        val hora = entrega.fechaHoraEntrega.substringAfter("T").take(5)
        "Entregado a las $hora"
    } else {
        "Completado"
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = lightGrayBg),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth().clickable { onVerDetalle() }
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(limeGreen.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.CheckCircle, null, tint = limeGreen, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Pedido #${entrega.id} • $tituloCompleto",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("$fechaCorta - $direccionCliente", fontSize = 12.sp, color = Color.Gray, maxLines = 2)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("₡${entrega.montoTotal.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Gray)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = textoEntrega,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = limeGreen
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            Icons.Outlined.ReceiptLong, "Ver Detalle", tint = limeGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
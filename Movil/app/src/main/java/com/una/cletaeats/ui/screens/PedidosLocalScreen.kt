package com.una.cletaeats.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.una.cletaeats.ViewModel.PedidoLocalViewModel
import com.una.cletaeats.ViewModel.UiState
import com.una.cletaeats.model.DetallePedidoLocal
import com.una.cletaeats.model.PedidoLocal
import com.una.cletaeats.database.CatalogoCacheDao
import com.una.cletaeats.model.Combo
import com.una.cletaeats.model.Restaurante
import com.una.cletaeats.utils.UserSession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ESTADOS_POSIBLES = listOf("Pendiente", "En Preparación", "En Camino", "Entregado", "Cancelado")

@Composable
fun PedidosLocalScreen(
    role: String,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val limeGreen = Color(0xFFB5C431)
    val oliveGreen = Color(0xFF4A4B38)
    val lightGrayBg = Color(0xFFF5F5F5)
    val darkGray = Color(0xFF333333)
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val idCliente = UserSession.getUserId(context)

    val viewModel: PedidoLocalViewModel = viewModel()
    val pedidosState by viewModel.pedidosState.collectAsState()

    var textoBusqueda by remember { mutableStateOf("") }
    var pedidoAEliminar by remember { mutableStateOf<PedidoLocal?>(null) }
    var pedidoAEditar by remember { mutableStateOf<PedidoLocal?>(null) }
    var estadoEditando by remember { mutableStateOf("") }
    var showCrearDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.cargarPedidos(idCliente)
    }

    // Diálogo de confirmación de eliminación
    pedidoAEliminar?.let { pedido ->
        AlertDialog(
            onDismissRequest = { pedidoAEliminar = null },
            containerColor = Color.White,
            title = { Text("Eliminar pedido", fontWeight = FontWeight.Bold) },
            text = { Text("¿Deseas eliminar el pedido de ${pedido.restauranteNombre}? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.eliminarPedido(pedido.id, idCliente)
                        pedidoAEliminar = null
                    }
                ) {
                    Text("Eliminar", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pedidoAEliminar = null }) {
                    Text("Cancelar", color = limeGreen)
                }
            }
        )
    }

    // Diálogo de edición de estado
    pedidoAEditar?.let { pedido ->
        AlertDialog(
            onDismissRequest = { pedidoAEditar = null },
            containerColor = Color.White,
            title = {
                Text("Cambiar estado del pedido", fontWeight = FontWeight.Bold, color = Color.Black)
            },
            text = {
                Column {
                    Text("Restaurante: ${pedido.restauranteNombre}", fontSize = 13.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Selecciona el nuevo estado:", fontSize = 14.sp, color = Color.Black)
                    Spacer(modifier = Modifier.height(8.dp))
                    ESTADOS_POSIBLES.forEach { estado ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { estadoEditando = estado }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = estadoEditando == estado,
                                onClick = { estadoEditando = estado },
                                colors = RadioButtonDefaults.colors(selectedColor = limeGreen)
                            )
                            Text(estado, fontSize = 14.sp, color = Color.Black, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (estadoEditando.isNotBlank()) {
                            viewModel.actualizarEstado(pedido.id, estadoEditando, idCliente)
                        }
                        pedidoAEditar = null
                    }
                ) {
                    Text("Guardar", color = limeGreen, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pedidoAEditar = null }) {
                    Text("Cancelar", color = Color.Gray)
                }
            }
        )
    }

    // Diálogo para crear un nuevo pedido local
    if (showCrearDialog) {
        CrearPedidoLocalDialog(
            limeGreen = limeGreen,
            onDismiss = { showCrearDialog = false },
            onConfirmar = { restaurante, restauranteId, combo, comboId, precio, cantidad ->
                val subtotal = precio * cantidad
                val iva = subtotal * 0.13
                val total = subtotal + iva
                val fecha = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).format(Date())
                val pedido = PedidoLocal(
                    idCliente = idCliente,
                    restauranteNombre = restaurante,
                    restauranteId = restauranteId,
                    fecha = fecha,
                    estado = "Pendiente",
                    subtotal = subtotal,
                    iva = iva,
                    total = total,
                    sincronizado = false,
                    detalles = listOf(
                        DetallePedidoLocal(
                            comboNombre = combo,
                            comboId = comboId,
                            precio = precio,
                            cantidad = cantidad
                        )
                    )
                )
                viewModel.crearPedido(pedido) {
                    viewModel.cargarPedidos(idCliente)
                }
                showCrearDialog = false
            }
        )
    }

    Scaffold(
        bottomBar = { CletaFooter(activeRole = role, onNavigate = onNavigate) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCrearDialog = true },
                containerColor = limeGreen,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo pedido local", modifier = Modifier.size(26.dp))
            }
        },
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

                Spacer(modifier = Modifier.width(12.dp))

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

            Spacer(modifier = Modifier.height(12.dp))

            // BADGE DE MODO ACTIVO
            Row(
                modifier = Modifier
                    .background(limeGreen.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.Storage,
                    contentDescription = null,
                    tint = limeGreen,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "Modo activo: CletaOffline",
                    fontSize = 12.sp,
                    color = limeGreen,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // BARRA DE BÚSQUEDA
            OutlinedTextField(
                value = textoBusqueda,
                onValueChange = { texto ->
                    textoBusqueda = texto
                    viewModel.buscarPedidos(idCliente, texto)
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar por restaurante o estado...", fontSize = 13.sp) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray)
                },
                trailingIcon = {
                    if (textoBusqueda.isNotEmpty()) {
                        IconButton(onClick = {
                            textoBusqueda = ""
                            viewModel.cargarPedidos(idCliente)
                            focusManager.clearFocus()
                        }) {
                            Icon(Icons.Default.Close, contentDescription = "Limpiar", tint = Color.Gray)
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = limeGreen,
                    unfocusedBorderColor = Color.LightGray,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color(0xFF333333)
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
            )

            Spacer(modifier = Modifier.height(16.dp))

            // LISTA
            when (pedidosState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = limeGreen)
                    }
                }

                is UiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            (pedidosState as UiState.Error).message,
                            color = Color.Gray
                        )
                    }
                }

                is UiState.Success -> {
                    val pedidos = (pedidosState as UiState.Success<List<PedidoLocal>>).data
                    if (pedidos.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Outlined.ShoppingBag,
                                    contentDescription = null,
                                    tint = Color.LightGray,
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    if (textoBusqueda.isBlank()) "Aún no tienes pedidos locales"
                                    else "Sin resultados para \"$textoBusqueda\"",
                                    color = Color.Gray,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    } else {
                        Text(
                            "${pedidos.size} pedido(s) encontrado(s)",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(pedidos) { pedido ->
                                TarjetaPedidoLocal(
                                    pedido = pedido,
                                    limeGreen = limeGreen,
                                    lightGrayBg = lightGrayBg,
                                    onEliminar = { pedidoAEliminar = pedido },
                                    onEditarEstado = {
                                        pedidoAEditar = pedido
                                        estadoEditando = pedido.estado
                                    }
                                )
                            }
                        }
                    }
                }

                else -> {}
            }
        }
    }
}

@Composable
private fun TarjetaPedidoLocal(
    pedido: PedidoLocal,
    limeGreen: Color,
    lightGrayBg: Color,
    onEliminar: () -> Unit,
    onEditarEstado: () -> Unit
) {
    val combosTexto = pedido.detalles.joinToString(", ") {
        "x${it.cantidad} ${it.comboNombre}"
    }.ifBlank { "Sin detalles" }

    val estadoColor = when (pedido.estado) {
        "Entregado" -> limeGreen
        "Cancelado" -> Color.Red
        "En Camino" -> Color(0xFF2196F3)
        "En Preparación" -> Color(0xFFFF9800)
        else -> Color.Gray
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = lightGrayBg),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.ShoppingBag,
                    contentDescription = null,
                    tint = limeGreen,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pedido.restauranteNombre,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = combosTexto,
                        fontSize = 12.sp,
                        color = Color.Gray,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (!pedido.sincronizado) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFFF3CD), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("Local", fontSize = 10.sp, color = Color(0xFF856404))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = Color.LightGray.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = pedido.fecha.substringBefore("T"),
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "₡${pedido.total.toInt()}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = limeGreen
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Badge de estado
                    Box(
                        modifier = Modifier
                            .background(estadoColor.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(pedido.estado, fontSize = 11.sp, color = estadoColor, fontWeight = FontWeight.Medium)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Botón editar estado
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(limeGreen.copy(alpha = 0.22f), RoundedCornerShape(8.dp))
                            .clickable { onEditarEstado() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Editar estado",
                            tint = limeGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Botón eliminar
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(Color.Red.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .clickable { onEliminar() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = Color.Red,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CrearPedidoLocalDialog(
    limeGreen: Color,
    onDismiss: () -> Unit,
    onConfirmar: (restaurante: String, restauranteId: Int, combo: String, comboId: Int, precio: Double, cantidad: Int) -> Unit
) {
    val context = LocalContext.current
    val dao = remember { CatalogoCacheDao(context) }

    val restaurantes = remember { dao.obtenerRestaurantes() }
    var restauranteSeleccionado by remember { mutableStateOf<Restaurante?>(null) }
    var combosDisponibles by remember { mutableStateOf<List<Combo>>(emptyList()) }
    var comboSeleccionado by remember { mutableStateOf<Combo?>(null) }
    var cantidadStr by remember { mutableStateOf("1") }
    var error by remember { mutableStateOf<String?>(null) }

    var expandedRestaurante by remember { mutableStateOf(false) }
    var expandedCombo by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text("Nuevo pedido local", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Color.Black)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                if (restaurantes.isEmpty()) {
                    Text(
                        "No hay catálogo disponible. Conéctate a internet una vez para cargar los restaurantes.",
                        fontSize = 12.sp,
                        color = Color(0xFFE65100),
                        lineHeight = 17.sp
                    )
                } else {
                    Text(
                        "Selecciona restaurante y combo. El precio se completa automáticamente.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        lineHeight = 17.sp
                    )
                }

                // Dropdown restaurante
                ExposedDropdownMenuBox(
                    expanded = expandedRestaurante,
                    onExpandedChange = { if (restaurantes.isNotEmpty()) expandedRestaurante = it }
                ) {
                    OutlinedTextField(
                        value = restauranteSeleccionado?.nombre ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Restaurante") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedRestaurante) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = limeGreen,
                            unfocusedBorderColor = Color.LightGray,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color(0xFF333333)
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = expandedRestaurante,
                        onDismissRequest = { expandedRestaurante = false }
                    ) {
                        restaurantes.forEach { r ->
                            DropdownMenuItem(
                                text = { Text(r.nombre, fontSize = 14.sp) },
                                onClick = {
                                    restauranteSeleccionado = r
                                    combosDisponibles = dao.obtenerCombosPorRestaurante(r.id)
                                    comboSeleccionado = null
                                    expandedRestaurante = false
                                    error = null
                                }
                            )
                        }
                    }
                }

                // Dropdown combo
                ExposedDropdownMenuBox(
                    expanded = expandedCombo,
                    onExpandedChange = { if (combosDisponibles.isNotEmpty()) expandedCombo = it }
                ) {
                    OutlinedTextField(
                        value = comboSeleccionado?.let { "Combo #${it.numeroCombo} - ${it.descripcion}" } ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Combo") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedCombo) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        enabled = combosDisponibles.isNotEmpty(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = limeGreen,
                            unfocusedBorderColor = Color.LightGray,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color(0xFF333333)
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = expandedCombo,
                        onDismissRequest = { expandedCombo = false }
                    ) {
                        combosDisponibles.forEach { c ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text("Combo #${c.numeroCombo} - ${c.descripcion}", fontSize = 14.sp)
                                        Text("₡${c.precio}", fontSize = 12.sp, color = limeGreen)
                                    }
                                },
                                onClick = {
                                    comboSeleccionado = c
                                    expandedCombo = false
                                    error = null
                                }
                            )
                        }
                    }
                }

                // Precio y cantidad
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = comboSeleccionado?.let { "₡${it.precio}" } ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Precio unitario") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = limeGreen,
                            unfocusedBorderColor = Color.LightGray,
                            disabledBorderColor = Color.LightGray,
                            disabledTextColor = Color(0xFF333333)
                        )
                    )
                    OutlinedTextField(
                        value = cantidadStr,
                        onValueChange = { cantidadStr = it; error = null },
                        label = { Text("Cantidad") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = limeGreen,
                            unfocusedBorderColor = Color.LightGray,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color(0xFF333333)
                        )
                    )
                }

                // Preview del total
                comboSeleccionado?.let { combo ->
                    val cantidad = cantidadStr.toIntOrNull() ?: 0
                    if (cantidad > 0) {
                        val subtotal = combo.precio * cantidad
                        val total = subtotal * 1.13
                        Text(
                            "Total estimado: ₡${total.toInt()} (IVA 13% incluido)",
                            fontSize = 12.sp,
                            color = limeGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                error?.let { msg ->
                    Text(msg, color = Color.Red, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cantidad = cantidadStr.toIntOrNull()
                    when {
                        restauranteSeleccionado == null -> error = "Selecciona un restaurante."
                        comboSeleccionado == null -> error = "Selecciona un combo."
                        cantidad == null || cantidad <= 0 -> error = "Ingresa una cantidad válida."
                        else -> onConfirmar(
                            restauranteSeleccionado!!.nombre,
                            restauranteSeleccionado!!.id,
                            "Combo #${comboSeleccionado!!.numeroCombo} - ${comboSeleccionado!!.descripcion}",
                            comboSeleccionado!!.id,
                            comboSeleccionado!!.precio.toDouble(),
                            cantidad
                        )
                    }
                }
            ) {
                Text("Guardar", color = limeGreen, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Color.Gray)
            }
        }
    )
}

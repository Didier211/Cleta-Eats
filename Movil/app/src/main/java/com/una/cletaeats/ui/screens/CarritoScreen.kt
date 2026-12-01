package com.una.cletaeats.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.una.cletaeats.model.DetallePedidoLocal
import com.una.cletaeats.model.PedidoLocal
import com.una.cletaeats.repository.PedidosRepositoryImpl
import com.una.cletaeats.utils.CartItem
import com.una.cletaeats.utils.CartManager
import com.una.cletaeats.utils.UserSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarritoScreen(
    role: String,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val limeGreen = Color(0xFFB5C431)
    val darkGray = Color(0xFF333333)
    val lightGrayBg = Color(0xFFF5F5F5)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val pedidosRepository = remember { PedidosRepositoryImpl(context) }

    // Estados
    var isSubmitting by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    val direccionCliente = UserSession.getUserAddress(context) ?: "Sin dirección registrada"
    val latCliente = UserSession.getUserLatitud(context)?.toString()?.toDoubleOrNull()
    val lonCliente = UserSession.getUserLongitud(context)?.toString()?.toDoubleOrNull()

    // Cálculos matemáticos en vivo
    val subtotal = CartManager.getSubtotal()
    val costoTransporte = CartManager.getCostoTransporte(latCliente, lonCliente)
    val iva = (subtotal * 0.13).toInt()
    val total = subtotal + costoTransporte + iva

    Scaffold(
        bottomBar = { CletaFooter(activeRole = role, onNavigate = onNavigate) },
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 1. TOP BAR
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.background(lightGrayBg, RoundedCornerShape(12.dp)).size(45.dp)
                ) {
                    Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Atrás", tint = darkGray, modifier = Modifier.size(20.dp))
                }

                Spacer(modifier = Modifier.width(16.dp))

                Box(
                    modifier = Modifier.background(lightGrayBg, RoundedCornerShape(12.dp)).size(55.dp, 45.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = "Carrito", tint = limeGreen)
                }
            }

            // 2. DIRECCIÓN
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text("Mi direccion", fontSize = 12.sp, color = Color.Gray)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = limeGreen, modifier = Modifier.size(16.dp))
                    Text(
                        text = direccionCliente,
                        fontSize = 14.sp,
                        color = darkGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (CartManager.items.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                    Text("Tu carrito está vacío", color = Color.Gray)
                }
            } else {
                // 3. LISTA DE PRODUCTOS Y RESUMEN
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(CartManager.items) { cartItem ->
                        CartItemCard(cartItem)
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Tarjeta de Resumen Financiero
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = lightGrayBg),
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(0.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                ResumenFila("Subtotal", "₡$subtotal", limeGreen)
                                Spacer(modifier = Modifier.height(8.dp))
                                ResumenFila("Costo de transporte", "₡$costoTransporte", limeGreen)
                                Spacer(modifier = Modifier.height(8.dp))
                                ResumenFila("IVA 13%", "₡$iva", limeGreen)

                                Spacer(modifier = Modifier.height(12.dp))

                                Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
                                    drawLine(
                                        color = Color.Gray,
                                        start = Offset(0f, 0f),
                                        end = Offset(size.width, 0f),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                ResumenFila("Total", "₡$total", limeGreen, isBold = true)
                            }
                        }
                    }

                    // =======================================================
                    // !!! BOTÓN CONFIRMAR MÁS PEQUEÑO Y CENTRADO !!!
                    // =======================================================
                    // =======================================================
                    // BOTÓN CONFIRMAR — igual en todos los modos
                    // =======================================================
                    item {
                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(140.dp)
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSubmitting) Color.Gray else limeGreen)
                                    .clickable(enabled = !isSubmitting) {
                                        if (isSubmitting) return@clickable

                                        val idCliente = UserSession.getUserId(context)
                                        val idRestaurante = CartManager.items.first().combo.idRestaurante
                                        val fecha = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).format(Date())

                                        val pedidoLocal = PedidoLocal(
                                            idCliente = idCliente,
                                            restauranteNombre = CartManager.currentRestauranteNombre,
                                            restauranteId = idRestaurante,
                                            fecha = fecha,
                                            estado = "Pendiente",
                                            subtotal = subtotal.toDouble(),
                                            iva = iva.toDouble(),
                                            total = total.toDouble(),
                                            sincronizado = false,
                                            detalles = CartManager.items.map { item ->
                                                DetallePedidoLocal(
                                                    comboNombre = "Combo#${item.combo.numeroCombo}",
                                                    comboId = item.combo.id,
                                                    precio = item.combo.precio.toDouble(),
                                                    cantidad = item.cantidad
                                                )
                                            }
                                        )

                                        isSubmitting = true
                                        scope.launch {
                                            try {
                                                val resultado = withContext(Dispatchers.IO) {
                                                    pedidosRepository.crearPedido(pedidoLocal)
                                                }
                                                if (resultado != -1L) {
                                                    showSuccessDialog = true
                                                } else {
                                                    Toast.makeText(context, "Hubo un error al procesar tu pedido.", Toast.LENGTH_LONG).show()
                                                }
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "Error al guardar el pedido.", Toast.LENGTH_LONG).show()
                                            } finally {
                                                isSubmitting = false
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSubmitting) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Save,
                                        contentDescription = "Guardar",
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // =======================================================
        // POP-UP (DIALOG) DE ÉXITO
        // =======================================================
        if (showSuccessDialog) {
            AlertDialog(
                onDismissRequest = { },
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
                        text = "¡Gracias por tu compra!",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        textAlign = TextAlign.Center,
                        color = darkGray
                    )
                },
                text = {
                    Text(
                        text = "Tu pedido ha sido recibido y el restaurante ya comenzó a prepararlo. ¡Pronto estará en camino!",
                        textAlign = TextAlign.Center,
                        color = Color.Gray
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showSuccessDialog = false
                            CartManager.clearCart()
                            onNavigate("home_cliente")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = limeGreen)
                    ) {
                        Text("Volver al inicio", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

@Composable
fun CartItemCard(cartItem: CartItem) {
    val limeGreen = Color(0xFFB5C431)

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = cartItem.combo.urlImagen,
                contentDescription = null,
                modifier = Modifier.size(70.dp).clip(RoundedCornerShape(8.dp)).background(Color.LightGray),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "${cartItem.restauranteNombre}-Combo#${cartItem.combo.numeroCombo}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Eliminar",
                        tint = Color.Gray,
                        modifier = Modifier.clickable { CartManager.removeItem(cartItem.combo.id) }
                    )
                }

                Text(text = "Precio : ₡${cartItem.combo.precio}", fontSize = 12.sp, color = limeGreen, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.background(Color.White, RoundedCornerShape(16.dp)).padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Remove, null, modifier = Modifier.size(16.dp).clickable { CartManager.updateQuantity(cartItem.combo.id, cartItem.cantidad - 1) })
                        Text("${cartItem.cantidad}", modifier = Modifier.padding(horizontal = 12.dp), fontWeight = FontWeight.Bold)
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp).clickable { CartManager.updateQuantity(cartItem.combo.id, cartItem.cantidad + 1) })
                    }

                    Text(
                        text = "₡${cartItem.combo.precio * cartItem.cantidad}",
                        fontWeight = FontWeight.ExtraBold,
                        color = limeGreen
                    )
                }
            }
        }
    }
}

@Composable
fun ResumenFila(texto: String, monto: String, colorMonto: Color, isBold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(texto, fontSize = if (isBold) 16.sp else 14.sp, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal)
        Text(monto, fontSize = if (isBold) 16.sp else 14.sp, fontWeight = FontWeight.ExtraBold, color = colorMonto)
    }
}
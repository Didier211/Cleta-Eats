package com.una.cletaeats.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.una.cletaeats.ViewModel.MisPedidosViewModel
import com.una.cletaeats.utils.NavRoutes

@Composable
fun FacturaPedidoScreen(
    viewModel: MisPedidosViewModel,
    role: String,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val limeGreen = Color(0xFFB5C431)
    val lightGrayBg = Color(0xFFF5F5F5)
    val darkGray = Color(0xFF333333)

    val pedido = viewModel.pedidoSeleccionado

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
                    Text("Factura del Pedido", color = limeGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // RECIBO IMPRESO TIPO TICKET
            if (pedido != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = lightGrayBg),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        // ENCABEZADO TIPO TICKET
                        Text(
                            text = "--- TICKET DE COMPRA ---",
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = darkGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "PEDIDO #${pedido.id}",
                            fontSize = 16.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.Black
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        val fechaCorta = pedido.fechaHoraRealizacion.substringBefore("T")
                        val horaPedido = pedido.fechaHoraRealizacion.substringAfter("T").take(5)

                        Text(text = "FECHA: $fechaCorta", fontSize = 13.sp, fontFamily = FontFamily.Monospace, color = darkGray)
                        Text(text = "HORA PEDIDO: $horaPedido", fontSize = 13.sp, fontFamily = FontFamily.Monospace, color = darkGray)

                        if (pedido.fechaHoraEntrega != null) {
                            val horaEntrega = pedido.fechaHoraEntrega.substringAfter("T").take(5)
                            Text(text = "HORA ENTREGA: $horaEntrega", fontSize = 13.sp, fontFamily = FontFamily.Monospace, color = darkGray)
                        }

                        Row(modifier = Modifier.padding(top = 4.dp)) {
                            Text(text = "ESTADO: ", fontSize = 13.sp, fontFamily = FontFamily.Monospace, color = darkGray)
                            Text(
                                text = pedido.estado.uppercase(),
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (pedido.estado.equals("Entregado", true)) limeGreen else Color.Gray
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        SeparadorTicket()
                        Spacer(modifier = Modifier.height(16.dp))

                        Text(text = "ARTÍCULOS", fontSize = 14.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold, color = Color.Black)
                        Spacer(modifier = Modifier.height(12.dp))

                        // LISTA DE DETALLES DEL PEDIDO
                        pedido.detallePedidos.forEach { detalle ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = "${detalle.cantidad}x COMBO #${detalle.combo.numeroCombo}",
                                    fontSize = 13.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = darkGray,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "₡${detalle.montoLinea.toInt()}",
                                    fontSize = 13.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.Black,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = "${pedido.restaurante.nombre.uppercase()} - ${detalle.combo.descripcion}",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        SeparadorTicket()
                        Spacer(modifier = Modifier.height(16.dp))

                        // TOTALES
                        ResumenFacturaFila("SUBTOTAL", "₡${pedido.subTotal.toInt()}")
                        ResumenFacturaFila("TRANSPORTE", "₡${pedido.costoTransporte.toInt()}")
                        ResumenFacturaFila("IVA (13%)", "₡${pedido.iva.toInt()}")

                        Spacer(modifier = Modifier.height(8.dp))

                        ResumenFacturaFila("TOTAL", "₡${pedido.montoTotal.toInt()}", isBold = true)

                        Spacer(modifier = Modifier.height(32.dp))

                        // FOOTER DE LA FACTURA (REPARTIDOR Y QUEJA)
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val nombreRepartidor = pedido.repartidor?.nombre ?: "Sin asignar"
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Entregado por:", fontSize = 11.sp, color = Color.Gray)
                                    Text(
                                        text = nombreRepartidor,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = darkGray
                                    )
                                }

                                // BOTÓN DE QUEJA CON ÍCONO NATIVO
                                IconButton(
                                    onClick = {

                                        pedido.repartidor?.let { repartidor ->

                                            onNavigate(

                                                NavRoutes.Queja.createRoute(

                                                    idPedido = pedido.id,

                                                    idCliente = pedido.idCliente,

                                                    idRepartidor = repartidor.id

                                                )

                                            )

                                        }

                                    },
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFE53935))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ReportProblem,
                                        contentDescription = "Reportar problema o queja",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "¡GRACIAS POR SU COMPRA!",
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SeparadorTicket() {
    Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
        drawLine(
            color = Color.LightGray,
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
        )
    }
}

@Composable
fun ResumenFacturaFila(label: String, monto: String, isBold: Boolean = false) {
    val darkGray = Color(0xFF333333)
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = if (isBold) 15.sp else 13.sp,
            fontFamily = FontFamily.Monospace,
            color = darkGray,
            fontWeight = if (isBold) FontWeight.ExtraBold else FontWeight.Normal
        )
        Text(
            text = monto,
            fontSize = if (isBold) 15.sp else 13.sp,
            fontFamily = FontFamily.Monospace,
            color = if (isBold) Color(0xFFB5C431) else darkGray,
            fontWeight = if (isBold) FontWeight.ExtraBold else FontWeight.Medium
        )
    }
}

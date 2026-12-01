package com.una.cletaeats.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.una.cletaeats.ViewModel.MisEntregasViewModel

@Composable
fun DetalleEntregaScreen(
    viewModel: MisEntregasViewModel,
    role: String,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val limeGreen = Color(0xFFB5C431)
    val lightGrayBg = Color(0xFFF5F5F5)
    val darkGray = Color(0xFF333333)

    val entrega = viewModel.entregaSeleccionada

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
                    Text("Detalle de Entrega", color = limeGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (entrega != null) {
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
                        // ENCABEZADO
                        Text(
                            text = "--- REPORTE DE ENTREGA ---",
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = darkGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "PEDIDO #${entrega.id}", 
                            fontSize = 16.sp, 
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold, 
                            color = Color.Black
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        val fechaCorta = entrega.fechaHoraRealizacion.substringBefore("T")
                        val horaPedido = entrega.fechaHoraRealizacion.substringAfter("T").take(5)
                        
                        Text(text = "FECHA: $fechaCorta", fontSize = 13.sp, fontFamily = FontFamily.Monospace, color = darkGray)
                        Text(text = "HORA PEDIDO: $horaPedido", fontSize = 13.sp, fontFamily = FontFamily.Monospace, color = darkGray)
                        
                        if (entrega.fechaHoraEntrega != null) {
                            val horaEntrega = entrega.fechaHoraEntrega.substringAfter("T").take(5)
                            Text(text = "HORA ENTREGA: $horaEntrega", fontSize = 13.sp, fontFamily = FontFamily.Monospace, color = darkGray)
                        }

                        Row(modifier = Modifier.padding(top = 4.dp)) {
                            Text(text = "ESTADO: ", fontSize = 13.sp, fontFamily = FontFamily.Monospace, color = darkGray)
                            Text(
                                text = entrega.estado.uppercase(), 
                                fontSize = 13.sp, 
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (entrega.estado.equals("Entregado", true)) limeGreen else Color.Gray
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        SeparadorDetalle()
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // INFORMACIÓN DEL CLIENTE Y RESTAURANTE
                        Text(text = "DATOS DE RUTA", fontSize = 14.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold, color = Color.Black)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(text = "RECOGER EN:", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.Gray)
                        Text(text = entrega.restaurante.nombre.uppercase(), fontSize = 13.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = darkGray)
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(text = "ENTREGAR A:", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.Gray)
                        Text(text = entrega.cliente.nombre.uppercase(), fontSize = 13.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = darkGray)
                        Text(text = "Tel: ${entrega.cliente.numeroCelular}", fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = darkGray)
                        Text(text = "Dir: ${entrega.cliente.direccionExacta ?: "N/A"}", fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = darkGray)

                        Spacer(modifier = Modifier.height(16.dp))
                        SeparadorDetalle()
                        Spacer(modifier = Modifier.height(16.dp))

                        // ARTÍCULOS
                        Text(text = "ARTÍCULOS A ENTREGAR", fontSize = 14.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold, color = Color.Black)
                        Spacer(modifier = Modifier.height(12.dp))

                        entrega.detallePedidos.forEach { detalle ->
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
                                text = detalle.combo.descripcion,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        SeparadorDetalle()
                        Spacer(modifier = Modifier.height(16.dp))

                        // TOTAL
                        ResumenDetalleFila("MONTO TOTAL", "₡${entrega.montoTotal.toInt()}", isBold = true)

                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SeparadorDetalle() {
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
fun ResumenDetalleFila(label: String, monto: String, isBold: Boolean = false) {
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
package com.una.cletaeats.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.una.cletaeats.ViewModel.QuejaViewModel
import com.una.cletaeats.ViewModel.UiState
import com.una.cletaeats.model.QuejaRequest

@Composable
fun QuejaScreen(
    idPedido: Int,
    idCliente: Int,
    idRepartidor: Int,
    role: String,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
    viewModel: QuejaViewModel
) {
    val limeGreen = Color(0xFFB5C431)
    val red = Color(0xFFE53935)
    val darkGray = Color(0xFF333333)
    val lightGray = Color(0xFFF5F5F5)

    var amabilidad by remember { mutableStateOf(0) }
    var tiempo by remember { mutableStateOf(0) }
    var presentacion by remember { mutableStateOf(0) }
    var descripcion by remember { mutableStateOf("") }

    val state by viewModel.quejaState.collectAsState()
    val isLoading = state is UiState.Loading
    val formularioValido = amabilidad > 0 && tiempo > 0 && presentacion > 0 && descripcion.isNotBlank()

    LaunchedEffect(state) {
        if (state is UiState.Success) {
            onBack()
            viewModel.resetState()
        }
    }

    Scaffold(
        bottomBar = {
            CletaFooter(activeRole = role, onNavigate = onNavigate)
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(45.dp)
                        .background(lightGray, RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.Default.ArrowBackIosNew, contentDescription = null, tint = darkGray)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "Registrar Queja",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = limeGreen
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = lightGray),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {

                    Text(
                        "Pedido #$idPedido",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = darkGray
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    StarRating("Amabilidad", amabilidad) { amabilidad = it }
                    Spacer(modifier = Modifier.height(20.dp))

                    StarRating("Tiempo de respuesta", tiempo) { tiempo = it }
                    Spacer(modifier = Modifier.height(20.dp))

                    StarRating("Presentación", presentacion) { presentacion = it }

                    Spacer(modifier = Modifier.height(24.dp))

                    OutlinedTextField(
                        value = descripcion,
                        onValueChange = { if (it.length <= 300) descripcion = it },
                        label = { Text("Descripción") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = limeGreen,
                            unfocusedBorderColor = Color(0xFFE0E0E0),
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            cursorColor = Color.Black,
                            focusedLabelColor = darkGray,
                            unfocusedLabelColor = Color.Gray
                        )
                    )

                    Text(
                        text = "${descripcion.length}/300",
                        fontSize = 11.sp,
                        color = if (descripcion.length > 280) red else Color.LightGray,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        textAlign = TextAlign.End
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    // Botón Enviar
                    var botonPressed by remember { mutableStateOf(false) }
                    val scaleBoton by animateFloatAsState(
                        targetValue = if (botonPressed) 0.88f else 1f,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium)
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .scale(scaleBoton)
                                .clip(CircleShape)
                                .background(if (formularioValido) red else Color(0xFFBDBDBD))
                                .clickable(enabled = formularioValido && !isLoading) {
                                    botonPressed = true
                                    viewModel.registrarQueja(
                                        QuejaRequest(
                                            idPedido = idPedido,
                                            idCliente = idCliente,
                                            idRepartidor = idRepartidor,
                                            amabilidad = amabilidad,
                                            tiempoRespuesta = tiempo,
                                            presentacion = presentacion,
                                            descripcion = descripcion
                                        )
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(26.dp))
                            } else {
                                Icon(Icons.Default.Send, contentDescription = "Enviar", tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                        }

                        AnimatedVisibility(visible = !formularioValido) {
                            Text(
                                "Completa todos los campos para continuar",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================== NUEVO COMPONENTE DE ESTRELLAS ====================

@Composable
fun StarRating(
    titulo: String,
    valor: Int,
    onSelect: (Int) -> Unit
) {
    Column {
        Text(
            text = titulo,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = Color(0xFF333333)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..5).forEach { star ->
                val isSelected = star <= valor

                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.25f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                )

                val color by animateColorAsState(
                    targetValue = if (isSelected) colorCalificacionQueja(star) else Color(0xFFE0E0E0),
                    animationSpec = tween(200)
                )

                Icon(
                    imageVector = if (isSelected) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier
                        .size(48.dp)
                        .scale(scale)
                        .clickable { onSelect(star) }
                )
            }
        }
    }
}

// ==================== COLOR SEGÚN CALIFICACIÓN ====================

fun colorCalificacionQueja(valor: Int): Color = when (valor) {
     1,2,3,4,5 -> Color(0xFFFFA726)  // Naranja/Amarillo
    else -> Color.Gray
}

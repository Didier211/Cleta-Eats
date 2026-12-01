package com.una.cletaeats.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.una.cletaeats.utils.CatalogoSincronizador
import com.una.cletaeats.utils.StorageMode
import com.una.cletaeats.utils.UserSession

@Composable
fun SelectorModoScreen(
    onContinue: () -> Unit
) {
    val limeGreen = Color(0xFFB5C431)
    val oliveGreen = Color(0xFF4A4B38)
    val lightGrayBg = Color(0xFFF5F5F5)
    val context = LocalContext.current

    val modoActual = UserSession.getStorageMode(context)
    var modoSeleccionado by remember { mutableStateOf(modoActual) }
    val userName = UserSession.getUserName(context) ?: "Usuario"

    // Al llegar aquí el login ya confirmó internet — cachear catálogo en background
    LaunchedEffect(Unit) {
        CatalogoSincronizador.sincronizarCatalogo(context)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Hola, $userName",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = oliveGreen
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "¿Con qué modo deseas trabajar hoy?",
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            TarjetaModo(
                modo = StorageMode.REMOTE,
                icono = Icons.Outlined.Wifi,
                seleccionado = modoSeleccionado == StorageMode.REMOTE,
                limeGreen = limeGreen,
                lightGrayBg = lightGrayBg,
                oliveGreen = oliveGreen,
                onClick = { modoSeleccionado = StorageMode.REMOTE }
            )

            Spacer(modifier = Modifier.height(16.dp))

            TarjetaModo(
                modo = StorageMode.LOCAL,
                icono = Icons.Outlined.Storage,
                seleccionado = modoSeleccionado == StorageMode.LOCAL,
                limeGreen = limeGreen,
                lightGrayBg = lightGrayBg,
                oliveGreen = oliveGreen,
                onClick = { modoSeleccionado = StorageMode.LOCAL }
            )

            Spacer(modifier = Modifier.height(16.dp))

            TarjetaModo(
                modo = StorageMode.CLOUD,
                icono = Icons.Outlined.Cloud,
                seleccionado = modoSeleccionado == StorageMode.CLOUD,
                limeGreen = limeGreen,
                lightGrayBg = lightGrayBg,
                oliveGreen = oliveGreen,
                onClick = { modoSeleccionado = StorageMode.CLOUD }
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    UserSession.saveStorageMode(context, modoSeleccionado)
                    onContinue()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = limeGreen),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "Continuar con ${modoSeleccionado.label}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }

        // Decoración inferior
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(6.dp)
                .background(limeGreen)
        )
    }
}

@Composable
private fun TarjetaModo(
    modo: StorageMode,
    icono: ImageVector,
    seleccionado: Boolean,
    limeGreen: Color,
    lightGrayBg: Color,
    oliveGreen: Color,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (seleccionado) limeGreen.copy(alpha = 0.12f) else lightGrayBg,
        animationSpec = tween(200),
        label = "bgColor"
    )
    val borderColor by animateColorAsState(
        targetValue = if (seleccionado) limeGreen else Color.Transparent,
        animationSpec = tween(200),
        label = "borderColor"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor, RoundedCornerShape(14.dp))
            .border(
                width = if (seleccionado) 2.dp else 0.dp,
                color = borderColor,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = if (seleccionado) limeGreen else Color.White,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icono,
                contentDescription = modo.label,
                tint = if (seleccionado) Color.White else Color.Gray,
                modifier = Modifier.size(26.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = modo.label,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = if (seleccionado) oliveGreen else Color.DarkGray
            )
            Text(
                text = modo.descripcion,
                fontSize = 12.sp,
                color = Color.Gray,
                lineHeight = 16.sp
            )
        }

        if (seleccionado) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(limeGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("✓", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

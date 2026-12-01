package com.una.cletaeats.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape // Importante para la forma circular
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.una.cletaeats.R
import com.una.cletaeats.ViewModel.AuthViewModel
import com.una.cletaeats.ViewModel.UiState
import com.una.cletaeats.ui.components.CletaTextField
import com.una.cletaeats.utils.ConectividadHelper
import com.una.cletaeats.utils.ValidationHelper

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: (String) -> Unit,
    onNavigateToRegister: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val loginState by viewModel.loginState.collectAsState()
    val context = LocalContext.current

    val limeGreen = Color(0xFFB5C431)
    val oliveGreen = Color(0xFF4A4B38)

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // 1. Logo mucho más grande
            Image(
                painter = painterResource(id = R.drawable.logo_cleta), // Asegúrate de tener logo_cleta.png en res/drawable
                contentDescription = "Logo CletaEats",
                modifier = Modifier
                    .size(150.dp) // <-- Aumentado de 80.dp a 150.dp
                    .padding(bottom = 24.dp) // <-- Padding ajustado
            )

            Text(
                text = "CLETA\nEATS",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 40.sp,
                color = oliveGreen,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Tu delivery de confianza",
                color = limeGreen,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(40.dp))

            CletaTextField(
                label = "EMAIL",
                value = email,
                placeholder = "Jiara Martins",
                onValueChange = { email = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            CletaTextField(
                label = "CONTRASEÑA",
                value = password,
                placeholder = "******",
                isPassword = true,
                onValueChange = { password = it }
            )

            Spacer(modifier = Modifier.height(30.dp))

            // 2. Botones de imagen circulares y centrados, sin texto
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center, // Centrar los botones en la fila
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Botón de Login Circular
                Button(
                    onClick = {
                        if (!ConectividadHelper.hayInternet(context)) {
                            viewModel.setLoginError("Lo sentimos, por motivos de seguridad no es posible iniciar sesión sin conexión a internet.")
                        } else if (ValidationHelper.isEmailValid(email)) {
                            viewModel.login(email, password)
                        } else {
                            viewModel.login(email, password)
                        }
                    },
                    modifier = Modifier.size(65.dp), // Tamaño circular del botón
                    colors = ButtonDefaults.buttonColors(containerColor = limeGreen),
                    shape = CircleShape // Forma completamente circular
                ) {
                    if (loginState is UiState.Loading) {
                        CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
                    } else {
                        // Solo el icono, más grande
                        Icon(
                            imageVector = Icons.Filled.ArrowForward,
                            contentDescription = "Icono entrar",
                            tint = Color.Black,
                            modifier = Modifier.size(32.dp) // Icono más grande y centrado
                        )
                    }
                }

                Spacer(modifier = Modifier.width(24.dp)) // Espacio entre los dos botones

                // Botón de Crear Cuenta Circular
                Button(
                    onClick = onNavigateToRegister,
                    modifier = Modifier.size(65.dp), // Tamaño circular del botón
                    colors = ButtonDefaults.buttonColors(containerColor = limeGreen),
                    shape = CircleShape // Forma completamente circular
                ) {
                    // Solo el icono, más grande
                    Icon(
                        imageVector = Icons.Filled.PersonAdd,
                        contentDescription = "Icono registro",
                        tint = Color.Black,
                        modifier = Modifier.size(32.dp) // Icono más grande y centrado
                    )
                }
            }

            // Espacio entre botones y mensaje de error
            Spacer(modifier = Modifier.height(16.dp))

            if (loginState is UiState.Error) {
                Text(
                    text = (loginState as UiState.Error).message,
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(80.dp)
                .background(
                    color = limeGreen,
                    shape = GenericShape { size, _ ->
                        moveTo(size.width * 0.15f, 0f)
                        lineTo(size.width * 0.85f, 0f)
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                )
        )
    }

    LaunchedEffect(loginState) {
        if (loginState is UiState.Success) {
            val user = (loginState as UiState.Success).data.usuario
            user?.let { onLoginSuccess(it.rol) }
        }
    }
}
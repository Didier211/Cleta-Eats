package com.una.cletaeats.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ShoppingBag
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
import com.una.cletaeats.R
import com.una.cletaeats.ViewModel.AuthViewModel
import com.una.cletaeats.ViewModel.UiState
import com.una.cletaeats.model.ClienteRequest
import com.una.cletaeats.model.RepartidorRequest
import com.una.cletaeats.ui.components.CletaTextField
import com.una.cletaeats.ui.components.RoleOption
import com.una.cletaeats.utils.ValidationHelper

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var identificacion by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("cliente") }

    var localError by remember { mutableStateOf<String?>(null) }

    val registerState by viewModel.registerState.collectAsState()

    val limeGreen = Color(0xFFB5C431)
    val oliveGreen = Color(0xFF4A4B38)

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 40.dp, end = 40.dp, top = 16.dp, bottom = 0.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Image(
                painter = painterResource(id = R.drawable.logo_cleta),
                contentDescription = "Logo CletaEats",
                modifier = Modifier.size(130.dp)
            )

            Text(
                text = "CREA TU CUENTA",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(12.dp))

            CletaTextField("NOMBRE", nombre, "Jiara Martins") { nombre = it }
            CletaTextField("IDENTIFICACIÓN", identificacion, "1-1111-1111") { identificacion = it }
            CletaTextField("EMAIL", email, "ejemplo@correo.com") { email = it }
            CletaTextField("NÚMERO TELEFÓNICO", telefono, "8888-8888") { telefono = it }
            CletaTextField("CONTRASEÑA", contrasena, "******", isPassword = true) { contrasena = it }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "¿CÓMO QUIERES REGISTRARTE?",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                RoleOption(
                    title = "CLIENTE",
                    icon = Icons.Default.ShoppingBag,
                    isSelected = selectedRole == "cliente",
                    activeColor = limeGreen,
                    onClick = { selectedRole = "cliente" }
                )

                RoleOption(
                    title = "REPARTIDOR",
                    icon = Icons.Default.DirectionsBike,
                    isSelected = selectedRole == "repartidor",
                    activeColor = limeGreen,
                    onClick = { selectedRole = "repartidor" }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    localError = when {
                        nombre.isBlank() -> "El nombre es obligatorio"
                        !ValidationHelper.isCedulaValid(identificacion) -> "Cédula inválida"
                        !ValidationHelper.isEmailValid(email) -> "Email inválido"
                        !ValidationHelper.isPhoneValid(telefono) -> "Teléfono inválido"
                        !ValidationHelper.isPasswordValid(contrasena) -> "La contraseña debe tener al menos 6 caracteres"
                        else -> null
                    }

                    if (localError == null) {
                        if (selectedRole == "cliente") {
                            // Al no enviar latitud ni longitud, tomarán el valor nulo por defecto
                            viewModel.registerCliente(ClienteRequest(identificacion, nombre, email, contrasena, telefono, null))
                        } else {
                            viewModel.registerRepartidor(RepartidorRequest(identificacion, nombre, email, contrasena, telefono, null))
                        }
                    }
                },
                modifier = Modifier.size(65.dp),
                colors = ButtonDefaults.buttonColors(containerColor = limeGreen),
                shape = CircleShape,
                contentPadding = PaddingValues(0.dp)
            ) {
                if (registerState is UiState.Loading) {
                    CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
                } else {
                    Icon(
                        imageVector = Icons.Filled.PersonAdd,
                        contentDescription = "Registrar",
                        tint = Color.Black,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            val displayError = localError ?: (if (registerState is UiState.Error) (registerState as UiState.Error).message else null)

            if (displayError != null) {
                Text(
                    text = displayError,
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp),
                    textAlign = TextAlign.Center
                )
            }

            TextButton(
                onClick = onNavigateToLogin,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text("¿Ya tienes cuenta? Inicia sesión", color = Color.Gray, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(70.dp))
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(60.dp)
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

    LaunchedEffect(registerState) {
        if (registerState is UiState.Success) {
            onRegisterSuccess()
            viewModel.resetStates()
        }
    }
}
package com.una.cletaeats.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.una.cletaeats.model.Combo
import com.una.cletaeats.network.RetrofitClient
import com.una.cletaeats.utils.CartManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestauranteCombosScreen(
    restauranteId: Int,
    restauranteNombre: String,
    role: String,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val limeGreen = Color(0xFFB5C431)
    val darkGray = Color(0xFF333333)

    var combos by remember { mutableStateOf<List<Combo>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) } // <-- ESTADO DEL MENSAJE DE ERROR
    val scope = rememberCoroutineScope()

    LaunchedEffect(restauranteId) {
        try {
            val response = RetrofitClient.instance.getCombosByRestaurante(restauranteId)
            if (response.isSuccessful) {
                combos = (response.body() ?: emptyList()).sortedBy { it.numeroCombo }
            }
        } catch (e: Exception) {
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        bottomBar = { CletaFooter(activeRole = role, onNavigate = onNavigate) },
        containerColor = Color.White
    ) { paddingValues ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = paddingValues.calculateBottomPadding() + 16.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize().statusBarsPadding()
        ) {
            // 1. HEADER
            item(span = { GridItemSpan(2) }) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.background(Color(0xFFF5F5F5), RoundedCornerShape(12.dp)).size(45.dp)
                    ) {
                        Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Atrás", tint = darkGray, modifier = Modifier.size(20.dp))
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp)
                            .height(45.dp)
                            .background(Color(0xFFF5F5F5), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = restauranteNombre,
                            color = limeGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    // --- CARRITO CON BURBUJA (BADGE) ---
                    IconButton(
                        onClick = { onNavigate("carrito") },
                        modifier = Modifier.background(Color(0xFFF5F5F5), RoundedCornerShape(12.dp)).size(45.dp)
                    ) {
                        val cartCount = CartManager.getTotalItemsCount()
                        BadgedBox(
                            badge = {
                                if (cartCount > 0) {
                                    Badge(containerColor = Color.Red, contentColor = Color.White) {
                                        Text("$cartCount")
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Carrito", tint = limeGreen)
                        }
                    }
                }
            }

            // --- MENSAJE DE ERROR INTEGRADO ---
            if (errorMessage != null) {
                item(span = { GridItemSpan(2) }) {
                    Text(
                        text = errorMessage!!,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFE53935), RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    )
                }
            }

            // 2. LISTA DE COMBOS
            if (isLoading) {
                item(span = { GridItemSpan(2) }) {
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = limeGreen)
                    }
                }
            } else if (combos.isEmpty()) {
                item(span = { GridItemSpan(2) }) {
                    Text(
                        text = "Este restaurante aún no tiene combos disponibles.",
                        color = Color.Gray,
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                items(combos) { combo ->
                    ComboCard(combo = combo, onAddToCart = {
                        val sePudoAgregar = CartManager.addItem(combo)

                        if (!sePudoAgregar) {
                            errorMessage = "No puedes mezclar restaurantes. ¡Vacía tu carrito primero!"
                            // Ocultamos el mensaje después de 3 segundos
                            scope.launch {
                                delay(3000)
                                errorMessage = null
                            }
                        } else {
                            // Si se agrega, limpiamos cualquier error previo
                            errorMessage = null
                        }
                    })
                }
            }
        }
    }
}

@Composable
fun ComboCard(combo: Combo, onAddToCart: () -> Unit) {
    val limeGreen = Color(0xFFB5C431)

    Column(modifier = Modifier.fillMaxWidth()) {
        AsyncImage(
            model = combo.urlImagen,
            contentDescription = combo.descripcion,
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFE0E0E0)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "Combo #${combo.numeroCombo}", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.Black)

        Text(
            text = combo.descripcion,
            fontSize = 12.sp,
            color = Color.DarkGray,
            maxLines = 3,
            lineHeight = 14.sp,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.height(42.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "₡${combo.precio}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = limeGreen)

            Icon(
                imageVector = Icons.Default.AddCircle,
                contentDescription = "Agregar al carrito",
                tint = limeGreen,
                modifier = Modifier.size(28.dp).clickable { onAddToCart() }
            )
        }
    }
}
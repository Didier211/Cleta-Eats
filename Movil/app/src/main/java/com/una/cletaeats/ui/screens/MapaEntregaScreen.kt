package com.una.cletaeats.ui.screens

import android.preference.PreferenceManager
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.net.HttpURLConnection
import java.net.URL

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapaEntregaScreen(
    latRestaurante: Double,
    lonRestaurante: Double,
    latCliente: Double,
    lonCliente: Double,
    onBack: () -> Unit
) {
    val limeGreen = Color(0xFFB5C431)
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope() // Para descargar la ruta en 2do plano

    // Configuración necesaria para OpenStreetMap (obligatorio)
    Configuration.getInstance().load(context, PreferenceManager.getDefaultSharedPreferences(context))
    Configuration.getInstance().userAgentValue = context.packageName

    // Recordar el mapa para que no se recargue constantemente
    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)

            // Puntos Geográficos
            val restaurantePoint = GeoPoint(latRestaurante, lonRestaurante)
            val clientePoint = GeoPoint(latCliente, lonCliente)

            // Marcador A: Restaurante
            val markerRes = Marker(this)
            markerRes.position = restaurantePoint
            markerRes.title = "Restaurante"
            markerRes.icon = androidx.core.content.ContextCompat.getDrawable(context, com.una.cletaeats.R.drawable.ic_restaurante_pin)
            markerRes.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            overlays.add(markerRes)

            // Marcador B: Cliente
            val markerCli = Marker(this)
            markerCli.position = clientePoint
            markerCli.title = "Cliente"
            markerCli.icon = androidx.core.content.ContextCompat.getDrawable(context, com.una.cletaeats.R.drawable.ic_cliente_pin)
            markerCli.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            overlays.add(markerCli)

            // Descargar y trazar la ruta
            coroutineScope.launch(Dispatchers.IO) {
                try {
                    // API pública de OSRM (Calcula rutas gratis por las calles)
                    val urlString = "https://router.project-osrm.org/route/v1/driving/$lonRestaurante,$latRestaurante;$lonCliente,$latCliente?overview=full&geometries=geojson"
                    val connection = URL(urlString).openConnection() as HttpURLConnection
                    connection.requestMethod = "GET"
                    connection.setRequestProperty("User-Agent", "CletaEatsApp") // OSRM pide que nos identifiquemos
                    connection.connect()

                    if (connection.responseCode == 200) {
                        val response = connection.inputStream.bufferedReader().use { it.readText() }
                        val jsonObject = JSONObject(response)
                        val routes = jsonObject.getJSONArray("routes")

                        if (routes.length() > 0) {
                            val route = routes.getJSONObject(0)
                            val geometry = route.getJSONObject("geometry")
                            val coordinates = geometry.getJSONArray("coordinates")

                            val geoPoints = ArrayList<GeoPoint>()
                            for (i in 0 until coordinates.length()) {
                                val coord = coordinates.getJSONArray(i)
                                // En GeoJSON el formato es [Longitud, Latitud]
                                val lon = coord.getDouble(0)
                                val lat = coord.getDouble(1)
                                geoPoints.add(GeoPoint(lat, lon))
                            }

                            // Cambiamos al hilo principal para dibujar en el mapa
                            withContext(Dispatchers.Main) {
                                val line = Polyline()
                                line.setPoints(geoPoints)
                                line.color = android.graphics.Color.parseColor("#1976D2") // Color Azul ruta
                                line.width = 12f

                                // Agregamos la línea al principio para que quede debajo de los pines
                                overlays.add(0, line)
                                invalidate() // Refrescar mapa

                                // Ajustar la cámara para que se vea toda la ruta con un margen
                                val boundingBox = BoundingBox.fromGeoPoints(geoPoints)
                                post {
                                    zoomToBoundingBox(boundingBox, true, 100) // 100px de margen
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    // Manejar el ciclo de vida del mapa
    DisposableEffect(Unit) {
        onDispose {
            mapView.onDetach()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ruta de Entrega", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = limeGreen)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            AndroidView(
                factory = { mapView },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
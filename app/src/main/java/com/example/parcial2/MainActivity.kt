package com.example.parcial2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlin.math.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MapDrawingScreen()
                }
            }
        }
    }
}

@Composable
fun MapDrawingScreen() {
    val initialPosition = LatLng(4.645907896773679, -74.07752831680602)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(initialPosition, 15f)
    }

    val puntos = remember { mutableStateListOf<LatLng>() }
    var distanciaTotal by remember { mutableStateOf(0.0) }
    var showAlert by remember { mutableStateOf(false) }

    fun calcularDistancia(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val radioTierra = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return radioTierra * c
    }

    fun borrarPuntos() {
        puntos.clear()
        distanciaTotal = 0.0
    }

    fun agregarPunto(latLng: LatLng) {
        if (puntos.size >= 8) {
            showAlert = true
            return
        }

        if (puntos.isNotEmpty()) {
            val ultimoPunto = puntos.last()
            val distancia = calcularDistancia(
                ultimoPunto.latitude,
                ultimoPunto.longitude,
                latLng.latitude,
                latLng.longitude
            )
            distanciaTotal += distancia
        }

        puntos.add(latLng)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            uiSettings = MapUiSettings(
                zoomControlsEnabled = true,
                zoomGesturesEnabled = true,
                rotationGesturesEnabled = true,
                tiltGesturesEnabled = true
            ),
            onMapLongClick = { latLng ->
                agregarPunto(latLng)
            }
        ) {
            puntos.forEach { punto ->
                Circle(
                    center = punto,
                    radius = 30.0,
                    fillColor = Color.Red,
                    strokeColor = Color.Red,
                    strokeWidth = 2f
                )
            }

            if (puntos.size > 1) {
                Polyline(
                    points = puntos.toList(),
                    color = Color.Red,
                    width = 16f
                )
            }

        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.95f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Distancia total: %.2f mts".format(distanciaTotal),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Coordenadas: ${puntos.size}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { borrarPuntos() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Borrar")
                    }
                }
            }
        }
    }

    if (showAlert) {
        AlertDialog(
            onDismissRequest = { showAlert = false },
            title = { Text("Limite alcanzado") },
            text = { Text("Excediste el limite de coordenadas permitidas (maximo 8 puntos)") },
            confirmButton = {
                TextButton(onClick = { showAlert = false }) {
                    Text("Aceptar")
                }
            }
        )
    }
}
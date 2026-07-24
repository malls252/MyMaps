package com.example.mymaps

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mymaps.network.DirectionsService
import com.example.mymaps.ui.theme.MyMapsTheme
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.maps.android.PolyUtil
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import android.util.Log

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyMapsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MapScreen()
                }
            }
        }
    }
}

@Composable
fun MapScreen() {
    val apiKey = "AIzaSyAs3c-XcBkMFPHtxYU9YxLeadxkHDBKbtI"
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    
    var originText by remember { mutableStateOf("-7.9731565,112.609915") }
    var destinationText by remember { mutableStateOf("-7.9826092,112.6282364") }
    
    var routePoints by remember { mutableStateOf<List<LatLng>>(emptyList()) }
    var distance by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    
    val transportModes = listOf("Car", "Motorcycle")
    var selectedMode by remember { mutableStateOf(transportModes[0]) }
    
    val originLatLng = remember(originText) { parseLatLng(originText) }
    val destLatLng = remember(destinationText) { parseLatLng(destinationText) }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(-7.977, 112.619), 14f)
    }

    val retrofit = remember {
        Retrofit.Builder()
            .baseUrl("https://maps.googleapis.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    val service = remember { retrofit.create(DirectionsService::class.java) }

    fun fetchRoute() {
        if (originText.isEmpty() || destinationText.isEmpty()) {
            Toast.makeText(context, "Input tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }
        
        isLoading = true
        scope.launch {
            try {
                // Mode 'motorcycle' hanya tersedia di region tertentu. Gunakan 'driving' jika gagal.
                val mode = if (selectedMode == "Motorcycle") "driving" else "driving" 
                // Catatan: Jika ingin mencoba mode khusus motor, ganti ke "motorcycle", 
                // tapi API Google seringkali mengembalikan error jika region tidak mendukung.
                
                val response = service.getDirections(originText, destinationText, mode, apiKey)
                Log.d("MapsAPI", "Status: ${response.status}")
                
                if (response.status == "OK" && response.routes.isNotEmpty()) {
                    val route = response.routes[0]
                    val points = PolyUtil.decode(route.overview_polyline.points)
                    routePoints = points
                    
                    val leg = route.legs[0]
                    distance = leg.distance.text
                    duration = leg.duration.text
                    
                    // Zoom ke rute
                    if (points.isNotEmpty()) {
                        cameraPositionState.position = CameraPosition.fromLatLngZoom(points[0], 14f)
                    }
                } else {
                    val errorDetail = response.error_message ?: "Cek apakah Directions API sudah aktif di Google Cloud Console"
                    Toast.makeText(context, "Gagal: ${response.status}\n$errorDetail", Toast.LENGTH_LONG).show()
                    routePoints = emptyList()
                }
            } catch (e: Exception) {
                Log.e("MapsAPI", "Error", e)
                Toast.makeText(context, "Terjadi kesalahan: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            } finally {
                isLoading = false
            }
        }
    }

    // Auto update rute jika mode diubah dan sudah ada rute sebelumnya
    LaunchedEffect(selectedMode) {
        if (routePoints.isNotEmpty()) {
            fetchRoute()
        }
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                OutlinedTextField(
                    value = originText,
                    onValueChange = { originText = it },
                    label = { Text("Origin (Lat,Lng atau Alamat)") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = destinationText,
                    onValueChange = { destinationText = it },
                    label = { Text("Destination (Lat,Lng atau Alamat)") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Place, contentDescription = null) }
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(Modifier.selectableGroup()) {
                    transportModes.forEach { text ->
                        Row(
                            Modifier.height(48.dp).selectable(
                                selected = (text == selectedMode),
                                onClick = { selectedMode = text },
                                role = Role.RadioButton
                            ).padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = (text == selectedMode), onClick = null)
                            Text(text = text, modifier = Modifier.padding(start = 16.dp))
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { fetchRoute() },
                        modifier = Modifier.weight(1f),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text("Cari Rute")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            originText = ""
                            destinationText = ""
                            routePoints = emptyList()
                            distance = ""
                            duration = ""
                        }
                    ) {
                        Text("Reset")
                    }
                }
                
                if (distance.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        InfoItem(Icons.Default.Info, "Jarak", distance)
                        InfoItem(Icons.Default.Timer, "Waktu", duration)
                        InfoItem(
                            if (selectedMode == "Car") Icons.Default.DirectionsCar else Icons.Default.DirectionsBike,
                            "Moda",
                            selectedMode
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState
            ) {
                originLatLng?.let { latLng ->
                    val markerState = rememberMarkerState(position = latLng)
                    LaunchedEffect(latLng) { markerState.position = latLng }
                    Marker(
                        state = markerState,
                        title = "Mulai",
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
                    )
                }
                destLatLng?.let { latLng ->
                    val markerState = rememberMarkerState(position = latLng)
                    LaunchedEffect(latLng) { markerState.position = latLng }
                    Marker(
                        state = markerState,
                        title = "Tujuan",
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
                    )
                }
                if (routePoints.isNotEmpty()) {
                    Polyline(
                        points = routePoints,
                        color = Color.Red, // Ganti jadi MERAH agar sangat terlihat
                        width = 12f
                    )
                }
            }
        }
    }
}

@Composable
fun InfoItem(icon: ImageVector, label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(text = label, fontSize = 12.sp, color = Color.Gray)
        Text(text = value, fontSize = 14.sp, style = MaterialTheme.typography.bodyMedium)
    }
}

fun parseLatLng(text: String): LatLng? {
    return try {
        val parts = text.split(",")
        if (parts.size == 2) {
            LatLng(parts[0].trim().toDouble(), parts[1].trim().toDouble())
        } else null
    } catch (e: Exception) {
        null
    }
}

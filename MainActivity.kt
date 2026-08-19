package com.example.myapplication4

import android.os.Bundle
import android.preference.PreferenceManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

// Paleta de colores
val Terracotta = Color(0xFFC85A32)
val Peach = Color(0xFFFCEADE)
val CreamBackground = Color(0xFFFFFDF9)
val CreamBorder = Color(0xFFF3E5DC)
val TextDark = Color(0xFF2B2118)
val TextMuted = Color(0xFF8C7A6B)

class MainActivity : ComponentActivity() {
override fun onCreate(savedInstanceState: Bundle?) {
super.onCreate(savedInstanceState)
setContent {
RescateAlimentosApp()
}
}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RescateAlimentosApp() {
var selectedTab by remember { mutableIntStateOf(0) }

Scaffold(
    topBar = {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = "APP",
                        fontSize = 10.sp,
                        color = TextMuted,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Rescate de Alimentos",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                }
            },
            actions = {
                BadgedBox(badge = { Badge { Text("5") } }) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notificaciones",
                        tint = TextDark,
                        modifier = Modifier.padding(end = 16.dp)
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = CreamBackground)
        )
    },
    bottomBar = {
        NavigationBar(containerColor = CreamBackground) {
            val items = listOf("Explorar", "Mapa", "Donar", "Actividad")
            val icons = listOf(
                Icons.Default.Search,
                Icons.Default.LocationOn,
                Icons.Default.Add,
                Icons.Default.Star
            )

            items.forEachIndexed { index, item ->
                NavigationBarItem(
                    icon = { Icon(icons[index], contentDescription = item) },
                    label = { Text(item) },
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Terracotta,
                        selectedTextColor = Terracotta,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted,
                        indicatorColor = Peach
                    )
                )
            }
        }
    },
    containerColor = CreamBackground
) { innerPadding ->
    Box(modifier = Modifier.padding(innerPadding)) {
        when (selectedTab) {
            0 -> ExplorarScreen()
            1 -> MapaScreen()
            2 -> DonarScreen()
            3 -> ActividadScreen()
        }
    }
}

}

// -----------------------------------------------------------------------------
// 1. PANTALLA EXPLORAR
// -----------------------------------------------------------------------------
data class Donacion(
val titulo: String,
val descripcion: String,
val peso: String,
val distancia: String,
val expiraEn: String
)

@Composable
fun ExplorarScreen() {
val donaciones = listOf(
Donacion("Café Kiosko", "Muffins, croissants y pan de centeno", "2 kg aprox.", "0.6 km", "Expira en 30 min"),
Donacion("Panadería El Sol", "Pan dulce, baguettes y panes integrales", "3 kg aprox.", "0.4 km", "Expira en 45 min"),
Donacion("Restaurante La Plaza", "Arroz con pollo, sopa de verduras", "15 porciones", "0.8 km", "Expira en 2 h")
)

LazyColumn(
    modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
) {
    item {
        Card(
            colors = CardDefaults.cardColors(containerColor = Terracotta),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Disponibles ahora", color = CreamBackground, fontSize = 12.sp)
                    Text("5 donaciones", color = CreamBackground, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Tu zona", color = CreamBackground, fontSize = 12.sp)
                    Text("Col. Centro", color = CreamBackground, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    items(donaciones) { item ->
        DonacionCard(donacion = item)
    }
}

}

@Composable
fun DonacionCard(donacion: Donacion) {
Card(
colors = CardDefaults.cardColors(containerColor = Color.White),
shape = RoundedCornerShape(16.dp),
elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
modifier = Modifier.fillMaxWidth()
) {
Column(modifier = Modifier.padding(16.dp)) {
Row(
modifier = Modifier.fillMaxWidth(),
horizontalArrangement = Arrangement.SpaceBetween
) {
Column(modifier = Modifier.weight(1f)) {
Text(text = donacion.titulo, fontWeight = FontWeight.Bold, color = TextDark, fontSize = 16.sp)
Text(text = donacion.descripcion, color = TextMuted, fontSize = 12.sp)
}
Surface(
color = Color(0xFFFFF0F0),
shape = RoundedCornerShape(8.dp)
) {
Text(
text = donacion.expiraEn,
color = Terracotta,
fontSize = 10.sp,
fontWeight = FontWeight.Bold,
modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
)
}
}

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(text = "📦 ${donacion.peso}", fontSize = 12.sp, color = TextMuted)
            Text(text = "📍 ${donacion.distancia}", fontSize = 12.sp, color = TextMuted)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { },
            colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Reservar esta donación", color = Color.White)
        }
    }
}

}

// -----------------------------------------------------------------------------
// 2. PANTALLA MAPA (CON USER-AGENT UNICO PARA EVITAR 403)
// -----------------------------------------------------------------------------
@Composable
fun MapaScreen() {
val context = LocalContext.current
val lifecycleOwner = LocalLifecycleOwner.current

remember {
    Configuration.getInstance().load(context, PreferenceManager.getDefaultSharedPreferences(context))
    // Se define un User-Agent personalizado específico para autorizar las peticiones
    Configuration.getInstance().userAgentValue = "RescateAlimentosApp\_v1\_App"
}

val mapView = remember {
    MapView(context).apply {
        setTileSource(TileSourceFactory.MAPNIK)
        setMultiTouchControls(true)

        controller.setZoom(15.0)
        controller.setCenter(GeoPoint(19.4326, -99.1332))

        val marker1 = Marker(this).apply {
            position = GeoPoint(19.4330, -99.1320)
            title = "Frutas y verduras"
            snippet = "Disponible para recolección"
        }
        overlays.add(marker1)

        val marker2 = Marker(this).apply {
            position = GeoPoint(19.4315, -99.1350)
            title = "Panadería El Sol"
            snippet = "Pan dulce y baguettes"
        }
        overlays.add(marker2)
    }
}

DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { \_, event ->
        when (event) {
            Lifecycle.Event.ON\_RESUME -> mapView\.onResume()
            Lifecycle.Event.ON\_PAUSE -> mapView\.onPause()
            else -> {}
        }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
        lifecycleOwner.lifecycle.removeObserver(observer)
    }
}

Box(modifier = Modifier.fillMaxSize()) {
    AndroidView(
        factory = { mapView },
        modifier = Modifier.fillMaxSize()
    )

    Surface(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Text("🟢 Supermercado", fontSize = 11.sp, color = TextMuted)
            Text("🟠 Restaurante", fontSize = 11.sp, color = TextMuted)
            Text("🟤 Panadería", fontSize = 11.sp, color = TextMuted)
        }
    }
}

}

// -----------------------------------------------------------------------------
// 3. PANTALLA PUBLICAR DONACIÓN
// -----------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonarScreen() {
var nombreEstablecimiento by remember { mutableStateOf("") }
var descripcion by remember { mutableStateOf("") }
var cantidad by remember { mutableStateOf("") }
var horaVencimiento by remember { mutableStateOf("") }
var tipoSeleccionado by remember { mutableStateOf("Panadería") }

Column(
    modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
) {
    Text("Publicar donación", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextDark)
    Text(
        "Comparte alimentos aptos para el consumo. Aparecerán en el mapa y en el feed de la comunidad.",
        fontSize = 12.sp,
        color = TextMuted
    )

    OutlinedTextField(
        value = nombreEstablecimiento,
        onValueChange = { nombreEstablecimiento = it },
        label = { Text("Nombre del establecimiento") },
        placeholder = { Text("Ej. Panadería El Sol") },
        modifier = Modifier.fillMaxWidth()
    )

    Text("Tipo de alimento", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextMuted)

    val tipos = listOf("Panadería", "Frutas y verduras", "Comida preparada", "Otro")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        tipos.chunked(2).forEach { rowTipos ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowTipos.forEach { tipo ->
                    FilterChip(
                        selected = tipoSeleccionado == tipo,
                        onClick = { tipoSeleccionado = tipo },
                        label = { Text(tipo, fontSize = 12.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    OutlinedTextField(
        value = descripcion,
        onValueChange = { descripcion = it },
        label = { Text("Descripción") },
        placeholder = { Text("Describe qué alimentos das...") },
        modifier = Modifier.fillMaxWidth(),
        minLines = 3
    )

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = cantidad,
            onValueChange = { cantidad = it },
            label = { Text("Cantidad aprox.") },
            placeholder = { Text("Ej. 5 kg") },
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = horaVencimiento,
            onValueChange = { horaVencimiento = it },
            label = { Text("Vence a las") },
            placeholder = { Text("18:00") },
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Button(
        onClick = { },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE89E81)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
    ) {
        Text("Publicar donación", color = Color.White, fontWeight = FontWeight.Bold)
    }
}

}

// -----------------------------------------------------------------------------
// 4. PANTALLA MI ACTIVIDAD
// -----------------------------------------------------------------------------
@Composable
fun ActividadScreen() {
Column(
modifier = Modifier
.fillMaxSize()
.padding(16.dp),
verticalArrangement = Arrangement.spacedBy(16.dp)
) {
Text("Mi actividad", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextDark)

    Card(
        colors = CardDefaults.cardColors(containerColor = Peach),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("🌱", fontSize = 32.sp)
            Column {
                Text("Tu impacto total", fontSize = 12.sp, color = TextMuted)
                Text("15 kg salvados", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Text("≈ 50 porciones evitadas del desperdicio", fontSize = 11.sp, color = TextMuted)
            }
        }
    }

    val historial = listOf(
        "Pan integral sobrante" to "20 jul · 2 kg",
        "Ensaladas preparadas" to "15 jul · 8 porciones",
        "Frutas de temporada" to "10 jul · 5 kg"
    )

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(historial) { (titulo, detalle) ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CreamBorder, RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32)
                        )
                        Column {
                            Text(titulo, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextDark)
                            Text(detalle, fontSize = 11.sp, color = TextMuted)
                        }
                    }
                    Text(
                        "Recogido",
                        fontSize = 10.sp,
                        color = Color(0xFF2E7D32),
                        modifier = Modifier
                            .background(Color(0xFFE8F5E9), CircleShape)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

}

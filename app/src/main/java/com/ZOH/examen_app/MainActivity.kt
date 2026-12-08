package com.ZOH.examen_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ZOH.examen_app.data.Publicacion
import com.ZOH.examen_app.ui.FormularioPublicacionScreen
import com.ZOH.examen_app.ui.PublicacionCard
import com.ZOH.examen_app.viewmodel.PublicacionViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: PublicacionViewModel = viewModel()

    NavHost(navController = navController, startDestination = "perfil") {
        composable("perfil") {
            PerfilScreen(
                viewModel = viewModel,
                onAgregarClick = { navController.navigate("formulario/-1") },
                onEditarClick = { id -> navController.navigate("formulario/$id") }
            )
        }
        composable(
            route = "formulario/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: -1
            FormularioPublicacionScreen(
                viewModel = viewModel,
                publicacionId = id,
                onVolver = { navController.popBackStack() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    viewModel: PublicacionViewModel,
    onAgregarClick: () -> Unit,
    onEditarClick: (Int) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val publicaciones by viewModel.publicaciones.collectAsState()
    var publicacionAEliminar by remember { mutableStateOf<Publicacion?>(null) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAgregarClick,
                containerColor = Color(0xFF5E239D),
                contentColor = Color.White
            ) {
                Text(text = "+", fontSize = 28.sp)
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.mi_portada),
                    contentDescription = "Portada",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .align(Alignment.TopCenter)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp)
                        .background(Color(0x99000000), shape = RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "UPP",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF5E239D)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            "Universidad Politécnica",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("de Pachuca", color = Color.White, fontSize = 10.sp)
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .size(32.dp)
                        .background(Color(0x99000000), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = android.R.drawable.ic_menu_share),
                        contentDescription = "Compartir",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = 24.dp, y = 0.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.mi_foto),
                        contentDescription = "Foto de perfil",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(115.dp)
                            .clip(CircleShape)
                            .border(4.dp, Color.White, CircleShape)
                            .background(Color.LightGray, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(36.dp)
                            .background(Color(0xFF5E239D), CircleShape)
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = android.R.drawable.ic_menu_camera),
                            contentDescription = "Editar foto",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-24).dp, y = (-45).dp)
                        .background(Color(0xFFF3E8FF), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        painter = painterResource(id = android.R.drawable.ic_menu_myplaces),
                        contentDescription = "Carrera",
                        tint = Color(0xFF5E239D),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "UPP TIID",
                        color = Color(0xFF5E239D),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Zayra Olvera",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Ingeniera en Tecnologías de la Información | Desarrolladora Mobile & Web",
                    fontSize = 14.sp,
                    color = Color(0xFF5E239D)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Estudiante de 4° cuatrimestre con experiencia en Kotlin, Jetpack Compose, Laravel y gestión de bases de datos. Actualmente colaboro como desarrolladora en la pagina web SegundaOportunidAPP.",
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Lenguajes de programación:",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                val lenguajes = listOf(
                    "Kotlin" to R.drawable.icono_kotlin,
                    "Java" to R.drawable.icono_java,
                    "C++" to R.drawable.icono_cpp,
                    "C#" to R.drawable.icono_cc,
                    "PHP" to R.drawable.icono_php,
                    "JavaScript" to R.drawable.icono_javascript,
                    "Python" to R.drawable.icono_phyton,
                    "Swift" to R.drawable.icono_swift,
                    "Dart" to R.drawable.icono_dart,
                    "Ruby" to R.drawable.icono_ruby
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    lenguajes.forEach { (nombre, icono) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(Color(0xFFF3E8FF), CircleShape)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Image(
                                painter = painterResource(id = icono),
                                contentDescription = nombre,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = nombre, color = Color.DarkGray, fontSize = 14.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Ubicación (UPP)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                val uppLocation = LatLng(19.9801, -98.6853)
                val cameraPositionState = rememberCameraPositionState {
                    this.position = CameraPosition.fromLatLngZoom(uppLocation, 16f)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState
                    ) {
                        Marker(
                            state = MarkerState(position = uppLocation),
                            title = "Universidad Politécnica de Pachuca",
                            snippet = "UPP"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Mis publicaciones (${publicaciones.size})",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5E239D)
                )

                Spacer(modifier = Modifier.height(8.dp))
            }

            if (publicaciones.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                        .background(Color(0xFFF3E8FF), RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aún no tienes publicaciones. Presiona '+' para crear una.",
                        color = Color(0xFF5E239D),
                        fontSize = 14.sp
                    )
                }
            } else {
                publicaciones.forEach { publicacion ->
                    PublicacionCard(
                        publicacion = publicacion,
                        onEditar = { onEditarClick(publicacion.id) },
                        onEliminar = { publicacionAEliminar = publicacion }
                    )
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    publicacionAEliminar?.let { publicacion ->
        AlertDialog(
            onDismissRequest = { publicacionAEliminar = null },
            title = { Text("Eliminar publicación") },
            text = { Text("¿Estás segura de que deseas eliminar \"${publicacion.titulo}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.eliminar(publicacion)
                        publicacionAEliminar = null
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Publicación eliminada")
                        }
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { publicacionAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}



package com.santiago.proyectofinal.ui.detalle

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.santiago.proyectofinal.ui.components.ErrorView
import com.santiago.proyectofinal.ui.components.LoadingView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleScreen(
    personajeId: Int,
    onNavigateBack: () -> Unit,
    viewModel: DetalleViewModel = viewModel(factory = DetalleViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(personajeId) {
        viewModel.cargar(personajeId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Personaje") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = uiState) {
                is DetalleUiState.Loading -> {
                    LoadingView()
                }
                is DetalleUiState.Error -> {
                    ErrorView(mensaje = state.mensaje, onReintentar = { viewModel.reintentar() })
                }
                is DetalleUiState.Success -> {
                    val detalle = state.detalle
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = detalle.nombre,
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        HorizontalDivider()

                        val alturaStr = if (detalle.alturaCm != null) "${detalle.alturaCm} cm" else "Desconocido"
                        val pesoStr = if (detalle.masaKg != null) "${detalle.masaKg} kg" else "Desconocido"
                        val anioStr = if (detalle.anioNacimiento == null || detalle.anioNacimiento.isBlank()) "Desconocido" else detalle.anioNacimiento
                        val generoStr = if (detalle.genero == null || detalle.genero.isBlank()) "Desconocido" else detalle.genero
                        val planetaStr = if (detalle.planetaNatal == null || detalle.planetaNatal.isBlank()) "Desconocido" else detalle.planetaNatal

                        DetalleRow(label = "Altura", value = alturaStr)
                        DetalleRow(label = "Peso", value = pesoStr)
                        DetalleRow(label = "Año de nacimiento", value = anioStr)
                        DetalleRow(label = "Género", value = generoStr)
                        DetalleRow(label = "Planeta natal", value = planetaStr)

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Películas",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        if (detalle.peliculas.isEmpty()) {
                            Text(text = "Desconocido", style = MaterialTheme.typography.bodyLarge)
                        } else {
                            detalle.peliculas.forEach { pelicula ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Text(
                                        text = pelicula,
                                        modifier = Modifier.padding(12.dp),
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetalleRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

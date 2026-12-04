package com.santiago.proyectofinal.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigatePersonajes: () -> Unit,
    onNavigatePeliculas: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Holocrón Galáctico") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Bienvenido al Archivo Galáctico",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onNavigatePersonajes,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Personajes")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onNavigatePeliculas,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Películas")
            }
        }
    }
}

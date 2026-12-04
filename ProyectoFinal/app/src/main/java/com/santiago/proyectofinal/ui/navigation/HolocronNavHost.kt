package com.santiago.proyectofinal.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.santiago.proyectofinal.ui.detalle.DetalleScreen
import com.santiago.proyectofinal.ui.home.HomeScreen
import com.santiago.proyectofinal.ui.peliculas.PeliculasScreen
import com.santiago.proyectofinal.ui.personajes.PersonajesScreen

@Composable
fun HolocronNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                onNavigatePersonajes = { navController.navigate("personajes") },
                onNavigatePeliculas = { navController.navigate("peliculas") }
            )
        }
        composable("personajes") {
            PersonajesScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateDetalle = { id -> navController.navigate("detalle/$id") }
            )
        }
        composable(
            route = "detalle/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 1
            DetalleScreen(
                personajeId = id,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("peliculas") {
            PeliculasScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

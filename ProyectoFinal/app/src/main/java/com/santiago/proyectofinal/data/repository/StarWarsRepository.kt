package com.santiago.proyectofinal.data.repository

import android.util.Log
import com.santiago.proyectofinal.data.mapper.idDesdeUrl
import com.santiago.proyectofinal.data.mapper.toDetalle
import com.santiago.proyectofinal.data.mapper.toPaginaPersonajes
import com.santiago.proyectofinal.data.mapper.toPelicula
import com.santiago.proyectofinal.data.mapper.toPersonaje
import com.santiago.proyectofinal.data.model.DetallePersonaje
import com.santiago.proyectofinal.data.model.PaginaPersonajes
import com.santiago.proyectofinal.data.model.Pelicula
import com.santiago.proyectofinal.data.model.Personaje
import com.santiago.proyectofinal.data.remote.StarWarsApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class StarWarsRepository(private val api: StarWarsApiService) {

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Holocron", "Fallo de red: ${e::class.simpleName}", e)
            Result.failure(e)
        }

    suspend fun obtenerPersonajes(pagina: Int): Result<PaginaPersonajes> = safeCall {
        Log.d("Holocron", "GET people/?page=$pagina")
        val dto = api.getPersonajes(pagina)
        val paginaPersonajes = dto.toPaginaPersonajes()
        paginaPersonajes
    }

    suspend fun buscarPersonajes(texto: String): Result<List<Personaje>> = safeCall {
        Log.d("Holocron", "GET people/?search=$texto")
        val dto = api.buscarPersonajes(texto)
        dto.results.map { it.toPersonaje() }
    }

    suspend fun obtenerDetalle(id: Int): Result<DetallePersonaje> = safeCall {
        val startTime = System.currentTimeMillis()
        val personajeDto = api.getPersonaje(id)

        val detalle = coroutineScope {
            val planetaId = personajeDto.homeworld.idDesdeUrl()
            val planetaDeferred = async {
                api.getPlaneta(planetaId).name
            }

            val peliculasDeferred = personajeDto.films.map { filmUrl ->
                async {
                    val filmId = filmUrl.idDesdeUrl()
                    api.getPelicula(filmId).title
                }
            }

            val planetaNombre = planetaDeferred.await()
            val peliculasTitulos = peliculasDeferred.awaitAll()

            personajeDto.toDetalle(planetaNombre, peliculasTitulos)
        }

        val elapsed = System.currentTimeMillis() - startTime
        Log.d("Holocron", "Detalle $id en $elapsed ms")
        detalle
    }

    suspend fun obtenerPeliculas(): Result<List<Pelicula>> = safeCall {
        val dto = api.getPeliculas()
        dto.results.map { it.toPelicula() }.sortedBy { it.episodio }
    }
}

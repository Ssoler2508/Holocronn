package com.santiago.proyectofinal.data.mapper

import com.santiago.proyectofinal.data.model.DetallePersonaje
import com.santiago.proyectofinal.data.model.Pelicula
import com.santiago.proyectofinal.data.model.Personaje
import com.santiago.proyectofinal.data.model.PaginaPersonajes
import com.santiago.proyectofinal.data.remote.dto.PageDto
import com.santiago.proyectofinal.data.remote.dto.PeliculaDto
import com.santiago.proyectofinal.data.remote.dto.PersonajeDto

fun String.idDesdeUrl(): Int = trimEnd('/').substringAfterLast('/').toInt()

fun String.aDoubleONull(): Double? = replace(",", "").trim().toDoubleOrNull()

fun PersonajeDto.toPersonaje(): Personaje {
    val parsedGender = if (gender == null || gender == "unknown" || gender == "n/a" || gender.isBlank()) null else gender
    return Personaje(
        id = url.idDesdeUrl(),
        nombre = name,
        genero = parsedGender
    )
}

fun PageDto<PersonajeDto>.toPaginaPersonajes(): PaginaPersonajes {
    return PaginaPersonajes(
        personajes = results.map { it.toPersonaje() },
        hayMas = next != null
    )
}

fun PersonajeDto.toDetalle(planetaNombre: String, peliculasTitulos: List<String>): DetallePersonaje {
    val parsedHeight = height?.replace(",", "")?.toIntOrNull() ?: 0
    val parsedMass = mass?.aDoubleONull() ?: 0.0
    val parsedBirthYear = if (birthYear == null || birthYear == "unknown" || birthYear == "n/a" || birthYear.isBlank()) null else birthYear
    val parsedGender = if (gender == null || gender == "unknown" || gender == "n/a" || gender.isBlank()) null else gender
    val parsedPlaneta = if (planetaNombre == null || planetaNombre == "unknown" || planetaNombre == "n/a" || planetaNombre.isBlank()) null else planetaNombre

    return DetallePersonaje(
        id = url.idDesdeUrl(),
        nombre = name,
        alturaCm = parsedHeight,
        masaKg = parsedMass,
        anioNacimiento = parsedBirthYear,
        genero = parsedGender,
        planetaNatal = parsedPlaneta,
        peliculas = peliculasTitulos
    )
}

fun PeliculaDto.toPelicula(): Pelicula {
    return Pelicula(
        id = url.idDesdeUrl(),
        episodio = episode_id,
        titulo = title,
        director = director,
        fechaEstreno = release_date
    )
}

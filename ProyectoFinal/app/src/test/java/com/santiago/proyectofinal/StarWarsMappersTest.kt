package com.santiago.proyectofinal

import com.santiago.proyectofinal.data.mapper.StarWarsMappers
import com.santiago.proyectofinal.data.remote.dto.PersonajeDto
import com.santiago.proyectofinal.data.remote.dto.PeliculaDto
import com.santiago.proyectofinal.data.model.DetallePersonaje
import com.santiago.proyectofinal.data.model.Pelicula
import com.santiago.proyectofinal.data.model.Personaje
import com.santiago.proyectofinal.data.mapper.aDoubleONull
import org.junit.Test
import org.junit.Assert.*
import org.junit.Before

class StarWarsMappersTest {

    @Test
    fun testToPersonaje_unknownGender_returnsNull() {
        val dto = PersonajeDto(
            name = "Test",
            height = "170",
            mass = "77",
            birthYear = "unknown",
            gender = "unknown",
            homeworld = "",
            films = emptyList(),
            url = "http://swapi.dev/api/people/1/"
        )
        val personaje = dto.toPersonaje()
        assertNull("Gender should be null when 'unknown'", personaje.genero)
    }

    @Test
    fun testToPersonaje_nAaGender_returnsNull() {
        val dto = PersonajeDto(
            name = "Test",
            height = "170",
            mass = "77",
            birthYear = "1991",
            gender = "n/a",
            homeworld = "",
            films = emptyList(),
            url = "http://swapi.dev/api/people/1/"
        )
        val personaje = dto.toPersonaje()
        assertNull("Gender should be null when 'n/a'", personaje.genero)
    }

    @Test
    fun testToPersonaje_blankGender_returnsNull() {
        val dto = PersonajeDto(
            name = "Test",
            height = "170",
            mass = "77",
            birthYear = "1991",
            gender = "",
            homeworld = "",
            films = emptyList(),
            url = "http://swapi.dev/api/people/1/"
        )
        val personaje = dto.toPersonaje()
        assertNull("Gender should be null when blank", personaje.genero)
    }

    @Test
    fun testToPersonaje_validGender_returnsGender() {
        val dto = PersonajeDto(
            name = "Test",
            height = "170",
            mass = "77",
            birthYear = "1991",
            gender = "Male",
            homeworld = "",
            films = emptyList(),
            url = "http://swapi.dev/api/people/1/"
        )
        val personaje = dto.toPersonaje()
        assertNotNull("Gender should not be null for valid value", personaje.genero)
        assertEquals("Male", personaje.genero)
    }

    @Test
    fun testADoubleONull_withCommas() {
        val result = "1,358".aDoubleONull()
        assertEquals("1358.0 should parse correctly", 1358.0, result, 0.01)
    }

    @Test
    fun testADoubleONull_unknown() {
        val result = "unknown".aDoubleONull()
        assertNull("unknown should return null", result)
    }

    @Test
    fun testADoubleONull_empty() {
        val result = "".aDoubleONull()
        assertNull("empty should return null", result)
    }

    @Test
    fun testToDetalle_unknownFields_returnsNull() {
        val dto = PersonajeDto(
            name = "Test",
            height = "170",
            mass = "77",
            birthYear = "unknown",
            gender = "unknown",
            homeworld = "",
            films = emptyList(),
            url = "http://swapi.dev/api/people/1/"
        )
        val detalle = dto.toDetalle("unknown", emptyList())
        assertNull("anioNacimiento should be null when 'unknown'", detalle.anioNacimiento)
        assertNull("genero should be null when 'unknown'", detalle.genero)
        assertNull("planetaNatal should be null when 'unknown'", detalle.planetaNatal)
    }

    @Test
    fun testToDetalle_normalFields_returnsCorrectValues() {
        val dto = PersonajeDto(
            name = "Test",
            height = "180",
            mass = "80.5",
            birthYear = "1990",
            gender = "Male",
            homeworld = "Hoth",
            films = emptyList(),
            url = "http://swapi.dev/api/people/1/"
        )
        val detalle = dto.toDetalle("Hoth", ["Film 1", "Film 2"])
        assertEquals("180", detalle.alturaCm?.toString())
        assertEquals("80.5", detalle.masaKg?.toString())
        assertEquals("1990", detalle.anioNacimiento)
        assertEquals("Male", detalle.genero)
        assertEquals("Hoth", detalle.planetaNatal)
        assertEquals(listOf("Film 1", "Film 2"), detalle.peliculas)
    }

    @Test
    fun testPeliculaOrder_byEpisodeId() {
        val dto1 = PeliculaDto(title = "A New Hope", episode_id = 4, director = "George Lucas", release_date = "1977-05-25", url = "")
        val dto2 = PeliculaDto(title = "The Empire Strikes Back", episode_id = 5, director = "Irvin Kershner", release_date = "1980-05-17", url = "")
        val dto3 = PeliculaDto(title = "Return of the Jedi", episode_id = 6, director = "Richard Marquand", release_date = "1983-05-25", url = "")
        val dto4 = PeliculaDto(title = "The Phantom Menace", episode_id = 1, director = "George Lucas", release_date = "1999-05-19", url = "")
        val dto5 = PeliculaDto(title = "Attack of the Clones", episode_id = 2, director = "George Lucas", release_date = "2002-05-16", url = "")
        val dto6 = PeliculaDto(title = "Revenge of the Sith", episode_id = 3, director = "George Lucas", release_date = "2005-05-19", url = "")

        val peliculas = listOf(dto1, dto2, dto3, dto4, dto5, dto6).toPelicula()

        assertEquals(1, peliculas[0].episodio)
        assertEquals(2, peliculas[1].episodio)
        assertEquals(3, peliculas[2].episodio)
        assertEquals(4, peliculas[3].episodio)
        assertEquals(5, peliculas[4].episodio)
        assertEquals(6, peliculas[5].episodio)
    }
}

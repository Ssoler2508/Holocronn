package com.santiago.proyectofinal.ui.personajes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.santiago.proyectofinal.HolocronApp
import com.santiago.proyectofinal.data.model.Personaje
import com.santiago.proyectofinal.data.repository.StarWarsRepository
import com.santiago.proyectofinal.ui.personajes.PersonajesUiState
import com.santiago.proyectofinal.ui.components.aMensajeUsuario
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PersonajesViewModel(private val repository: StarWarsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<PersonajesUiState>(PersonajesUiState.Loading)
    val uiState: StateFlow<PersonajesUiState> = _uiState.asStateFlow()

    private var paginaActual = 1
    private var ultimaConsulta: String? = null
    private var currentJob: Job? = null
    private var esBusqueda = false

    init {
        cargarPrimeraPagina()
    }

    private fun cargarPrimeraPagina() {
        currentJob?.cancel()
        esBusqueda = false
        ultimaConsulta = null
        paginaActual = 1
        _uiState.value = PersonajesUiState.Loading

        currentJob = viewModelScope.launch {
            val result = repository.obtenerPersonajes(paginaActual)
            result.fold(
                onSuccess = { pagina ->
                    if (pagina.personajes.isEmpty()) {
                        _uiState.value = PersonajesUiState.Empty("")
                    } else {
                        _uiState.value = PersonajesUiState.Success(
                            personajes = pagina.personajes,
                            hayMas = pagina.hayMas
                        )
                    }
                },
                onFailure = { throwable ->
                    _uiState.value = PersonajesUiState.Error(throwable.aMensajeUsuario())
                }
            )
        }
    }

    fun cargarMas() {
        val currentState = _uiState.value as? PersonajesUiState.Success ?: return
        if (!currentState.hayMas || currentState.cargandoMas) return

        if (esBusqueda) return

        _uiState.value = currentState.copy(cargandoMas = true, errorPaginacion = null)

        viewModelScope.launch {
            val siguientePagina = paginaActual + 1
            val result = repository.obtenerPersonajes(siguientePagina)
            result.fold(
                onSuccess = { pagina ->
                    paginaActual = siguientePagina
                    val listaActualizada = currentState.personajes + pagina.personajes
                    _uiState.value = PersonajesUiState.Success(
                        personajes = listaActualizada.distinctBy { it.id },
                        hayMas = pagina.hayMas,
                        cargandoMas = false,
                        errorPaginacion = null
                    )
                },
                onFailure = { throwable ->
                    _uiState.value = currentState.copy(
                        cargandoMas = false,
                        errorPaginacion = throwable.aMensajeUsuario()
                    )
                }
            )
        }
    }

    fun buscar(texto: String) {
        val query = texto.trim()
        if (query.isEmpty()) {
            cargarPrimeraPagina()
            return
        }

        currentJob?.cancel()
        esBusqueda = true
        ultimaConsulta = query
        _uiState.value = PersonajesUiState.Loading

        currentJob = viewModelScope.launch {
            val result = repository.buscarPersonajes(query)
            result.fold(
                onSuccess = { lista ->
                    if (lista.isEmpty()) {
                        _uiState.value = PersonajesUiState.Empty(query)
                    } else {
                        _uiState.value = PersonajesUiState.Success(
                            personajes = lista,
                            hayMas = false
                        )
                    }
                },
                onFailure = { throwable ->
                    _uiState.value = PersonajesUiState.Error(throwable.aMensajeUsuario())
                }
            )
        }
    }

    fun reintentar() {
        if (esBusqueda && ultimaConsulta != null) {
            ultimaConsulta?.let { buscar(it) }
        } else {
            cargarPrimeraPagina()
        }
    }

    companion object {
        @Suppress("UNCHECKED_CAST")
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val app = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]) as HolocronApp
                return PersonajesViewModel(app.container.repository) as T
            }
        }
    }
}

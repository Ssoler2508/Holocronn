package com.santiago.proyectofinal.ui.peliculas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.santiago.proyectofinal.HolocronApp
import com.santiago.proyectofinal.data.model.Pelicula
import com.santiago.proyectofinal.data.repository.StarWarsRepository
import com.santiago.proyectofinal.ui.peliculas.PeliculasUiState
import com.santiago.proyectofinal.ui.components.aMensajeUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PeliculasViewModel(private val repository: StarWarsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<PeliculasUiState>(PeliculasUiState.Loading)
    val uiState: StateFlow<PeliculasUiState> = _uiState.asStateFlow()

    init {
        cargarPeliculas()
    }

    fun cargarPeliculas() {
        _uiState.value = PeliculasUiState.Loading
        viewModelScope.launch {
            val result = repository.obtenerPeliculas()
            result.fold(
                onSuccess = { peliculas ->
                    _uiState.value = PeliculasUiState.Success(peliculas)
                },
                onFailure = { throwable ->
                    _uiState.value = PeliculasUiState.Error(throwable.aMensajeUsuario())
                }
            )
        }
    }

    fun reintentar() {
        cargarPeliculas()
    }

    companion object {
        @Suppress("UNCHECKED_CAST")
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val app = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]) as HolocronApp
                return PeliculasViewModel(app.container.repository) as T
            }
        }
    }
}

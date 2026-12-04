package com.santiago.proyectofinal.ui.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.santiago.proyectofinal.HolocronApp
import com.santiago.proyectofinal.data.model.DetallePersonaje
import com.santiago.proyectofinal.data.repository.StarWarsRepository
import com.santiago.proyectofinal.ui.detalle.DetalleUiState
import com.santiago.proyectofinal.ui.components.aMensajeUsuario
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetalleViewModel(private val repository: StarWarsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<DetalleUiState>(DetalleUiState.Loading)
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    private var loadedId: Int? = null
    private var isLoading = false
    private var currentJob: Job? = null
    private var ultimoIdIntentado: Int? = null

    fun cargar(id: Int) {
        if (loadedId == id || (isLoading && ultimoIdIntentado == id)) return

        currentJob?.cancel()
        loadedId = id
        ultimoIdIntentado = id
        isLoading = true
        _uiState.value = DetalleUiState.Loading

        currentJob = viewModelScope.launch {
            val result = repository.obtenerDetalle(id)
            isLoading = false
            result.fold(
                onSuccess = { detalle ->
                    _uiState.value = DetalleUiState.Success(detalle)
                },
                onFailure = { throwable ->
                    _uiState.value = DetalleUiState.Error(throwable.aMensajeUsuario())
                }
            )
        }
    }

    fun reintentar() {
        ultimoIdIntentado?.let { id ->
            loadedId = null
            cargar(id)
        }
    }

    companion object {
        @Suppress("UNCHECKED_CAST")
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val app = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]) as HolocronApp
                return DetalleViewModel(app.container.repository) as T
            }
        }
    }
}

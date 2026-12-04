package com.santiago.proyectofinal.ui.detalle

import com.santiago.proyectofinal.data.model.DetallePersonaje

sealed interface DetalleUiState {
    data object Loading : DetalleUiState
    data class Success(val detalle: DetallePersonaje) : DetalleUiState
    data class Error(val mensaje: String) : DetalleUiState
}

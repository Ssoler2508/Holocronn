package com.santiago.proyectofinal.di

import com.santiago.proyectofinal.data.remote.RetrofitClient
import com.santiago.proyectofinal.data.repository.StarWarsRepository

class AppContainer {
    val repository: StarWarsRepository by lazy { StarWarsRepository(RetrofitClient.api) }
}

package com.santiago.proyectofinal.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PeliculaDto(
    val title: String,
    @SerializedName("episode_id") val episode_id: Int,
    val director: String,
    @SerializedName("release_date") val release_date: String,
    val url: String
)

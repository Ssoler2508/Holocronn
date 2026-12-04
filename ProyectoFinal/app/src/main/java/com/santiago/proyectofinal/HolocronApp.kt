package com.santiago.proyectofinal

import android.app.Application
import com.santiago.proyectofinal.di.AppContainer

class HolocronApp : Application() {
    val container = AppContainer()
}

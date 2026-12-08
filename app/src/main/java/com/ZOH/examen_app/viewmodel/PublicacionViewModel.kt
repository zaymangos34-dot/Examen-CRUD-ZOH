package com.ZOH.examen_app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ZOH.examen_app.data.AppDatabase
import com.ZOH.examen_app.data.Publicacion
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PublicacionViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).publicacionDao()

    val publicaciones: StateFlow<List<Publicacion>> = dao.obtenerTodas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun insertar(titulo: String, contenido: String, categoria: String) {
        viewModelScope.launch {
            dao.insertar(Publicacion(titulo = titulo, contenido = contenido, categoria = categoria))
        }
    }

    fun actualizar(publicacion: Publicacion) {
        viewModelScope.launch {
            dao.actualizar(publicacion)
        }
    }

    fun eliminar(publicacion: Publicacion) {
        viewModelScope.launch {
            dao.eliminar(publicacion)
        }
    }

    suspend fun obtenerPorId(id: Int): Publicacion? = dao.obtenerPorId(id)
}


package com.ZOH.examen_app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PublicacionDao {
    @Query("SELECT * FROM publicaciones ORDER BY id DESC")
    fun obtenerTodas(): Flow<List<Publicacion>>

    @Query("SELECT * FROM publicaciones WHERE id = :id")
    suspend fun obtenerPorId(id: Int): Publicacion?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(publicacion: Publicacion)

    @Update
    suspend fun actualizar(publicacion: Publicacion)

    @Delete
    suspend fun eliminar(publicacion: Publicacion)
}


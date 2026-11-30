package com.amaranto.data.documents.db

import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.RoomDatabase
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

/** Fila del índice de documentos. El contenido va en un archivo aparte. */
@Entity(tableName = "documentos")
data class DocumentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val pageCount: Int,
    val updatedAtMillis: Long,
    val color: String,
    val favorite: Boolean,
    val trashedAtMillis: Long?,
)

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documentos")
    fun observe(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documentos")
    suspend fun all(): List<DocumentEntity>

    @Query("SELECT * FROM documentos WHERE id = :id")
    suspend fun find(id: String): DocumentEntity?

    @Upsert
    suspend fun put(document: DocumentEntity)

    @Query("DELETE FROM documentos WHERE id = :id")
    suspend fun remove(id: String)
}

/**
 * Base de datos de la app. Al cambiar una tabla hay que subir `version` y escribir la
 * migración: borrar y crear de nuevo perdería el índice de documentos.
 */
@Database(entities = [DocumentEntity::class], version = 1, exportSchema = false)
abstract class AmarantoDatabase : RoomDatabase() {
    abstract fun documents(): DocumentDao
}

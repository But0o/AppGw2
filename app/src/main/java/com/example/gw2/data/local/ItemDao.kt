// ItemDao.kt
package com.example.gw2.data.local

import androidx.paging.PagingSource
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    @Query("SELECT * FROM items WHERE name LIKE :pattern")
    fun searchByName(pattern: String): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items")
    fun pagingSource(): PagingSource<Int, ItemEntity>

    /** Flujo en tiempo real de todos los items: NO debe ser suspend */
    @Query("SELECT * FROM items")
    fun getAllItems(): Flow<List<ItemEntity>>

    /** Una sola vez, devuelve la lista completa */
    @Query("SELECT * FROM items")
    fun getAllItemsOnce(): List<ItemEntity>

    /** Sólo los IDs, una vez */
    @Query("SELECT id FROM items")
    fun getAllIds(): List<Int>

    /** Inserta o actualiza */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(entities: List<ItemEntity>)

    /** Borra todo; puede devolver el número de filas borradas */
    @Query("DELETE FROM items")
    fun clearAll(): Int
}

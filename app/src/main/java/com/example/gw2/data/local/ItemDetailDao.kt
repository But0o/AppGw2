// ItemDetailDao.kt
package com.example.gw2.data.local

import androidx.room.*

@Dao
interface ItemDetailDao {
    // Ajusta el nombre de la tabla y columna a los tuyos
    @Query("SELECT payloadJson FROM cached_item_details WHERE id = :id")
     fun getJsonById(id: Int): String


    @Insert(onConflict = OnConflictStrategy.REPLACE)
        fun insert(detail: CachedItemDetail)
}

// app/src/main/java/com/example/gw2/data/repository/ItemRepository.kt
package com.example.gw2.data.repository

import android.util.Log
import com.example.gw2.data.api.IGw2Api
import com.example.gw2.data.local.ItemDao
import com.example.gw2.data.local.ItemDetailDao
import com.example.gw2.data.local.ItemEntity
import com.example.gw2.data.model.ItemDetail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ItemRepository(
    val api: IGw2Api,
    val itemDao: ItemDao,
    detailDao: ItemDetailDao
) {
    fun ItemEntity.toItemDetail(): ItemDetail =
        ItemDetail(
            id      = this.id,
            name    = this.name,
            icon    = this.icon,
            type    = this.type,
            rarity  = this.rarity,
            level   = this.level,
            details = null,         // o ajusta según necesites
            game_types = null
        )

    /** Precarga todos los ítems desde la API y los guarda en SQLite */
    suspend fun preloadAllItems(onProgress: (Int)->Unit): List<ItemDetail> = withContext(Dispatchers.IO) {
        // 1) pide todos los IDs de la API
        val allIds = api.getAllItemIds()

        // 2) mira cuántos ya tienes en Room
        val cachedIds = itemDao.getAllIds()
        val missingIds = allIds - cachedIds.toSet()  // set difference

        // 3) si no falta ninguno, recupera desde BD y devuelve directo
        if (missingIds.isEmpty()) {
            return@withContext itemDao.getAllItemsOnce()
                .map { it.toItemDetail() }
        }

        // 4) si faltan, sólo descarga esos en chunks de 200
        val chunks = missingIds.chunked(200)
        var loaded = cachedIds.size

        val newlyFetched = mutableListOf<ItemDetail>()
        for (chunk in chunks) {
            val itemsChunk = api.getItemsByIds(chunk.joinToString(","))
            // conviértelos a entidad y guárdalos en Room
            val entities = itemsChunk.map { dto -> dto.toEntity() }
            itemDao.insertAll(entities)

            loaded += itemsChunk.size
            onProgress(loaded)
            newlyFetched += itemsChunk
        }

        // 5) combina lo que estaba en BD + lo nuevo para devolver el total
        val allDetails = itemDao.getAllItemsOnce().map { it.toItemDetail() }
        allDetails
    }

    /** Flujo de todos los ítems cacheados en SQLite */
     fun getItemsFlow(): Flow<List<ItemDetail>> =
        itemDao.getAllItems().map { entities ->
            entities.map { it.toDomain() }
        }

    /** Obtiene los IDs vía API (sin tocar SQLite) */
    suspend fun getAllItemIds(): List<Int> = api.getAllItemIds()

    /** Obtiene detalles de ítems vía API (sin tocar SQLite) */
    suspend fun getItemsByIds(ids: List<Int>): List<ItemDetail> =
        api.getItemsByIds(ids.joinToString(","))

    /** Busca en la cache precargada (Room) */
    suspend fun searchItemsByName(query: String): List<ItemDetail> =
        getItemsFlow().first().filter { it.name.contains(query, ignoreCase = true) }

    // Mappers de dominio <-> entidad
    private fun ItemEntity.toDomain() = ItemDetail(
        id = id, name = name, icon = icon,
        type = type, rarity = rarity, level = level
    )

    private fun ItemDetail.toEntity() = ItemEntity(
        id = id, name = name, icon = icon,
        type = type, rarity = rarity, level = level
    )
}

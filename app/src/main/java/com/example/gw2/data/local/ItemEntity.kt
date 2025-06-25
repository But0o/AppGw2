package com.example.gw2.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.gw2.data.model.ItemDetail


@Entity(tableName = "items")
data class ItemEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val icon: String?,
    val type: String,
    val rarity: String,
    val level: Int

)

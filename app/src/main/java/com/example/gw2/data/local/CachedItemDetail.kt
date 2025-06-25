package com.example.gw2.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_item_details")
data class CachedItemDetail(
    @PrimaryKey val id: Int,
    val payloadJson: String
)

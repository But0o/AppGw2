// app/src/main/java/com/example/gw2/data/model/AccountResponse.kt
package com.example.gw2.data.model

import com.google.gson.annotations.SerializedName

data class AccountResponse(
    val id: String,
    val name: String,
    /**
     * La lista de expansiones / DLC a las que tiene acceso el usuario
     */
    val access: List<String>,
    /**
     * Su rango en WvW
     */
    @SerializedName("wvw_rank")
    val wvwRank: Int
    // puedes añadir aquí otros campos si luego los necesitas
)

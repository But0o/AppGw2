// app/src/main/java/com/example/gw2/utils/ItemViewModel.kt
package com.example.gw2.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gw2.data.model.ItemDetail
import com.example.gw2.data.repository.ItemRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ItemViewModel(
    private val repository: ItemRepository
) : ViewModel() {

    // indicador de carga
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    /** Lista reactiva de todos los ítems desde Room */
    val itemsFlow: StateFlow<List<ItemDetail>> =
        repository.getItemsFlow()
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        // al iniciar, precargamos todo en BD
        viewModelScope.launch {
            _isLoading.value = true
            repository.preloadAllItems { loadedCount ->
                // aquí podrías mapear loadedCount a un % si necesitas un progress bar
            }
            _isLoading.value = false
        }
    }
}

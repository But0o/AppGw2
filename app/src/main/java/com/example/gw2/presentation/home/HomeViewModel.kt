// app/src/main/java/com/example/gw2/presentation/home/HomeViewModel.kt
package com.example.gw2.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gw2.data.model.ItemDetail
import com.example.gw2.data.repository.ItemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: ItemRepository
) : ViewModel() {

    private val _recommendedItems = MutableStateFlow<List<ItemDetail>>(emptyList())
    val recommendedItems: StateFlow<List<ItemDetail>> = _recommendedItems

    init {
        viewModelScope.launch {
            try {
                val allIds = repository.getAllItemIds()
                val randomIds = allIds.shuffled().take(10)
                val items = repository.getItemsByIds(randomIds)
                _recommendedItems.value = items
            } catch (e: Exception) {
                e.printStackTrace()
                _recommendedItems.value = emptyList()
            }
        }
    }
}

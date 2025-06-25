// app/src/main/java/com/example/gw2/utils/SplashViewModel.kt
package com.example.gw2.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gw2.data.repository.ItemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SplashViewModel(
    private val repository: ItemRepository
): ViewModel() {

    private val _totalCount       = MutableStateFlow(0)
    val totalCount: StateFlow<Int> = _totalCount

    private val _currentCount     = MutableStateFlow(0)
    val currentCount: StateFlow<Int> = _currentCount

    private val _isLoadingComplete = MutableStateFlow(false)
    val isLoadingComplete: StateFlow<Boolean> = _isLoadingComplete

    fun loadAllItems() {
        viewModelScope.launch {
            // 1) primero pedimos todos los IDs para saber el total
            val allIds = repository.api.getAllItemIds()
            _totalCount.value = allIds.size

            // 2) delegamos toda la lógica de cache+red a preloadAllItems
            repository.preloadAllItems { loadedSoFar ->
                _currentCount.value = loadedSoFar
            }

            // 3) cuando termine, marcamos completado
            _isLoadingComplete.value = true
        }
    }
}

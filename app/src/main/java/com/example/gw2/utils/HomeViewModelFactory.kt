package com.example.gw2.presentation.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.gw2.data.repository.ItemRepository
import com.example.gw2.presentation.home.HomeViewModel

class HomeViewModelFactory(
    private val repository: ItemRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(cls: Class<T>): T =
        HomeViewModel(repository) as T
}
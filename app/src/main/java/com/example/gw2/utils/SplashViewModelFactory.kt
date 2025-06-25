package com.example.gw2.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.gw2.data.local.ItemDao
import com.example.gw2.data.local.ItemDetailDao
import com.example.gw2.data.repository.ItemRepository

class SplashViewModelFactory(
    itemDao:   ItemDao,
    detailDao: ItemDetailDao,
    val repository: ItemRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(cls: Class<T>): T =
        SplashViewModel(repository) as T
}

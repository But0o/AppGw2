// app/src/main/java/com/example/gw2/presentation/profile/ProfileViewModelFactory.kt
package com.example.gw2.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.gw2.data.RetrofitInstance
import com.example.gw2.presentation.profile.UserProfileViewModel

class ProfileViewModelFactory() : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Usamos tu instancia de Retrofit / IGw2Api
        val api = RetrofitInstance.api
        return UserProfileViewModel(api) as T
    }
}

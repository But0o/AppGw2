// app/src/main/java/com/example/gw2/presentation/profile/UserProfileViewModel.kt
package com.example.gw2.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gw2.data.api.IGw2Api
import com.example.gw2.data.model.AccountResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UserProfileViewModel(
    private val api: IGw2Api
) : ViewModel() {

    private val _account = MutableStateFlow<AccountResponse?>(null)
    val account: StateFlow<AccountResponse?> = _account

    private val _apiKey = MutableStateFlow("")
    val apiKey: StateFlow<String> = _apiKey

    fun updateApiKey(newKey: String) {
        _apiKey.value = newKey
        loadAccount()
    }

    private fun loadAccount() {
        val key = _apiKey.value.takeIf { it.isNotBlank() } ?: return
        viewModelScope.launch {
            runCatching {
                api.getAccount(key)
            }.onSuccess {
                _account.value = it
            }.onFailure {
                _account.value = null
            }
        }
    }
}

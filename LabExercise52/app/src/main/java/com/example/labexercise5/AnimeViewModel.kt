package com.example.labexercise5

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class GhibliViewModel : ViewModel() {
    var filmList by mutableStateOf<List<GhibliFilm>>(emptyList())
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    fun fetchFilms() {
        viewModelScope.launch {
            isLoading = true
            try {
                val response = RetrofitClient.apiService.getFilms()
                filmList = response
                errorMessage = null
            } catch (e: Exception) {
                errorMessage = "Error: ${e.localizedMessage} (${e.javaClass.simpleName})"
            } finally {
                isLoading = false
            }
        }
    }
}

package com.example.sbtechincaltest.photoScreen

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

/**
 *  ViewModel for the Photos Screen, we provide a PhotoService interface so we can Unit test the API request
 *  in order to mockk a response and override the default, normally we just provide our local RetroFitClient.api
 */
class PhotoViewModel(private val api: PhotoService = RetrofitClient.api) : ViewModel() {

    // Model of UI state for the PhotoScreen View
    data class PhotoUIState(
        val images: List<ImageItem> = emptyList(),
        val searchQuery: String = "",
        val errorMessage: String? = null,
        val loading: Boolean = true,
        val isRefreshing: Boolean = false
    )

    private val _uiState = mutableStateOf(PhotoUIState())
    val uiState: State<PhotoUIState> = _uiState

    // Call to request the photos from the API
    fun fetchImages() {
        viewModelScope.launch {
            // Update "loading" state, clear "errorMessage"
            _uiState.value = _uiState.value.copy(loading = true, errorMessage = null)
            try {
                val result = api.getImages()
                // Update UI State with results
                _uiState.value = _uiState.value.copy(
                    images = result.products,
                    loading = false,
                    errorMessage = null
                )
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = _uiState.value.copy(
                    loading = false,
                    errorMessage = "Failed to load images"
                )
            }
        }
    }

    // Called from search after debounce; update UI state with new query value
    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }
}

object RetrofitClient {
    val api: PhotoService by lazy {
        Retrofit.Builder()
            .baseUrl("https://dummyjson.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PhotoService::class.java)
    }
}

interface PhotoService {
    @GET("products?select=id,title,thumbnail")
    suspend fun getImages(): ProductResponse
}

data class ImageItem(
    val id: Int,
    val title: String,
    val thumbnail: String
)

data class ProductResponse(
    val products: List<ImageItem>
)
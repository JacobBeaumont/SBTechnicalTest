package com.example.sbtechincaltest

import com.example.sbtechincaltest.photoScreen.PhotoViewModel
import com.example.sbtechincaltest.photoScreen.ImageItem
import com.example.sbtechincaltest.photoScreen.PhotoService
import com.example.sbtechincaltest.photoScreen.ProductResponse
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PhotoViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var mockApi: PhotoService
    private lateinit var viewModel: PhotoViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockApi = mockk()
        viewModel = PhotoViewModel(mockApi)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `fetchImages api call success results in populated image list with no errors`() = runTest {
        val mockImages = listOf(
            ImageItem(1, "Mascara", "https://www.fakeurl.com/thumbnail.png"),
            ImageItem(2, "Lipstick", "https://www.fakeurl.com/thumb.png"),
            ImageItem(3, "Powder Canister", "https://www.fakeurl.com/nail.png"),
        )
        val mockResponse = ProductResponse(mockImages)

        coEvery { mockApi.getImages() } returns mockResponse

        viewModel.fetchImages()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(mockImages, state.images)
        assertFalse(state.loading)
        assertNull(state.errorMessage)
    }

    @Test
    fun `fetchImages api call failure results in empty image list with error message to display`() = runTest {
        coEvery { mockApi.getImages() } throws RuntimeException("No internet connection")

        viewModel.fetchImages()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.images.isEmpty())
        assertFalse(state.loading)
        assertEquals("Failed to load images", state.errorMessage)
    }

    @Test
    fun `call to update search query is reflected in the UI state`() {
        viewModel.updateSearchQuery("phone")
        val state = viewModel.uiState.value
        assertEquals("phone", state.searchQuery)
    }
}
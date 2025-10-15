package com.example.sbtechincaltest

import android.content.Context
import com.example.sbtechincaltest.loginScreen.LoginViewModel
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LoginViewModelTest {
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setup() {
        viewModel = LoginViewModel()
    }

    @Test
    fun `username error does not appear if the username input field is not empty`() {
        viewModel.onUsernameChanged("username")

        assertEquals("username", viewModel.uiState.value.username)
        assertFalse(viewModel.uiState.value.usernameError)
    }

    @Test
    fun `password error does not appear if the password input field is not empty`() {
        viewModel.onPasswordChanged("password")

        assertEquals("password", viewModel.uiState.value.password)
        assertFalse(viewModel.uiState.value.passwordError)
    }

    @Test
    fun `both errors appear if the input fields are left blank when the user clicks login button`() {
        val mockContext = mockk<Context>(relaxed = true)
        viewModel.onLoginClicked(mockContext)

        assertTrue(viewModel.uiState.value.usernameError)
        assertTrue(viewModel.uiState.value.passwordError)
    }

    @Test
    fun `no errors appear if the input fields are populated when the user clicks login button`() {
        val mockContext = mockk<Context>(relaxed = true)
        viewModel.onUsernameChanged("username")
        viewModel.onPasswordChanged("password")
        viewModel.onLoginClicked(mockContext)

        assertFalse(viewModel.uiState.value.usernameError)
        assertFalse(viewModel.uiState.value.passwordError)
    }

    @Test
    fun `only password error appears when input field is left empty and the user clicks login button`() {
        val mockContext = mockk<Context>(relaxed = true)
        viewModel.onUsernameChanged("user")
        viewModel.onLoginClicked(mockContext)

        assertFalse(viewModel.uiState.value.usernameError)
        assertTrue(viewModel.uiState.value.passwordError)
    }

    @Test
    fun `both errors no longer appear after the user populates previously empty input fields`() {
        val mockContext = mockk<Context>(relaxed = true)
        viewModel.onLoginClicked(mockContext)
        assertTrue(viewModel.uiState.value.usernameError)
        assertTrue(viewModel.uiState.value.passwordError)

        viewModel.onUsernameChanged("user")
        viewModel.onPasswordChanged("pass")

        assertFalse(viewModel.uiState.value.usernameError)
        assertFalse(viewModel.uiState.value.passwordError)
    }
}
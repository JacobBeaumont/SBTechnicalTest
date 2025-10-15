package com.example.sbtechincaltest.loginScreen

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import com.example.sbtechincaltest.photoScreen.PhotoActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Representation of the UI state for the Login screen
data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val usernameError: Boolean = false,
    val passwordError: Boolean = false
)

class LoginViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState

    fun onUsernameChanged(newUsername: String) {
        // Known "defect", deleting all the text from the input field triggers the error to be shown
        _uiState.value = _uiState.value.copy(
            username = newUsername,
            usernameError = newUsername.isBlank()
        )
    }

    fun onPasswordChanged(newPassword: String) {
        // See above defect
        _uiState.value = _uiState.value.copy(
            password = newPassword,
            passwordError = newPassword.isBlank()
        )
    }

    fun onLoginClicked(context: Context) {
        val current = _uiState.value

        // Notify errors to be shown for the respective input fields if left empty
        _uiState.value = current.copy(
            usernameError = current.username.isBlank(),
            passwordError = current.password.isBlank()
        )

        // If no errors are present for the username and password fields, navigate to the next activity
        if (!_uiState.value.usernameError && !_uiState.value.passwordError) {
            // Better to use a NavController for this, passing context in a viewModel isn't best practice
            val intent = Intent(context, PhotoActivity::class.java)
            context.startActivity(intent)
        }
    }
}
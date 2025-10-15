package com.example.sbtechincaltest.loginScreen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.sbtechincaltest.ui.theme.SBTechnicalTestTheme

class LoginActivity : ComponentActivity() {
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SBTechnicalTestTheme {
                val uiState by viewModel.uiState.collectAsState()
                LoginScreen(
                    uiState = uiState,
                    onUsernameChange = viewModel::onUsernameChanged,
                    onPasswordChange = viewModel::onPasswordChanged,
                    onLoginClick = viewModel::onLoginClicked
                )
            }
        }
    }
}
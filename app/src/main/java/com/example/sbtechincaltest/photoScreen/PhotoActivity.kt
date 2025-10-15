package com.example.sbtechincaltest.photoScreen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.sbtechincaltest.ui.theme.SBTechnicalTestTheme

class PhotoActivity : ComponentActivity() {
    private val viewModel: PhotoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SBTechnicalTestTheme {
                PhotoScreen(viewModel)
            }
        }
    }
}
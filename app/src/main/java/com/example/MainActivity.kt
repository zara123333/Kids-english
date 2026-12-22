package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.WordPopApp
import com.example.ui.theme.WordPopTheme
import com.example.viewmodel.WordPopViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: WordPopViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            WordPopTheme(darkTheme = state.isDarkMode) {
                WordPopApp(viewModel = viewModel)
            }
        }
    }
}

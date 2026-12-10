package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.TokenManager
import com.example.ternakku.ui.theme.TernakApp
import com.example.ternakku.ui.theme.TernakViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val tokenManager = remember { TokenManager(applicationContext) }
                val viewModel: TernakViewModel = viewModel(
                    factory = TernakViewModel.Factory(tokenManager)
                )
                TernakApp(viewModel = viewModel)
            }
        }
    }
}

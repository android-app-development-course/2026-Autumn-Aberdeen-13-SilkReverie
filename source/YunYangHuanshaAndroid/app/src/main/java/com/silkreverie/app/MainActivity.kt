package com.silkreverie.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.silkreverie.app.ui.AppViewModel
import com.silkreverie.app.ui.SilkApp
import com.silkreverie.app.ui.theme.SilkReverieTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SilkReverieTheme {
                val appViewModel: AppViewModel = viewModel()
                SilkApp(appViewModel)
            }
        }
    }
}

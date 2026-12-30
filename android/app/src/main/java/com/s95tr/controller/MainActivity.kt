package com.s95tr.controller

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.s95tr.controller.ui.SoundbarViewModel
import com.s95tr.controller.ui.screens.MainScreen
import com.s95tr.controller.ui.theme.S95TRTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            S95TRTheme {
                val vm: SoundbarViewModel = viewModel()
                MainScreen(viewModel = vm)
            }
        }
    }
}

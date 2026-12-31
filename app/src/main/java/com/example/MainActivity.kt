package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.FormulaFlowRoot
import com.example.ui.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as FormulaFlowApp
        setContent {
            val vm: MainViewModel = viewModel(
                factory = MainViewModel.Factory(app.repository, app.preferencesRepository)
            )
            FormulaFlowRoot(viewModel = vm)
        }
    }
}

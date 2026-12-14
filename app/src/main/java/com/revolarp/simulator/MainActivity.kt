package com.revolarp.simulator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.revolarp.simulator.ui.RevolarpNavHost
import com.revolarp.simulator.ui.theme.RevolarpBlack
import com.revolarp.simulator.ui.theme.RevolarpTheme
import com.revolarp.simulator.viewmodel.MainViewModel
import com.revolarp.simulator.viewmodel.MainViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as RevolarpApp
        setContent {
            RevolarpTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = RevolarpBlack) {
                    val vm: MainViewModel = viewModel(
                        factory = MainViewModelFactory(app.repository)
                    )
                    RevolarpNavHost(vm)
                }
            }
        }
    }
}

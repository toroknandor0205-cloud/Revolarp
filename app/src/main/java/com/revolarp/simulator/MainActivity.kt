package com.revolarp.simulator

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.revolarp.simulator.ui.RevolarpNavHost
import com.revolarp.simulator.ui.screens.LockGate
import com.revolarp.simulator.ui.theme.RevolarpBlack
import com.revolarp.simulator.ui.theme.RevolarpTheme
import com.revolarp.simulator.viewmodel.MainViewModel
import com.revolarp.simulator.viewmodel.MainViewModelFactory

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        } catch (_: Exception) {
            // some OEMs reject FLAG_SECURE; ignore
        }
        enableEdgeToEdge()
        val app = application as RevolarpApp
        setContent {
            RevolarpTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = RevolarpBlack) {
                    var unlocked by remember { mutableStateOf(false) }
                    if (!unlocked) {
                        LockGate(onUnlocked = { unlocked = true })
                    } else {
                        val vm: MainViewModel = viewModel(
                            factory = MainViewModelFactory(app.repository)
                        )
                        RevolarpNavHost(vm)
                    }
                }
            }
        }
    }
}

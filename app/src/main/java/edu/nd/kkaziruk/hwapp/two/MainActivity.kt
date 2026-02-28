package edu.nd.kkaziruk.hwapp.two

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import edu.nd.kkaziruk.hwapp.two.sync.SyncScheduler
import edu.nd.kkaziruk.hwapp.two.ui.MainScreen
import edu.nd.kkaziruk.hwapp.two.ui.MainViewModel
import edu.nd.kkaziruk.hwapp.two.ui.theme.HwAppTwoTheme

class MainActivity : ComponentActivity() {

    private val vm by viewModels<MainViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        SyncScheduler.schedule(this)

        setContent {
            HwAppTwoTheme {
                MainScreen(vm)
            }
        }
    }
}
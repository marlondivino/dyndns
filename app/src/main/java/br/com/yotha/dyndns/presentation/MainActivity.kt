package br.com.yotha.dyndns.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import br.com.yotha.dyndns.presentation.ui.MainScreen
import br.com.yotha.dyndns.presentation.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val vpnPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        // After returning from VPN dialog, the user might have accepted.
        // We can just try to start the service again.
        // The ViewModel will check VpnService.prepare() again.
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: MainViewModel = viewModel()
                    val vpnIntent by viewModel.vpnPermissionIntent.collectAsState()

                    LaunchedEffect(vpnIntent) {
                        vpnIntent?.let {
                            vpnPermissionLauncher.launch(it)
                            viewModel.onVpnPermissionHandled()
                        }
                    }

                    MainScreen(viewModel)
                }
            }
        }
    }
}

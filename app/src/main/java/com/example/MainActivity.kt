package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.NexoraViewModel

/**
 * Standard launcher icon entry point. Hosts the full NEXORA Launcher experience immediately
 * so users can launch, preview, and select NEXORA as their default Home App from Settings.
 */
class MainActivity : ComponentActivity() {

    private val viewModel: NexoraViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NexoraLauncherRoot(viewModel = viewModel, hostActivity = this)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.onHomeButtonPressed()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshSystemState()
    }
}

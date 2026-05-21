package com.milliproductions.upthecount

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.milliproductions.upthecount.data.CategoryStore // Import your CategoryStore database
import com.milliproductions.upthecount.ui.ContentView
import com.milliproductions.upthecount.ui.theme.Theme
import com.milliproductions.upthecount.viewmodels.GameViewModel

class MainActivity : ComponentActivity() {

    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🛠️ INITIALIZE YOUR CATEGORY STORE DATABASE HERE:
        // Pass your application context to CategoryStore so it can load database JSONs/Assets
        CategoryStore.initialize(applicationContext)

        setContent {
            Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ContentView(vm = gameViewModel)
                }
            }
        }
    }
}
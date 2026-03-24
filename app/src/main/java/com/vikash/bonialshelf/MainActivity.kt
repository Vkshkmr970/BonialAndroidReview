package com.vikash.bonialshelf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.vikash.bonialshelf.presentation.BrochureShelfScreen
import com.vikash.bonialshelf.presentation.theme.BonialShelfTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BonialShelfTheme {
                BrochureShelfScreen()
            }
        }
    }
}

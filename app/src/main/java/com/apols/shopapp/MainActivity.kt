package com.apols.shopapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.apols.shopapp.app.presentation.navigation.ShopManagerNavHost
import com.apols.shopapp.ui.theme.ShopManagerTheme
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.init
import io.github.vinceglb.filekit.manualFileKitCoreInitialization

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        FileKit.manualFileKitCoreInitialization(this)
        FileKit.init(this)
        setContent {
            ShopManagerTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ShopManagerNavHost()
                }
            }
        }
    }
}
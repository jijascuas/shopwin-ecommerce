package com.shopwin.ecommerce

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.shopwin.ecommerce.ui.ShopwinApp
import com.shopwin.ecommerce.ui.ShopwinViewModel
import com.shopwin.ecommerce.ui.theme.ShopwinTheme

class MainActivity : ComponentActivity() {
    private val viewModel: ShopwinViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShopwinTheme {
                ShopwinApp(viewModel = viewModel)
            }
        }
    }
}

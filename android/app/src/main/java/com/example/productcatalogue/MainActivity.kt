package com.example.productcatalogue

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import dagger.hilt.android.AndroidEntryPoint
import com.example.productcatalogue.presentation.CatalogueApp
import com.example.productcatalogue.presentation.theme.CatalogueTheme
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val localNetworkPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->

            if (isGranted) {
                showCatalogue()
            } else {
                Toast.makeText(
                    this,
                    "Local network permission is required to load the catalogue.",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        checkLocalNetworkPermission()
    }

    private fun checkLocalNetworkPermission() {
        // Android 17 (API 37) requires this permission.
        // Older Android versions don't need it.
        if (Build.VERSION.SDK_INT >= 37) {

            val permissionGranted =
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_LOCAL_NETWORK
                ) == PackageManager.PERMISSION_GRANTED

            if (!permissionGranted) {
                localNetworkPermissionLauncher.launch(
                    Manifest.permission.ACCESS_LOCAL_NETWORK
                )
                return
            }
        }

        showCatalogue()
    }

    private fun showCatalogue() {
        setContent {
            CatalogueTheme {
                CatalogueApp()
            }
        }
    }
}


package com.example.blogreadervrid

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

object CheckNetwork {
    @Composable
    fun isInternetAvailable(): Boolean {
        val context = LocalContext.current
        var isInternetAvailable by remember { mutableStateOf(false) }

        DisposableEffect(Unit) {
            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    isInternetAvailable = true
                }

                override fun onLost(network: Network) {
                    isInternetAvailable = false
                }
            }

            val request = NetworkRequest.Builder().build()
            connectivityManager.registerNetworkCallback(request, callback)

            onDispose {
                connectivityManager.unregisterNetworkCallback(callback)
            }
        }

        return isInternetAvailable
    }
}

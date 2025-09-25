package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log

class NetworkMonitor(private val context: Context, private val callback: NetworkCallback) {
    interface NetworkCallback {
        fun onNetworkAvailable()
        fun onNetworkLost()
    }
    private var isNetworkAvailable: Boolean = false

    private var connectivityManager: ConnectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private lateinit var networkCallback: ConnectivityManager.NetworkCallback

    fun startNetworkCallback() {
        Log.e("TAG", "startNetworkCallback:::++++::::" )
        networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                Log.e("TAG", "onavailable::::::::" )
                callback.onNetworkAvailable()
                isNetworkAvailable = true
            }

            override fun onLost(network: Network) {
                Log.e("TAG", "onLost::::::::" )
                callback.onNetworkLost()
                isNetworkAvailable = false
            }
        }

        val networkRequest = NetworkRequest.Builder().build()
        Log.e("TAG", "startNetworkCallback::::+++++:::")
        connectivityManager.registerNetworkCallback(networkRequest, networkCallback)
        checkInitialNetworkState()
    }

    fun stopNetworkCallback() {
        if (::networkCallback.isInitialized) {
            connectivityManager.unregisterNetworkCallback(networkCallback)
        }
    }

    private fun checkInitialNetworkState() {
        Log.e("TAG", "checkInitialNetworkState:::::::11111111::::::")
        val network = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(network)
        if (capabilities != null && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
            callback.onNetworkAvailable()
        } else {
            callback.onNetworkLost()
        }
    }



}

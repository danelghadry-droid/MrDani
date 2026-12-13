package com.example.bridge

import android.util.Log

interface AndroidVpnEngine {
    fun connect(selectedConfig: String): Boolean
    fun disconnect(): Boolean
}

object AndroidVPN : AndroidVpnEngine {

    private const val TAG = "AndroidVPNBridge"

    @Volatile
    var externalEngineHook: AndroidVpnEngine? = null

    @Volatile
    var isTunnelActive: Boolean = false
        private set

    @Volatile
    var activeConfigUri: String? = null
        private set

    @Volatile
    var lastBridgeActionLog: String = "آماده فراخوانی AndroidVPN.connect(selectedConfig)"
        private set

    override fun connect(selectedConfig: String): Boolean {
        activeConfigUri = selectedConfig
        isTunnelActive = true
        val protocolScheme = selectedConfig.substringBefore("://", "tunnel").lowercase()
        val serverTag = selectedConfig.substringAfterLast("#", "Server")
        lastBridgeActionLog = "AndroidVPN.connect($protocolScheme://...#$serverTag)"
        Log.i(TAG, "AndroidVPN.connect invoked with config: $selectedConfig")
        return externalEngineHook?.connect(selectedConfig) ?: true
    }

    override fun disconnect(): Boolean {
        isTunnelActive = false
        lastBridgeActionLog = "AndroidVPN.disconnect()"
        Log.i(TAG, "AndroidVPN.disconnect invoked")
        return externalEngineHook?.disconnect() ?: true
    }
}

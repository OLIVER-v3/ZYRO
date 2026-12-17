package com.zyro.vpn.vpn

import android.net.VpnService
import android.content.Intent
import android.os.ParcelFileDescriptor
import android.util.Log

/**
 * Android VPN permission/service lifecycle shell.
 * Connect a verified sing-box libbox runtime here before enabling production tunnel use.
 */
class ZyroVpnService : VpnService() {
    private var tun: ParcelFileDescriptor? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                Log.i(TAG, "Start requested. VPN core adapter is not connected in this starter.")
                // TODO: create libbox service and route its TUN descriptor through this VpnService.
            }
            ACTION_STOP -> stopTunnel()
        }
        return START_NOT_STICKY
    }

    private fun stopTunnel() {
        runCatching { tun?.close() }
        tun = null
        stopSelf()
    }

    override fun onDestroy() {
        stopTunnel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.zyro.vpn.START"
        const val ACTION_STOP = "com.zyro.vpn.STOP"
        private const val TAG = "ZYRO-VPN"
    }
}

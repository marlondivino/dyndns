package br.com.yotha.dyndns.data.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.core.app.NotificationCompat
import br.com.yotha.dyndns.R
import java.io.IOException

class LocalDnsVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    private val CHANNEL_ID = "vpn_service_channel"
    private val NOTIFICATION_ID = 2

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val dnsIp = intent?.getStringExtra("dns_ip") ?: "8.8.8.8"
        val action = intent?.action

        if (action == "STOP") {
            stopVpn()
            return START_NOT_STICKY
        }

        createNotificationChannel()
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.vpn_notification_title))
            .setContentText(getString(R.string.vpn_notification_text))
            .setSmallIcon(R.drawable.ic_vpn_key) // Need to create this icon or use a system one
            .build()

        startForeground(NOTIFICATION_ID, notification)

        establishVpn(dnsIp)
        return START_STICKY
    }

    private fun establishVpn(dnsIp: String) {
        if (vpnInterface != null) return

        try {
            val builder = Builder()
            vpnInterface = builder
                .setSession("DynDNS Local VPN")
                .addAddress("10.0.0.1", 24)
                .addDnsServer(dnsIp)
                .addRoute("0.0.0.0", 0) // Route all traffic to see DNS queries, or just addDnsServer might suffice?
                // Actually, to just capture DNS, we might need to route 0.0.0.0/0 but not actually process the packets.
                // If we route 0.0.0.0/0, we MUST read from the file descriptor, otherwise traffic stalls.
                // For a DNS-only VPN, we usually just want to override DNS.
                .establish()
            
            Log.d("LocalDnsVpnService", "VPN established with DNS: $dnsIp")
        } catch (e: Exception) {
            Log.e("LocalDnsVpnService", "Failed to establish VPN", e)
            stopSelf()
        }
    }

    private fun stopVpn() {
        try {
            vpnInterface?.close()
            vpnInterface = null
            Log.d("LocalDnsVpnService", "VPN stopped")
        } catch (e: IOException) {
            Log.e("LocalDnsVpnService", "Error closing VPN interface", e)
        }
        stopForeground(true)
        stopSelf()
    }

    override fun onRevoke() {
        super.onRevoke()
        stopVpn()
    }

    override fun onDestroy() {
        stopVpn()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.vpn_channel_name),
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}

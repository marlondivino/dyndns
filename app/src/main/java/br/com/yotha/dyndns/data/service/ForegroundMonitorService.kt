package br.com.yotha.dyndns.data.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import br.com.yotha.dyndns.R
import br.com.yotha.dyndns.data.repository.PreferencesManager
import kotlinx.coroutines.*

class ForegroundMonitorService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.Default + Job())
    private var monitorJob: Job? = null
    private lateinit var usageDetector: AppUsageDetector
    private lateinit var prefsManager: PreferencesManager

    private val CHANNEL_ID = "monitor_service_channel"
    private val NOTIFICATION_ID = 1

    private var isVpnActive = false

    override fun onCreate() {
        super.onCreate()
        usageDetector = AppUsageDetector(this)
        prefsManager = PreferencesManager(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == "STOP") {
            stopMonitoring()
            return START_NOT_STICKY
        }

        startForegroundService()
        startMonitoring()
        return START_STICKY
    }

    private fun startForegroundService() {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.monitor_notification_title))
            .setContentText(getString(R.string.monitor_notification_text))
            .setSmallIcon(R.drawable.ic_vpn_key)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        startForeground(NOTIFICATION_ID, notification)
    }

    private fun startMonitoring() {
        if (monitorJob?.isActive == true) return

        monitorJob = serviceScope.launch {
            while (isActive) {
                val config = prefsManager.getConfig()
                if (!config.isMonitoringActive) {
                    stopMonitoring()
                    break
                }

                val currentApp = usageDetector.getForegroundApp()
                Log.d("ForegroundMonitor", "Current foreground app: $currentApp")

                if (currentApp == config.targetPackage && config.targetPackage.isNotEmpty()) {
                    if (!isVpnActive) {
                        startVpn(config.dnsIp)
                    }
                } else {
                    if (isVpnActive) {
                        stopVpn()
                    }
                }

                delay(500) // 500ms as requested
            }
        }
    }

    private fun startVpn(dnsIp: String) {
        val intent = Intent(this, LocalDnsVpnService::class.java).apply {
            putExtra("dns_ip", dnsIp)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        isVpnActive = true
    }

    private fun stopVpn() {
        val intent = Intent(this, LocalDnsVpnService::class.java).apply {
            action = "STOP"
        }
        startService(intent)
        isVpnActive = false
    }

    private fun stopMonitoring() {
        monitorJob?.cancel()
        stopVpn()
        stopForeground(true)
        stopSelf()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.monitor_channel_name),
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}

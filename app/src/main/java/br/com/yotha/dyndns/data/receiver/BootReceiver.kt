package br.com.yotha.dyndns.data.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import br.com.yotha.dyndns.data.repository.PreferencesManager
import br.com.yotha.dyndns.data.service.ForegroundMonitorService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefsManager = PreferencesManager(context)
            val config = prefsManager.getConfig()
            
            if (config.isMonitoringActive) {
                val serviceIntent = Intent(context, ForegroundMonitorService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent)
                } else {
                    context.startService(serviceIntent)
                }
            }
        }
    }
}

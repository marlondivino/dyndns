package br.com.yotha.dyndns.data.repository

import android.content.Context
import android.content.SharedPreferences
import br.com.yotha.dyndns.domain.model.AppMonitoringConfig

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("dyndns_prefs", Context.MODE_PRIVATE)

    fun saveConfig(config: AppMonitoringConfig) {
        prefs.edit().apply {
            putString("target_package", config.targetPackage)
            putString("dns_ip", config.dnsIp)
            putBoolean("monitoring_active", config.isMonitoringActive)
            apply()
        }
    }

    fun getConfig(): AppMonitoringConfig {
        return AppMonitoringConfig(
            targetPackage = prefs.getString("target_package", "") ?: "",
            dnsIp = prefs.getString("dns_ip", "8.8.8.8") ?: "8.8.8.8",
            isMonitoringActive = prefs.getBoolean("monitoring_active", false)
        )
    }
}

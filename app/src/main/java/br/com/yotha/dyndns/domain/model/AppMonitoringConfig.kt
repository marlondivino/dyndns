package br.com.yotha.dyndns.domain.model

data class AppMonitoringConfig(
    val targetPackage: String = "",
    val dnsIp: String = "8.8.8.8",
    val isMonitoringActive: Boolean = false
)

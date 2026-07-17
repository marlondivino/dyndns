package br.com.yotha.dyndns.presentation.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.yotha.dyndns.data.repository.PreferencesManager
import br.com.yotha.dyndns.data.service.ForegroundMonitorService
import br.com.yotha.dyndns.domain.model.AppMonitoringConfig
import br.com.yotha.dyndns.domain.model.VpnStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsManager = PreferencesManager(application)

    private val _uiState = MutableStateFlow(AppMonitoringConfig())
    val uiState: StateFlow<AppMonitoringConfig> = _uiState.asStateFlow()

    private val _vpnStatus = MutableStateFlow(VpnStatus.IDLE)
    val vpnStatus: StateFlow<VpnStatus> = _vpnStatus.asStateFlow()

    private val _vpnPermissionIntent = MutableStateFlow<Intent?>(null)
    val vpnPermissionIntent: StateFlow<Intent?> = _vpnPermissionIntent.asStateFlow()

    init {
        _uiState.value = prefsManager.getConfig()
        updateStatus()
    }

    fun onTargetPackageChange(newPackage: String) {
        _uiState.value = _uiState.value.copy(targetPackage = newPackage)
    }

    fun onDnsIpChange(newIp: String) {
        _uiState.value = _uiState.value.copy(dnsIp = newIp)
    }

    fun onVpnPermissionHandled() {
        _vpnPermissionIntent.value = null
    }

    fun toggleMonitoring() {
        val newState = !_uiState.value.isMonitoringActive
        
        if (newState) {
            val vpnIntent = android.net.VpnService.prepare(getApplication())
            if (vpnIntent != null) {
                _vpnPermissionIntent.value = vpnIntent
                return
            }
        }

        _uiState.value = _uiState.value.copy(isMonitoringActive = newState)
        prefsManager.saveConfig(_uiState.value)
        
        if (newState) {
            startService()
        } else {
            stopService()
        }
        updateStatus()
    }

    private fun startService() {
        val intent = Intent(getApplication(), ForegroundMonitorService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getApplication<Application>().startForegroundService(intent)
        } else {
            getApplication<Application>().startService(intent)
        }
    }

    private fun stopService() {
        val intent = Intent(getApplication(), ForegroundMonitorService::class.java).apply {
            action = "STOP"
        }
        getApplication<Application>().startService(intent)
    }

    fun updateStatus() {
        viewModelScope.launch {
            if (!hasUsageStatsPermission()) {
                _vpnStatus.value = VpnStatus.MISSING_PERMISSIONS
            } else if (_uiState.value.isMonitoringActive) {
                _vpnStatus.value = VpnStatus.MONITORING
            } else {
                _vpnStatus.value = VpnStatus.IDLE
            }
        }
    }

    private fun hasUsageStatsPermission(): Boolean {
        val appOps = getApplication<Application>().getSystemService(Context.APP_OPS_SERVICE) as android.app.AppOpsManager
        val mode = appOps.checkOpNoThrow(
            android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            getApplication<Application>().packageName
        )
        return mode == android.app.AppOpsManager.MODE_ALLOWED
    }
}

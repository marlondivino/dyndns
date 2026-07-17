package br.com.yotha.dyndns.presentation.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import br.com.yotha.dyndns.R
import br.com.yotha.dyndns.domain.model.VpnStatus
import br.com.yotha.dyndns.presentation.viewmodel.MainViewModel

@Composable
fun MainScreen(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val vpnStatus by viewModel.vpnStatus.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium
        )

        StatusIndicator(vpnStatus, uiState.targetPackage, uiState.dnsIp)

        OutlinedTextField(
            value = uiState.dnsIp,
            onValueChange = { viewModel.onDnsIpChange(it) },
            label = { Text(stringResource(R.string.label_dns_ip)) },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = uiState.targetPackage,
            onValueChange = { viewModel.onTargetPackageChange(it) },
            label = { Text(stringResource(R.string.label_target_package)) },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { viewModel.toggleMonitoring() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (uiState.isMonitoringActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        ) {
            Text(
                if (uiState.isMonitoringActive) stringResource(R.string.btn_stop_monitor)
                else stringResource(R.string.btn_start_monitor)
            )
        }

        if (vpnStatus == VpnStatus.MISSING_PERMISSIONS) {
            Button(
                onClick = {
                    context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.btn_grant_usage_access))
            }
        }
    }

    // Update status when screen is visible
    LaunchedEffect(Unit) {
        viewModel.updateStatus()
    }
}

@Composable
fun StatusIndicator(status: VpnStatus, targetApp: String, dns: String) {
    val statusText = when (status) {
        VpnStatus.IDLE -> stringResource(R.string.status_idle)
        VpnStatus.MONITORING -> stringResource(R.string.status_monitoring, targetApp)
        VpnStatus.VPN_ACTIVE -> stringResource(R.string.status_vpn_active, dns)
        VpnStatus.MISSING_PERMISSIONS -> stringResource(R.string.status_missing_permissions)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = when (status) {
                VpnStatus.VPN_ACTIVE -> MaterialTheme.colorScheme.primaryContainer
                VpnStatus.MISSING_PERMISSIONS -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            Text(text = statusText, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.LocalStrings
import com.example.model.ActiveNetworkStatus
import com.example.model.ScannedWifiNetwork
import com.example.model.ScannerUiState
import com.example.model.SecurityRiskLevel
import com.example.model.SignalQuality
import com.example.model.TransportType
import com.example.ui.components.CyberCard
import com.example.ui.components.MetricTile
import com.example.ui.components.RadarPulseRing
import com.example.ui.components.SignalBarsIndicator
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBgDeep
import com.example.ui.theme.CyberBorderSubtle
import com.example.ui.theme.CyberRed
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ScannerScreen(
    scannerState: ScannerUiState,
    activeStatus: ActiveNetworkStatus,
    onTriggerScan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    var showKotlinGuide by remember { mutableStateOf(false) }

    val permissionsToRequest = remember {
        buildList {
            add(Manifest.permission.ACCESS_FINE_LOCATION)
            add(Manifest.permission.ACCESS_COARSE_LOCATION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.NEARBY_WIFI_DEVICES)
            }
        }.toTypedArray()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        onTriggerScan()
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 920.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header & Scan CTA
            item {
                CyberCard(accentColor = NeonGreen) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadarPulseRing(
                            isActive = scannerState is ScannerUiState.Scanning,
                            accentColor = NeonGreen
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.scannerHeaderTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = strings.scannerHeaderSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            if (!activeStatus.isLocationPermissionGranted) {
                                permissionLauncher.launch(permissionsToRequest)
                            } else {
                                onTriggerScan()
                            }
                        },
                        enabled = scannerState !is ScannerUiState.Scanning,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreen,
                            contentColor = CyberBgDeep
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("wifi_scan_button")
                    ) {
                        if (scannerState is ScannerUiState.Scanning) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = CyberBgDeep,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(strings.scanningInProgress)
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Radar,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.scanNowButton)
                        }
                    }
                }
            }

            // Active WiFi Link Summary
            item {
                val activeColor = if (activeStatus.transportType == TransportType.WIFI) {
                    NeonGreen
                } else {
                    ElectricBlue
                }
                CyberCard(accentColor = activeColor) {
                    Text(
                        text = strings.activeConnectionSection,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricTile(
                            label = strings.activeNetworkLabel,
                            value = activeStatus.ssid ?: if (activeStatus.transportType == TransportType.WIFI) {
                                strings.ssidProtectedLabel
                            } else {
                                "—"
                            },
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = strings.securityProtocolLabel,
                            value = activeStatus.securityProtocol ?: "—",
                            valueColor = ElectricBlue,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // State-specific honest output
            when (scannerState) {
                is ScannerUiState.PermissionRequired -> {
                    item {
                        DiagnosticActionCard(
                            icon = Icons.Filled.Lock,
                            title = strings.permissionRequiredTitle,
                            body = strings.permissionRequiredBody,
                            accent = CyberAmber,
                            buttonText = strings.grantLocationPermButton,
                            buttonTag = "grant_location_perm_button",
                            onAction = { permissionLauncher.launch(permissionsToRequest) }
                        )
                    }
                }
                is ScannerUiState.WifiDisabled -> {
                    item {
                        DiagnosticActionCard(
                            icon = Icons.Filled.WifiOff,
                            title = strings.wifiDisabledTitle,
                            body = strings.wifiDisabledBody,
                            accent = CyberRed,
                            buttonText = strings.openWifiSettingsButton,
                            buttonTag = "open_wifi_settings_button",
                            onAction = {
                                context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
                            }
                        )
                    }
                }
                is ScannerUiState.LocationDisabled -> {
                    item {
                        DiagnosticActionCard(
                            icon = Icons.Filled.LocationOff,
                            title = strings.locationDisabledTitle,
                            body = strings.locationDisabledBody,
                            accent = CyberAmber,
                            buttonText = strings.openLocationSettingsButton,
                            buttonTag = "open_location_settings_button",
                            onAction = {
                                context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                            }
                        )
                    }
                }
                is ScannerUiState.Ready -> {
                    if (scannerState.scanThrottled) {
                        item {
                            CyberCard(accentColor = CyberAmber) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.WarningAmber,
                                        contentDescription = null,
                                        tint = CyberAmber,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = strings.scanThrottledNotice,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberAmber
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "${strings.nearbyNetworksSection} (${scannerState.networks.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }

                    if (scannerState.networks.isEmpty()) {
                        item {
                            CyberCard(accentColor = ElectricBlue) {
                                Text(
                                    text = strings.noNetworksAvailableTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ElectricBlue
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = strings.noNetworksAvailableBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    } else {
                        items(scannerState.networks) { network ->
                            ScannedNetworkCard(network = network)
                        }
                    }
                }
                is ScannerUiState.Error -> {
                    item {
                        CyberCard(accentColor = CyberRed) {
                            Text(
                                text = scannerState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CyberRed
                            )
                        }
                    }
                }
                ScannerUiState.Idle, ScannerUiState.Scanning -> Unit
            }

            // Android Permission & Hardware Limitations Card
            item {
                CyberCard(accentColor = ElectricBlue) {
                    Text(
                        text = strings.hardwareLimitationTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = ElectricBlue
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    strings.hardwareLimitationBullets.forEach { bullet ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "•",
                                color = NeonGreen,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = bullet,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Native Kotlin Implementation Reference Card
            item {
                CyberCard(
                    accentColor = NeonGreen,
                    onClick = { showKotlinGuide = !showKotlinGuide }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Code,
                                contentDescription = null,
                                tint = NeonGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = strings.kotlinGuideTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = strings.kotlinGuideSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Icon(
                            imageVector = if (showKotlinGuide) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            tint = NeonGreen
                        )
                    }

                    AnimatedVisibility(visible = showKotlinGuide) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CyberBgDeep)
                                    .border(1.dp, CyberBorderSubtle, RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = """
                                        val wm = context.getSystemService(WifiManager::class.java)
                                        val cm = context.getSystemService(ConnectivityManager::class.java)
                                        // Requires ACCESS_FINE_LOCATION + Location Services ON
                                        val caps = cm.getNetworkCapabilities(cm.activeNetwork)
                                        val wifiInfo = caps?.transportInfo as? WifiInfo
                                        val results = wm.scanResults // throttled 4x / 2 min
                                    """.trimIndent(),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = JetBrainsMonoFamily
                                    ),
                                    color = NeonGreen
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun DiagnosticActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String,
    accent: androidx.compose.ui.graphics.Color,
    buttonText: String,
    buttonTag: String,
    onAction: () -> Unit
) {
    CyberCard(accentColor = accent) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = accent
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onAction,
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag(buttonTag)
        ) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = buttonText)
        }
    }
}

@Composable
private fun ScannedNetworkCard(network: ScannedWifiNetwork) {
    val strings = LocalStrings.current
    val riskColor = when (network.securityRiskLevel) {
        SecurityRiskLevel.SECURE -> NeonGreen
        SecurityRiskLevel.MODERATE -> ElectricBlue
        SecurityRiskLevel.WEAK -> CyberRed
    }
    val qualityLabel = when (network.signalQuality) {
        SignalQuality.EXCELLENT -> strings.signalQualityExcellent
        SignalQuality.GOOD -> strings.signalQualityGood
        SignalQuality.FAIR -> strings.signalQualityFair
        SignalQuality.WEAK -> strings.signalQualityWeak
    }

    CyberCard(accentColor = riskColor) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (network.isHidden) strings.hiddenSsidLabel else network.ssid,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                StatusPill(text = network.securityType, accentColor = riskColor)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                SignalBarsIndicator(
                    signalPercent = network.signalPercent,
                    accentColor = riskColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${network.rssiDbm} dBm • $qualityLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricTile(
                label = strings.bandLabel,
                value = network.bandLabel,
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                label = strings.channelLabel,
                value = if (network.channel > 0) "CH ${network.channel}" else "—",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

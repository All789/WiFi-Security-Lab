package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.WifiFind
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.LocalStrings
import com.example.model.ActiveNetworkStatus
import com.example.model.TransportType
import com.example.ui.components.CyberCard
import com.example.ui.components.LiveIndicatorDot
import com.example.ui.components.MetricTile
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBgCard
import com.example.ui.theme.CyberBgCardElevated
import com.example.ui.theme.CyberBgDeep
import com.example.ui.theme.CyberBorderGlow
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.CyberRed
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DashboardScreen(
    networkStatus: ActiveNetworkStatus,
    onRefreshNetwork: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenPasswordTester: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenLab: () -> Unit,
    onOpenReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current

    val statusText = when (networkStatus.transportType) {
        TransportType.WIFI ->
            if (networkStatus.isSsidRedacted) strings.statusRestricted else strings.statusConnectedWifi
        TransportType.CELLULAR -> strings.statusConnectedCellular
        TransportType.OTHER -> strings.statusConnectedWifi
        TransportType.NONE -> strings.statusDisconnected
    }

    val statusColor = when (networkStatus.transportType) {
        TransportType.WIFI -> if (networkStatus.isSsidRedacted) CyberAmber else NeonGreen
        TransportType.CELLULAR -> ElectricBlue
        TransportType.OTHER -> ElectricBlue
        TransportType.NONE -> CyberRed
    }

    val ssidDisplay = when {
        networkStatus.transportType != TransportType.WIFI -> "—"
        networkStatus.ssid != null -> networkStatus.ssid
        else -> strings.ssidProtectedLabel
    }

    val bandDisplay = networkStatus.frequencyMhz?.let { freq ->
        when {
            freq in 2400..2500 -> "2.4 GHz"
            freq in 4900..5900 -> "5 GHz"
            freq >= 5925 -> "6 GHz"
            else -> "$freq MHz"
        }
    } ?: "—"

    val rssiDisplay = networkStatus.rssiDbm?.let { "$it dBm" } ?: "—"
    val protocolDisplay = networkStatus.securityProtocol ?: "—"

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 640.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 920.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Banner with WiFi Security Lab logo
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, CyberBorderGlow, RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        CyberBgDeep.copy(alpha = 0.94f),
                                        CyberBgDeep.copy(alpha = 0.72f),
                                        CyberBgDeep.copy(alpha = 0.35f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_app_logo),
                            contentDescription = strings.appName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.5.dp, NeonGreen.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            StatusPill(
                                text = "ANDROID NATIVE LAB",
                                accentColor = NeonGreen
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = strings.appName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = strings.appTagline,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Network Security Status Card
            item {
                CyberCard(accentColor = statusColor) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            LiveIndicatorDot(color = statusColor)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.networkStatusTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onRefreshNetwork,
                            modifier = Modifier.testTag("dashboard_refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = strings.refreshStatus,
                                tint = ElectricBlue
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    StatusPill(text = statusText, accentColor = statusColor)
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricTile(
                            label = strings.activeNetworkLabel,
                            value = ssidDisplay,
                            valueColor = if (networkStatus.ssid != null) NeonGreen else TextSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = strings.securityProtocolLabel,
                            value = protocolDisplay,
                            valueColor = ElectricBlue,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricTile(
                            label = strings.signalLabel,
                            value = rssiDisplay,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = strings.frequencyLabel,
                            value = bandDisplay,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Section Title
            item {
                Column {
                    Text(
                        text = strings.modulesTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = strings.quickLaunchDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // Modules Grid / Stack
            item {
                val cards = listOf(
                    ModuleItem(
                        title = strings.cardScannerTitle,
                        subtitle = strings.cardScannerSubtitle,
                        icon = Icons.Filled.WifiFind,
                        accent = NeonGreen,
                        tag = "card_wifi_scanner",
                        onClick = onOpenScanner
                    ),
                    ModuleItem(
                        title = strings.cardPasswordTitle,
                        subtitle = strings.cardPasswordSubtitle,
                        icon = Icons.Filled.Password,
                        accent = ElectricBlue,
                        tag = "card_password_tester",
                        onClick = onOpenPasswordTester
                    ),
                    ModuleItem(
                        title = strings.cardGuideTitle,
                        subtitle = strings.cardGuideSubtitle,
                        icon = Icons.Filled.Security,
                        accent = CyberAmber,
                        tag = "card_wpa_guide",
                        onClick = onOpenGuide
                    ),
                    ModuleItem(
                        title = strings.cardLabTitle,
                        subtitle = strings.cardLabSubtitle,
                        icon = Icons.Filled.BugReport,
                        accent = CyberPurple,
                        tag = "card_demo_lab",
                        onClick = onOpenLab
                    ),
                    ModuleItem(
                        title = strings.cardReportTitle,
                        subtitle = strings.cardReportSubtitle,
                        icon = Icons.Filled.Assessment,
                        accent = NeonGreen,
                        tag = "card_security_report",
                        onClick = onOpenReport
                    )
                )

                if (isWide) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        cards.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { item ->
                                    ModuleActionCard(
                                        item = item,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        cards.forEach { item ->
                            ModuleActionCard(item = item)
                        }
                    }
                }
            }

            // Android Hardware & Native Transparency Card
            item {
                CyberCard(
                    accentColor = ElectricBlue,
                    containerColor = CyberBgCardElevated.copy(alpha = 0.6f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.androidRuntimeNoticeTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = ElectricBlue
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = strings.androidRuntimeNoticeBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    if (networkStatus.lastCheckedFormatted.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Last telemetry sync: ${networkStatus.lastCheckedFormatted}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

private data class ModuleItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
private fun ModuleActionCard(
    item: ModuleItem,
    modifier: Modifier = Modifier
) {
    CyberCard(
        modifier = modifier.testTag(item.tag),
        accentColor = item.accent,
        onClick = item.onClick,
        containerColor = CyberBgCard
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(item.accent.copy(alpha = 0.14f))
                    .border(1.dp, item.accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = item.accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = item.title,
                tint = item.accent,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

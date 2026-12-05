package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.localization.LocalStrings
import com.example.model.ActiveNetworkStatus
import com.example.model.TransportType
import com.example.ui.components.CyberCard
import com.example.ui.components.MetricTile
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBgDeep
import com.example.ui.theme.CyberBorderSubtle
import com.example.ui.theme.CyberRed
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SecurityGuideScreen(
    activeStatus: ActiveNetworkStatus,
    checklist: List<Boolean>,
    onToggleChecklist: (Int, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val checkedCount = checklist.count { it }
    val checklistPercent = if (checklist.isNotEmpty()) {
        (checkedCount * 100) / checklist.size
    } else 0

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 920.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                CyberCard(accentColor = CyberAmber) {
                    Text(
                        text = strings.guideHeaderTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.guideHeaderSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // Live Device Security Assessment
            item {
                val isWifi = activeStatus.transportType == TransportType.WIFI
                val accent = if (isWifi && activeStatus.securityRatingHigh == true) {
                    NeonGreen
                } else if (isWifi) {
                    CyberAmber
                } else {
                    ElectricBlue
                }

                CyberCard(accentColor = accent) {
                    Text(
                        text = strings.currentConnectionAuditTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    if (isWifi) {
                        Text(
                            text = strings.auditReadyWifi,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricTile(
                                label = strings.activeNetworkLabel,
                                value = activeStatus.ssid ?: strings.ssidProtectedLabel,
                                modifier = Modifier.weight(1f)
                            )
                            MetricTile(
                                label = strings.securityProtocolLabel,
                                value = activeStatus.securityProtocol ?: "—",
                                valueColor = accent,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Text(
                            text = strings.auditNoWifi,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Protocol Comparison Section
            item {
                Text(
                    text = strings.protocolComparisonTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }

            item {
                ProtocolCard(
                    title = strings.wpa3Title,
                    badge = strings.wpa3Badge,
                    points = strings.wpa3Points,
                    icon = Icons.Filled.VerifiedUser,
                    accent = NeonGreen
                )
            }

            item {
                ProtocolCard(
                    title = strings.wpa2Title,
                    badge = strings.wpa2Badge,
                    points = strings.wpa2Points,
                    icon = Icons.Filled.Shield,
                    accent = ElectricBlue
                )
            }

            item {
                ProtocolCard(
                    title = strings.legacyWeakTitle,
                    badge = strings.legacyWeakBadge,
                    points = strings.legacyWeakPoints,
                    icon = Icons.Filled.GppBad,
                    accent = CyberRed
                )
            }

            // Common Router Misconfigurations
            item {
                CyberCard(accentColor = CyberAmber) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = null,
                            tint = CyberAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.commonWeaknessesTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberAmber
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    strings.weaknessesList.forEach { (title, detail) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(CyberBgDeep.copy(alpha = 0.7f))
                                .border(1.dp, CyberBorderSubtle, RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Personal Router Hardening Checklist
            item {
                CyberCard(accentColor = NeonGreen) {
                    Text(
                        text = strings.routerChecklistTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = strings.routerChecklistSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.routerScoreLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary
                        )
                        StatusPill(
                            text = "$checkedCount / ${checklist.size} ($checklistPercent%)",
                            accentColor = if (checklistPercent >= 70) NeonGreen else CyberAmber
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { checklistPercent / 100f },
                        color = if (checklistPercent >= 70) NeonGreen else CyberAmber,
                        trackColor = CyberBgDeep,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    strings.routerChecklistItems.forEachIndexed { index, label ->
                        val isChecked = checklist.getOrElse(index) { false }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onToggleChecklist(index, !isChecked) }
                                .padding(vertical = 4.dp, horizontal = 2.dp)
                                .testTag("router_checklist_item_$index"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { onToggleChecklist(index, it) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = NeonGreen,
                                    uncheckedColor = TextSecondary,
                                    checkmarkColor = CyberBgDeep
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isChecked) TextPrimary else TextSecondary
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun ProtocolCard(
    title: String,
    badge: String,
    points: List<String>,
    icon: ImageVector,
    accent: Color
) {
    CyberCard(accentColor = accent) {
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
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusPill(text = badge, accentColor = accent)
        }
        Spacer(modifier = Modifier.height(10.dp))
        points.forEach { pt ->
            Row(
                modifier = Modifier.padding(vertical = 3.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "•",
                    color = accent,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = pt,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.localization.LocalStrings
import com.example.model.ActiveNetworkStatus
import com.example.model.PasswordAssessment
import com.example.model.SecurityGrade
import com.example.model.StrengthTier
import com.example.model.TransportType
import com.example.ui.components.AnimatedCircularScoreGauge
import com.example.ui.components.CyberCard
import com.example.ui.components.MetricTile
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBgDeep
import com.example.ui.theme.CyberRed
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SecurityReportScreen(
    activeStatus: ActiveNetworkStatus,
    passwordAssessment: PasswordAssessment,
    routerChecklist: List<Boolean>,
    reportTimestamp: String,
    overallScore: Int,
    overallGrade: SecurityGrade,
    onRefreshAudit: () -> Unit,
    onOpenPasswordTester: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val context = LocalContext.current

    val gradeColor = when (overallGrade) {
        SecurityGrade.A -> NeonGreen
        SecurityGrade.B -> ElectricBlue
        SecurityGrade.C -> CyberAmber
        SecurityGrade.D -> CyberRed
    }
    val ratingText = when (overallGrade) {
        SecurityGrade.A -> strings.ratingExcellent
        SecurityGrade.B -> strings.ratingGood
        SecurityGrade.C -> strings.ratingModerate
        SecurityGrade.D -> strings.ratingNeedsAttention
    }

    val recommendations = buildList {
        if (activeStatus.transportType == TransportType.WIFI && activeStatus.securityRatingHigh != true) {
            add(strings.wpa3Points.first())
        }
        if (passwordAssessment.tier == StrengthTier.EMPTY ||
            passwordAssessment.tier == StrengthTier.WEAK ||
            passwordAssessment.tier == StrengthTier.FAIR
        ) {
            add(strings.suggestionLength)
        }
        if (routerChecklist.getOrElse(1) { false }.not()) {
            add(strings.routerChecklistItems[1])
        }
        if (routerChecklist.getOrElse(2) { false }.not()) {
            add(strings.routerChecklistItems[2])
        }
        if (routerChecklist.getOrElse(3) { false }.not()) {
            add(strings.routerChecklistItems[3])
        }
        if (isEmpty()) {
            add(strings.suggestionExcellent)
        }
    }

    val reportSummaryText = buildString {
        appendLine("WiFi Security Lab — Audit Report")
        appendLine("${strings.testDateLabel}: $reportTimestamp")
        appendLine("${strings.overallRatingTitle}: $overallScore/100 ($ratingText)")
        appendLine()
        appendLine("${strings.reportNetworkSection}:")
        appendLine("- Transport: ${activeStatus.transportType.name}")
        appendLine("- SSID: ${activeStatus.ssid ?: strings.ssidProtectedLabel}")
        appendLine("- Security: ${activeStatus.securityProtocol ?: "N/A"}")
        appendLine()
        appendLine("${strings.reportPasswordSection}:")
        if (passwordAssessment.tier == StrengthTier.EMPTY) {
            appendLine("- ${strings.noPasswordTestedYet}")
        } else {
            appendLine("- Score: ${passwordAssessment.score}/100 | Entropy: ${passwordAssessment.entropyBits} bits | Length: ${passwordAssessment.length}")
        }
        appendLine()
        appendLine("${strings.reportRouterSection}: ${routerChecklist.count { it }}/${routerChecklist.size}")
        appendLine()
        appendLine("${strings.reportRecommendationsSection}:")
        recommendations.forEach { appendLine("• $it") }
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
            // Header + Overall Gauge
            item {
                CyberCard(accentColor = gradeColor) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.reportHeaderTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = strings.reportHeaderSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        OutlinedButton(
                            onClick = onRefreshAudit,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("refresh_report_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = strings.refreshReportButton,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AnimatedCircularScoreGauge(
                            score = overallScore,
                            gradeLabel = overallGrade.name,
                            accentColor = gradeColor
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        StatusPill(text = ratingText, accentColor = gradeColor)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${strings.testDateLabel}: $reportTimestamp",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Network Information Available
            item {
                CyberCard(accentColor = ElectricBlue) {
                    Text(
                        text = strings.reportNetworkSection,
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
                            value = if (activeStatus.transportType == TransportType.WIFI) {
                                activeStatus.ssid ?: strings.ssidProtectedLabel
                            } else {
                                activeStatus.transportType.name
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

            // Password Strength Assessment (Non-sensitive metrics only)
            item {
                CyberCard(accentColor = NeonGreen) {
                    Text(
                        text = strings.reportPasswordSection,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (passwordAssessment.tier == StrengthTier.EMPTY) {
                        Text(
                            text = strings.noPasswordTestedYet,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onOpenPasswordTester,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("report_open_password_tester")
                        ) {
                            Text(strings.goToPasswordTester)
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricTile(
                                label = strings.strengthLabel,
                                value = "${passwordAssessment.score}/100",
                                valueColor = NeonGreen,
                                modifier = Modifier.weight(1f)
                            )
                            MetricTile(
                                label = strings.entropyLabel,
                                value = "${passwordAssessment.entropyBits} ${strings.bitsUnit}",
                                valueColor = ElectricBlue,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Router Hardening Summary
            item {
                val checkedCount = routerChecklist.count { it }
                CyberCard(accentColor = CyberAmber) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.reportRouterSection,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        StatusPill(
                            text = "$checkedCount / ${routerChecklist.size}",
                            accentColor = if (checkedCount >= 4) NeonGreen else CyberAmber
                        )
                    }
                }
            }

            // Priority Recommendations
            item {
                CyberCard(accentColor = ElectricBlue) {
                    Text(
                        text = strings.reportRecommendationsSection,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    recommendations.forEach { rec ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "→",
                                color = NeonGreen,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = rec,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Share & Copy Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(
                                ClipData.newPlainText("WiFi Security Report", reportSummaryText)
                            )
                            onShowMessage(strings.reportCopiedMessage)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("copy_report_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.copyReportButton)
                    }

                    Button(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, strings.reportHeaderTitle)
                                putExtra(Intent.EXTRA_TEXT, reportSummaryText)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, strings.shareReportButton))
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreen,
                            contentColor = CyberBgDeep
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("share_report_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.shareReportButton)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

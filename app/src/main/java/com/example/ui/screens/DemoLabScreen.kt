package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.model.FictionalTestProfile
import com.example.model.SimulationResult
import com.example.ui.components.CyberCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBgCardElevated
import com.example.ui.theme.CyberBgDeep
import com.example.ui.theme.CyberBorderSubtle
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.CyberRed
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DemoLabScreen(
    language: AppLanguage,
    profiles: List<FictionalTestProfile>,
    selectedProfile: FictionalTestProfile,
    isSimulating: Boolean,
    simulationResult: SimulationResult?,
    onSelectProfile: (FictionalTestProfile) -> Unit,
    onRunSimulation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Auth Flow, 1 = Key Resilience
    var handshakeIsWpa3 by remember { mutableStateOf(false) }
    var handshakeStep by remember { mutableIntStateOf(0) }

    val steps = if (handshakeIsWpa3) strings.wpa3Steps else strings.wpa2Steps

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 920.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header + Safe Educational Banner
            item {
                CyberCard(accentColor = CyberPurple) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Science,
                            contentDescription = null,
                            tint = CyberPurple,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.labHeaderTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.labHeaderSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(NeonGreen.copy(alpha = 0.1f))
                            .border(1.dp, NeonGreen.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = null,
                                tint = NeonGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.labSafetyBanner,
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonGreen
                            )
                        }
                    }
                }
            }

            // Tab Switcher
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LabTabButton(
                        label = strings.tabHandshakeSim,
                        selected = activeTab == 0,
                        accent = ElectricBlue,
                        tag = "lab_tab_handshake",
                        onClick = { activeTab = 0 },
                        modifier = Modifier.weight(1f)
                    )
                    LabTabButton(
                        label = strings.tabResilienceLab,
                        selected = activeTab == 1,
                        accent = NeonGreen,
                        tag = "lab_tab_resilience",
                        onClick = { activeTab = 1 },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (activeTab == 0) {
                // Handshake Visualizer
                item {
                    CyberCard(accentColor = ElectricBlue) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LabTabButton(
                                label = strings.handshakeModeWpa2,
                                selected = !handshakeIsWpa3,
                                accent = CyberAmber,
                                tag = "handshake_mode_wpa2",
                                onClick = {
                                    handshakeIsWpa3 = false
                                    handshakeStep = 0
                                },
                                modifier = Modifier.weight(1f)
                            )
                            LabTabButton(
                                label = strings.handshakeModeWpa3,
                                selected = handshakeIsWpa3,
                                accent = NeonGreen,
                                tag = "handshake_mode_wpa3",
                                onClick = {
                                    handshakeIsWpa3 = true
                                    handshakeStep = 0
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Visual Client <-> AP Packet Exchange Diagram
                        val isApToClient = handshakeStep % 2 == 0
                        val activeAccent = if (handshakeIsWpa3) NeonGreen else CyberAmber
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(CyberBgDeep)
                                .border(1.dp, CyberBorderSubtle, RoundedCornerShape(14.dp))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Filled.Smartphone,
                                    contentDescription = "Client",
                                    tint = ElectricBlue,
                                    modifier = Modifier.size(30.dp)
                                )
                                Text(
                                    text = "Client",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                            ) {
                                StatusPill(
                                    text = "${strings.handshakeStepLabel} ${handshakeStep + 1}/${steps.size}",
                                    accentColor = activeAccent
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (isApToClient) "← AP Frame ←" else "→ Client Frame →",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = JetBrainsMonoFamily
                                    ),
                                    color = activeAccent
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Filled.Router,
                                    contentDescription = "Access Point",
                                    tint = activeAccent,
                                    modifier = Modifier.size(30.dp)
                                )
                                Text(
                                    text = "Router AP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        AnimatedContent(
                            targetState = handshakeStep,
                            label = "handshakeStepContent"
                        ) { idx ->
                            val (title, body) = steps[idx]
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CyberBgCardElevated)
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = activeAccent
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { handshakeStep = 0 },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("handshake_reset_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.handshakeReset)
                            }
                            Button(
                                onClick = {
                                    handshakeStep = (handshakeStep + 1) % steps.size
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricBlue,
                                    contentColor = CyberBgDeep
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("handshake_next_button")
                            ) {
                                Text(strings.handshakeNextStep)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                // Safe Key Resilience Experiment
                item {
                    CyberCard(accentColor = NeonGreen) {
                        StatusPill(
                            text = strings.fictionalDataTag,
                            accentColor = ElectricBlue
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = strings.resilienceTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = strings.resilienceSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = strings.selectFictionalProfile,
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            profiles.forEach { profile ->
                                val isSelected = profile.id == selectedProfile.id
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) NeonGreen.copy(alpha = 0.12f) else CyberBgDeep,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) NeonGreen else CyberBorderSubtle
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSelectProfile(profile) }
                                        .testTag("fictional_profile_${profile.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (language == AppLanguage.BENGALI) {
                                                    profile.labelBn
                                                } else {
                                                    profile.labelEn
                                                },
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (isSelected) NeonGreen else TextPrimary
                                            )
                                            Text(
                                                text = profile.samplePassword,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontFamily = JetBrainsMonoFamily
                                                ),
                                                color = ElectricBlue
                                            )
                                        }
                                        StatusPill(
                                            text = if (language == AppLanguage.BENGALI) {
                                                profile.categoryBn
                                            } else {
                                                profile.categoryEn
                                            },
                                            accentColor = if (isSelected) NeonGreen else TextSecondary
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = onRunSimulation,
                            enabled = !isSimulating,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonGreen,
                                contentColor = CyberBgDeep
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("run_resilience_sim_button")
                        ) {
                            if (isSimulating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = CyberBgDeep,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.runningSimulation)
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.runSimulationButton)
                            }
                        }
                    }
                }

                if (simulationResult != null && !isSimulating) {
                    item {
                        val animOnline by animateFloatAsState(
                            targetValue = simulationResult.onlineProgress,
                            animationSpec = tween(600),
                            label = "onlineBar"
                        )
                        val animOffline by animateFloatAsState(
                            targetValue = simulationResult.offlineProgress,
                            animationSpec = tween(600),
                            label = "offlineBar"
                        )
                        val offlineColor = when {
                            simulationResult.entropyBits < 40 -> CyberRed
                            simulationResult.entropyBits < 65 -> CyberAmber
                            else -> NeonGreen
                        }

                        CyberCard(accentColor = offlineColor) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = simulationResult.profile.samplePassword,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = TextPrimary
                                )
                                StatusPill(
                                    text = "${simulationResult.entropyBits} ${strings.bitsUnit}",
                                    accentColor = ElectricBlue
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = strings.onlineGuessLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { animOnline },
                                color = NeonGreen,
                                trackColor = CyberBgDeep,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (language == AppLanguage.BENGALI) {
                                    simulationResult.onlineDurationBn
                                } else {
                                    simulationResult.onlineDurationEn
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = NeonGreen
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = strings.offlineGpuMathLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { animOffline },
                                color = offlineColor,
                                trackColor = CyberBgDeep,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (language == AppLanguage.BENGALI) {
                                    simulationResult.offlineDurationBn
                                } else {
                                    simulationResult.offlineDurationEn
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = offlineColor
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = strings.lessonTakeawayTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = ElectricBlue
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (language == AppLanguage.BENGALI) {
                                    simulationResult.takeawayBn
                                } else {
                                    simulationResult.takeawayEn
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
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
private fun LabTabButton(
    label: String,
    selected: Boolean,
    accent: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.16f) else CyberBgDeep,
        border = BorderStroke(1.dp, if (selected) accent else CyberBorderSubtle),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) accent else TextSecondary
            )
        }
    }
}

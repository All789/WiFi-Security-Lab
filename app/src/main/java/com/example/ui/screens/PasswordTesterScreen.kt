package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.localization.LocalStrings
import com.example.model.PasswordAssessment
import com.example.model.PasswordSuggestionKey
import com.example.model.StrengthTier
import com.example.ui.components.CyberCard
import com.example.ui.components.MetricTile
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBgDeep
import com.example.ui.theme.CyberBorderSubtle
import com.example.ui.theme.CyberRed
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PasswordTesterScreen(
    passwordInput: String,
    assessment: PasswordAssessment,
    onPasswordChange: (String) -> Unit,
    onGenerateStrongSample: () -> Unit,
    onTestWeakSample: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    var passwordVisible by remember { mutableStateOf(false) }

    val tierColor by animateColorAsState(
        targetValue = when (assessment.tier) {
            StrengthTier.EMPTY -> TextMuted
            StrengthTier.WEAK -> CyberRed
            StrengthTier.FAIR -> CyberAmber
            StrengthTier.STRONG -> ElectricBlue
            StrengthTier.FORTRESS -> NeonGreen
        },
        animationSpec = tween(250),
        label = "tierColor"
    )

    val tierLabel = when (assessment.tier) {
        StrengthTier.EMPTY -> strings.strengthEmpty
        StrengthTier.WEAK -> strings.strengthWeak
        StrengthTier.FAIR -> strings.strengthFair
        StrengthTier.STRONG -> strings.strengthStrong
        StrengthTier.FORTRESS -> strings.strengthFortress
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
            // Header + Local Privacy Badge
            item {
                CyberCard(accentColor = ElectricBlue) {
                    StatusPill(
                        text = strings.localPrivacyBadge,
                        accentColor = NeonGreen
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = strings.passwordHeaderTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.passwordHeaderSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // Password Input Card
            item {
                CyberCard(accentColor = tierColor) {
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = onPasswordChange,
                        label = { Text(strings.passwordInputLabel) },
                        placeholder = { Text(strings.passwordInputHint) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = JetBrainsMonoFamily
                        ),
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            autoCorrectEnabled = false
                        ),
                        trailingIcon = {
                            Row {
                                IconButton(
                                    onClick = { passwordVisible = !passwordVisible },
                                    modifier = Modifier.testTag("toggle_password_visibility")
                                ) {
                                    Icon(
                                        imageVector = if (passwordVisible) {
                                            Icons.Filled.VisibilityOff
                                        } else {
                                            Icons.Filled.Visibility
                                        },
                                        contentDescription = if (passwordVisible) {
                                            strings.hidePasswordDesc
                                        } else {
                                            strings.showPasswordDesc
                                        },
                                        tint = ElectricBlue
                                    )
                                }
                                if (passwordInput.isNotEmpty()) {
                                    IconButton(
                                        onClick = onClear,
                                        modifier = Modifier.testTag("clear_password_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Clear,
                                            contentDescription = strings.clearPassword,
                                            tint = TextSecondary
                                        )
                                    }
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonGreen,
                            unfocusedBorderColor = CyberBorderSubtle,
                            focusedLabelColor = NeonGreen,
                            unfocusedLabelColor = TextSecondary,
                            cursorColor = NeonGreen,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("password_input_field")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onGenerateStrongSample,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("generate_strong_sample_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoFixHigh,
                                contentDescription = null,
                                tint = NeonGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.generateStrongExample, color = NeonGreen)
                        }
                        TextButton(
                            onClick = onTestWeakSample,
                            colors = ButtonDefaults.textButtonColors(contentColor = CyberAmber),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("test_weak_sample_button")
                        ) {
                            Text(strings.testWeakExample)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Strength Meter
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.strengthLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary
                        )
                        StatusPill(text = tierLabel, accentColor = tierColor)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { (assessment.score / 100f).coerceIn(0f, 1f) },
                        color = tierColor,
                        trackColor = CyberBgDeep,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricTile(
                            label = strings.lengthLabel,
                            value = "${assessment.length}",
                            valueColor = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = strings.entropyLabel,
                            value = "${assessment.entropyBits} ${strings.bitsUnit}",
                            valueColor = tierColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Character Variety Checklist
            item {
                CyberCard(accentColor = ElectricBlue) {
                    Text(
                        text = strings.charVarietyTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VarietyChip(strings.checkLowercase, assessment.hasLowercase)
                        VarietyChip(strings.checkUppercase, assessment.hasUppercase)
                        VarietyChip(strings.checkDigits, assessment.hasDigits)
                        VarietyChip(strings.checkSymbols, assessment.hasSymbols)
                        VarietyChip(strings.checkLength12, assessment.length >= 12)
                        VarietyChip(
                            strings.checkNoCommonPattern,
                            assessment.tier != StrengthTier.EMPTY && assessment.hasNoCommonPattern
                        )
                    }
                }
            }

            // Recommendations
            if (assessment.suggestions.isNotEmpty()) {
                item {
                    CyberCard(accentColor = tierColor) {
                        Text(
                            text = strings.suggestionsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        assessment.suggestions.forEach { key ->
                            val text = when (key) {
                                PasswordSuggestionKey.LENGTH -> strings.suggestionLength
                                PasswordSuggestionKey.UPPERCASE -> strings.suggestionUppercase
                                PasswordSuggestionKey.LOWERCASE -> strings.suggestionLowercase
                                PasswordSuggestionKey.DIGITS -> strings.suggestionDigits
                                PasswordSuggestionKey.SYMBOLS -> strings.suggestionSymbols
                                PasswordSuggestionKey.COMMON_PATTERN -> strings.suggestionCommonPattern
                                PasswordSuggestionKey.REPEATED -> strings.suggestionRepeated
                                PasswordSuggestionKey.EXCELLENT -> strings.suggestionExcellent
                            }
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = if (key == PasswordSuggestionKey.EXCELLENT) "✓" else "→",
                                    color = if (key == PasswordSuggestionKey.EXCELLENT) NeonGreen else CyberAmber,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = text,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Privacy Guarantee Note
            item {
                CyberCard(accentColor = NeonGreen) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Filled.PrivacyTip,
                            contentDescription = null,
                            tint = NeonGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = strings.neverStoredNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun VarietyChip(
    label: String,
    passed: Boolean
) {
    val accent = if (passed) NeonGreen else TextMuted
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (passed) NeonGreen.copy(alpha = 0.12f) else CyberBgDeep)
            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (passed) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (passed) TextPrimary else TextSecondary
        )
    }
}

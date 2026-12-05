package com.example.model

enum class TransportType {
    WIFI,
    CELLULAR,
    OTHER,
    NONE
}

enum class SignalQuality {
    EXCELLENT,
    GOOD,
    FAIR,
    WEAK
}

enum class SecurityGrade {
    A, B, C, D
}

enum class StrengthTier {
    EMPTY,
    WEAK,
    FAIR,
    STRONG,
    FORTRESS
}

enum class PasswordSuggestionKey {
    LENGTH,
    UPPERCASE,
    LOWERCASE,
    DIGITS,
    SYMBOLS,
    COMMON_PATTERN,
    REPEATED,
    EXCELLENT
}

data class ActiveNetworkStatus(
    val transportType: TransportType = TransportType.NONE,
    val isWifiHardwareAvailable: Boolean = true,
    val isWifiEnabled: Boolean = false,
    val isLocationPermissionGranted: Boolean = false,
    val isLocationServicesEnabled: Boolean = false,
    val ssid: String? = null,
    val isSsidRedacted: Boolean = false,
    val securityProtocol: String? = null,
    val securityRatingHigh: Boolean? = null,
    val rssiDbm: Int? = null,
    val frequencyMhz: Int? = null,
    val linkSpeedMbps: Int? = null,
    val lastCheckedFormatted: String = ""
)

data class ScannedWifiNetwork(
    val ssid: String,
    val isHidden: Boolean,
    val securityType: String,
    val securityRiskLevel: SecurityRiskLevel,
    val rssiDbm: Int,
    val signalQuality: SignalQuality,
    val signalPercent: Int,
    val frequencyMhz: Int,
    val bandLabel: String,
    val channel: Int
)

enum class SecurityRiskLevel {
    SECURE,     // WPA3, OWE
    MODERATE,   // WPA2-CCMP
    WEAK        // WEP, WPA1, TKIP, Open
}

sealed interface ScannerUiState {
    data object Idle : ScannerUiState
    data object Scanning : ScannerUiState
    data class PermissionRequired(val activeStatus: ActiveNetworkStatus) : ScannerUiState
    data class WifiDisabled(val activeStatus: ActiveNetworkStatus) : ScannerUiState
    data class LocationDisabled(val activeStatus: ActiveNetworkStatus) : ScannerUiState
    data class Ready(
        val activeStatus: ActiveNetworkStatus,
        val networks: List<ScannedWifiNetwork>,
        val scanThrottled: Boolean = false
    ) : ScannerUiState
    data class Error(val message: String, val activeStatus: ActiveNetworkStatus) : ScannerUiState
}

data class PasswordAssessment(
    val length: Int = 0,
    val hasLowercase: Boolean = false,
    val hasUppercase: Boolean = false,
    val hasDigits: Boolean = false,
    val hasSymbols: Boolean = false,
    val hasNoCommonPattern: Boolean = true,
    val entropyBits: Int = 0,
    val score: Int = 0,
    val tier: StrengthTier = StrengthTier.EMPTY,
    val suggestions: List<PasswordSuggestionKey> = emptyList(),
    val evaluatedTimestamp: String = ""
)

data class FictionalTestProfile(
    val id: String,
    val labelEn: String,
    val labelBn: String,
    val samplePassword: String,
    val categoryEn: String,
    val categoryBn: String
)

data class SimulationResult(
    val profile: FictionalTestProfile,
    val entropyBits: Int,
    val onlineDurationEn: String,
    val onlineDurationBn: String,
    val offlineDurationEn: String,
    val offlineDurationBn: String,
    val onlineProgress: Float,
    val offlineProgress: Float,
    val takeawayEn: String,
    val takeawayBn: String
)

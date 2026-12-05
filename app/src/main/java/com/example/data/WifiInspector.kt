package com.example.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.ScanResult
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.model.ActiveNetworkStatus
import com.example.model.ScannedWifiNetwork
import com.example.model.SecurityRiskLevel
import com.example.model.SignalQuality
import com.example.model.TransportType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WifiInspector(private val context: Context) {

    private val wifiManager: WifiManager? =
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private val connectivityManager: ConnectivityManager? =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private val locationManager: LocationManager? =
        context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun isLocationServicesEnabled(): Boolean {
        val lm = locationManager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            lm.isLocationEnabled
        } else {
            @Suppress("DEPRECATION")
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        }
    }

    fun isWifiHardwareSupported(): Boolean {
        return context.packageManager.hasSystemFeature(PackageManager.FEATURE_WIFI) &&
            wifiManager != null
    }

    @Suppress("DEPRECATION")
    fun inspectActiveNetwork(): ActiveNetworkStatus {
        val timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val permGranted = hasLocationPermission()
        val locEnabled = isLocationServicesEnabled()
        val hwAvailable = isWifiHardwareSupported()
        val wifiEnabled = runCatching { wifiManager?.isWifiEnabled ?: false }.getOrDefault(false)

        val cm = connectivityManager
        val activeNetwork = cm?.activeNetwork
        val capabilities = activeNetwork?.let { cm.getNetworkCapabilities(it) }

        val transport = when {
            capabilities == null -> TransportType.NONE
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> TransportType.WIFI
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> TransportType.CELLULAR
            else -> TransportType.OTHER
        }

        if (transport != TransportType.WIFI) {
            return ActiveNetworkStatus(
                transportType = transport,
                isWifiHardwareAvailable = hwAvailable,
                isWifiEnabled = wifiEnabled,
                isLocationPermissionGranted = permGranted,
                isLocationServicesEnabled = locEnabled,
                lastCheckedFormatted = timestamp
            )
        }

        val wifiInfo: WifiInfo? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            (capabilities?.transportInfo as? WifiInfo)
                ?: runCatching { wifiManager?.connectionInfo }.getOrNull()
        } else {
            runCatching { wifiManager?.connectionInfo }.getOrNull()
        }

        val rawSsid = wifiInfo?.ssid?.removeSurrounding("\"")
        val isUnknownSsid = rawSsid.isNullOrBlank() ||
            rawSsid == "<unknown ssid>" ||
            rawSsid == WifiManager.UNKNOWN_SSID

        val securityLabel = resolveWifiInfoSecurity(wifiInfo)
        val highSecurity = securityLabel?.let {
            it.contains("WPA3", ignoreCase = true) ||
                it.contains("WPA2", ignoreCase = true) ||
                it.contains("OWE", ignoreCase = true)
        }

        return ActiveNetworkStatus(
            transportType = TransportType.WIFI,
            isWifiHardwareAvailable = hwAvailable,
            isWifiEnabled = wifiEnabled,
            isLocationPermissionGranted = permGranted,
            isLocationServicesEnabled = locEnabled,
            ssid = if (!permGranted || isUnknownSsid) null else rawSsid,
            isSsidRedacted = !permGranted || isUnknownSsid,
            securityProtocol = securityLabel,
            securityRatingHigh = highSecurity,
            rssiDbm = wifiInfo?.rssi?.takeIf { it in -127..-1 },
            frequencyMhz = wifiInfo?.frequency?.takeIf { it > 0 },
            linkSpeedMbps = wifiInfo?.linkSpeed?.takeIf { it > 0 },
            lastCheckedFormatted = timestamp
        )
    }

    @Suppress("DEPRECATION")
    fun scanNearbyNetworks(): Pair<List<ScannedWifiNetwork>, Boolean> {
        val wm = wifiManager ?: return Pair(emptyList(), false)
        if (!hasLocationPermission() || !wm.isWifiEnabled || !isLocationServicesEnabled()) {
            return Pair(emptyList(), false)
        }

        val scanStarted = runCatching { wm.startScan() }.getOrDefault(false)
        val rawResults: List<ScanResult> = try {
            wm.scanResults ?: emptyList()
        } catch (_: SecurityException) {
            emptyList()
        }

        val mapped = rawResults
            .sortedByDescending { it.level }
            .map { result -> mapScanResult(result) }

        return Pair(mapped, !scanStarted)
    }

    @Suppress("DEPRECATION")
    private fun mapScanResult(result: ScanResult): ScannedWifiNetwork {
        val rawSsid = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            result.wifiSsid?.toString()?.removeSurrounding("\"").orEmpty()
        } else {
            result.SSID.orEmpty()
        }
        val isHidden = rawSsid.isBlank()
        val displaySsid = if (isHidden) "<Hidden SSID>" else rawSsid

        val caps = result.capabilities.orEmpty().uppercase(Locale.ROOT)
        val (securityType, riskLevel) = parseCapabilities(caps)

        val rssi = result.level
        val signalPercent = WifiManager.calculateSignalLevel(rssi, 100).coerceIn(0, 100)
        val quality = when {
            rssi >= -55 -> SignalQuality.EXCELLENT
            rssi >= -67 -> SignalQuality.GOOD
            rssi >= -78 -> SignalQuality.FAIR
            else -> SignalQuality.WEAK
        }

        val freq = result.frequency
        val band = when {
            freq in 2400..2500 -> "2.4 GHz"
            freq in 4900..5900 -> "5 GHz"
            freq >= 5925 -> "6 GHz"
            else -> "$freq MHz"
        }

        return ScannedWifiNetwork(
            ssid = displaySsid,
            isHidden = isHidden,
            securityType = securityType,
            securityRiskLevel = riskLevel,
            rssiDbm = rssi,
            signalQuality = quality,
            signalPercent = signalPercent,
            frequencyMhz = freq,
            bandLabel = band,
            channel = frequencyToChannel(freq)
        )
    }

    private fun parseCapabilities(caps: String): Pair<String, SecurityRiskLevel> {
        return when {
            caps.contains("SAE") && caps.contains("PSK") ->
                Pair("WPA3-SAE / WPA2-PSK", SecurityRiskLevel.SECURE)
            caps.contains("SAE") ->
                Pair("WPA3-SAE", SecurityRiskLevel.SECURE)
            caps.contains("OWE") ->
                Pair("Enhanced Open (OWE)", SecurityRiskLevel.SECURE)
            caps.contains("EAP") ->
                Pair("WPA2/WPA3-Enterprise", SecurityRiskLevel.SECURE)
            caps.contains("WPA2") || caps.contains("RSN") -> {
                if (caps.contains("TKIP") && !caps.contains("CCMP")) {
                    Pair("WPA2-TKIP (Legacy)", SecurityRiskLevel.WEAK)
                } else {
                    Pair("WPA2-PSK (AES)", SecurityRiskLevel.MODERATE)
                }
            }
            caps.contains("WPA-PSK") || caps.contains("WPA") ->
                Pair("WPA-PSK (Legacy)", SecurityRiskLevel.WEAK)
            caps.contains("WEP") ->
                Pair("WEP (Insecure)", SecurityRiskLevel.WEAK)
            else ->
                Pair("Open (Unencrypted)", SecurityRiskLevel.WEAK)
        }
    }

    private fun resolveWifiInfoSecurity(info: WifiInfo?): String? {
        if (info == null) return null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return when (info.currentSecurityType) {
                WifiInfo.SECURITY_TYPE_SAE -> "WPA3-SAE"
                WifiInfo.SECURITY_TYPE_PSK -> "WPA2-PSK"
                WifiInfo.SECURITY_TYPE_EAP -> "WPA2-Enterprise"
                WifiInfo.SECURITY_TYPE_EAP_WPA3_ENTERPRISE,
                WifiInfo.SECURITY_TYPE_EAP_WPA3_ENTERPRISE_192_BIT -> "WPA3-Enterprise"
                WifiInfo.SECURITY_TYPE_OWE -> "Enhanced Open (OWE)"
                WifiInfo.SECURITY_TYPE_WEP -> "WEP (Insecure)"
                WifiInfo.SECURITY_TYPE_OPEN -> "Open (Unencrypted)"
                else -> null
            }
        }
        return null
    }

    private fun frequencyToChannel(freqMhz: Int): Int {
        return when {
            freqMhz == 2484 -> 14
            freqMhz in 2412..2472 -> (freqMhz - 2407) / 5
            freqMhz in 5170..5885 -> (freqMhz - 5000) / 5
            freqMhz in 5955..7115 -> (freqMhz - 5950) / 5
            else -> 0
        }
    }
}

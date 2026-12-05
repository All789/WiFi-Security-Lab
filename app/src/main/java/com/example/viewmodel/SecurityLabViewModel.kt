package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PasswordAnalyzer
import com.example.data.PreferencesRepository
import com.example.data.WifiInspector
import com.example.localization.AppLanguage
import com.example.model.ActiveNetworkStatus
import com.example.model.FictionalTestProfile
import com.example.model.PasswordAssessment
import com.example.model.ScannerUiState
import com.example.model.SecurityGrade
import com.example.model.SimulationResult
import com.example.model.StrengthTier
import com.example.model.TransportType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SecurityLabViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application.applicationContext)
    private val wifiInspector = WifiInspector(application.applicationContext)

    val language: StateFlow<AppLanguage> = prefsRepo.languageFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppLanguage.ENGLISH)

    val routerChecklist: StateFlow<List<Boolean>> = prefsRepo.routerChecklistFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, List(6) { false })

    private val _activeNetworkStatus = MutableStateFlow(ActiveNetworkStatus())
    val activeNetworkStatus: StateFlow<ActiveNetworkStatus> = _activeNetworkStatus.asStateFlow()

    private val _scannerState = MutableStateFlow<ScannerUiState>(ScannerUiState.Idle)
    val scannerState: StateFlow<ScannerUiState> = _scannerState.asStateFlow()

    // Password input stays strictly in volatile RAM and is never persisted
    private val _passwordInput = MutableStateFlow("")
    val passwordInput: StateFlow<String> = _passwordInput.asStateFlow()

    private val _passwordAssessment = MutableStateFlow(PasswordAssessment())
    val passwordAssessment: StateFlow<PasswordAssessment> = _passwordAssessment.asStateFlow()

    // Educational Demo Lab state
    val fictionalProfiles: List<FictionalTestProfile> = PasswordAnalyzer.fictionalLabProfiles()
    private val _selectedProfile = MutableStateFlow(fictionalProfiles.first())
    val selectedProfile: StateFlow<FictionalTestProfile> = _selectedProfile.asStateFlow()

    private val _isSimulating = MutableStateFlow(false)
    val isSimulating: StateFlow<Boolean> = _isSimulating.asStateFlow()

    private val _simulationResult = MutableStateFlow<SimulationResult?>(
        PasswordAnalyzer.simulateResilience(fictionalProfiles.first())
    )
    val simulationResult: StateFlow<SimulationResult?> = _simulationResult.asStateFlow()

    private val _reportTimestamp = MutableStateFlow(currentTimestamp())
    val reportTimestamp: StateFlow<String> = _reportTimestamp.asStateFlow()

    init {
        refreshNetworkStatus()
    }

    fun toggleLanguage() {
        val next = if (language.value == AppLanguage.ENGLISH) {
            AppLanguage.BENGALI
        } else {
            AppLanguage.ENGLISH
        }
        viewModelScope.launch {
            prefsRepo.setLanguage(next)
        }
    }

    fun refreshNetworkStatus() {
        viewModelScope.launch {
            val status = withContext(Dispatchers.IO) {
                wifiInspector.inspectActiveNetwork()
            }
            _activeNetworkStatus.value = status
            _reportTimestamp.value = currentTimestamp()
        }
    }

    fun triggerWifiScan() {
        viewModelScope.launch {
            _scannerState.value = ScannerUiState.Scanning
            delay(350) // brief visual scan feedback while inspecting OS APIs
            val status = withContext(Dispatchers.IO) {
                wifiInspector.inspectActiveNetwork()
            }
            _activeNetworkStatus.value = status

            when {
                !status.isWifiEnabled -> {
                    _scannerState.value = ScannerUiState.WifiDisabled(status)
                }
                !status.isLocationPermissionGranted -> {
                    _scannerState.value = ScannerUiState.PermissionRequired(status)
                }
                !status.isLocationServicesEnabled -> {
                    _scannerState.value = ScannerUiState.LocationDisabled(status)
                }
                else -> {
                    val (results, throttled) = withContext(Dispatchers.IO) {
                        wifiInspector.scanNearbyNetworks()
                    }
                    _scannerState.value = ScannerUiState.Ready(
                        activeStatus = status,
                        networks = results,
                        scanThrottled = throttled
                    )
                }
            }
        }
    }

    fun updatePasswordInput(value: String) {
        _passwordInput.value = value
        _passwordAssessment.value = PasswordAnalyzer.evaluate(value)
    }

    fun generateStrongSamplePassword() {
        updatePasswordInput(PasswordAnalyzer.generateStrongSample())
    }

    fun loadWeakEducationalSample() {
        updatePasswordInput("wifi1234")
    }

    fun clearPasswordInput() {
        _passwordInput.value = ""
        _passwordAssessment.value = PasswordAssessment()
    }

    fun toggleRouterChecklist(index: Int, checked: Boolean) {
        viewModelScope.launch {
            prefsRepo.toggleRouterChecklistItem(index, checked)
        }
    }

    fun selectFictionalProfile(profile: FictionalTestProfile) {
        _selectedProfile.value = profile
    }

    fun runResilienceSimulation() {
        val profile = _selectedProfile.value
        viewModelScope.launch {
            _isSimulating.value = true
            delay(450)
            _simulationResult.value = PasswordAnalyzer.simulateResilience(profile)
            _isSimulating.value = false
        }
    }

    fun refreshAuditReport() {
        refreshNetworkStatus()
        _reportTimestamp.value = currentTimestamp()
    }

    fun computeOverallSecurityScore(): Pair<Int, SecurityGrade> {
        val net = _activeNetworkStatus.value
        val pwd = _passwordAssessment.value
        val checklist = routerChecklist.value

        var score = 0

        // Network posture (up to 35 pts)
        score += when {
            net.transportType == TransportType.WIFI && net.securityRatingHigh == true -> 35
            net.transportType == TransportType.WIFI && net.securityProtocol != null -> 15
            net.transportType == TransportType.WIFI -> 24
            net.transportType == TransportType.CELLULAR -> 25
            else -> 18
        }

        // Password strength posture (up to 35 pts)
        score += when (pwd.tier) {
            StrengthTier.FORTRESS -> 35
            StrengthTier.STRONG -> 30
            StrengthTier.FAIR -> 20
            StrengthTier.WEAK -> 8
            StrengthTier.EMPTY -> 10
        }

        // Router checklist posture (up to 30 pts)
        val checkedCount = checklist.count { it }
        score += (checkedCount * 5)

        val finalScore = score.coerceIn(0, 100)
        val grade = when {
            finalScore >= 85 -> SecurityGrade.A
            finalScore >= 70 -> SecurityGrade.B
            finalScore >= 50 -> SecurityGrade.C
            else -> SecurityGrade.D
        }
        return Pair(finalScore, grade)
    }

    private fun currentTimestamp(): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
    }
}

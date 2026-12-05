package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.WifiFind
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.WifiFind
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.localization.AppLanguage
import com.example.localization.BengaliStrings
import com.example.localization.EnglishStrings
import com.example.localization.LocalStrings
import com.example.ui.components.CyberTopBar
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DemoLabScreen
import com.example.ui.screens.PasswordTesterScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.SecurityGuideScreen
import com.example.ui.screens.SecurityReportScreen
import com.example.ui.theme.CyberBgCard
import com.example.ui.theme.CyberBgDeep
import com.example.ui.theme.CyberBgSurface
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenContainer
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WifiSecurityLabTheme
import com.example.viewmodel.SecurityLabViewModel
import kotlinx.coroutines.launch

object Routes {
    const val DASHBOARD = "dashboard"
    const val SCANNER = "scanner"
    const val PASSWORD = "password"
    const val GUIDE = "guide"
    const val LAB = "lab"
    const val REPORT = "report"
}

private data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            val viewModel: SecurityLabViewModel = viewModel()
            WifiSecurityLabApp(viewModel = viewModel)
        }
    }
}

@Composable
fun WifiSecurityLabApp(viewModel: SecurityLabViewModel) {
    val language by viewModel.language.collectAsStateWithLifecycle()
    val activeNetworkStatus by viewModel.activeNetworkStatus.collectAsStateWithLifecycle()
    val scannerState by viewModel.scannerState.collectAsStateWithLifecycle()
    val passwordInput by viewModel.passwordInput.collectAsStateWithLifecycle()
    val passwordAssessment by viewModel.passwordAssessment.collectAsStateWithLifecycle()
    val routerChecklist by viewModel.routerChecklist.collectAsStateWithLifecycle()
    val selectedProfile by viewModel.selectedProfile.collectAsStateWithLifecycle()
    val isSimulating by viewModel.isSimulating.collectAsStateWithLifecycle()
    val simulationResult by viewModel.simulationResult.collectAsStateWithLifecycle()
    val reportTimestamp by viewModel.reportTimestamp.collectAsStateWithLifecycle()

    val strings = if (language == AppLanguage.BENGALI) BengaliStrings else EnglishStrings
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.DASHBOARD
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    CompositionLocalProvider(LocalStrings provides strings) {
        WifiSecurityLabTheme(isBengali = language == AppLanguage.BENGALI) {
            val destinations = listOf(
                NavDestination(Routes.DASHBOARD, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home),
                NavDestination(Routes.SCANNER, strings.navScanner, Icons.Filled.WifiFind, Icons.Outlined.WifiFind),
                NavDestination(Routes.PASSWORD, strings.navPassword, Icons.Filled.Password, Icons.Outlined.Password),
                NavDestination(Routes.GUIDE, strings.navGuide, Icons.Filled.Security, Icons.Outlined.Security),
                NavDestination(Routes.LAB, strings.navLab, Icons.Filled.BugReport, Icons.Outlined.BugReport),
                NavDestination(Routes.REPORT, strings.navReport, Icons.Filled.Assessment, Icons.Outlined.Assessment)
            )

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CyberBgDeep)
            ) {
                val useNavRail = maxWidth >= 680.dp

                Scaffold(
                    containerColor = CyberBgDeep,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    topBar = {
                        CyberTopBar(
                            language = language,
                            onToggleLanguage = { viewModel.toggleLanguage() }
                        )
                    },
                    bottomBar = {
                        if (!useNavRail) {
                            NavigationBar(
                                containerColor = CyberBgSurface,
                                tonalElevation = 4.dp
                            ) {
                                destinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTo(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = NeonGreen,
                                            selectedTextColor = NeonGreen,
                                            indicatorColor = NeonGreenContainer,
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        ),
                                        modifier = Modifier.testTag("nav_${dest.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavRail) {
                            NavigationRail(
                                containerColor = CyberBgSurface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                destinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTo(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = NeonGreen,
                                            selectedTextColor = NeonGreen,
                                            indicatorColor = NeonGreenContainer,
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        ),
                                        modifier = Modifier.testTag("rail_${dest.route}")
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(CyberBgDeep)
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = Routes.DASHBOARD,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                composable(Routes.DASHBOARD) {
                                    DashboardScreen(
                                        networkStatus = activeNetworkStatus,
                                        onRefreshNetwork = { viewModel.refreshNetworkStatus() },
                                        onOpenScanner = { navigateTo(Routes.SCANNER) },
                                        onOpenPasswordTester = { navigateTo(Routes.PASSWORD) },
                                        onOpenGuide = { navigateTo(Routes.GUIDE) },
                                        onOpenLab = { navigateTo(Routes.LAB) },
                                        onOpenReport = { navigateTo(Routes.REPORT) }
                                    )
                                }
                                composable(Routes.SCANNER) {
                                    ScannerScreen(
                                        scannerState = scannerState,
                                        activeStatus = activeNetworkStatus,
                                        onTriggerScan = { viewModel.triggerWifiScan() }
                                    )
                                }
                                composable(Routes.PASSWORD) {
                                    PasswordTesterScreen(
                                        passwordInput = passwordInput,
                                        assessment = passwordAssessment,
                                        onPasswordChange = { viewModel.updatePasswordInput(it) },
                                        onGenerateStrongSample = { viewModel.generateStrongSamplePassword() },
                                        onTestWeakSample = { viewModel.loadWeakEducationalSample() },
                                        onClear = { viewModel.clearPasswordInput() }
                                    )
                                }
                                composable(Routes.GUIDE) {
                                    SecurityGuideScreen(
                                        activeStatus = activeNetworkStatus,
                                        checklist = routerChecklist,
                                        onToggleChecklist = { idx, checked ->
                                            viewModel.toggleRouterChecklist(idx, checked)
                                        }
                                    )
                                }
                                composable(Routes.LAB) {
                                    DemoLabScreen(
                                        language = language,
                                        profiles = viewModel.fictionalProfiles,
                                        selectedProfile = selectedProfile,
                                        isSimulating = isSimulating,
                                        simulationResult = simulationResult,
                                        onSelectProfile = { viewModel.selectFictionalProfile(it) },
                                        onRunSimulation = { viewModel.runResilienceSimulation() }
                                    )
                                }
                                composable(Routes.REPORT) {
                                    val (overallScore, overallGrade) = viewModel.computeOverallSecurityScore()
                                    SecurityReportScreen(
                                        activeStatus = activeNetworkStatus,
                                        passwordAssessment = passwordAssessment,
                                        routerChecklist = routerChecklist,
                                        reportTimestamp = reportTimestamp,
                                        overallScore = overallScore,
                                        overallGrade = overallGrade,
                                        onRefreshAudit = { viewModel.refreshAuditReport() },
                                        onOpenPasswordTester = { navigateTo(Routes.PASSWORD) },
                                        onShowMessage = { msg ->
                                            scope.launch { snackbarHostState.showSnackbar(msg) }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

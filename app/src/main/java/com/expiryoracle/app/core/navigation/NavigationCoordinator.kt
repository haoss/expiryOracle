package com.expiryoracle.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.expiryoracle.app.core.di.AppContainer
import com.expiryoracle.app.core.di.ViewModelFactory
import com.expiryoracle.app.presentation.about.AboutScreen
import com.expiryoracle.app.presentation.analysis.AnalysisScreen
import com.expiryoracle.app.presentation.home.HomeScreen
import com.expiryoracle.app.presentation.home.HomeViewModel
import com.expiryoracle.app.presentation.outdatedimage.OutdatedImageScreen
import com.expiryoracle.app.presentation.result.ResultScreen
import com.expiryoracle.app.presentation.scanner.ScannerScreen
import com.expiryoracle.app.presentation.scanner.ScannerViewModel
import com.expiryoracle.app.presentation.settings.SettingsScreen
import com.expiryoracle.app.presentation.settings.SettingsViewModel

@Composable
fun NavigationCoordinator(
    appContainer: AppContainer,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = OracleRoutes.HOME
    ) {
        composable(OracleRoutes.HOME) {
            val factory = remember(appContainer) {
                ViewModelFactory {
                    HomeViewModel(
                        settingsRepository = appContainer.settingsRepository,
                        entitlementRepository = appContainer.entitlementRepository
                    )
                }
            }
            val homeViewModel: HomeViewModel = viewModel(factory = factory)
            HomeScreen(
                viewModel = homeViewModel,
                onStartDiagnostics = { navController.navigate(OracleRoutes.SCANNER) },
                onOpenSettings = { navController.navigate(OracleRoutes.SETTINGS) },
                onOpenAbout = { navController.navigate(OracleRoutes.ABOUT) }
            )
        }

        composable(OracleRoutes.SCANNER) {
            val factory = remember(appContainer) {
                ViewModelFactory {
                    ScannerViewModel(
                        settingsRepository = appContainer.settingsRepository,
                        privacyManager = appContainer.privacyManager
                    )
                }
            }
            val scannerViewModel: ScannerViewModel = viewModel(factory = factory)
            ScannerScreen(
                viewModel = scannerViewModel,
                cameraController = appContainer.cameraController,
                hapticsController = appContainer.hapticsController,
                onBack = { navController.popBackStack(OracleRoutes.HOME, inclusive = false) },
                onOpenOutdatedImage = { navController.navigate(OracleRoutes.OUTDATED_IMAGE) },
                onProceedToAnalysis = { navController.navigate(OracleRoutes.ANALYSIS) }
            )
        }

        composable(OracleRoutes.OUTDATED_IMAGE) {
            OutdatedImageScreen(
                onOpenCamera = {
                    navController.popBackStack(OracleRoutes.SCANNER, inclusive = false)
                },
                onBackToScanner = {
                    navController.popBackStack(OracleRoutes.SCANNER, inclusive = false)
                }
            )
        }

        composable(OracleRoutes.ANALYSIS) {
            AnalysisScreen(
                onBackToScanner = {
                    navController.popBackStack(OracleRoutes.SCANNER, inclusive = false)
                },
                onProceedToResult = {
                    navController.navigate(OracleRoutes.RESULT) {
                        popUpTo(OracleRoutes.ANALYSIS) { inclusive = true }
                    }
                }
            )
        }

        composable(OracleRoutes.RESULT) {
            ResultScreen(
                onScanAgain = {
                    navController.navigate(OracleRoutes.SCANNER) {
                        popUpTo(OracleRoutes.HOME) { inclusive = false }
                    }
                },
                onBackHome = {
                    navController.popBackStack(OracleRoutes.HOME, inclusive = false)
                }
            )
        }

        composable(OracleRoutes.SETTINGS) {
            val factory = remember(appContainer) {
                ViewModelFactory {
                    SettingsViewModel(
                        settingsRepository = appContainer.settingsRepository,
                        localeController = appContainer.localeController,
                        hapticsAvailability = appContainer.hapticsController
                    )
                }
            }
            val settingsViewModel: SettingsViewModel = viewModel(factory = factory)
            SettingsScreen(
                viewModel = settingsViewModel,
                onBack = { navController.popBackStack() },
                onSessionReset = {
                    navController.navigate(OracleRoutes.HOME) {
                        popUpTo(OracleRoutes.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(OracleRoutes.ABOUT) {
            AboutScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}

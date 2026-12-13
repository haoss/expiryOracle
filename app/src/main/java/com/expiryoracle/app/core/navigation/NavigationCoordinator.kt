package com.expiryoracle.app.core.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringArrayResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.expiryoracle.app.R
import com.expiryoracle.app.core.di.AppContainer
import com.expiryoracle.app.core.di.ViewModelFactory
import com.expiryoracle.app.core.sound.OracleSound
import com.expiryoracle.app.domain.entitlement.FeatureId
import com.expiryoracle.app.domain.result.ObjectPack
import com.expiryoracle.app.domain.settings.LabIdentity
import com.expiryoracle.app.domain.settings.UserSettings
import com.expiryoracle.app.presentation.about.AboutScreen
import com.expiryoracle.app.presentation.analysis.AnalysisScreen
import com.expiryoracle.app.presentation.appeal.AppealScreen
import com.expiryoracle.app.presentation.analysis.AnalysisViewModel
import com.expiryoracle.app.presentation.home.HomeScreen
import com.expiryoracle.app.presentation.home.HomeViewModel
import com.expiryoracle.app.presentation.journal.JournalScreen
import com.expiryoracle.app.presentation.outdatedimage.OutdatedImageScreen
import com.expiryoracle.app.presentation.premium.PremiumScreen
import com.expiryoracle.app.presentation.result.ResultCardType
import com.expiryoracle.app.presentation.result.ResultScreen
import com.expiryoracle.app.presentation.scanner.ScannerScreen
import com.expiryoracle.app.presentation.scanner.ScannerViewModel
import com.expiryoracle.app.presentation.settings.SettingsScreen
import com.expiryoracle.app.presentation.settings.SettingsViewModel
import kotlinx.coroutines.launch

@Composable
fun NavigationCoordinator(
    appContainer: AppContainer,
    navController: NavHostController = rememberNavController()
) {
    // Sounds play only with the Settings switch on and the Support purchase owned.
    val appSettings by appContainer.settingsRepository.settingsFlow
        .collectAsStateWithLifecycle(initialValue = UserSettings())
    val appPremium by appContainer.entitlementRepository.premium.collectAsStateWithLifecycle()
    LaunchedEffect(appSettings.soundsEnabled, appPremium) {
        appContainer.soundController.enabled = appSettings.soundsEnabled &&
            appContainer.entitlementRepository.isFeatureAvailable(FeatureId.PREMIUM_SOUNDS)
    }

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
                onOpenAbout = { navController.navigate(OracleRoutes.ABOUT) },
                onOpenPremium = { navController.navigate(OracleRoutes.PREMIUM) },
                onOpenJournal = { navController.navigate(OracleRoutes.JOURNAL) }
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
            val objectPack by appContainer.scanSessionHolder.objectPack.collectAsStateWithLifecycle()
            val premium by appContainer.entitlementRepository.premium.collectAsStateWithLifecycle()
            val packsUnlocked = remember(premium) {
                appContainer.entitlementRepository
                    .isFeatureAvailable(FeatureId.PREMIUM_RESULT_COLLECTION_OBJECTS)
            }
            // Access can be revoked (refund) while a paid pack is selected.
            LaunchedEffect(objectPack, packsUnlocked) {
                if (!objectPack.isFree && !packsUnlocked) {
                    appContainer.scanSessionHolder.selectObjectPack(ObjectPack.NONE)
                }
            }
            ScannerScreen(
                objectPack = objectPack,
                packsUnlocked = packsUnlocked,
                onSelectObjectPack = appContainer.scanSessionHolder::selectObjectPack,
                onOpenPremium = { navController.navigate(OracleRoutes.PREMIUM) },
                viewModel = scannerViewModel,
                cameraController = appContainer.cameraController,
                hapticsController = appContainer.hapticsController,
                soundController = appContainer.soundController,
                hasUnstableSignalNotice = { appContainer.scanSessionHolder.consumeUnstableSignalNotice() },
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
            val variantCount = stringArrayResource(R.array.result_explanations).size
            val factory = remember(appContainer, variantCount) {
                ViewModelFactory {
                    AnalysisViewModel(
                        frameAnalyzer = appContainer.frameAnalyzer,
                        privacyManager = appContainer.privacyManager,
                        scanSessionHolder = appContainer.scanSessionHolder,
                        settingsRepository = appContainer.settingsRepository,
                        exhibitJournal = appContainer.exhibitJournalRepository,
                        variantCount = variantCount
                    )
                }
            }
            val analysisViewModel: AnalysisViewModel = viewModel(factory = factory)
            AnalysisScreen(
                viewModel = analysisViewModel,
                hapticsController = appContainer.hapticsController,
                soundController = appContainer.soundController,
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
            val activeResult by appContainer.scanSessionHolder.activeResult.collectAsStateWithLifecycle()
            // Collected so the screen updates as soon as a purchase completes.
            val premium by appContainer.entitlementRepository.premium.collectAsStateWithLifecycle()
            val unlockedCards = remember(premium) {
                buildSet {
                    add(ResultCardType.REPORT)
                    val entitlements = appContainer.entitlementRepository
                    if (entitlements.isFeatureAvailable(FeatureId.PREMIUM_CARD_CERTIFICATE)) {
                        add(ResultCardType.CERTIFICATE)
                    }
                    if (entitlements.isFeatureAvailable(FeatureId.PREMIUM_CARD_LABEL)) {
                        add(ResultCardType.LABEL)
                    }
                }
            }
            val settings by appContainer.settingsRepository.settingsFlow
                .collectAsStateWithLifecycle(initialValue = UserSettings())
            val labUnlocked = remember(premium) {
                appContainer.entitlementRepository.isFeatureAvailable(FeatureId.PREMIUM_CUSTOM_LAB)
            }
            ResultScreen(
                scanResult = activeResult,
                unlockedCards = unlockedCards,
                lab = if (labUnlocked) settings.lab else LabIdentity(),
                onOpenPremium = { navController.navigate(OracleRoutes.PREMIUM) },
                onOpenAppeal = { navController.navigate(OracleRoutes.APPEAL) },
                onScanAgain = {
                    appContainer.scanSessionHolder.clearResult()
                    navController.navigate(OracleRoutes.SCANNER) {
                        popUpTo(OracleRoutes.HOME) { inclusive = false }
                    }
                },
                onBackHome = {
                    appContainer.scanSessionHolder.clearResult()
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
            val premium by appContainer.entitlementRepository.premium.collectAsStateWithLifecycle()
            val labUnlocked = remember(premium) {
                appContainer.entitlementRepository.isFeatureAvailable(FeatureId.PREMIUM_CUSTOM_LAB)
            }
            val soundsUnlocked = remember(premium) {
                appContainer.entitlementRepository.isFeatureAvailable(FeatureId.PREMIUM_SOUNDS)
            }
            SettingsScreen(
                viewModel = settingsViewModel,
                labUnlocked = labUnlocked,
                soundsUnlocked = soundsUnlocked,
                onPreviewSound = { appContainer.soundController.preview(OracleSound.SHUTTER) },
                onOpenPremium = { navController.navigate(OracleRoutes.PREMIUM) },
                onBack = { navController.popBackStack() },
                onSessionReset = {
                    appContainer.scanSessionHolder.clearResult()
                    appContainer.privacyManager.clearActivePayload()
                    navController.navigate(OracleRoutes.HOME) {
                        popUpTo(OracleRoutes.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(OracleRoutes.PREMIUM) {
            val repository = appContainer.playEntitlementRepository
            val premium by repository.premium.collectAsStateWithLifecycle()
            val activity = LocalActivity.current
            PremiumScreen(
                state = premium,
                onBuy = { activity?.let(repository::launchPurchase) },
                onRestore = repository::restore,
                onBack = { navController.popBackStack() }
            )
        }

        composable(OracleRoutes.APPEAL) {
            val premium by appContainer.entitlementRepository.premium.collectAsStateWithLifecycle()
            val unlocked = remember(premium) {
                appContainer.entitlementRepository.isFeatureAvailable(FeatureId.PREMIUM_GAME_APPEAL)
            }
            AppealScreen(
                unlocked = unlocked,
                onOpenPremium = { navController.navigate(OracleRoutes.PREMIUM) },
                // Back to the same result; if it is gone (process death) Result sends us home.
                onBackToResult = { navController.popBackStack() }
            )
        }

        composable(OracleRoutes.JOURNAL) {
            val journal = appContainer.exhibitJournalRepository
            val found by journal.found.collectAsStateWithLifecycle(initialValue = emptySet())
            val premium by appContainer.entitlementRepository.premium.collectAsStateWithLifecycle()
            val unlocked = remember(premium) {
                appContainer.entitlementRepository
                    .isFeatureAvailable(FeatureId.PREMIUM_RESULT_COLLECTION_RARE)
            }
            val scope = rememberCoroutineScope()
            JournalScreen(
                found = found,
                unlocked = unlocked,
                onOpenPremium = { navController.navigate(OracleRoutes.PREMIUM) },
                onClear = { scope.launch { journal.clear() } },
                onBack = { navController.popBackStack() }
            )
        }

        composable(OracleRoutes.ABOUT) {
            AboutScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}

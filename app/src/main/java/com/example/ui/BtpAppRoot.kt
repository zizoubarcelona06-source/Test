package com.example.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.BtpApplication
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppStrings
import com.example.core.localization.cloudStringsFor
import com.example.core.navigation.BtpBackOutcome
import com.example.core.navigation.BtpNavOutcome
import com.example.core.navigation.BtpNavigationController
import com.example.core.navigation.DetailEntityType
import com.example.core.navigation.NavRoute
import com.example.core.navigation.buildBreadcrumbs
import com.example.core.navigation.routeShortLabel
import com.example.core.sector.CustomSectorSpec
import com.example.core.sector.SectorCatalog
import com.example.core.sector.SectorProfile
import com.example.core.sector.VeltronModuleKey
import com.example.core.sector.VeltronModuleRegistry
import com.example.core.security.RolePermissions
import com.example.BuildConfig
import com.example.core.sync.SyncState
import com.example.core.update.AppUpdateCheckState
import com.example.core.update.AppUpdateHelper
import com.example.core.update.RemoteReleaseInfo
import com.example.core.update.UpdateSource
import com.example.data.local.entity.CompanyWorkspaceEntity
import com.example.data.local.entity.UserAccountEntity
import com.example.ui.components.AppUpdateAvailableDialog
import com.example.ui.components.BtpBrandEmblem
import com.example.ui.components.BtpExitConfirmationDialog
import com.example.ui.components.BtpInnerNavigationStrip
import com.example.ui.components.BtpRestrictedAccessScreen
import com.example.ui.components.BtpTopNavigationBar
import com.example.ui.components.LanguagePickerDialog
import com.example.ui.screens.auth.CloudWorkspaceDialog
import com.example.ui.screens.auth.CompanyRegistrationDialog
import com.example.ui.screens.auth.CompanySwitcherDialog
import com.example.ui.screens.auth.LoginScreen
import com.example.ui.screens.auth.WelcomeScreen
import com.example.ui.screens.dashboard.BtpDestinationTab
import com.example.ui.screens.dashboard.DashboardScreen
import com.example.ui.screens.details.BtpEntityDetailScreen
import com.example.ui.screens.finance.ExpenseFormDialog
import com.example.ui.screens.finance.FinanceHubScreen
import com.example.ui.screens.projects.ProjectFormDialog
import com.example.ui.screens.projects.ProjectsHubScreen
import com.example.ui.screens.projects.ScheduleTaskFormDialog
import com.example.ui.screens.reports.ReportsAndSecurityScreen
import com.example.ui.screens.resources.EmployeeFormDialog
import com.example.ui.screens.resources.EquipmentFormDialog
import com.example.ui.screens.resources.ResourcesHubScreen
import com.example.ui.screens.topbar.BtpChatDialog
import com.example.ui.screens.topbar.FaultReportDialog
import com.example.ui.screens.topbar.GlobalSearchDialog
import com.example.ui.screens.topbar.NotificationsCenterDialog
import com.example.ui.screens.topbar.QuickActionType
import com.example.ui.screens.topbar.QuickActionsDialog
import com.example.ui.screens.topbar.SyncStatusDialog
import com.example.ui.screens.topbar.TasksCenterDialog
import com.example.ui.screens.topbar.UserProfileDialog
import com.example.ui.screens.topbar.notificationTargetTab
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.BtpManagerTheme
import com.example.ui.theme.NavyPrimaryDark
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import com.example.viewmodel.AuthViewModel
import com.example.viewmodel.BtpViewModelFactory
import com.example.viewmodel.DashboardViewModel
import com.example.viewmodel.EnterpriseViewModel
import com.example.viewmodel.FinanceViewModel
import com.example.viewmodel.ProjectsViewModel
import com.example.viewmodel.ReportsViewModel
import com.example.viewmodel.ResourcesViewModel
import com.example.viewmodel.TopBarCenterViewModel
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.launch

private data class NavItem(
    val tab: BtpDestinationTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private enum class ActiveTopBarSheet {
    NONE,
    CHAT,
    NOTIFICATIONS,
    PROFILE,
    SEARCH,
    QUICK_ACTIONS,
    TASKS,
    SYNC,
    LANGUAGE
}

@Composable
fun BtpAppRoot(application: BtpApplication) {
    val factory = remember(application) { BtpViewModelFactory(application) }
    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val preferences by authViewModel.preferences.collectAsStateWithLifecycle()
    val allUsers by authViewModel.allUsers.collectAsStateWithLifecycle()
    val workspaceState by authViewModel.workspaceState.collectAsStateWithLifecycle()
    val companyMembers by authViewModel.companyMembers.collectAsStateWithLifecycle()
    val companyWorkspaces by authViewModel.companyWorkspaces.collectAsStateWithLifecycle()
    val customSectors by authViewModel.customSectors.collectAsStateWithLifecycle()
    val workspaceBannerDismissed by authViewModel.workspaceBannerDismissed.collectAsStateWithLifecycle()

    val isDark = preferences.darkThemeOverride ?: isSystemInDarkTheme()
    val activeLangCode = authState.currentUser?.preferredLanguageCode ?: preferences.languageCode
    val currentLanguage = AppLanguage.fromCode(activeLangCode)

    val activeCustomSpec = remember(customSectors, preferences.activeSectorCode) {
        customSectors.firstOrNull { it.code.equals(preferences.activeSectorCode, ignoreCase = true) }?.let {
            CustomSectorSpec(
                code = it.code,
                displayName = it.displayName,
                tagline = it.tagline,
                baseTemplateCode = it.baseTemplateCode,
                primaryColorHex = it.primaryColorHex,
                accentColorHex = it.accentColorHex
            )
        }
    }
    val sectorProfile = remember(preferences.activeSectorCode, currentLanguage, activeCustomSpec) {
        SectorCatalog.resolve(preferences.activeSectorCode, currentLanguage, activeCustomSpec)
    }

    val activeWorkspace = remember(companyWorkspaces, preferences.activeCompanyId) {
        companyWorkspaces.firstOrNull { it.id == preferences.activeCompanyId }
    }
    var showLoginForm by rememberSaveable { mutableStateOf(false) }
    var showPreLoginCompanyDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(authState.currentUser?.id) {
        if (authState.currentUser != null) {
            showLoginForm = false
            showPreLoginCompanyDialog = false
        }
    }

    BtpManagerTheme(darkTheme = isDark, language = currentLanguage) {
        val strings = LocalAppStrings.current
        val cs = remember(currentLanguage) { cloudStringsFor(currentLanguage) }
        val mainNavItems = remember(strings) {
            listOf(
                NavItem(BtpDestinationTab.DASHBOARD, strings.navDashboard, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
                NavItem(BtpDestinationTab.PROJECTS, strings.navProjects, Icons.Filled.Apartment, Icons.Outlined.Apartment),
                NavItem(BtpDestinationTab.RESOURCES, strings.navResources, Icons.Filled.Inventory2, Icons.Outlined.Inventory2),
                NavItem(BtpDestinationTab.FINANCE, strings.navFinance, Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
                NavItem(BtpDestinationTab.REPORTS, strings.navReports, Icons.Filled.Assessment, Icons.Outlined.Assessment)
            )
        }

        when {
            authState.isInitializing -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        BtpBrandEmblem(size = 76.dp, onDarkBackground = true)
                        Spacer(modifier = Modifier.height(16.dp))
                        CircularProgressIndicator(color = AmberSecondary)
                    }
                }
            }
            authState.currentUser == null -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (!showLoginForm) {
                        WelcomeScreen(
                            currentLanguage = currentLanguage,
                            onSelectLanguage = authViewModel::setLanguage,
                            onOpenLogin = {
                                authViewModel.clearMessages()
                                showLoginForm = true
                            },
                            onOpenCompanyRegistration = {
                                authViewModel.clearMessages()
                                showPreLoginCompanyDialog = true
                            }
                        )
                    } else {
                        BackHandler(enabled = true) {
                            if (showPreLoginCompanyDialog) {
                                showPreLoginCompanyDialog = false
                            } else {
                                showLoginForm = false
                            }
                        }
                        LoginScreen(
                            uiState = authState,
                            companyName = preferences.companyName,
                            currentLanguage = currentLanguage,
                            onSelectLanguage = authViewModel::setLanguage,
                            onLogin = authViewModel::login,
                            onLoginDemo = authViewModel::loginDemo,
                            onGoogleSignIn = authViewModel::signInWithGoogle,
                            onAttemptAutoSignIn = authViewModel::attemptAutoSignIn,
                            onClearError = authViewModel::clearMessages,
                            onRegister = authViewModel::registerAccount,
                            onBackToWelcome = { showLoginForm = false },
                            onOpenCompanyRegistration = {
                                authViewModel.clearMessages()
                                showPreLoginCompanyDialog = true
                            },
                            onRecoverPassword = authViewModel::recoverPassword
                        )
                    }

                    if (showPreLoginCompanyDialog) {
                        CompanyRegistrationDialog(
                            uiState = authState,
                            customSectors = customSectors,
                            currentLanguage = currentLanguage,
                            onRegisterCompanyWithAdmin = { cName, sectorCode, curr, adminName, adminPhone, adminPass, hint, customTitle, customTagline ->
                                authViewModel.registerCompanyWithAdmin(
                                    companyName = cName,
                                    sectorCode = sectorCode,
                                    currencySymbol = curr,
                                    adminFullName = adminName,
                                    adminPhone = adminPhone,
                                    adminPassword = adminPass,
                                    recoveryHint = hint,
                                    customSectorTitle = customTitle,
                                    customSectorTagline = customTagline,
                                    rememberMe = true
                                )
                            },
                            onClearError = authViewModel::clearMessages,
                            onDismiss = { showPreLoginCompanyDialog = false }
                        )
                    }
                }
            }
            else -> {
                val dashboardViewModel: DashboardViewModel = viewModel(factory = factory)
                val projectsViewModel: ProjectsViewModel = viewModel(factory = factory)
                val resourcesViewModel: ResourcesViewModel = viewModel(factory = factory)
                val financeViewModel: FinanceViewModel = viewModel(factory = factory)
                val reportsViewModel: ReportsViewModel = viewModel(factory = factory)
                val topBarViewModel: TopBarCenterViewModel = viewModel(factory = factory)
                val enterpriseViewModel: EnterpriseViewModel = viewModel(factory = factory)

                val dashboardState by dashboardViewModel.uiState.collectAsStateWithLifecycle()
                val projectsState by projectsViewModel.uiState.collectAsStateWithLifecycle()
                val resourcesState by resourcesViewModel.uiState.collectAsStateWithLifecycle()
                val financeState by financeViewModel.uiState.collectAsStateWithLifecycle()
                val reportsState by reportsViewModel.uiState.collectAsStateWithLifecycle()

                // Enterprise module reactive states
                val attendanceLogs by enterpriseViewModel.attendanceLogs.collectAsStateWithLifecycle()
                val workerTransactions by enterpriseViewModel.workerTransactions.collectAsStateWithLifecycle()
                val payrollBatches by enterpriseViewModel.payrollBatches.collectAsStateWithLifecycle()
                val payrollItems by enterpriseViewModel.payrollItems.collectAsStateWithLifecycle()
                val payrollPayments by enterpriseViewModel.payrollPayments.collectAsStateWithLifecycle()
                val maintenanceLogs by enterpriseViewModel.maintenanceLogs.collectAsStateWithLifecycle()
                val warehouses by enterpriseViewModel.warehouses.collectAsStateWithLifecycle()
                val equipmentMovements by enterpriseViewModel.equipmentMovements.collectAsStateWithLifecycle()
                val vehicles by enterpriseViewModel.vehicles.collectAsStateWithLifecycle()
                val vehicleTrips by enterpriseViewModel.vehicleTrips.collectAsStateWithLifecycle()
                val siteDailyLogs by enterpriseViewModel.siteDailyLogs.collectAsStateWithLifecycle()
                val projectTenders by enterpriseViewModel.projectTenders.collectAsStateWithLifecycle()
                val financialLedger by enterpriseViewModel.financialLedger.collectAsStateWithLifecycle()
                val financialAuditLogs by enterpriseViewModel.financialAuditLogs.collectAsStateWithLifecycle()
                val currencyRates by enterpriseViewModel.currencyRates.collectAsStateWithLifecycle()
                val stockMovements by enterpriseViewModel.stockMovements.collectAsStateWithLifecycle()
                val purchaseOrders by enterpriseViewModel.purchaseOrders.collectAsStateWithLifecycle()
                val documentRequests by enterpriseViewModel.documentRequests.collectAsStateWithLifecycle()
                val enterpriseFeedback by enterpriseViewModel.feedbackMessage.collectAsStateWithLifecycle()

                // Top Bar reactive states
                val permissions by topBarViewModel.permissions.collectAsStateWithLifecycle()
                val filteredChannels by topBarViewModel.filteredChannels.collectAsStateWithLifecycle()
                val selectedChannelId by topBarViewModel.selectedChannelId.collectAsStateWithLifecycle()
                val selectedChannelMessages by topBarViewModel.selectedChannelMessages.collectAsStateWithLifecycle()
                val chatFilterType by topBarViewModel.chatFilterType.collectAsStateWithLifecycle()
                val chatSearchQuery by topBarViewModel.chatSearchQuery.collectAsStateWithLifecycle()
                val unreadChatCount by topBarViewModel.unreadChatCount.collectAsStateWithLifecycle()

                val visibleNotifications by topBarViewModel.visibleNotifications.collectAsStateWithLifecycle()
                val notificationPreferences by topBarViewModel.notificationPreferences.collectAsStateWithLifecycle()
                val unreadNotificationsCount by topBarViewModel.unreadNotificationsCount.collectAsStateWithLifecycle()

                val activeDevices by topBarViewModel.activeUserDevices.collectAsStateWithLifecycle()

                val globalSearchQuery by topBarViewModel.globalSearchQuery.collectAsStateWithLifecycle()
                val globalSearchCategory by topBarViewModel.globalSearchCategory.collectAsStateWithLifecycle()
                val globalSearchResults by topBarViewModel.globalSearchResults.collectAsStateWithLifecycle()

                val centerTasks by topBarViewModel.tasks.collectAsStateWithLifecycle()
                val pendingTasksCount by topBarViewModel.pendingOrOverdueTasksCount.collectAsStateWithLifecycle()
                val projectsList by topBarViewModel.projectsList.collectAsStateWithLifecycle()
                val sitesList by topBarViewModel.sitesList.collectAsStateWithLifecycle()
                val equipmentList by topBarViewModel.equipmentList.collectAsStateWithLifecycle()

                val syncSnapshot by topBarViewModel.syncSnapshot.collectAsStateWithLifecycle()
                val syncOutbox by topBarViewModel.syncOutbox.collectAsStateWithLifecycle()

                val navController = rememberSaveable(saver = BtpNavigationController.Saver) {
                    BtpNavigationController()
                }
                val currentRoute = navController.currentRoute
                val currentTab = currentRoute.tab
                val projectsSubTab = if (currentTab == BtpDestinationTab.PROJECTS) currentRoute.subTab else 0
                val resourcesSubTab = if (currentTab == BtpDestinationTab.RESOURCES) currentRoute.subTab else 0
                val financeSubTab = if (currentTab == BtpDestinationTab.FINANCE) currentRoute.subTab else 0
                val reportsSubTab = if (currentTab == BtpDestinationTab.REPORTS) currentRoute.subTab else 0

                // Preserve LazyListState scroll positions across tab switches & detail navigation
                val dashboardListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
                val projectsListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
                val sitesListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
                val tasksListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
                val employeesListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
                val equipmentListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
                val materialsListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
                val expensesListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
                val invoicesListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
                val clientsListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
                val suppliersListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
                val reportsListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
                val securityListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }

                var activeSheet by rememberSaveable { mutableStateOf(ActiveTopBarSheet.NONE) }
                var showCompanySwitcherDialog by remember { mutableStateOf(false) }
                var showCloudWorkspaceDialog by remember { mutableStateOf(false) }
                var showExitConfirmDialog by remember { mutableStateOf(false) }

                var showQuickWorkerDialog by remember { mutableStateOf(false) }
                var showQuickProjectDialog by remember { mutableStateOf(false) }
                var showQuickExpenseDialog by remember { mutableStateOf(false) }
                var showQuickEquipmentDialog by remember { mutableStateOf(false) }
                var showQuickFaultDialog by remember { mutableStateOf(false) }
                var showQuickTaskDialog by remember { mutableStateOf(false) }

                val snackbarHostState = remember { SnackbarHostState() }
                val coroutineScope = rememberCoroutineScope()
                val context = LocalContext.current

                // Automatic Update Detection (Google Play In-App Updates + GitHub Releases / Custom JSON)
                var updateCheckState by remember { mutableStateOf<AppUpdateCheckState>(AppUpdateCheckState.Idle) }
                var activeUpdateDialog by remember { mutableStateOf<Pair<RemoteReleaseInfo, UpdateSource>?>(null) }
                val appUpdateManager = remember(context) {
                    runCatching { AppUpdateManagerFactory.create(context.applicationContext) }.getOrNull()
                }
                val playUpdateLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartIntentSenderForResult()
                ) { _ -> }

                DisposableEffect(appUpdateManager) {
                    val manager = appUpdateManager
                    if (manager == null) {
                        onDispose {}
                    } else {
                        val listener = InstallStateUpdatedListener { state ->
                            if (state.installStatus() == InstallStatus.DOWNLOADED) {
                                updateCheckState = AppUpdateCheckState.PlayReadyToInstall("تم تنزيل التحديث — اضغط لإعادة التشغيل والتثبيت")
                                coroutineScope.launch {
                                    val res = snackbarHostState.showSnackbar(
                                        message = "تم تنزيل التحديث الجديد للتطبيق.",
                                        actionLabel = "تثبيت",
                                        duration = SnackbarDuration.Indefinite
                                    )
                                    if (res == SnackbarResult.ActionPerformed) {
                                        runCatching { manager.completeUpdate() }
                                    }
                                }
                            }
                        }
                        runCatching { manager.registerListener(listener) }
                        onDispose {
                            runCatching { manager.unregisterListener(listener) }
                        }
                    }
                }

                val triggerUpdateCheck: (Boolean) -> Unit = { manual ->
                    if (manual) updateCheckState = AppUpdateCheckState.Checking
                    var playHandled = false
                    appUpdateManager?.appUpdateInfo?.addOnSuccessListener { info ->
                        if (info.installStatus() == InstallStatus.DOWNLOADED) {
                            playHandled = true
                            updateCheckState = AppUpdateCheckState.PlayReadyToInstall("تم تنزيل التحديث — اضغط لإعادة التشغيل والتثبيت")
                        } else if (
                            info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                            info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
                        ) {
                            playHandled = true
                            runCatching {
                                appUpdateManager.startUpdateFlowForResult(
                                    info,
                                    playUpdateLauncher,
                                    AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
                                )
                            }
                        }
                    }

                    val feed = preferences.updateFeedUrl
                    if (feed.isNotBlank()) {
                        coroutineScope.launch {
                            val result = AppUpdateHelper.checkRemoteUpdate(
                                rawFeedUrl = feed,
                                currentVersionCode = BuildConfig.VERSION_CODE,
                                currentVersionName = BuildConfig.VERSION_NAME
                            )
                            result.onSuccess { release ->
                                if (release != null) {
                                    updateCheckState = AppUpdateCheckState.UpdateAvailable(release, UpdateSource.REMOTE_FEED)
                                    if (manual || release.versionName != preferences.dismissedUpdateVersion) {
                                        activeUpdateDialog = release to UpdateSource.REMOTE_FEED
                                    }
                                } else if (!playHandled) {
                                    updateCheckState = if (manual) {
                                        AppUpdateCheckState.UpToDate("v${BuildConfig.VERSION_NAME}")
                                    } else {
                                        AppUpdateCheckState.Idle
                                    }
                                }
                            }.onFailure { err ->
                                if (manual) {
                                    updateCheckState = AppUpdateCheckState.Error(err.message ?: "تعذر الاتصال بخادم التحديثات.")
                                }
                            }
                        }
                    } else if (manual && !playHandled) {
                        updateCheckState = AppUpdateCheckState.Error("أدخل رابط مستودع GitHub أو ملف التحديثات أولاً (أو حدّث عبر Google Play عند النشر).")
                    }
                }

                LaunchedEffect(authState.currentUser?.id, preferences.autoCheckUpdates, preferences.updateFeedUrl) {
                    if (authState.currentUser != null && preferences.autoCheckUpdates) {
                        triggerUpdateCheck(false)
                    }
                }

                LaunchedEffect(authState.currentUser) {
                    topBarViewModel.setActiveUser(authState.currentUser)
                }

                LaunchedEffect(authState.currentUser?.id) {
                    navController.resetToHome()
                    activeSheet = ActiveTopBarSheet.NONE
                    showExitConfirmDialog = false
                }

                LaunchedEffect(permissions) {
                    if (navController.sanitizeForPermissions(permissions)) {
                        snackbarHostState.showSnackbar(cs.accessDeniedNavMsg)
                    }
                }

                LaunchedEffect(enterpriseFeedback) {
                    val msg = enterpriseFeedback
                    if (!msg.isNullOrBlank()) {
                        snackbarHostState.showSnackbar(msg)
                        enterpriseViewModel.clearFeedback()
                    }
                }

                val navigateToRoute: (NavRoute) -> Unit = { target ->
                    when (navController.navigateTo(target, permissions)) {
                        BtpNavOutcome.Navigated, BtpNavOutcome.AlreadyCurrent -> Unit
                        is BtpNavOutcome.AccessDenied -> {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(cs.accessDeniedNavMsg)
                            }
                        }
                    }
                }

                val navigateTo: (BtpDestinationTab, Int) -> Unit = { tab, subTab ->
                    navigateToRoute(NavRoute(tab = tab, subTab = subTab))
                }

                val openDetail: (BtpDestinationTab, Int, DetailEntityType, Long, String, Int) -> Unit =
                    { tab, subTab, detailType, detailId, label, partnerTab ->
                        when (
                            navController.openDetail(
                                tab = tab,
                                subTab = subTab,
                                detailType = detailType,
                                detailId = detailId,
                                detailLabel = label,
                                permissions = permissions,
                                partnerTypeTab = partnerTab
                            )
                        ) {
                            BtpNavOutcome.Navigated, BtpNavOutcome.AlreadyCurrent -> Unit
                            is BtpNavOutcome.AccessDenied -> {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(cs.accessDeniedNavMsg)
                                }
                            }
                        }
                    }

                val handleBreadcrumbClick: (NavRoute) -> Unit = { target ->
                    when (navController.navigateViaBreadcrumb(target, permissions)) {
                        BtpNavOutcome.Navigated, BtpNavOutcome.AlreadyCurrent -> Unit
                        is BtpNavOutcome.AccessDenied -> {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(cs.accessDeniedNavMsg)
                            }
                        }
                    }
                }

                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val visibleModules = remember(activeWorkspace, permissions) {
                    VeltronModuleRegistry.visibleModulesFor(activeWorkspace, permissions)
                }

                val handleBackNavigation: () -> Unit = {
                    when {
                        drawerState.isOpen -> {
                            coroutineScope.launch { drawerState.close() }
                        }
                        showQuickWorkerDialog -> showQuickWorkerDialog = false
                        showQuickProjectDialog -> showQuickProjectDialog = false
                        showQuickExpenseDialog -> showQuickExpenseDialog = false
                        showQuickEquipmentDialog -> showQuickEquipmentDialog = false
                        showQuickFaultDialog -> showQuickFaultDialog = false
                        showQuickTaskDialog -> showQuickTaskDialog = false
                        showCompanySwitcherDialog -> showCompanySwitcherDialog = false
                        showCloudWorkspaceDialog -> showCloudWorkspaceDialog = false
                        activeSheet != ActiveTopBarSheet.NONE -> activeSheet = ActiveTopBarSheet.NONE
                        showExitConfirmDialog -> showExitConfirmDialog = false
                        activeUpdateDialog?.let { (rel, _) -> if (!rel.isMandatory) activeUpdateDialog = null } != null -> Unit
                        else -> {
                            when (navController.popBack(permissions)) {
                                is BtpBackOutcome.NavigatedBack -> Unit
                                BtpBackOutcome.ConfirmAppExit -> showExitConfirmDialog = true
                            }
                        }
                    }
                }

                BackHandler(enabled = true) {
                    handleBackNavigation()
                }

                val sectionTitle = remember(currentRoute, strings, cs, sectorProfile) {
                    routeShortLabel(currentRoute, strings, cs, sectorProfile)
                }
                val visibleBottomNavItems = remember(mainNavItems, permissions.canViewFinance) {
                    mainNavItems.filter { permissions.canViewFinance || it.tab != BtpDestinationTab.FINANCE }
                }

                val navigateByModuleKey: (VeltronModuleKey) -> Unit = { key ->
                    when (key) {
                        VeltronModuleKey.HOME -> navigateTo(BtpDestinationTab.DASHBOARD, 0)
                        VeltronModuleKey.PROJECTS -> navigateTo(BtpDestinationTab.PROJECTS, 0)
                        VeltronModuleKey.HR -> navigateTo(BtpDestinationTab.RESOURCES, 3)
                        VeltronModuleKey.WORKERS -> navigateTo(BtpDestinationTab.RESOURCES, 0)
                        VeltronModuleKey.FINANCE -> navigateTo(BtpDestinationTab.FINANCE, 0)
                        VeltronModuleKey.ACCOUNTING -> navigateTo(BtpDestinationTab.FINANCE, 3)
                        VeltronModuleKey.STOCK -> navigateTo(BtpDestinationTab.RESOURCES, 2)
                        VeltronModuleKey.EQUIPMENT -> navigateTo(BtpDestinationTab.RESOURCES, 1)
                        VeltronModuleKey.TRANSPORT -> navigateTo(BtpDestinationTab.RESOURCES, 5)
                        VeltronModuleKey.MAINTENANCE -> navigateTo(BtpDestinationTab.RESOURCES, 4)
                        VeltronModuleKey.PURCHASES -> navigateTo(BtpDestinationTab.RESOURCES, 2)
                        VeltronModuleKey.SUPPLIERS -> navigateToRoute(
                            NavRoute(tab = BtpDestinationTab.FINANCE, subTab = 2, partnerTypeTab = 1)
                        )
                        VeltronModuleKey.CLIENTS -> navigateToRoute(
                            NavRoute(tab = BtpDestinationTab.FINANCE, subTab = 2, partnerTypeTab = 0)
                        )
                        VeltronModuleKey.INVOICES -> navigateTo(BtpDestinationTab.FINANCE, 1)
                        VeltronModuleKey.REPORTS -> navigateTo(BtpDestinationTab.REPORTS, 0)
                        VeltronModuleKey.MESSAGES -> activeSheet = ActiveTopBarSheet.CHAT
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useExecutiveWideLayout = maxWidth >= 700.dp

                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        gesturesEnabled = !useExecutiveWideLayout,
                        drawerContent = {
                            VeltronNavigationDrawerSheet(
                                currentUser = authState.currentUser,
                                companyName = preferences.companyName,
                                sectorProfile = sectorProfile,
                                currentLanguage = currentLanguage,
                                isDark = isDark,
                                pendingTasksCount = pendingTasksCount,
                                syncState = syncSnapshot.syncState,
                                visibleModules = visibleModules,
                                onSelectModule = { key ->
                                    coroutineScope.launch { drawerState.close() }
                                    navigateByModuleKey(key)
                                },
                                onOpenProfile = {
                                    coroutineScope.launch { drawerState.close() }
                                    activeSheet = ActiveTopBarSheet.PROFILE
                                },
                                onOpenQuickActions = {
                                    coroutineScope.launch { drawerState.close() }
                                    activeSheet = ActiveTopBarSheet.QUICK_ACTIONS
                                },
                                onOpenTasksCenter = {
                                    coroutineScope.launch { drawerState.close() }
                                    activeSheet = ActiveTopBarSheet.TASKS
                                },
                                onOpenSyncStatus = {
                                    coroutineScope.launch { drawerState.close() }
                                    activeSheet = ActiveTopBarSheet.SYNC
                                },
                                onOpenLanguagePicker = {
                                    coroutineScope.launch { drawerState.close() }
                                    activeSheet = ActiveTopBarSheet.LANGUAGE
                                },
                                onToggleDarkTheme = { enabled ->
                                    authViewModel.setDarkThemeMode(enabled)
                                },
                                onOpenCompanySwitcher = {
                                    coroutineScope.launch { drawerState.close() }
                                    showCompanySwitcherDialog = true
                                },
                                onOpenSettings = {
                                    coroutineScope.launch { drawerState.close() }
                                    navigateTo(BtpDestinationTab.REPORTS, 1)
                                },
                                onLogout = {
                                    coroutineScope.launch { drawerState.close() }
                                    authViewModel.logout()
                                }
                            )
                        }
                    ) {
                        Scaffold(
                            contentWindowInsets = WindowInsets.navigationBars,
                            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                            topBar = {
                                BtpTopNavigationBar(
                                    currentUser = authState.currentUser,
                                    companyName = preferences.companyName,
                                    sectionTitle = sectionTitle,
                                    currentLanguage = currentLanguage,
                                    unreadChatCount = unreadChatCount,
                                    unreadNotificationsCount = unreadNotificationsCount,
                                    pendingTasksCount = pendingTasksCount,
                                    syncSnapshot = syncSnapshot,
                                    sectorProfile = sectorProfile,
                                    showBackButton = !currentRoute.isRootHome,
                                    showDrawerButton = !useExecutiveWideLayout,
                                    onBackClick = handleBackNavigation,
                                    onOpenDrawer = {
                                        coroutineScope.launch { drawerState.open() }
                                    },
                                    onOpenCompanySwitcher = { showCompanySwitcherDialog = true },
                                    onOpenSettings = { navigateTo(BtpDestinationTab.REPORTS, 1) },
                                    onOpenChat = { activeSheet = ActiveTopBarSheet.CHAT },
                                    onOpenNotifications = { activeSheet = ActiveTopBarSheet.NOTIFICATIONS },
                                    onOpenProfile = { activeSheet = ActiveTopBarSheet.PROFILE },
                                    onOpenGlobalSearch = { activeSheet = ActiveTopBarSheet.SEARCH },
                                    onOpenQuickActions = { activeSheet = ActiveTopBarSheet.QUICK_ACTIONS },
                                    onOpenTasksCenter = { activeSheet = ActiveTopBarSheet.TASKS },
                                    onOpenSyncStatus = { activeSheet = ActiveTopBarSheet.SYNC },
                                    onOpenLanguagePicker = { activeSheet = ActiveTopBarSheet.LANGUAGE },
                                    onLogout = authViewModel::logout
                                )
                            },
                            bottomBar = {
                                if (useExecutiveWideLayout) {
                                    ExecutiveBottomShortcutStrip(
                                        sectorProfile = sectorProfile,
                                        activeCompanyBadge = "${sectorProfile.shortBadge} (${cs.activeCompanyTag})",
                                        projectsLabel = strings.navProjects,
                                        reportsLabel = strings.navReports,
                                        sitesLabel = strings.modSites,
                                        scheduleLabel = strings.modSchedule,
                                        notificationsLabel = strings.topBar.notificationsTitle,
                                        helpLabel = cs.settingsNavLabel,
                                        unreadNotifications = unreadNotificationsCount,
                                        isOnline = syncSnapshot.syncState == SyncState.ONLINE || workspaceState.isCloudLinked,
                                        connectedLabel = if (workspaceState.isCloudLinked) cs.cloudConnectedBadge else cs.localOnlyBadge,
                                        versionLabel = cs.versionLabel,
                                        onSectorClick = { showCompanySwitcherDialog = true },
                                        onProjectsClick = { navigateTo(BtpDestinationTab.PROJECTS, 0) },
                                        onReportsClick = { navigateTo(BtpDestinationTab.REPORTS, 0) },
                                        onSitesClick = { navigateTo(BtpDestinationTab.PROJECTS, 1) },
                                        onScheduleClick = { navigateTo(BtpDestinationTab.PROJECTS, 2) },
                                        onNotificationsClick = { activeSheet = ActiveTopBarSheet.NOTIFICATIONS },
                                        onHelpClick = { activeSheet = ActiveTopBarSheet.PROFILE }
                                    )
                                } else {
                                    Column {
                                        HorizontalDivider(
                                            thickness = 0.75.dp,
                                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                        )
                                        NavigationBar(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            tonalElevation = 0.dp
                                        ) {
                                            visibleBottomNavItems.forEach { item ->
                                                val selected = currentTab == item.tab
                                                NavigationBarItem(
                                                    selected = selected,
                                                    onClick = { navigateTo(item.tab, 0) },
                                                    icon = {
                                                        Icon(
                                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                            contentDescription = item.label
                                                        )
                                                    },
                                                    label = {
                                                        Text(
                                                            text = item.label,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    },
                                                    colors = NavigationBarItemDefaults.colors(
                                                        selectedIconColor = AmberSecondary,
                                                        selectedTextColor = AmberSecondary,
                                                        indicatorColor = AmberSecondary.copy(alpha = 0.14f),
                                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                                    ),
                                                    modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                                                )
                                            }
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
                                if (useExecutiveWideLayout) {
                                    ExecutiveNavySidebar(
                                        currentTab = currentTab,
                                        projectsSubTab = projectsSubTab,
                                        resourcesSubTab = resourcesSubTab,
                                        financeSubTab = financeSubTab,
                                        reportsSubTab = reportsSubTab,
                                        permissions = permissions,
                                        sectorProfile = sectorProfile,
                                        visibleModules = visibleModules,
                                        homeLabel = cs.homeNavLabel,
                                        onNavigate = navigateTo,
                                        onOpenChat = { activeSheet = ActiveTopBarSheet.CHAT },
                                        onOpenProfile = { activeSheet = ActiveTopBarSheet.PROFILE },
                                        onOpenCompanySwitcher = { showCompanySwitcherDialog = true }
                                    )
                                }

                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .widthIn(max = 1240.dp)
                                ) {
                                    if (!currentRoute.isRootHome && useExecutiveWideLayout) {
                                        val breadcrumbs = remember(currentRoute, strings, cs, sectorProfile) {
                                            buildBreadcrumbs(currentRoute, strings, cs, sectorProfile)
                                        }
                                        val prevLabel = remember(navController.backStack, permissions, strings, cs, sectorProfile) {
                                            navController.previousAccessibleLabel(permissions, strings, cs, sectorProfile)
                                        }
                                        BtpInnerNavigationStrip(
                                            breadcrumbs = breadcrumbs,
                                            previousPageLabel = prevLabel,
                                            isWideScreen = useExecutiveWideLayout,
                                            cs = cs,
                                            accentColor = AmberSecondary,
                                            onBackClick = handleBackNavigation,
                                            onBreadcrumbClick = handleBreadcrumbClick
                                        )
                                    }

                                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                        Crossfade(targetState = currentRoute, label = "route_crossfade") { route ->
                                            when {
                                                !navController.canAccess(route, permissions) -> {
                                                    BtpRestrictedAccessScreen(
                                                        cs = cs,
                                                        onBackClick = handleBackNavigation,
                                                        onReturnHome = { navController.resetToHome() }
                                                    )
                                                }
                                                 route.isDetail -> {
                                                    val actorName = authState.currentUser?.fullName ?: "المدير العام"
                                                    BtpEntityDetailScreen(
                                                        route = route,
                                                        projectsState = projectsState,
                                                        resourcesState = resourcesState,
                                                        financeState = financeState,
                                                        currency = preferences.currencySymbol,
                                                        currentLanguage = currentLanguage,
                                                        cs = cs,
                                                        permissions = permissions,
                                                        suggestedEquipmentCategories = sectorProfile.suggestedEquipmentCategories,
                                                        onBack = handleBackNavigation,
                                                        onSaveProject = projectsViewModel::saveProject,
                                                        onDeleteProject = projectsViewModel::deleteProject,
                                                        onSaveSite = projectsViewModel::saveSite,
                                                        onDeleteSite = projectsViewModel::deleteSite,
                                                        onSaveTask = projectsViewModel::saveTask,
                                                        onToggleTaskComplete = projectsViewModel::toggleTaskComplete,
                                                        onDeleteTask = projectsViewModel::deleteTask,
                                                        onCycleEmployeeAttendance = resourcesViewModel::cycleEmployeeAttendance,
                                                        onSaveEmployee = resourcesViewModel::saveEmployee,
                                                        onDeleteEmployee = resourcesViewModel::deleteEmployee,
                                                        onCycleEquipmentStatus = resourcesViewModel::cycleEquipmentStatus,
                                                        onSaveEquipment = resourcesViewModel::saveEquipment,
                                                        onDeleteEquipment = resourcesViewModel::deleteEquipment,
                                                        onAdjustMaterialStock = resourcesViewModel::adjustMaterialStock,
                                                        onSaveMaterial = resourcesViewModel::saveMaterial,
                                                        onDeleteMaterial = resourcesViewModel::deleteMaterial,
                                                        onSaveExpense = financeViewModel::saveExpense,
                                                        onDeleteExpense = financeViewModel::deleteExpense,
                                                        onSaveInvoice = financeViewModel::saveInvoice,
                                                        onRecordPayment = financeViewModel::recordPayment,
                                                        onDeleteInvoice = financeViewModel::deleteInvoice,
                                                        onSaveClient = financeViewModel::saveClient,
                                                        onDeleteClient = financeViewModel::deleteClient,
                                                        onSaveSupplier = financeViewModel::saveSupplier,
                                                        onDeleteSupplier = financeViewModel::deleteSupplier,
                                                        companyName = preferences.companyName,
                                                        currentUserFullName = actorName,
                                                        attendanceLogs = attendanceLogs,
                                                        workerTransactions = workerTransactions,
                                                        payrollItems = payrollItems,
                                                        warehouses = warehouses,
                                                        maintenanceLogs = maintenanceLogs,
                                                        equipmentMovements = equipmentMovements,
                                                        onRecordAttendance = { emp, st, hrs, ot, notes ->
                                                            enterpriseViewModel.recordAttendance(emp, st, hrs, ot, notes)
                                                        },
                                                        onRecordWorkerTransaction = { emp, t, amt, desc, np, ns, rd, rt ->
                                                            enterpriseViewModel.recordWorkerTransaction(
                                                                employee = emp,
                                                                type = t,
                                                                amount = amt,
                                                                description = desc,
                                                                newProjectName = np,
                                                                newSiteName = ns,
                                                                approvedBy = actorName,
                                                                rewardPointsDelta = rd,
                                                                ratingScore = rt
                                                            )
                                                        },
                                                        onSaveExtendedEquipment = { eq, recordExpense ->
                                                            enterpriseViewModel.saveEquipmentWithFinance(eq, recordExpense, actorName)
                                                        },
                                                        onRecordMaintenance = { mLog ->
                                                            enterpriseViewModel.recordMaintenance(mLog, actorName)
                                                        },
                                                        onRecordMovement = enterpriseViewModel::recordMovement,
                                                        documentRequests = documentRequests,
                                                        onSubmitDocumentRequest = { emp, docType, proj, notes, autoApprove ->
                                                            enterpriseViewModel.submitDocumentRequest(
                                                                employee = emp,
                                                                documentType = docType,
                                                                projectName = proj,
                                                                requestedBy = actorName,
                                                                notes = notes,
                                                                autoApprove = autoApprove,
                                                                approverName = actorName
                                                            )
                                                        },
                                                        onApproveDocumentRequest = { req, pdfPath ->
                                                            enterpriseViewModel.approveDocumentRequest(req, actorName, pdfPath)
                                                        },
                                                        onRejectDocumentRequest = { req, reason ->
                                                            enterpriseViewModel.rejectDocumentRequest(req, actorName, reason)
                                                        },
                                                        onFeedback = { msg ->
                                                            coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                                                        }
                                                    )
                                                }
                                                else -> when (route.tab) {
                                                    BtpDestinationTab.DASHBOARD -> DashboardScreen(
                                                        uiState = dashboardState,
                                                        currentUser = authState.currentUser,
                                                        companyName = preferences.companyName,
                                                        currency = preferences.currencySymbol,
                                                        currentLanguage = currentLanguage,
                                                        sectorProfile = sectorProfile,
                                                        activeWorkspace = activeWorkspace,
                                                        onSelectLanguage = authViewModel::setLanguage,
                                                        onNavigate = navigateTo,
                                                        onOpenCompanySwitcher = { showCompanySwitcherDialog = true },
                                                        onOpenChat = { activeSheet = ActiveTopBarSheet.CHAT },
                                                        onOpenClients = {
                                                            navigateToRoute(
                                                                NavRoute(tab = BtpDestinationTab.FINANCE, subTab = 2, partnerTypeTab = 0)
                                                            )
                                                        },
                                                        onOpenSuppliers = {
                                                            navigateToRoute(
                                                                NavRoute(tab = BtpDestinationTab.FINANCE, subTab = 2, partnerTypeTab = 1)
                                                            )
                                                        },
                                                        onUpdateWorkspaceModules = authViewModel::updateWorkspaceEnabledModules,
                                                        onLogout = authViewModel::logout,
                                                        permissions = permissions,
                                                        listState = dashboardListState,
                                                        onOpenProjectDetail = { projId, projName ->
                                                            openDetail(BtpDestinationTab.PROJECTS, 0, DetailEntityType.PROJECT, projId, projName, 0)
                                                        },
                                                        onOpenTaskDetail = { taskId, taskTitle ->
                                                            openDetail(BtpDestinationTab.PROJECTS, 2, DetailEntityType.TASK, taskId, taskTitle, 0)
                                                        }
                                                    )
                                                    BtpDestinationTab.PROJECTS -> ProjectsHubScreen(
                                                        uiState = projectsState,
                                                        selectedSubTab = route.subTab,
                                                        onSubTabChange = { navigateTo(BtpDestinationTab.PROJECTS, it) },
                                                        currency = preferences.currencySymbol,
                                                        onSearchChange = projectsViewModel::setSearchQuery,
                                                        onStatusFilterChange = projectsViewModel::setStatusFilter,
                                                        onSaveProject = projectsViewModel::saveProject,
                                                        onDeleteProject = projectsViewModel::deleteProject,
                                                        onSaveSite = projectsViewModel::saveSite,
                                                        onDeleteSite = projectsViewModel::deleteSite,
                                                        onSaveTask = projectsViewModel::saveTask,
                                                        onToggleTaskComplete = projectsViewModel::toggleTaskComplete,
                                                        onDeleteTask = projectsViewModel::deleteTask,
                                                        permissions = permissions,
                                                        projectsListState = projectsListState,
                                                        sitesListState = sitesListState,
                                                        tasksListState = tasksListState,
                                                        onOpenProjectDetail = { project ->
                                                            openDetail(BtpDestinationTab.PROJECTS, 0, DetailEntityType.PROJECT, project.id, project.name, 0)
                                                        },
                                                        onOpenSiteDetail = { site ->
                                                            openDetail(BtpDestinationTab.PROJECTS, 1, DetailEntityType.SITE, site.id, site.name, 0)
                                                        },
                                                        onOpenTaskDetail = { task ->
                                                            openDetail(BtpDestinationTab.PROJECTS, 2, DetailEntityType.TASK, task.id, task.title, 0)
                                                        },
                                                        currentUserFullName = authState.currentUser?.fullName ?: "المدير العام",
                                                        siteDailyLogs = siteDailyLogs,
                                                        projectTenders = projectTenders,
                                                        onSaveSiteDailyLog = enterpriseViewModel::saveSiteDailyLog,
                                                        onSaveProjectTender = enterpriseViewModel::saveProjectTender,
                                                        onDeleteProjectTender = enterpriseViewModel::deleteProjectTender
                                                    )
                                                    BtpDestinationTab.RESOURCES -> ResourcesHubScreen(
                                                        uiState = resourcesState,
                                                        selectedSubTab = route.subTab,
                                                        onSubTabChange = { navigateTo(BtpDestinationTab.RESOURCES, it) },
                                                        currency = preferences.currencySymbol,
                                                        onSearchChange = resourcesViewModel::setSearchQuery,
                                                        onToggleLowStockOnly = resourcesViewModel::toggleLowStockOnly,
                                                        onCycleEmployeeAttendance = resourcesViewModel::cycleEmployeeAttendance,
                                                        onSaveEmployee = resourcesViewModel::saveEmployee,
                                                        onDeleteEmployee = resourcesViewModel::deleteEmployee,
                                                        onCycleEquipmentStatus = resourcesViewModel::cycleEquipmentStatus,
                                                        onSaveEquipment = resourcesViewModel::saveEquipment,
                                                        onDeleteEquipment = resourcesViewModel::deleteEquipment,
                                                        onAdjustMaterialStock = resourcesViewModel::adjustMaterialStock,
                                                        onSaveMaterial = resourcesViewModel::saveMaterial,
                                                        onDeleteMaterial = resourcesViewModel::deleteMaterial,
                                                        suggestedEquipmentCategories = sectorProfile.suggestedEquipmentCategories,
                                                        currentLanguage = currentLanguage,
                                                        permissions = permissions,
                                                        employeesListState = employeesListState,
                                                        equipmentListState = equipmentListState,
                                                        materialsListState = materialsListState,
                                                        onOpenEmployeeDetail = { emp ->
                                                            openDetail(BtpDestinationTab.RESOURCES, 0, DetailEntityType.EMPLOYEE, emp.id, emp.fullName, 0)
                                                        },
                                                        onOpenEquipmentDetail = { eq ->
                                                            openDetail(BtpDestinationTab.RESOURCES, 1, DetailEntityType.EQUIPMENT, eq.id, eq.name, 0)
                                                        },
                                                        onOpenMaterialDetail = { mat ->
                                                            openDetail(BtpDestinationTab.RESOURCES, 2, DetailEntityType.MATERIAL, mat.id, mat.name, 0)
                                                        },
                                                        companyName = preferences.companyName,
                                                        currentUserFullName = authState.currentUser?.fullName ?: "المدير العام",
                                                        projectNames = projectsState.projects.map { it.name },
                                                        payrollBatches = payrollBatches,
                                                        payrollItems = payrollItems,
                                                        payrollPayments = payrollPayments,
                                                        warehouses = warehouses,
                                                        maintenanceLogs = maintenanceLogs,
                                                        equipmentMovements = equipmentMovements,
                                                        vehicles = vehicles,
                                                        vehicleTrips = vehicleTrips,
                                                        onGeneratePayrollBatch = enterpriseViewModel::generatePayrollBatch,
                                                        onRecordPayrollPayment = enterpriseViewModel::recordPayrollPayment,
                                                        onUpdatePayrollStatus = enterpriseViewModel::updatePayrollStatus,
                                                        onSaveWarehouse = enterpriseViewModel::saveWarehouse,
                                                        onSaveVehicle = enterpriseViewModel::saveVehicle,
                                                        onRecordVehicleTrip = { trip ->
                                                            enterpriseViewModel.recordVehicleTrip(trip, authState.currentUser?.fullName ?: "مسؤول النقل")
                                                        },
                                                        stockMovements = stockMovements,
                                                        purchaseOrders = purchaseOrders,
                                                        onRecordStockMovement = enterpriseViewModel::recordStockMovement,
                                                        onSavePurchaseOrder = enterpriseViewModel::savePurchaseOrder,
                                                        onFeedback = { msg ->
                                                            coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                                                        }
                                                    )
                                                    BtpDestinationTab.FINANCE -> FinanceHubScreen(
                                                        uiState = financeState,
                                                        projectNames = projectsState.projects.map { it.name },
                                                        selectedSubTab = route.subTab,
                                                        onSubTabChange = { navigateTo(BtpDestinationTab.FINANCE, it) },
                                                        currency = preferences.currencySymbol,
                                                        onSearchChange = financeViewModel::setSearchQuery,
                                                        onExpenseCategoryChange = financeViewModel::setExpenseCategoryFilter,
                                                        onSaveExpense = financeViewModel::saveExpense,
                                                        onDeleteExpense = financeViewModel::deleteExpense,
                                                        onSaveInvoice = financeViewModel::saveInvoice,
                                                        onRecordPayment = financeViewModel::recordPayment,
                                                        onDeleteInvoice = financeViewModel::deleteInvoice,
                                                        onSaveClient = financeViewModel::saveClient,
                                                        onDeleteClient = financeViewModel::deleteClient,
                                                        onSaveSupplier = financeViewModel::saveSupplier,
                                                        onDeleteSupplier = financeViewModel::deleteSupplier,
                                                        partnerTypeTab = route.partnerTypeTab,
                                                        onPartnerTypeTabChange = { newPartnerTab ->
                                                            navigateToRoute(
                                                                NavRoute(
                                                                    tab = BtpDestinationTab.FINANCE,
                                                                    subTab = 2,
                                                                    partnerTypeTab = newPartnerTab
                                                                )
                                                            )
                                                        },
                                                        permissions = permissions,
                                                        expensesListState = expensesListState,
                                                        invoicesListState = invoicesListState,
                                                        clientsListState = clientsListState,
                                                        suppliersListState = suppliersListState,
                                                        onOpenExpenseDetail = { exp ->
                                                            openDetail(BtpDestinationTab.FINANCE, 0, DetailEntityType.EXPENSE, exp.id, exp.title, 0)
                                                        },
                                                        onOpenInvoiceDetail = { inv ->
                                                            openDetail(BtpDestinationTab.FINANCE, 1, DetailEntityType.INVOICE, inv.id, inv.invoiceNumber, 0)
                                                        },
                                                        onOpenClientDetail = { client ->
                                                            openDetail(BtpDestinationTab.FINANCE, 2, DetailEntityType.CLIENT, client.id, client.name, 0)
                                                        },
                                                        onOpenSupplierDetail = { supplier ->
                                                            openDetail(BtpDestinationTab.FINANCE, 2, DetailEntityType.SUPPLIER, supplier.id, supplier.name, 1)
                                                        },
                                                        companyName = preferences.companyName,
                                                        currentUserFullName = authState.currentUser?.fullName ?: "المحاسب",
                                                        financialLedger = financialLedger,
                                                        financialAuditLogs = financialAuditLogs,
                                                        currencyRates = currencyRates,
                                                        onPostManualLedgerEntry = enterpriseViewModel::postManualLedgerEntry,
                                                        onApproveLedgerEntry = { entry ->
                                                            enterpriseViewModel.approveLedgerEntry(entry, authState.currentUser?.fullName ?: "المدير العام")
                                                        },
                                                        onEditLedgerWithAudit = { entry, t, a, st, reason ->
                                                            enterpriseViewModel.editLedgerEntryWithAudit(
                                                                entry = entry,
                                                                newTitle = t,
                                                                newAmount = a,
                                                                newPaymentStatus = st,
                                                                modifiedBy = authState.currentUser?.fullName ?: "المحاسب",
                                                                reason = reason
                                                            )
                                                        },
                                                        onAttemptDeleteLedger = { entry ->
                                                            enterpriseViewModel.attemptDeleteLedger(entry, authState.currentUser?.fullName ?: "المستخدم")
                                                        },
                                                        onSaveCurrencyRate = enterpriseViewModel::saveCurrencyRate,
                                                        onFeedback = { msg ->
                                                            coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                                                        }
                                                    )
                                                    BtpDestinationTab.REPORTS -> ReportsAndSecurityScreen(
                                                        reportsState = reportsState,
                                                        authState = authState,
                                                        preferences = preferences,
                                                        allUsers = allUsers,
                                                        currentLanguage = currentLanguage,
                                                        onSelectLanguage = authViewModel::setLanguage,
                                                        selectedSubTab = route.subTab,
                                                        onSubTabChange = { navigateTo(BtpDestinationTab.REPORTS, it) },
                                                        onCreateUser = authViewModel::createUser,
                                                        onChangePassword = authViewModel::changeCurrentPassword,
                                                        onToggleUserActive = authViewModel::toggleUserActive,
                                                        onSetDarkThemeMode = authViewModel::setDarkThemeMode,
                                                        onUpdateCompanySettings = authViewModel::updateCompanySettings,
                                                        onResetSampleData = authViewModel::resetDemoData,
                                                        onLogout = authViewModel::logout,
                                                        onClearMessages = authViewModel::clearMessages,
                                                        workspaceState = workspaceState,
                                                        companyMembers = companyMembers,
                                                        sectorProfile = sectorProfile,
                                                        onOpenCompanySwitcher = { showCompanySwitcherDialog = true },
                                                        onOpenCloudWorkspace = { showCloudWorkspaceDialog = true },
                                                        onUpdateCloudMemberRole = authViewModel::updateCloudMemberRole,
                                                        permissions = permissions,
                                                        reportsListState = reportsListState,
                                                        securityListState = securityListState,
                                                        projects = projectsState.projects,
                                                        equipment = resourcesState.equipment,
                                                        maintenanceLogs = maintenanceLogs,
                                                        vehicles = vehicles,
                                                        payrollBatches = payrollBatches,
                                                        suppliers = financeState.suppliers,
                                                        ledger = financialLedger,
                                                        onCreateJsonBackup = { onDone ->
                                                            enterpriseViewModel.createJsonBackup(context, onDone)
                                                        },
                                                        onRestoreJsonBackup = enterpriseViewModel::restoreJsonBackup,
                                                        onFeedback = { msg ->
                                                            coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                                                        },
                                                        updateCheckState = updateCheckState,
                                                        onToggleAutoCheckUpdates = authViewModel::setAutoCheckUpdates,
                                                        onSaveUpdateFeedUrl = { url ->
                                                            authViewModel.setUpdateFeedUrl(url)
                                                            coroutineScope.launch {
                                                                snackbarHostState.showSnackbar("تم حفظ مصدر التحديثات")
                                                            }
                                                        },
                                                        onCheckUpdatesNow = { triggerUpdateCheck(true) },
                                                        onInstallUpdate = { release, source ->
                                                            if (source == UpdateSource.GOOGLE_PLAY) {
                                                                triggerUpdateCheck(true)
                                                            } else if (!AppUpdateHelper.openUpdateUrl(context, release.downloadUrl)) {
                                                                coroutineScope.launch {
                                                                    snackbarHostState.showSnackbar("تعذر فتح رابط التحديث")
                                                                }
                                                            }
                                                        },
                                                        onCompletePlayUpdate = {
                                                            runCatching { appUpdateManager?.completeUpdate() }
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

                    // Active Top Navigation Bar Overlay Centers
                    when (activeSheet) {
                        ActiveTopBarSheet.CHAT -> {
                            BtpChatDialog(
                                currentUser = authState.currentUser,
                                permissions = permissions,
                                channels = filteredChannels,
                                selectedChannelId = selectedChannelId,
                                messages = selectedChannelMessages,
                                filterType = chatFilterType,
                                searchQuery = chatSearchQuery,
                                allUsers = allUsers,
                                projects = projectsList,
                                onSelectChannel = topBarViewModel::selectChannel,
                                onFilterTypeChange = topBarViewModel::setChatFilterType,
                                onSearchQueryChange = topBarViewModel::setChatSearchQuery,
                                onSendMessage = topBarViewModel::sendChatMessage,
                                onStartDirectChat = topBarViewModel::startDirectConversation,
                                onCreateGroupChannel = topBarViewModel::createGroupChannel,
                                onMarkAllRead = topBarViewModel::markAllChannelsRead,
                                onDismiss = { activeSheet = ActiveTopBarSheet.NONE }
                            )
                        }
                        ActiveTopBarSheet.NOTIFICATIONS -> {
                            NotificationsCenterDialog(
                                notifications = visibleNotifications,
                                preferences = notificationPreferences,
                                permissions = permissions,
                                onMarkRead = topBarViewModel::markNotificationRead,
                                onMarkAllRead = topBarViewModel::markAllNotificationsRead,
                                onTogglePreference = topBarViewModel::toggleNotificationPreference,
                                onNavigateFromNotification = { notif ->
                                    if (notif.category == "CHAT") {
                                        activeSheet = ActiveTopBarSheet.CHAT
                                    } else {
                                        activeSheet = ActiveTopBarSheet.NONE
                                        navigateTo(notificationTargetTab(notif.targetTab), notif.targetSubTab)
                                    }
                                },
                                onDismiss = { activeSheet = ActiveTopBarSheet.NONE }
                            )
                        }
                        ActiveTopBarSheet.PROFILE -> {
                            val currentUser = authState.currentUser
                            if (currentUser != null) {
                                UserProfileDialog(
                                    user = currentUser,
                                    companyName = preferences.companyName,
                                    currentLanguage = currentLanguage,
                                    devices = activeDevices,
                                    onUpdateProfile = authViewModel::updateCurrentUserProfile,
                                    onVerifyAndChangePassword = authViewModel::verifyAndChangePassword,
                                    onOpenLanguagePicker = { activeSheet = ActiveTopBarSheet.LANGUAGE },
                                    onRevokeDevice = topBarViewModel::revokeDeviceSession,
                                    onLogout = authViewModel::logout,
                                    onDismiss = { activeSheet = ActiveTopBarSheet.NONE }
                                )
                            }
                        }
                        ActiveTopBarSheet.SEARCH -> {
                            GlobalSearchDialog(
                                query = globalSearchQuery,
                                selectedCategory = globalSearchCategory,
                                results = globalSearchResults,
                                permissions = permissions,
                                onQueryChange = topBarViewModel::setGlobalSearchQuery,
                                onCategoryChange = topBarViewModel::setGlobalSearchCategory,
                                onResultClick = { result ->
                                    if (result.openChatChannelId != null) {
                                        topBarViewModel.selectChannel(result.openChatChannelId)
                                        activeSheet = ActiveTopBarSheet.CHAT
                                    } else {
                                        activeSheet = ActiveTopBarSheet.NONE
                                        navigateTo(result.targetTab, result.targetSubTab)
                                    }
                                },
                                onDismiss = { activeSheet = ActiveTopBarSheet.NONE }
                            )
                        }
                        ActiveTopBarSheet.QUICK_ACTIONS -> {
                            QuickActionsDialog(
                                permissions = permissions,
                                onTriggerAction = { action ->
                                    activeSheet = ActiveTopBarSheet.NONE
                                    when (action) {
                                        QuickActionType.ADD_WORKER -> showQuickWorkerDialog = true
                                        QuickActionType.ADD_PROJECT -> showQuickProjectDialog = true
                                        QuickActionType.RECORD_EXPENSE -> showQuickExpenseDialog = true
                                        QuickActionType.ADD_EQUIPMENT -> showQuickEquipmentDialog = true
                                        QuickActionType.REPORT_FAULT -> showQuickFaultDialog = true
                                        QuickActionType.SEND_MESSAGE -> activeSheet = ActiveTopBarSheet.CHAT
                                        QuickActionType.CREATE_TASK -> showQuickTaskDialog = true
                                    }
                                },
                                onDismiss = { activeSheet = ActiveTopBarSheet.NONE }
                            )
                        }
                        ActiveTopBarSheet.TASKS -> {
                            TasksCenterDialog(
                                currentUser = authState.currentUser,
                                tasks = centerTasks,
                                onToggleComplete = topBarViewModel::toggleTaskComplete,
                                onUpdateProgress = topBarViewModel::updateTaskProgress,
                                onAddTaskClick = {
                                    activeSheet = ActiveTopBarSheet.NONE
                                    showQuickTaskDialog = true
                                },
                                onDismiss = { activeSheet = ActiveTopBarSheet.NONE }
                            )
                        }
                        ActiveTopBarSheet.SYNC -> {
                            SyncStatusDialog(
                                snapshot = syncSnapshot,
                                outbox = syncOutbox,
                                onSyncNow = topBarViewModel::syncNow,
                                onRetryFailed = topBarViewModel::retryFailedSync,
                                onClearSynced = topBarViewModel::clearSyncedOutbox,
                                onDismiss = { activeSheet = ActiveTopBarSheet.NONE },
                                workspaceState = workspaceState,
                                currentLanguage = currentLanguage,
                                onOpenCloudWorkspace = { showCloudWorkspaceDialog = true }
                            )
                        }
                        ActiveTopBarSheet.LANGUAGE -> {
                            LanguagePickerDialog(
                                currentLanguage = currentLanguage,
                                onSelectLanguage = authViewModel::setLanguage,
                                onDismiss = { activeSheet = ActiveTopBarSheet.NONE }
                            )
                        }
                        ActiveTopBarSheet.NONE -> Unit
                    }

                    // Company Switcher & Multi-Sector Registration Dialog
                    if (showCompanySwitcherDialog) {
                        CompanySwitcherDialog(
                            workspaces = companyWorkspaces,
                            activeCompanyId = preferences.activeCompanyId,
                            customSectors = customSectors,
                            currentLanguage = currentLanguage,
                            isCloudSignedIn = workspaceState.isGoogleSignedIn,
                            onSwitchCompany = authViewModel::switchActiveCompany,
                            onRegisterCompany = { name, sectorCode, currency, customTitle, customTagline ->
                                authViewModel.registerLocalCompanyWithSector(
                                    companyName = name,
                                    sectorCode = sectorCode,
                                    currencySymbol = currency,
                                    customSectorTitle = customTitle,
                                    customSectorTagline = customTagline
                                )
                            },
                            onOpenCloudWorkspace = { showCloudWorkspaceDialog = true },
                            onDismiss = { showCompanySwitcherDialog = false }
                        )
                    }

                    // Cloud Workspace Setup Dialog (for Google-signed-in accounts or manual trigger)
                    LaunchedEffect(authState.statusMessage, workspaceState.isCloudLinked) {
                        if (workspaceState.isCloudLinked &&
                            (authState.statusMessage == "MSG_COMPANY_CREATED" || authState.statusMessage == "MSG_COMPANY_JOINED")
                        ) {
                            showCloudWorkspaceDialog = false
                        }
                    }

                    if ((workspaceState.needsWorkspaceSetup && !workspaceBannerDismissed) || showCloudWorkspaceDialog) {
                        CloudWorkspaceDialog(
                            initialCompanyName = preferences.companyName,
                            initialCurrency = preferences.currencySymbol,
                            currentLanguage = currentLanguage,
                            isLoading = authState.isLoading,
                            errorMessage = authState.errorMessage,
                            customSectors = customSectors,
                            onCreateWorkspace = { name, currency, defaultRole, sectorCode, customTitle, customTagline ->
                                authViewModel.createCompanyWorkspace(
                                    companyName = name,
                                    currencySymbol = currency,
                                    defaultInviteRole = defaultRole,
                                    sectorCode = sectorCode,
                                    customSectorTitle = customTitle,
                                    customSectorTagline = customTagline
                                )
                            },
                            onJoinWorkspace = { code ->
                                authViewModel.joinCompanyByInviteCode(code)
                            },
                            onSkipForNow = {
                                showCloudWorkspaceDialog = false
                                authViewModel.clearMessages()
                                authViewModel.dismissWorkspaceSetupForNow()
                            }
                        )
                    }

                    // Quick Actions target dialogs
                    if (showQuickWorkerDialog) {
                        EmployeeFormDialog(
                            initial = null,
                            onSave = {
                                topBarViewModel.saveEmployee(it)
                                showQuickWorkerDialog = false
                                navigateTo(BtpDestinationTab.RESOURCES, 0)
                            },
                            onDismiss = { showQuickWorkerDialog = false }
                        )
                    }
                    if (showQuickProjectDialog) {
                        ProjectFormDialog(
                            initial = null,
                            onSave = {
                                topBarViewModel.saveProject(it)
                                showQuickProjectDialog = false
                                navigateTo(BtpDestinationTab.PROJECTS, 0)
                            },
                            onDismiss = { showQuickProjectDialog = false }
                        )
                    }
                    if (showQuickExpenseDialog) {
                        ExpenseFormDialog(
                            initial = null,
                            projectNames = projectsList.map { it.name },
                            onSave = {
                                topBarViewModel.saveExpense(it)
                                showQuickExpenseDialog = false
                                navigateTo(BtpDestinationTab.FINANCE, 0)
                            },
                            onDismiss = { showQuickExpenseDialog = false }
                        )
                    }
                    if (showQuickEquipmentDialog) {
                        EquipmentFormDialog(
                            initial = null,
                            suggestedCategories = sectorProfile.suggestedEquipmentCategories,
                            currentLanguage = currentLanguage,
                            onSave = {
                                topBarViewModel.saveEquipment(it)
                                showQuickEquipmentDialog = false
                                navigateTo(BtpDestinationTab.RESOURCES, 1)
                            },
                            onDismiss = { showQuickEquipmentDialog = false }
                        )
                    }
                    if (showQuickFaultDialog) {
                        FaultReportDialog(
                            equipmentNames = equipmentList.map { it.name },
                            siteNames = sitesList.map { it.name },
                            onSubmit = { eqName, siteName, severity, desc ->
                                topBarViewModel.reportEquipmentFault(eqName, siteName, severity, desc)
                                showQuickFaultDialog = false
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(strings.topBar.faultRecordedMsg)
                                }
                            },
                            onDismiss = { showQuickFaultDialog = false }
                        )
                    }
                    if (showQuickTaskDialog) {
                        ScheduleTaskFormDialog(
                            initial = null,
                            projectNames = projectsList.map { it.name },
                            onSave = {
                                topBarViewModel.saveTask(it)
                                showQuickTaskDialog = false
                                activeSheet = ActiveTopBarSheet.TASKS
                            },
                            onDismiss = { showQuickTaskDialog = false }
                        )
                    }
                    if (showExitConfirmDialog) {
                        BtpExitConfirmationDialog(
                            cs = cs,
                            onConfirmExit = {
                                showExitConfirmDialog = false
                                (context as? Activity)?.finish()
                            },
                            onStayInApp = { showExitConfirmDialog = false }
                        )
                    }
                    activeUpdateDialog?.let { (release, source) ->
                        AppUpdateAvailableDialog(
                            release = release,
                            source = source,
                            onInstallUpdate = {
                                activeUpdateDialog = null
                                if (source == UpdateSource.GOOGLE_PLAY) {
                                    triggerUpdateCheck(true)
                                } else if (!AppUpdateHelper.openUpdateUrl(context, release.downloadUrl)) {
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("تعذر فتح رابط التحديث")
                                    }
                                }
                            },
                            onDismiss = {
                                authViewModel.dismissUpdateVersion(release.versionName)
                                activeUpdateDialog = null
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VeltronNavigationDrawerSheet(
    currentUser: UserAccountEntity?,
    companyName: String,
    sectorProfile: SectorProfile,
    currentLanguage: AppLanguage,
    isDark: Boolean,
    pendingTasksCount: Int,
    syncState: SyncState,
    visibleModules: List<VeltronModuleKey>,
    onSelectModule: (VeltronModuleKey) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenQuickActions: () -> Unit,
    onOpenTasksCenter: () -> Unit,
    onOpenSyncStatus: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onOpenCompanySwitcher: () -> Unit,
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit
) {
    val strings = LocalAppStrings.current
    val tb = strings.topBar
    ModalDrawerSheet(
        drawerContainerColor = NavyPrimaryDark,
        drawerContentColor = Color.White,
        modifier = Modifier.widthIn(max = 310.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenProfile)
                    .testTag("topbar_profile_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(10.dp)
                ) {
                    BtpBrandEmblem(size = 44.dp, onDarkBackground = true)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentUser?.fullName ?: "VELTRON MANAGER",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$companyName • ${sectorProfile.shortBadge}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        currentUser?.let {
                            Text(
                                text = tb.translateRole(it.role),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Quick utility pills inside drawer (Language, Tasks, Quick Add, Sync)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = AmberSecondary.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenQuickActions)
                        .testTag("topbar_quick_actions_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "+ ${tb.quickActionsTitle}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = AmberBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                    }
                }
                Surface(
                    color = Color.White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenLanguagePicker)
                        .testTag("dashboard_language_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = currentLanguage.nativeName,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                    }
                }
            }

            SidebarNavRow(
                label = if (pendingTasksCount > 0) "${tb.tasksCenterTitle} ($pendingTasksCount)" else tb.tasksCenterTitle,
                icon = Icons.Default.CalendarMonth,
                isActive = false,
                onClick = onOpenTasksCenter,
                testTag = "topbar_tasks_button"
            )

            SidebarNavRow(
                label = when (syncState) {
                    SyncState.ONLINE -> "${tb.syncStatusTitle}: ${tb.syncOnline}"
                    SyncState.OFFLINE -> "${tb.syncStatusTitle}: ${tb.syncOffline}"
                    SyncState.SYNCHRONIZING -> tb.syncSynchronizing
                    SyncState.SYNC_ERROR -> "${tb.syncStatusTitle}: ${tb.syncError}"
                },
                icon = if (syncState == SyncState.ONLINE) Icons.Default.CheckCircle else Icons.Default.CloudOff,
                isActive = false,
                onClick = onOpenSyncStatus,
                testTag = "topbar_sync_button"
            )

            HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

            visibleModules.forEach { key ->
                SidebarNavRow(
                    label = key.label(currentLanguage),
                    icon = key.icon,
                    isActive = false,
                    onClick = { onSelectModule(key) },
                    testTag = "drawer_module_${key.id.lowercase()}"
                )
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.14f), modifier = Modifier.padding(vertical = 4.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onToggleDarkTheme(!isDark) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                        contentDescription = strings.themeDark,
                        tint = AmberBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = strings.themeDark,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
                Switch(
                    checked = isDark,
                    onCheckedChange = onToggleDarkTheme
                )
            }

            SidebarNavRow(
                label = "تبديل / تسجيل شركة",
                icon = Icons.Default.SwapHoriz,
                isActive = false,
                onClick = onOpenCompanySwitcher
            )

            SidebarNavRow(
                label = strings.companySettingsTitle,
                icon = Icons.Filled.Security,
                isActive = false,
                onClick = onOpenSettings
            )

            SidebarNavRow(
                label = strings.lockExitBtn,
                icon = Icons.Default.Logout,
                isActive = false,
                onClick = onLogout
            )
        }
    }
}

@Composable
private fun ExecutiveNavySidebar(
    currentTab: BtpDestinationTab,
    projectsSubTab: Int,
    resourcesSubTab: Int,
    financeSubTab: Int,
    reportsSubTab: Int,
    permissions: RolePermissions,
    sectorProfile: SectorProfile,
    visibleModules: List<VeltronModuleKey>,
    homeLabel: String,
    onNavigate: (BtpDestinationTab, Int) -> Unit,
    onOpenChat: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenCompanySwitcher: () -> Unit
) {
    val labels = sectorProfile.moduleTitles
    fun modTitle(idx: Int, fallback: String): String = labels.getOrNull(idx)?.title ?: fallback
    val enabledSet = remember(visibleModules) { visibleModules.toSet() }

    Column(
        modifier = Modifier
            .width(215.dp)
            .fillMaxHeight()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF071D46), NavyPrimaryDark, Color(0xFF061635))
                )
            )
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            SidebarNavRow(
                label = homeLabel,
                icon = Icons.Filled.Home,
                isActive = currentTab == BtpDestinationTab.DASHBOARD,
                onClick = { onNavigate(BtpDestinationTab.DASHBOARD, 0) },
                testTag = "nav_dashboard"
            )
            if (VeltronModuleKey.PROJECTS in enabledSet) {
                SidebarNavRow(
                    label = modTitle(0, "Projects"),
                    icon = Icons.Filled.Apartment,
                    isActive = currentTab == BtpDestinationTab.PROJECTS && projectsSubTab == 0,
                    onClick = { onNavigate(BtpDestinationTab.PROJECTS, 0) },
                    testTag = "nav_projects"
                )
                SidebarNavRow(
                    label = modTitle(1, "Sites"),
                    icon = Icons.Filled.Domain,
                    isActive = currentTab == BtpDestinationTab.PROJECTS && projectsSubTab == 1,
                    onClick = { onNavigate(BtpDestinationTab.PROJECTS, 1) }
                )
                SidebarNavRow(
                    label = modTitle(2, "Schedule"),
                    icon = Icons.Filled.CalendarMonth,
                    isActive = currentTab == BtpDestinationTab.PROJECTS && projectsSubTab == 2,
                    onClick = { onNavigate(BtpDestinationTab.PROJECTS, 2) }
                )
            }
            if (VeltronModuleKey.EQUIPMENT in enabledSet) {
                SidebarNavRow(
                    label = modTitle(4, "Equipment"),
                    icon = Icons.Filled.PrecisionManufacturing,
                    isActive = currentTab == BtpDestinationTab.RESOURCES && resourcesSubTab == 1,
                    onClick = { onNavigate(BtpDestinationTab.RESOURCES, 1) },
                    testTag = "nav_resources"
                )
            }
            if (VeltronModuleKey.STOCK in enabledSet || VeltronModuleKey.PURCHASES in enabledSet) {
                SidebarNavRow(
                    label = modTitle(8, "Stock"),
                    icon = Icons.Filled.Inventory2,
                    isActive = currentTab == BtpDestinationTab.RESOURCES && resourcesSubTab == 2,
                    onClick = { onNavigate(BtpDestinationTab.RESOURCES, 2) }
                )
            }
            if (permissions.canViewFinance && (VeltronModuleKey.FINANCE in enabledSet || VeltronModuleKey.ACCOUNTING in enabledSet || VeltronModuleKey.INVOICES in enabledSet)) {
                SidebarNavRow(
                    label = modTitle(10, "Finance"),
                    icon = Icons.Filled.AccountBalanceWallet,
                    isActive = currentTab == BtpDestinationTab.FINANCE,
                    onClick = { onNavigate(BtpDestinationTab.FINANCE, 0) },
                    testTag = "nav_finance"
                )
            }
            if (VeltronModuleKey.WORKERS in enabledSet || VeltronModuleKey.HR in enabledSet) {
                SidebarNavRow(
                    label = modTitle(11, "HR"),
                    icon = Icons.Filled.Groups,
                    isActive = currentTab == BtpDestinationTab.RESOURCES && resourcesSubTab == 0,
                    onClick = { onNavigate(BtpDestinationTab.RESOURCES, 0) }
                )
            }
            if (VeltronModuleKey.REPORTS in enabledSet) {
                SidebarNavRow(
                    label = modTitle(7, "Reports"),
                    icon = Icons.Filled.Assessment,
                    isActive = currentTab == BtpDestinationTab.REPORTS && reportsSubTab == 0,
                    onClick = { onNavigate(BtpDestinationTab.REPORTS, 0) },
                    testTag = "nav_reports"
                )
            }
            if (VeltronModuleKey.MESSAGES in enabledSet) {
                SidebarNavRow(
                    label = modTitle(15, "Chat"),
                    icon = Icons.Filled.ChatBubbleOutline,
                    isActive = false,
                    onClick = onOpenChat
                )
            }
            SidebarNavRow(
                label = modTitle(13, "Security"),
                icon = Icons.Filled.Security,
                isActive = currentTab == BtpDestinationTab.REPORTS && reportsSubTab == 1,
                onClick = { onNavigate(BtpDestinationTab.REPORTS, 1) }
            )
            SidebarNavRow(
                label = modTitle(14, "Profile"),
                icon = Icons.Filled.HelpOutline,
                isActive = false,
                onClick = onOpenProfile
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Bottom Sector Visual Promo Card (matching reference left-bottom artwork + slogan)
        Card(
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, AmberBright.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenCompanySwitcher)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = sectorProfile.heroBannerRes),
                    contentDescription = sectorProfile.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, NavyPrimaryDark.copy(alpha = 0.92f))
                            )
                        )
                )
                Text(
                    text = sectorProfile.sidebarSlogan,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                )
            }
        }
    }
}

@Composable
private fun SidebarNavRow(
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    onClick: () -> Unit,
    testTag: String? = null
) {
    Surface(
        color = if (isActive) AmberBright else Color.Transparent,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) Color(0xFF0A1D3D) else Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (isActive) Color(0xFF0A1D3D) else Color.White.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExecutiveBottomShortcutStrip(
    sectorProfile: SectorProfile,
    activeCompanyBadge: String,
    projectsLabel: String,
    reportsLabel: String,
    sitesLabel: String,
    scheduleLabel: String,
    notificationsLabel: String,
    helpLabel: String,
    unreadNotifications: Int,
    isOnline: Boolean,
    connectedLabel: String,
    versionLabel: String,
    onSectorClick: () -> Unit,
    onProjectsClick: () -> Unit,
    onReportsClick: () -> Unit,
    onSitesClick: () -> Unit,
    onScheduleClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onHelpClick: () -> Unit
) {
    Surface(
        color = Color(0xFF08245A),
        shadowElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(AmberBright.copy(alpha = 0.65f))
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = AmberBright,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onSectorClick)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(id = sectorProfile.emblemRes),
                            contentDescription = activeCompanyBadge,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = activeCompanyBadge,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0A1D3D),
                            maxLines = 1
                        )
                    }
                }

                BottomStripButton(icon = Icons.Filled.Apartment, label = projectsLabel, onClick = onProjectsClick)
                BottomStripButton(icon = Icons.Filled.Assessment, label = reportsLabel, onClick = onReportsClick)
                BottomStripButton(icon = Icons.Filled.LocationOn, label = sitesLabel, onClick = onSitesClick)
                BottomStripButton(icon = Icons.Filled.CalendarMonth, label = scheduleLabel, onClick = onScheduleClick)
                BottomStripButton(
                    icon = Icons.Filled.Notifications,
                    label = notificationsLabel,
                    badge = unreadNotifications,
                    onClick = onNotificationsClick
                )
                BottomStripButton(icon = Icons.Filled.HelpOutline, label = helpLabel, onClick = onHelpClick)

                Column(horizontalAlignment = Alignment.End) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isOnline) Icons.Filled.CheckCircle else Icons.Filled.CloudOff,
                            contentDescription = null,
                            tint = if (isOnline) StatusSuccess else AmberBright,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = connectedLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = versionLabel,
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomStripButton(
    icon: ImageVector,
    label: String,
    badge: Int = 0,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Box {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            if (badge > 0) {
                Surface(
                    color = StatusDanger,
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(12.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (badge > 9) "9+" else "$badge",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
        Text(
            text = label,
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.9f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

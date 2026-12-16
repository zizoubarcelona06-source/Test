package com.example.ui.screens.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppStrings
import com.example.core.localization.cloudStringsFor
import com.example.core.sector.SectorCatalog
import com.example.core.sector.SectorProfile
import com.example.core.security.RolePermissionPolicy
import com.example.core.security.RolePermissions
import com.example.core.util.Formatters
import com.example.data.local.entity.UserAccountEntity
import com.example.ui.components.BtpUnifiedModuleIcon
import com.example.ui.components.LanguagePickerDialog
import com.example.ui.components.StatusChip
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavyPrimaryDark
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerBg
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.viewmodel.DashboardAlertType
import com.example.viewmodel.DashboardUiState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class BtpDestinationTab {
    DASHBOARD, PROJECTS, RESOURCES, FINANCE, REPORTS
}

private enum class ModuleActionType {
    NAVIGATE, COMPANY_SWITCHER, CHAT
}

private data class ExecutiveModuleCardData(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color,
    val isAlert: Boolean,
    val tag: String,
    val actionType: ModuleActionType = ModuleActionType.NAVIGATE,
    val targetTab: BtpDestinationTab = BtpDestinationTab.DASHBOARD,
    val targetSubTab: Int = 0
)

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    currentUser: UserAccountEntity?,
    companyName: String,
    currency: String,
    currentLanguage: AppLanguage,
    sectorProfile: SectorProfile = SectorCatalog.resolve("BTP", currentLanguage),
    onSelectLanguage: (AppLanguage) -> Unit,
    onNavigate: (BtpDestinationTab, Int) -> Unit,
    onOpenCompanySwitcher: () -> Unit = {},
    onOpenChat: () -> Unit = {},
    onLogout: () -> Unit,
    permissions: RolePermissions = RolePermissionPolicy.permissionsFor("مدير عام"),
    listState: LazyListState = rememberLazyListState(),
    onOpenProjectDetail: (Long, String) -> Unit = { _, _ -> },
    onOpenTaskDetail: (Long, String) -> Unit = { _, _ -> }
) {
    val strings = LocalAppStrings.current
    val cs = remember(currentLanguage) { cloudStringsFor(currentLanguage) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    // Live ticking clock matching executive top-right card
    var currentMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val locale = remember(currentLanguage) { Locale(currentLanguage.code) }
    val timeText = remember(currentMillis, locale) {
        SimpleDateFormat("HH:mm:ss", locale).format(Date(currentMillis))
    }
    val dateText = remember(currentMillis, locale) {
        SimpleDateFormat("EEEE, dd MMMM yyyy", locale).format(Date(currentMillis))
    }

    val labels = sectorProfile.moduleTitles
    fun modTitle(idx: Int, fallback: String): String = labels.getOrNull(idx)?.title ?: fallback
    fun modSub(idx: Int, fallback: String): String = labels.getOrNull(idx)?.subtitle ?: fallback

    val modules = listOf(
        ExecutiveModuleCardData(
            title = modTitle(0, strings.modProjects),
            subtitle = "${uiState.totalProjectsCount} • ${modSub(0, strings.modProjectsSub)}",
            icon = Icons.Filled.Apartment,
            accentColor = Color(0xFF1D4ED8),
            isAlert = false,
            tag = "shortcut_projects_0",
            targetTab = BtpDestinationTab.PROJECTS,
            targetSubTab = 0
        ),
        ExecutiveModuleCardData(
            title = modTitle(1, strings.modSites),
            subtitle = "${uiState.activeSitesCount} • ${modSub(1, strings.modSitesSub)}",
            icon = Icons.Filled.Domain,
            accentColor = Color(0xFF0284C7),
            isAlert = false,
            tag = "shortcut_projects_1",
            targetTab = BtpDestinationTab.PROJECTS,
            targetSubTab = 1
        ),
        ExecutiveModuleCardData(
            title = modTitle(2, strings.modSchedule),
            subtitle = "${uiState.upcomingTasks.size} • ${modSub(2, strings.modScheduleSub)}",
            icon = Icons.Filled.CalendarMonth,
            accentColor = Color(0xFF0E7490),
            isAlert = false,
            tag = "shortcut_projects_2",
            targetTab = BtpDestinationTab.PROJECTS,
            targetSubTab = 2
        ),
        ExecutiveModuleCardData(
            title = modTitle(3, strings.modSchedule),
            subtitle = modSub(3, strings.modScheduleSub),
            icon = Icons.Filled.TaskAlt,
            accentColor = Color(0xFFF59E0B),
            isAlert = uiState.overdueTasksCount > 0,
            tag = "shortcut_tasks_overview",
            targetTab = BtpDestinationTab.PROJECTS,
            targetSubTab = 2
        ),
        ExecutiveModuleCardData(
            title = modTitle(4, strings.modEquipment),
            subtitle = "${uiState.activeEquipmentCount} • ${modSub(4, strings.modEquipmentSub)}",
            icon = Icons.Filled.PrecisionManufacturing,
            accentColor = Color(0xFFD97706),
            isAlert = uiState.maintenanceEquipmentCount > 0,
            tag = "shortcut_resources_1",
            targetTab = BtpDestinationTab.RESOURCES,
            targetSubTab = 1
        ),
        ExecutiveModuleCardData(
            title = modTitle(5, strings.modSites),
            subtitle = modSub(5, strings.modSitesSub),
            icon = Icons.Filled.VerifiedUser,
            accentColor = StatusSuccess,
            isAlert = false,
            tag = "shortcut_safety",
            targetTab = BtpDestinationTab.PROJECTS,
            targetSubTab = 1
        ),
        ExecutiveModuleCardData(
            title = modTitle(6, strings.modInvoices),
            subtitle = "${uiState.overdueInvoicesCount} • ${modSub(6, strings.modInvoicesSub)}",
            icon = Icons.AutoMirrored.Filled.ReceiptLong,
            accentColor = Color(0xFF0F766E),
            isAlert = uiState.overdueInvoicesCount > 0,
            tag = "shortcut_finance_1",
            targetTab = BtpDestinationTab.FINANCE,
            targetSubTab = 1
        ),
        ExecutiveModuleCardData(
            title = modTitle(7, strings.modReports),
            subtitle = modSub(7, strings.modReportsSub),
            icon = Icons.Filled.Assessment,
            accentColor = Color(0xFF16A34A),
            isAlert = false,
            tag = "shortcut_reports_0",
            targetTab = BtpDestinationTab.REPORTS,
            targetSubTab = 0
        ),
        ExecutiveModuleCardData(
            title = modTitle(8, strings.modInventory),
            subtitle = "${uiState.lowStockCount} • ${modSub(8, strings.modInventorySub)}",
            icon = Icons.Filled.Inventory2,
            accentColor = Color(0xFFB45309),
            isAlert = uiState.lowStockCount > 0,
            tag = "shortcut_resources_2",
            targetTab = BtpDestinationTab.RESOURCES,
            targetSubTab = 2
        ),
        ExecutiveModuleCardData(
            title = modTitle(9, strings.clientsLabel),
            subtitle = modSub(9, strings.modPartnersSub),
            icon = Icons.Filled.Handshake,
            accentColor = Color(0xFF7C3AED),
            isAlert = false,
            tag = "shortcut_finance_2",
            targetTab = BtpDestinationTab.FINANCE,
            targetSubTab = 2
        ),
        ExecutiveModuleCardData(
            title = modTitle(10, strings.modExpenses),
            subtitle = Formatters.formatMoney(uiState.totalExpenses, currency),
            icon = Icons.Filled.AccountBalanceWallet,
            accentColor = Color(0xFF4F46E5),
            isAlert = false,
            tag = "shortcut_finance_0",
            targetTab = BtpDestinationTab.FINANCE,
            targetSubTab = 0
        ),
        ExecutiveModuleCardData(
            title = modTitle(11, strings.modEmployees),
            subtitle = "${uiState.presentEmployeesCount}/${uiState.totalEmployeesCount} • ${modSub(11, strings.modEmployeesSub)}",
            icon = Icons.Filled.Badge,
            accentColor = Color(0xFF2563EB),
            isAlert = false,
            tag = "shortcut_resources_0",
            targetTab = BtpDestinationTab.RESOURCES,
            targetSubTab = 0
        ),
        ExecutiveModuleCardData(
            title = modTitle(12, strings.attendanceStatusLabel),
            subtitle = "${uiState.presentEmployeesCount} ${strings.translateTerm("حاضر")}",
            icon = Icons.Filled.FactCheck,
            accentColor = StatusSuccess,
            isAlert = false,
            tag = "shortcut_attendance",
            targetTab = BtpDestinationTab.RESOURCES,
            targetSubTab = 0
        ),
        ExecutiveModuleCardData(
            title = modTitle(13, strings.modSecurity),
            subtitle = modSub(13, strings.modSecuritySub),
            icon = Icons.Filled.Security,
            accentColor = Color(0xFF0D9488),
            isAlert = false,
            tag = "shortcut_reports_1",
            targetTab = BtpDestinationTab.REPORTS,
            targetSubTab = 1
        ),
        ExecutiveModuleCardData(
            title = modTitle(14, strings.companySettingsTitle),
            subtitle = "$companyName • ${sectorProfile.shortBadge}",
            icon = Icons.Filled.Business,
            accentColor = Color(0xFF475569),
            isAlert = false,
            tag = "shortcut_company_switcher",
            actionType = ModuleActionType.COMPANY_SWITCHER
        ),
        ExecutiveModuleCardData(
            title = modTitle(15, strings.topBar.chatTitle),
            subtitle = modSub(15, strings.topBar.chatTitle),
            icon = Icons.Filled.ChatBubble,
            accentColor = Color(0xFF0284C7),
            isAlert = false,
            tag = "shortcut_chat_direct",
            actionType = ModuleActionType.CHAT
        )
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isTablet = maxWidth >= 700.dp
        val moduleColumns = if (isTablet) 4 else 2

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Executive Hero Banner + Live Clock/Date Card (side-by-side on wide, stacked neatly on phone)
            item {
                if (isTablet) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(152.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectorHeroBannerCard(
                            userName = currentUser?.fullName.orEmpty(),
                            welcomePrefix = strings.welcomePrefix,
                            companyName = companyName,
                            sectorProfile = sectorProfile,
                            onSwitchCompany = onOpenCompanySwitcher,
                            modifier = Modifier
                                .weight(2.2f)
                                .fillMaxHeight()
                        )
                        LiveClockDateCard(
                            timeText = timeText,
                            dateText = dateText,
                            primaryColor = sectorProfile.primaryColor,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectorHeroBannerCard(
                            userName = currentUser?.fullName.orEmpty(),
                            welcomePrefix = strings.welcomePrefix,
                            companyName = companyName,
                            sectorProfile = sectorProfile,
                            onSwitchCompany = onOpenCompanySwitcher,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(156.dp)
                        )
                        LiveClockDateCard(
                            timeText = timeText,
                            dateText = dateText,
                            primaryColor = sectorProfile.primaryColor,
                            compact = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // 4 Colored Gradient KPI Cards matching Executive Mockup (Blue, Green, Amber, Purple)
            item {
                val kpiProjectsVal = "${uiState.activeProjectsCount}"
                val kpiWorkersVal = "${uiState.totalEmployeesCount}"
                val kpiEquipmentVal = "${uiState.availableOrActiveEquipmentCount}"
                val kpiBudgetVal = Formatters.formatMoney(uiState.remainingBudget, currency)

                if (isTablet) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ExecutiveGradientKpiCard(
                            title = sectorProfile.kpiProjectsTitle,
                            value = kpiProjectsVal,
                            icon = Icons.Filled.Apartment,
                            colors = listOf(Color(0xFF1D4ED8), Color(0xFF3B82F6)),
                            onClick = { onNavigate(BtpDestinationTab.PROJECTS, 0) },
                            modifier = Modifier.weight(1f)
                        )
                        ExecutiveGradientKpiCard(
                            title = sectorProfile.kpiWorkforceTitle,
                            value = kpiWorkersVal,
                            icon = Icons.Filled.Groups,
                            colors = listOf(Color(0xFF15803D), Color(0xFF22C55E)),
                            onClick = { onNavigate(BtpDestinationTab.RESOURCES, 0) },
                            modifier = Modifier.weight(1f)
                        )
                        ExecutiveGradientKpiCard(
                            title = sectorProfile.kpiEquipmentTitle,
                            value = kpiEquipmentVal,
                            icon = Icons.Filled.PrecisionManufacturing,
                            colors = listOf(Color(0xFFD97706), Color(0xFFF59E0B)),
                            onClick = { onNavigate(BtpDestinationTab.RESOURCES, 1) },
                            modifier = Modifier.weight(1f)
                        )
                        ExecutiveGradientKpiCard(
                            title = sectorProfile.kpiBudgetTitle,
                            value = kpiBudgetVal,
                            icon = Icons.Filled.AccountBalanceWallet,
                            colors = listOf(Color(0xFF7E22CE), Color(0xFFA855F7)),
                            onClick = { onNavigate(BtpDestinationTab.FINANCE, 0) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ExecutiveGradientKpiCard(
                                title = sectorProfile.kpiProjectsTitle,
                                value = kpiProjectsVal,
                                icon = Icons.Filled.Apartment,
                                colors = listOf(Color(0xFF1D4ED8), Color(0xFF3B82F6)),
                                onClick = { onNavigate(BtpDestinationTab.PROJECTS, 0) },
                                modifier = Modifier.weight(1f)
                            )
                            ExecutiveGradientKpiCard(
                                title = sectorProfile.kpiWorkforceTitle,
                                value = kpiWorkersVal,
                                icon = Icons.Filled.Groups,
                                colors = listOf(Color(0xFF15803D), Color(0xFF22C55E)),
                                onClick = { onNavigate(BtpDestinationTab.RESOURCES, 0) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ExecutiveGradientKpiCard(
                                title = sectorProfile.kpiEquipmentTitle,
                                value = kpiEquipmentVal,
                                icon = Icons.Filled.PrecisionManufacturing,
                                colors = listOf(Color(0xFFD97706), Color(0xFFF59E0B)),
                                onClick = { onNavigate(BtpDestinationTab.RESOURCES, 1) },
                                modifier = Modifier.weight(1f)
                            )
                            ExecutiveGradientKpiCard(
                                title = sectorProfile.kpiBudgetTitle,
                                value = kpiBudgetVal,
                                icon = Icons.Filled.AccountBalanceWallet,
                                colors = listOf(Color(0xFF7E22CE), Color(0xFFA855F7)),
                                onClick = { onNavigate(BtpDestinationTab.FINANCE, 0) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 16 Sector-Adapted Module Cards Grid (4x4 tablet / 2x8 phone)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    modules.chunked(moduleColumns).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { mod ->
                                val isModuleLocked = mod.actionType == ModuleActionType.NAVIGATE &&
                                    mod.targetTab == BtpDestinationTab.FINANCE &&
                                    !permissions.canViewFinance
                                ExecutiveModuleCard(
                                    data = mod,
                                    isLocked = isModuleLocked,
                                    onClick = {
                                        when (mod.actionType) {
                                            ModuleActionType.NAVIGATE -> onNavigate(mod.targetTab, mod.targetSubTab)
                                            ModuleActionType.COMPANY_SWITCHER -> onOpenCompanySwitcher()
                                            ModuleActionType.CHAT -> onOpenChat()
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(moduleColumns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Bottom 3-Card Analytics & Activity Row (Sector Projects, Sector Statistics Donut, Upcoming Tasks & Alerts)
            item {
                if (isTablet) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        SectorProjectsOverviewCard(
                            title = sectorProfile.projectsSectionTitle,
                            viewAllLabel = strings.viewAll,
                            uiState = uiState,
                            sectorProfile = sectorProfile,
                            onViewAll = { onNavigate(BtpDestinationTab.PROJECTS, 0) },
                            onOpenProject = onOpenProjectDetail,
                            modifier = Modifier.weight(1f)
                        )
                        SectorStatisticsDonutCard(
                            title = sectorProfile.statsSectionTitle,
                            uiState = uiState,
                            completedLabel = cs.completedLabel,
                            inProgressLabel = cs.inProgressLabel,
                            overdueLabel = cs.overdueLabel,
                            projectsLabel = strings.tabProjects,
                            onOpenReports = { onNavigate(BtpDestinationTab.REPORTS, 0) },
                            modifier = Modifier.weight(1f)
                        )
                        UpcomingTasksAndAlertsCard(
                            title = cs.upcomingTasksTitle,
                            viewAllLabel = strings.viewAll,
                            uiState = uiState,
                            onViewAll = { onNavigate(BtpDestinationTab.PROJECTS, 2) },
                            onOpenTask = onOpenTaskDetail,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectorProjectsOverviewCard(
                            title = sectorProfile.projectsSectionTitle,
                            viewAllLabel = strings.viewAll,
                            uiState = uiState,
                            sectorProfile = sectorProfile,
                            onViewAll = { onNavigate(BtpDestinationTab.PROJECTS, 0) },
                            onOpenProject = onOpenProjectDetail,
                            modifier = Modifier.fillMaxWidth()
                        )
                        SectorStatisticsDonutCard(
                            title = sectorProfile.statsSectionTitle,
                            uiState = uiState,
                            completedLabel = cs.completedLabel,
                            inProgressLabel = cs.inProgressLabel,
                            overdueLabel = cs.overdueLabel,
                            projectsLabel = strings.tabProjects,
                            onOpenReports = { onNavigate(BtpDestinationTab.REPORTS, 0) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        UpcomingTasksAndAlertsCard(
                            title = cs.upcomingTasksTitle,
                            viewAllLabel = strings.viewAll,
                            uiState = uiState,
                            onViewAll = { onNavigate(BtpDestinationTab.PROJECTS, 2) },
                            onOpenTask = onOpenTaskDetail,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    if (showLanguageDialog) {
        LanguagePickerDialog(
            currentLanguage = currentLanguage,
            onSelectLanguage = onSelectLanguage,
            onDismiss = { showLanguageDialog = false }
        )
    }
}

@Composable
private fun SectorHeroBannerCard(
    userName: String,
    welcomePrefix: String,
    companyName: String,
    sectorProfile: SectorProfile,
    onSwitchCompany: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = NavyPrimaryDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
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
                            colors = listOf(
                                NavyPrimaryDark.copy(alpha = 0.25f),
                                NavyPrimaryDark.copy(alpha = 0.62f),
                                NavyPrimaryDark.copy(alpha = 0.88f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = sectorProfile.primaryColor.copy(alpha = 0.82f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, AmberBright.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onSwitchCompany)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Image(
                                painter = painterResource(id = sectorProfile.emblemRes),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "$companyName • ${sectorProfile.shortBadge}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = null,
                                tint = AmberBright,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (userName.isNotBlank()) "$welcomePrefix $userName" else companyName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = sectorProfile.heroTagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.92f),
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveClockDateCard(
    timeText: String,
    dateText: String,
    primaryColor: Color,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = NavyPrimaryDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (compact) Modifier else Modifier.fillMaxHeight())
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF072357), primaryColor, Color(0xFF0A327A))
                    )
                )
                .padding(horizontal = 16.dp, vertical = if (compact) 12.dp else 16.dp),
            contentAlignment = Alignment.Center
        ) {
            if (compact) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = AmberBright, modifier = Modifier.size(22.dp))
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = AmberBright, modifier = Modifier.size(28.dp))
                        Text(
                            text = timeText,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(20.dp))
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f),
                            fontWeight = FontWeight.Medium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExecutiveGradientKpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    colors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(colors))
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.92f),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ExecutiveModuleCard(
    data: ExecutiveModuleCardData,
    isLocked: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .alpha(if (isLocked) 0.68f else 1f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(data.tag),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (data.isAlert) StatusDanger.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BtpUnifiedModuleIcon(
                icon = data.icon,
                isAlert = data.isAlert,
                accentColor = data.accentColor,
                size = 42.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = data.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = data.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = if (isLocked) Icons.Filled.Lock else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = if (isLocked) StatusDanger.copy(alpha = 0.75f) else NavyPrimary.copy(alpha = 0.65f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SectorProjectsOverviewCard(
    title: String,
    viewAllLabel: String,
    uiState: DashboardUiState,
    sectorProfile: SectorProfile,
    onViewAll: () -> Unit,
    onOpenProject: (Long, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyPrimary)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = onViewAll,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = viewAllLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberBright,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val topProjects = uiState.recentProjects.take(2)
                if (topProjects.isEmpty()) {
                    Text(
                        text = "-",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    topProjects.forEach { proj ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenProject(proj.id, proj.name) }
                        ) {
                            Image(
                                painter = painterResource(id = sectorProfile.heroBannerRes),
                                contentDescription = proj.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = proj.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    StatusChip(label = proj.status)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    LinearProgressIndicator(
                                        progress = { (proj.progressPercent / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(7.dp)
                                            .clip(CircleShape),
                                        color = StatusSuccess,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    Text(
                                        text = "${proj.progressPercent}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Text(
                                    text = "${proj.clientName} • ${proj.endDate}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectorStatisticsDonutCard(
    title: String,
    uiState: DashboardUiState,
    completedLabel: String,
    inProgressLabel: String,
    overdueLabel: String,
    projectsLabel: String,
    onOpenReports: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalCount = (uiState.completedProjectsCount + uiState.activeProjectsCount + uiState.overdueTasksCount)
        .coerceAtLeast(1)
    val completionPct = ((uiState.completedProjectsCount * 100f) / uiState.totalProjectsCount.coerceAtLeast(1))
        .toInt()
        .coerceIn(0, 100)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpenReports)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyPrimary)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(projectsLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${uiState.totalProjectsCount}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(overdueLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${uiState.overdueTasksCount}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = StatusDanger)
                }

                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(86.dp)) {
                    val completedSweep = (uiState.completedProjectsCount.toFloat() / totalCount) * 360f
                    val activeSweep = (uiState.activeProjectsCount.toFloat() / totalCount) * 360f
                    val overdueSweep = (uiState.overdueTasksCount.toFloat() / totalCount) * 360f
                    val trackBg = MaterialTheme.colorScheme.surfaceVariant
                    Canvas(modifier = Modifier.size(76.dp)) {
                        val stroke = 10.dp.toPx()
                        drawArc(trackBg, 0f, 360f, false, style = Stroke(stroke))
                        var angle = -90f
                        if (completedSweep > 0f) {
                            drawArc(StatusSuccess, angle, completedSweep, false, style = Stroke(stroke, cap = StrokeCap.Butt))
                            angle += completedSweep
                        }
                        if (activeSweep > 0f) {
                            drawArc(StatusInfo, angle, activeSweep, false, style = Stroke(stroke, cap = StrokeCap.Butt))
                            angle += activeSweep
                        }
                        if (overdueSweep > 0f) {
                            drawArc(AmberSecondary, angle, overdueSweep, false, style = Stroke(stroke, cap = StrokeCap.Butt))
                        }
                    }
                    Text(
                        text = "$completionPct%",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LegendCountRow(color = StatusSuccess, label = completedLabel, count = uiState.completedProjectsCount)
                    LegendCountRow(color = StatusInfo, label = inProgressLabel, count = uiState.activeProjectsCount)
                    LegendCountRow(color = AmberSecondary, label = overdueLabel, count = uiState.overdueTasksCount)
                }
            }
        }
    }
}

@Composable
private fun LegendCountRow(color: Color, label: String, count: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "$count",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun UpcomingTasksAndAlertsCard(
    title: String,
    viewAllLabel: String,
    uiState: DashboardUiState,
    onViewAll: () -> Unit,
    onOpenTask: (Long, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyPrimary)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = onViewAll,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = viewAllLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberBright,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                uiState.upcomingTasks.take(3).forEachIndexed { idx, task ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenTask(task.id, task.title) },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = NavyPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = task.dueDate,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (idx < uiState.upcomingTasks.take(3).lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    }
                }

                uiState.alerts.firstOrNull()?.let { firstAlert ->
                    Surface(
                        color = StatusDangerBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = if (firstAlert.isUrgent) StatusDanger else StatusWarning,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${firstAlert.subject} • ${firstAlert.detailPrimary}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (firstAlert.isUrgent) StatusDanger else StatusWarning,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppStrings
import com.example.core.localization.cloudStringsFor
import com.example.core.sector.SectorCatalog
import com.example.core.sector.SectorProfile
import com.example.core.sector.VeltronModuleKey
import com.example.core.sector.VeltronModuleRegistry
import com.example.core.security.RolePermissionPolicy
import com.example.core.security.RolePermissions
import com.example.core.util.Formatters
import com.example.data.local.entity.CompanyWorkspaceEntity
import com.example.data.local.entity.UserAccountEntity
import com.example.ui.components.BtpUnifiedModuleIcon
import com.example.ui.components.LanguagePickerDialog
import com.example.ui.components.StatusChip
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.NavyPrimaryDark
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.viewmodel.DashboardUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class BtpDestinationTab {
    DASHBOARD, PROJECTS, RESOURCES, FINANCE, REPORTS
}

private enum class ModuleActionType {
    NAVIGATE, COMPANY_SWITCHER, CHAT, CLIENTS, SUPPLIERS
}

private data class ExecutiveModuleCardData(
    val key: VeltronModuleKey,
    val title: String,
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
    activeWorkspace: CompanyWorkspaceEntity? = null,
    onSelectLanguage: (AppLanguage) -> Unit,
    onNavigate: (BtpDestinationTab, Int) -> Unit,
    onOpenCompanySwitcher: () -> Unit = {},
    onOpenChat: () -> Unit = {},
    onOpenClients: () -> Unit = { onNavigate(BtpDestinationTab.FINANCE, 2) },
    onOpenSuppliers: () -> Unit = { onNavigate(BtpDestinationTab.FINANCE, 2) },
    onUpdateWorkspaceModules: (companyId: String, enabledModulesCsv: String) -> Unit = { _, _ -> },
    onLogout: () -> Unit,
    permissions: RolePermissions = RolePermissionPolicy.permissionsFor("مدير عام"),
    listState: LazyListState = rememberLazyListState(),
    onOpenProjectDetail: (Long, String) -> Unit = { _, _ -> },
    onOpenTaskDetail: (Long, String) -> Unit = { _, _ -> }
) {
    val strings = LocalAppStrings.current
    val cs = remember(currentLanguage) { cloudStringsFor(currentLanguage) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showCustomizeModulesDialog by remember { mutableStateOf(false) }

    // Calm static daily date string (avoids stressful 1Hz ticking recompositions)
    val locale = remember(currentLanguage) { Locale(currentLanguage.code) }
    val dateText = remember(locale) {
        SimpleDateFormat("EEEE • d MMM yyyy", locale).format(Date())
    }

    val visibleKeys = remember(activeWorkspace, permissions) {
        VeltronModuleRegistry.visibleModulesFor(activeWorkspace, permissions)
    }

    val modules = remember(visibleKeys, uiState, currentLanguage) {
        visibleKeys.map { key ->
            val (actionType, tab, subTab) = when (key) {
                VeltronModuleKey.HOME -> Triple(ModuleActionType.NAVIGATE, BtpDestinationTab.DASHBOARD, 0)
                VeltronModuleKey.PROJECTS -> Triple(ModuleActionType.NAVIGATE, BtpDestinationTab.PROJECTS, 0)
                VeltronModuleKey.HR -> Triple(ModuleActionType.NAVIGATE, BtpDestinationTab.RESOURCES, 3)
                VeltronModuleKey.WORKERS -> Triple(ModuleActionType.NAVIGATE, BtpDestinationTab.RESOURCES, 0)
                VeltronModuleKey.FINANCE -> Triple(ModuleActionType.NAVIGATE, BtpDestinationTab.FINANCE, 0)
                VeltronModuleKey.ACCOUNTING -> Triple(ModuleActionType.NAVIGATE, BtpDestinationTab.FINANCE, 3)
                VeltronModuleKey.STOCK -> Triple(ModuleActionType.NAVIGATE, BtpDestinationTab.RESOURCES, 2)
                VeltronModuleKey.EQUIPMENT -> Triple(ModuleActionType.NAVIGATE, BtpDestinationTab.RESOURCES, 1)
                VeltronModuleKey.TRANSPORT -> Triple(ModuleActionType.NAVIGATE, BtpDestinationTab.RESOURCES, 5)
                VeltronModuleKey.MAINTENANCE -> Triple(ModuleActionType.NAVIGATE, BtpDestinationTab.RESOURCES, 4)
                VeltronModuleKey.PURCHASES -> Triple(ModuleActionType.NAVIGATE, BtpDestinationTab.RESOURCES, 2)
                VeltronModuleKey.SUPPLIERS -> Triple(ModuleActionType.SUPPLIERS, BtpDestinationTab.FINANCE, 2)
                VeltronModuleKey.CLIENTS -> Triple(ModuleActionType.CLIENTS, BtpDestinationTab.FINANCE, 2)
                VeltronModuleKey.INVOICES -> Triple(ModuleActionType.NAVIGATE, BtpDestinationTab.FINANCE, 1)
                VeltronModuleKey.REPORTS -> Triple(ModuleActionType.NAVIGATE, BtpDestinationTab.REPORTS, 0)
                VeltronModuleKey.MESSAGES -> Triple(ModuleActionType.CHAT, BtpDestinationTab.DASHBOARD, 0)
            }
            val isAlert = when (key) {
                VeltronModuleKey.EQUIPMENT -> uiState.maintenanceEquipmentCount > 0
                VeltronModuleKey.STOCK -> uiState.lowStockCount > 0
                VeltronModuleKey.INVOICES -> uiState.overdueInvoicesCount > 0
                VeltronModuleKey.PROJECTS -> uiState.overdueTasksCount > 0
                else -> false
            }
            ExecutiveModuleCardData(
                key = key,
                title = key.label(currentLanguage),
                icon = key.icon,
                accentColor = key.accentColor,
                isAlert = isAlert,
                tag = "shortcut_${key.id.lowercase()}",
                actionType = actionType,
                targetTab = tab,
                targetSubTab = subTab
            )
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isTablet = maxWidth >= 700.dp
        val moduleColumns = if (isTablet) 5 else 3

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Calm Compact Welcome Banner with integrated date & sector identity
            item {
                SectorHeroBannerCard(
                    userName = currentUser?.fullName.orEmpty(),
                    welcomePrefix = strings.welcomePrefix,
                    companyName = companyName,
                    dateText = dateText,
                    sectorProfile = sectorProfile,
                    onSwitchCompany = onOpenCompanySwitcher,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isTablet) 140.dp else 124.dp)
                )
            }

            // 2. Calm M3 Surface KPI Cards (no loud neon gradients)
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
                        CalmKpiCard(
                            title = sectorProfile.kpiProjectsTitle,
                            value = kpiProjectsVal,
                            icon = Icons.Filled.Apartment,
                            accentColor = Color(0xFF2563EB),
                            onClick = { onNavigate(BtpDestinationTab.PROJECTS, 0) },
                            modifier = Modifier.weight(1f)
                        )
                        CalmKpiCard(
                            title = sectorProfile.kpiWorkforceTitle,
                            value = kpiWorkersVal,
                            icon = Icons.Filled.Groups,
                            accentColor = Color(0xFF16A34A),
                            onClick = { onNavigate(BtpDestinationTab.RESOURCES, 0) },
                            modifier = Modifier.weight(1f)
                        )
                        CalmKpiCard(
                            title = sectorProfile.kpiEquipmentTitle,
                            value = kpiEquipmentVal,
                            icon = Icons.Filled.PrecisionManufacturing,
                            accentColor = AmberSecondary,
                            onClick = { onNavigate(BtpDestinationTab.RESOURCES, 1) },
                            modifier = Modifier.weight(1f)
                        )
                        CalmKpiCard(
                            title = sectorProfile.kpiBudgetTitle,
                            value = kpiBudgetVal,
                            icon = Icons.Filled.AccountBalanceWallet,
                            accentColor = Color(0xFF7C3AED),
                            onClick = { onNavigate(BtpDestinationTab.FINANCE, 0) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CalmKpiCard(
                                title = sectorProfile.kpiProjectsTitle,
                                value = kpiProjectsVal,
                                icon = Icons.Filled.Apartment,
                                accentColor = Color(0xFF2563EB),
                                onClick = { onNavigate(BtpDestinationTab.PROJECTS, 0) },
                                modifier = Modifier.weight(1f)
                            )
                            CalmKpiCard(
                                title = sectorProfile.kpiWorkforceTitle,
                                value = kpiWorkersVal,
                                icon = Icons.Filled.Groups,
                                accentColor = Color(0xFF16A34A),
                                onClick = { onNavigate(BtpDestinationTab.RESOURCES, 0) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CalmKpiCard(
                                title = sectorProfile.kpiEquipmentTitle,
                                value = kpiEquipmentVal,
                                icon = Icons.Filled.PrecisionManufacturing,
                                accentColor = AmberSecondary,
                                onClick = { onNavigate(BtpDestinationTab.RESOURCES, 1) },
                                modifier = Modifier.weight(1f)
                            )
                            CalmKpiCard(
                                title = sectorProfile.kpiBudgetTitle,
                                value = kpiBudgetVal,
                                icon = Icons.Filled.AccountBalanceWallet,
                                accentColor = Color(0xFF7C3AED),
                                onClick = { onNavigate(BtpDestinationTab.FINANCE, 0) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 3. Clean App-Launcher Grid for Active Modules (Breathable 3xN on phone, 5xN on tablet)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = sectorProfile.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (permissions.canManageUsers && activeWorkspace != null) {
                            TextButton(
                                onClick = { showCustomizeModulesDialog = true },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("customize_modules_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "تخصيص (${modules.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    modules.chunked(moduleColumns).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { mod ->
                                CalmModuleGridTile(
                                    data = mod,
                                    onClick = {
                                        when (mod.actionType) {
                                            ModuleActionType.NAVIGATE -> onNavigate(mod.targetTab, mod.targetSubTab)
                                            ModuleActionType.COMPANY_SWITCHER -> onOpenCompanySwitcher()
                                            ModuleActionType.CHAT -> onOpenChat()
                                            ModuleActionType.CLIENTS -> onOpenClients()
                                            ModuleActionType.SUPPLIERS -> onOpenSuppliers()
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

            // 4. Calm Editorial Summary Cards (No Heavy Dark Headers or Alarmist Red Boxes)
            item {
                if (isTablet) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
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
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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

    if (showCustomizeModulesDialog && activeWorkspace != null) {
        val currentEnabled = remember(activeWorkspace) {
            VeltronModuleRegistry.resolveCompanyModules(activeWorkspace).toMutableSet()
        }
        var selectedKeys by remember(activeWorkspace) { mutableStateOf(currentEnabled.toSet()) }

        AlertDialog(
            onDismissRequest = { showCustomizeModulesDialog = false },
            title = { Text("تخصيص وحدات الشركة (${activeWorkspace.name})", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "اختر الوحدات الظاهرة لموظفي هذه الشركة حسب نشاطها:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    VeltronModuleKey.entries.forEach { key ->
                        val mandatory = key == VeltronModuleKey.HOME || key == VeltronModuleKey.MESSAGES
                        val checked = key in selectedKeys
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(key.icon, contentDescription = null, tint = key.accentColor, modifier = Modifier.size(18.dp))
                                Text(key.label(currentLanguage), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            }
                            Switch(
                                checked = checked,
                                enabled = !mandatory,
                                onCheckedChange = { isOn ->
                                    selectedKeys = if (isOn) selectedKeys + key else selectedKeys - key
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val csv = selectedKeys.joinToString(",") { it.id }
                        onUpdateWorkspaceModules(activeWorkspace.id, csv)
                        showCustomizeModulesDialog = false
                    }
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showCustomizeModulesDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun SectorHeroBannerCard(
    userName: String,
    welcomePrefix: String,
    companyName: String,
    dateText: String,
    sectorProfile: SectorProfile,
    onSwitchCompany: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = NavyPrimaryDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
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
                                NavyPrimaryDark.copy(alpha = 0.45f),
                                NavyPrimaryDark.copy(alpha = 0.78f),
                                NavyPrimaryDark.copy(alpha = 0.92f)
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
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onSwitchCompany)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "$companyName • ${sectorProfile.shortBadge}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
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

                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (userName.isNotBlank()) "$welcomePrefix $userName" else companyName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = sectorProfile.heroTagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun CalmKpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = accentColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CalmModuleGridTile(
    data: ExecutiveModuleCardData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .heightIn(min = 98.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(data.tag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box {
                BtpUnifiedModuleIcon(
                    icon = data.icon,
                    isAlert = false,
                    accentColor = data.accentColor,
                    size = 44.dp
                )
                if (data.isAlert) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(AmberSecondary)
                    )
                }
            }
            Text(
                text = data.title,
                style = MaterialTheme.typography.labelMedium.copy(lineHeight = 15.sp),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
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
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = onViewAll,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = viewAllLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = AmberSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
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
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenProject(proj.id, proj.name) }
                                .padding(vertical = 2.dp)
                        ) {
                            Image(
                                painter = painterResource(id = sectorProfile.heroBannerRes),
                                contentDescription = proj.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = proj.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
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
                                            .height(6.dp)
                                            .clip(CircleShape),
                                        color = StatusSuccess,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    Text(
                                        text = "${proj.progressPercent}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpenReports)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(projectsLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${uiState.totalProjectsCount}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(overdueLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${uiState.overdueTasksCount}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AmberSecondary)
                }

                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(82.dp)) {
                    val completedSweep = (uiState.completedProjectsCount.toFloat() / totalCount) * 360f
                    val activeSweep = (uiState.activeProjectsCount.toFloat() / totalCount) * 360f
                    val overdueSweep = (uiState.overdueTasksCount.toFloat() / totalCount) * 360f
                    val trackBg = MaterialTheme.colorScheme.surfaceVariant
                    Canvas(modifier = Modifier.size(72.dp)) {
                        val stroke = 9.dp.toPx()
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
                        fontWeight = FontWeight.Bold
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
                .size(8.dp)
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
            fontWeight = FontWeight.Bold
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
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = onViewAll,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = viewAllLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = AmberSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                uiState.upcomingTasks.take(3).forEachIndexed { idx, task ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenTask(task.id, task.title) }
                            .padding(vertical = 4.dp),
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
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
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
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = StatusWarning,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${firstAlert.subject} • ${firstAlert.detailPrimary}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium,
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

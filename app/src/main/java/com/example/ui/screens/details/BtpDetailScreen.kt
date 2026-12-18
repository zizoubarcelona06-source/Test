package com.example.ui.screens.details

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.Domain
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.CloudStrings
import com.example.core.localization.LocalAppStrings
import com.example.core.navigation.DetailEntityType
import com.example.core.navigation.NavRoute
import com.example.core.security.RolePermissions
import com.example.core.util.EquipmentImageArtwork
import com.example.core.util.Formatters
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.EmployeeEntity
import com.example.data.local.entity.EquipmentEntity
import com.example.data.local.entity.EquipmentMaintenanceLogEntity
import com.example.data.local.entity.EquipmentMovementEntity
import com.example.data.local.entity.ExpenseEntity
import com.example.data.local.entity.InvoiceEntity
import com.example.data.local.entity.MaterialEntity
import com.example.data.local.entity.PayrollWorkerItemEntity
import com.example.data.local.entity.ProfessionalDocumentRequestEntity
import com.example.data.local.entity.ProjectEntity
import com.example.data.local.entity.ScheduleTaskEntity
import com.example.data.local.entity.SiteEntity
import com.example.data.local.entity.SupplierEntity
import com.example.data.local.entity.WarehouseEntity
import com.example.data.local.entity.WorkerAttendanceLogEntity
import com.example.data.local.entity.WorkerTransactionEntity
import com.example.ui.components.BtpUnifiedModuleIcon
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.ProgressRing
import com.example.ui.components.StatusChip
import com.example.ui.screens.finance.ClientFormDialog
import com.example.ui.screens.finance.ExpenseFormDialog
import com.example.ui.screens.finance.InvoiceDocumentExportRow
import com.example.ui.screens.finance.InvoiceFormDialog
import com.example.ui.screens.finance.RecordPaymentDialog
import com.example.ui.screens.finance.SupplierFormDialog
import com.example.ui.screens.projects.ProjectFormDialog
import com.example.ui.screens.projects.ProjectProfitLossCard
import com.example.ui.screens.projects.ScheduleTaskFormDialog
import com.example.ui.screens.projects.SiteFormDialog
import com.example.ui.screens.resources.EmployeeFormDialog
import com.example.ui.screens.resources.EquipmentFormDialog
import com.example.ui.screens.resources.EquipmentProfileDetailSection
import com.example.ui.screens.resources.MaterialFormDialog
import com.example.ui.screens.resources.WorkerProfileDetailSection
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import com.example.viewmodel.FinanceUiState
import com.example.viewmodel.ProjectsUiState
import com.example.viewmodel.ResourcesUiState

@Composable
fun BtpEntityDetailScreen(
    route: NavRoute,
    projectsState: ProjectsUiState,
    resourcesState: ResourcesUiState,
    financeState: FinanceUiState,
    currency: String,
    currentLanguage: AppLanguage,
    cs: CloudStrings,
    permissions: RolePermissions,
    suggestedEquipmentCategories: List<String>,
    onBack: () -> Unit,
    onSaveProject: (ProjectEntity) -> Unit,
    onDeleteProject: (ProjectEntity) -> Unit,
    onSaveSite: (SiteEntity) -> Unit,
    onDeleteSite: (SiteEntity) -> Unit,
    onSaveTask: (ScheduleTaskEntity) -> Unit,
    onToggleTaskComplete: (ScheduleTaskEntity) -> Unit,
    onDeleteTask: (ScheduleTaskEntity) -> Unit,
    onCycleEmployeeAttendance: (EmployeeEntity) -> Unit,
    onSaveEmployee: (EmployeeEntity) -> Unit,
    onDeleteEmployee: (EmployeeEntity) -> Unit,
    onCycleEquipmentStatus: (EquipmentEntity) -> Unit,
    onSaveEquipment: (EquipmentEntity) -> Unit,
    onDeleteEquipment: (EquipmentEntity) -> Unit,
    onAdjustMaterialStock: (MaterialEntity, Double) -> Unit,
    onSaveMaterial: (MaterialEntity) -> Unit,
    onDeleteMaterial: (MaterialEntity) -> Unit,
    onSaveExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onSaveInvoice: (InvoiceEntity) -> Unit,
    onRecordPayment: (InvoiceEntity, Double) -> Unit,
    onDeleteInvoice: (InvoiceEntity) -> Unit,
    onSaveClient: (ClientEntity) -> Unit,
    onDeleteClient: (ClientEntity) -> Unit,
    onSaveSupplier: (SupplierEntity) -> Unit,
    onDeleteSupplier: (SupplierEntity) -> Unit,
    // Enterprise Worker/Equipment/Project/Invoice extensions
    companyName: String = "شركة البنيان",
    currentUserFullName: String = "المدير العام",
    attendanceLogs: List<WorkerAttendanceLogEntity> = emptyList(),
    workerTransactions: List<WorkerTransactionEntity> = emptyList(),
    payrollItems: List<PayrollWorkerItemEntity> = emptyList(),
    warehouses: List<WarehouseEntity> = emptyList(),
    maintenanceLogs: List<EquipmentMaintenanceLogEntity> = emptyList(),
    equipmentMovements: List<EquipmentMovementEntity> = emptyList(),
    onRecordAttendance: (EmployeeEntity, status: String, hours: Double, overtime: Double, notes: String) -> Unit = { _, _, _, _, _ -> },
    onRecordWorkerTransaction: (EmployeeEntity, type: String, amount: Double, desc: String, newProj: String, newSite: String, rewardDelta: Int, rating: Double) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onSaveExtendedEquipment: (EquipmentEntity, recordPurchaseExpense: Boolean) -> Unit = { _, _ -> },
    onRecordMaintenance: (EquipmentMaintenanceLogEntity) -> Unit = {},
    onRecordMovement: (EquipmentMovementEntity) -> Unit = {},
    documentRequests: List<ProfessionalDocumentRequestEntity> = emptyList(),
    onSubmitDocumentRequest: (EmployeeEntity, documentType: String, projectName: String, notes: String, autoApprove: Boolean) -> Unit = { _, _, _, _, _ -> },
    onApproveDocumentRequest: (request: ProfessionalDocumentRequestEntity, pdfPath: String) -> Unit = { _, _ -> },
    onRejectDocumentRequest: (request: ProfessionalDocumentRequestEntity, reason: String) -> Unit = { _, _ -> },
    onFeedback: (String) -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val detailId = route.detailId ?: return
    val detailType = route.detailType ?: return

    var showEditDialog by remember(route) { mutableStateOf(false) }
    var showDeleteConfirm by remember(route) { mutableStateOf(false) }
    var showPaymentDialog by remember(route) { mutableStateOf(false) }

    val projectNames = remember(projectsState.projects) { projectsState.projects.map { it.name } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        when (detailType) {
            DetailEntityType.PROJECT -> {
                val project = projectsState.projects.firstOrNull { it.id == detailId }
                if (project == null) {
                    MissingDetailCard(cs = cs, onBack = onBack)
                    return@Column
                }
                val linkedSites = projectsState.sites.filter { it.projectName == project.name }
                val linkedTasks = projectsState.tasks.filter { it.projectName == project.name }

                DetailHeaderCard(
                    title = project.name,
                    subtitle = "${project.code} • ${project.clientName}",
                    badge = project.status,
                    leadingContent = {
                        ProgressRing(
                            progressPercent = project.progressPercent,
                            color = if (project.progressPercent >= 75) StatusSuccess else AmberSecondary
                        )
                    }
                ) {
                    LinearProgressIndicator(
                        progress = { (project.progressPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = AmberSecondary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }

                DetailAttributesGrid(
                    items = listOf(
                        strings.clientName to project.clientName,
                        strings.locationLabel to project.location,
                        strings.estimatedBudget to Formatters.formatMoney(project.budget, currency),
                        strings.spentAmountLabel to Formatters.formatMoney(project.spentAmount, currency),
                        strings.startDate to project.startDate,
                        strings.endDate to project.endDate,
                        cs.linkedSitesLabel to "${linkedSites.size}",
                        cs.linkedTasksLabel to "${linkedTasks.size}"
                    )
                )

                if (project.description.isNotBlank()) {
                    DetailNoteCard(title = strings.projectDesc, body = project.description)
                }

                ProjectProfitLossCard(
                    project = project,
                    currency = currency,
                    companyName = companyName,
                    employees = resourcesState.employees,
                    equipment = resourcesState.equipment,
                    expenses = financeState.expenses,
                    invoices = financeState.invoices,
                    onFeedback = onFeedback
                )

                DetailActionsFooter(
                    cs = cs,
                    canEdit = permissions.canAddProject,
                    canDelete = permissions.canAddProject,
                    onBack = onBack,
                    onEdit = { showEditDialog = true },
                    onDelete = { showDeleteConfirm = true }
                )

                if (showEditDialog) {
                    ProjectFormDialog(
                        initial = project,
                        onSave = { onSaveProject(it); showEditDialog = false },
                        onDismiss = { showEditDialog = false }
                    )
                }
                if (showDeleteConfirm) {
                    ConfirmDeleteDialog(
                        title = strings.deleteProjectTitle,
                        message = "${strings.confirmDeletePrefix} \"${project.name}\"؟",
                        onConfirm = {
                            onDeleteProject(project)
                            showDeleteConfirm = false
                            onBack()
                        },
                        onDismiss = { showDeleteConfirm = false }
                    )
                }
            }

            DetailEntityType.SITE -> {
                val site = projectsState.sites.firstOrNull { it.id == detailId }
                if (site == null) {
                    MissingDetailCard(cs = cs, onBack = onBack)
                    return@Column
                }
                DetailHeaderCard(
                    title = site.name,
                    subtitle = site.projectName,
                    badge = site.status,
                    leadingContent = {
                        BtpUnifiedModuleIcon(icon = Icons.Outlined.Domain, isAccentOrange = false, size = 48.dp)
                    }
                )
                DetailAttributesGrid(
                    items = listOf(
                        strings.linkedProject to site.projectName,
                        strings.supervisorName to site.supervisorName,
                        strings.workersCount to "${site.workerCount}",
                        strings.safetyStatus to site.safetyStatus,
                        strings.addressLabel to site.address
                    )
                )
                if (site.dailyNote.isNotBlank()) {
                    DetailNoteCard(title = strings.dailyFieldNote, body = site.dailyNote)
                }
                DetailActionsFooter(
                    cs = cs,
                    canEdit = permissions.canAddProject,
                    canDelete = permissions.canAddProject,
                    onBack = onBack,
                    onEdit = { showEditDialog = true },
                    onDelete = { showDeleteConfirm = true }
                )
                if (showEditDialog) {
                    SiteFormDialog(
                        initial = site,
                        projectNames = projectNames,
                        onSave = { onSaveSite(it); showEditDialog = false },
                        onDismiss = { showEditDialog = false }
                    )
                }
                if (showDeleteConfirm) {
                    ConfirmDeleteDialog(
                        title = strings.deleteSiteTitle,
                        message = "${strings.confirmDeletePrefix} \"${site.name}\"؟",
                        onConfirm = {
                            onDeleteSite(site)
                            showDeleteConfirm = false
                            onBack()
                        },
                        onDismiss = { showDeleteConfirm = false }
                    )
                }
            }

            DetailEntityType.TASK -> {
                val task = projectsState.tasks.firstOrNull { it.id == detailId }
                if (task == null) {
                    MissingDetailCard(cs = cs, onBack = onBack)
                    return@Column
                }
                DetailHeaderCard(
                    title = task.title,
                    subtitle = "${task.projectName} • ${task.siteName}",
                    badge = task.priority,
                    leadingContent = {
                        BtpUnifiedModuleIcon(icon = Icons.Outlined.EventNote, isAccentOrange = !task.isCompleted, size = 48.dp)
                    }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = task.isCompleted, onCheckedChange = { onToggleTaskComplete(task) })
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (task.isCompleted) cs.completedLabel else cs.inProgressLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                DetailAttributesGrid(
                    items = listOf(
                        strings.projectLabel to task.projectName,
                        strings.siteLabel to task.siteName,
                        strings.assignedTeam to task.assignedTeam,
                        strings.startDate to task.startDate,
                        strings.dueDateLabel to task.dueDate,
                        strings.progressLabel to "${task.progress}%"
                    )
                )
                DetailActionsFooter(
                    cs = cs,
                    canEdit = permissions.canCreateTask,
                    canDelete = permissions.canCreateTask,
                    onBack = onBack,
                    onEdit = { showEditDialog = true },
                    onDelete = { showDeleteConfirm = true }
                )
                if (showEditDialog) {
                    ScheduleTaskFormDialog(
                        initial = task,
                        projectNames = projectNames,
                        onSave = { onSaveTask(it); showEditDialog = false },
                        onDismiss = { showEditDialog = false }
                    )
                }
                if (showDeleteConfirm) {
                    ConfirmDeleteDialog(
                        title = strings.deleteTaskTitle,
                        message = "${strings.confirmDeletePrefix} \"${task.title}\"؟",
                        onConfirm = {
                            onDeleteTask(task)
                            showDeleteConfirm = false
                            onBack()
                        },
                        onDismiss = { showDeleteConfirm = false }
                    )
                }
            }

            DetailEntityType.EMPLOYEE -> {
                val employee = resourcesState.employees.firstOrNull { it.id == detailId }
                if (employee == null) {
                    MissingDetailCard(cs = cs, onBack = onBack)
                    return@Column
                }
                DetailHeaderCard(
                    title = employee.fullName,
                    subtitle = "${employee.role} • ${employee.assignedSiteName}",
                    badge = employee.attendanceStatus,
                    onBadgeClick = { onCycleEmployeeAttendance(employee) },
                    leadingContent = {
                        BtpUnifiedModuleIcon(icon = Icons.Outlined.Badge, isAccentOrange = false, size = 50.dp)
                    }
                )
                DetailAttributesGrid(
                    items = listOf(
                        strings.roleLabel to employee.role,
                        strings.assignedSiteLabel to employee.assignedSiteName,
                        strings.phoneLabel to employee.phone,
                        strings.nationalIdLabel to employee.nationalId,
                        strings.dailyWageLabel to Formatters.formatMoney(employee.dailyWage, currency),
                        strings.attendanceStatusLabel to employee.attendanceStatus,
                        strings.hireDateLabel to employee.hireDate
                    )
                )
                WorkerProfileDetailSection(
                    employee = employee,
                    currency = currency,
                    companyName = companyName,
                    projectNames = projectNames,
                    attendanceLogs = attendanceLogs.filter { it.employeeId == employee.id },
                    transactions = workerTransactions.filter { it.employeeId == employee.id },
                    payrollHistory = payrollItems.filter { it.employeeId == employee.id },
                    documentRequests = documentRequests.filter { it.employeeId == employee.id },
                    permissions = permissions,
                    currentUserFullName = currentUserFullName,
                    onUpdateEmployee = onSaveEmployee,
                    onRecordAttendance = { st, h, ot, n -> onRecordAttendance(employee, st, h, ot, n) },
                    onRecordTransaction = { t, amt, d, np, ns, rd, rt -> onRecordWorkerTransaction(employee, t, amt, d, np, ns, rd, rt) },
                    onSubmitDocumentRequest = { docType, proj, notes, autoApprove ->
                        onSubmitDocumentRequest(employee, docType, proj, notes, autoApprove)
                    },
                    onApproveDocumentRequest = onApproveDocumentRequest,
                    onRejectDocumentRequest = onRejectDocumentRequest,
                    onFeedback = onFeedback
                )
                DetailActionsFooter(
                    cs = cs,
                    canEdit = permissions.canAddEmployee,
                    canDelete = permissions.canAddEmployee,
                    onBack = onBack,
                    onEdit = { showEditDialog = true },
                    onDelete = { showDeleteConfirm = true }
                )
                if (showEditDialog) {
                    EmployeeFormDialog(
                        initial = employee,
                        onSave = { onSaveEmployee(it); showEditDialog = false },
                        onDismiss = { showEditDialog = false }
                    )
                }
                if (showDeleteConfirm) {
                    ConfirmDeleteDialog(
                        title = strings.deleteEmployeeTitle,
                        message = "${strings.confirmDeletePrefix} \"${employee.fullName}\"؟",
                        onConfirm = {
                            onDeleteEmployee(employee)
                            showDeleteConfirm = false
                            onBack()
                        },
                        onDismiss = { showDeleteConfirm = false }
                    )
                }
            }

            DetailEntityType.EQUIPMENT -> {
                val eq = resourcesState.equipment.firstOrNull { it.id == detailId }
                if (eq == null) {
                    MissingDetailCard(cs = cs, onBack = onBack)
                    return@Column
                }
                DetailHeaderCard(
                    title = eq.name,
                    subtitle = "${eq.code} • ${eq.category}",
                    badge = eq.status,
                    onBadgeClick = { onCycleEquipmentStatus(eq) },
                    leadingContent = {
                        EquipmentImageArtwork(
                            imageUri = eq.imageUri,
                            category = eq.category,
                            name = eq.name,
                            size = 64.dp
                        )
                    }
                )
                DetailAttributesGrid(
                    items = listOf(
                        strings.serialCodeLabel to eq.code,
                        strings.categoryLabel to eq.category,
                        strings.assignedSiteLabel to eq.assignedSiteName,
                        strings.operationalStatusLabel to eq.status,
                        strings.nextMaintenanceLabel to eq.nextMaintenanceDate,
                        strings.hourlyCostLabel to Formatters.formatMoney(eq.hourlyCost, currency)
                    )
                )
                EquipmentProfileDetailSection(
                    equipment = eq,
                    currency = currency,
                    companyName = companyName,
                    projectNames = projectNames,
                    warehouses = warehouses,
                    maintenanceLogs = maintenanceLogs.filter { it.equipmentId == eq.id },
                    movements = equipmentMovements.filter { it.equipmentId == eq.id },
                    permissions = permissions,
                    currentUserFullName = currentUserFullName,
                    onSaveExtendedEquipment = onSaveExtendedEquipment,
                    onRecordMaintenance = onRecordMaintenance,
                    onRecordMovement = onRecordMovement,
                    onFeedback = onFeedback
                )
                DetailActionsFooter(
                    cs = cs,
                    canEdit = permissions.canAddEquipment,
                    canDelete = permissions.canAddEquipment,
                    onBack = onBack,
                    onEdit = { showEditDialog = true },
                    onDelete = { showDeleteConfirm = true }
                )
                if (showEditDialog) {
                    EquipmentFormDialog(
                        initial = eq,
                        suggestedCategories = suggestedEquipmentCategories,
                        currentLanguage = currentLanguage,
                        onSave = { onSaveEquipment(it); showEditDialog = false },
                        onDismiss = { showEditDialog = false }
                    )
                }
                if (showDeleteConfirm) {
                    ConfirmDeleteDialog(
                        title = strings.deleteEquipmentTitle,
                        message = "${strings.confirmDeletePrefix} \"${eq.name}\"؟",
                        onConfirm = {
                            onDeleteEquipment(eq)
                            showDeleteConfirm = false
                            onBack()
                        },
                        onDismiss = { showDeleteConfirm = false }
                    )
                }
            }

            DetailEntityType.MATERIAL -> {
                val mat = resourcesState.materials.firstOrNull { it.id == detailId }
                if (mat == null) {
                    MissingDetailCard(cs = cs, onBack = onBack)
                    return@Column
                }
                DetailHeaderCard(
                    title = mat.name,
                    subtitle = "${mat.sku} • ${mat.supplierName}",
                    badge = if (mat.isLowStock) strings.lowStockBadge else Formatters.formatQuantity(mat.quantityInStock, mat.unit),
                    leadingContent = {
                        BtpUnifiedModuleIcon(
                            icon = Icons.Outlined.Inventory2,
                            isAccentOrange = false,
                            isAlert = mat.isLowStock,
                            size = 50.dp
                        )
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = { onAdjustMaterialStock(mat, -1.0) }) {
                            Icon(Icons.Default.Remove, contentDescription = "-")
                        }
                        Text(
                            text = Formatters.formatQuantity(mat.quantityInStock, mat.unit),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        IconButton(onClick = { onAdjustMaterialStock(mat, 1.0) }) {
                            Icon(Icons.Default.Add, contentDescription = "+")
                        }
                    }
                }
                DetailAttributesGrid(
                    items = listOf(
                        strings.skuLabel to mat.sku,
                        strings.currentQtyLabel to Formatters.formatQuantity(mat.quantityInStock, mat.unit),
                        strings.minThresholdLabel to Formatters.formatQuantity(mat.minThreshold, mat.unit),
                        strings.unitPriceLabel to Formatters.formatMoney(mat.unitPrice, currency),
                        strings.supplierLabel to mat.supplierName,
                        strings.warehouseLabel to mat.warehouseLocation
                    )
                )
                DetailActionsFooter(
                    cs = cs,
                    canEdit = true,
                    canDelete = true,
                    onBack = onBack,
                    onEdit = { showEditDialog = true },
                    onDelete = { showDeleteConfirm = true }
                )
                if (showEditDialog) {
                    MaterialFormDialog(
                        initial = mat,
                        onSave = { onSaveMaterial(it); showEditDialog = false },
                        onDismiss = { showEditDialog = false }
                    )
                }
                if (showDeleteConfirm) {
                    ConfirmDeleteDialog(
                        title = strings.deleteMaterialTitle,
                        message = "${strings.confirmDeletePrefix} \"${mat.name}\"؟",
                        onConfirm = {
                            onDeleteMaterial(mat)
                            showDeleteConfirm = false
                            onBack()
                        },
                        onDismiss = { showDeleteConfirm = false }
                    )
                }
            }

            DetailEntityType.EXPENSE -> {
                val exp = financeState.expenses.firstOrNull { it.id == detailId }
                if (exp == null) {
                    MissingDetailCard(cs = cs, onBack = onBack)
                    return@Column
                }
                DetailHeaderCard(
                    title = exp.title,
                    subtitle = "${exp.projectName} • ${exp.date}",
                    badge = exp.category,
                    leadingContent = {
                        BtpUnifiedModuleIcon(icon = Icons.Outlined.Payments, isAccentOrange = true, size = 48.dp)
                    }
                )
                DetailAttributesGrid(
                    items = listOf(
                        strings.amountLabel to Formatters.formatMoney(exp.amount, currency),
                        strings.categoryLabel to exp.category,
                        strings.paymentMethodLabel to exp.paymentMethod,
                        strings.projectLabel to exp.projectName,
                        strings.dateLabel to exp.date
                    )
                )
                if (exp.notes.isNotBlank()) {
                    DetailNoteCard(title = strings.notesLabel, body = exp.notes)
                }
                DetailActionsFooter(
                    cs = cs,
                    canEdit = permissions.canAddExpense,
                    canDelete = permissions.canAddExpense,
                    onBack = onBack,
                    onEdit = { showEditDialog = true },
                    onDelete = { showDeleteConfirm = true }
                )
                if (showEditDialog) {
                    ExpenseFormDialog(
                        initial = exp,
                        projectNames = projectNames,
                        onSave = { onSaveExpense(it); showEditDialog = false },
                        onDismiss = { showEditDialog = false }
                    )
                }
                if (showDeleteConfirm) {
                    ConfirmDeleteDialog(
                        title = strings.deleteExpenseTitle,
                        message = "${strings.confirmDeletePrefix} \"${exp.title}\"؟",
                        onConfirm = {
                            onDeleteExpense(exp)
                            showDeleteConfirm = false
                            onBack()
                        },
                        onDismiss = { showDeleteConfirm = false }
                    )
                }
            }

            DetailEntityType.INVOICE -> {
                val inv = financeState.invoices.firstOrNull { it.id == detailId }
                if (inv == null) {
                    MissingDetailCard(cs = cs, onBack = onBack)
                    return@Column
                }
                DetailHeaderCard(
                    title = inv.invoiceNumber,
                    subtitle = "${inv.partyName} • ${inv.projectName}",
                    badge = inv.status,
                    leadingContent = {
                        BtpUnifiedModuleIcon(icon = Icons.AutoMirrored.Outlined.ReceiptLong, isAccentOrange = true, size = 48.dp)
                    }
                ) {
                    if (inv.remainingAmount > 0 && permissions.canAddExpense) {
                        Button(
                            onClick = { showPaymentDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = AmberSecondary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Payments, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.paymentBtn, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                DetailAttributesGrid(
                    items = listOf(
                        strings.invoiceTypeLabel to strings.translateTerm(inv.type),
                        strings.partyNameLabel to inv.partyName,
                        strings.totalAmountLabel to Formatters.formatMoney(inv.totalAmount, currency),
                        strings.paidAmountLabel to Formatters.formatMoney(inv.paidAmount, currency),
                        strings.remainingBalanceLabel to Formatters.formatMoney(inv.remainingAmount, currency),
                        strings.issueDateLabel to inv.issueDate,
                        strings.dueDateLabel to inv.dueDate
                    )
                )
                InvoiceDocumentExportRow(
                    invoice = inv,
                    companyName = companyName,
                    currency = currency,
                    onFeedback = onFeedback
                )
                DetailActionsFooter(
                    cs = cs,
                    canEdit = permissions.canAddExpense,
                    canDelete = permissions.canAddExpense,
                    onBack = onBack,
                    onEdit = { showEditDialog = true },
                    onDelete = { showDeleteConfirm = true }
                )
                if (showEditDialog) {
                    InvoiceFormDialog(
                        initial = inv,
                        projectNames = projectNames,
                        onSave = { onSaveInvoice(it); showEditDialog = false },
                        onDismiss = { showEditDialog = false }
                    )
                }
                if (showPaymentDialog) {
                    RecordPaymentDialog(
                        invoice = inv,
                        currency = currency,
                        onConfirmPayment = { amt ->
                            onRecordPayment(inv, amt)
                            showPaymentDialog = false
                        },
                        onDismiss = { showPaymentDialog = false }
                    )
                }
                if (showDeleteConfirm) {
                    ConfirmDeleteDialog(
                        title = strings.deleteInvoiceTitle,
                        message = "${strings.confirmDeletePrefix} ${inv.invoiceNumber}؟",
                        onConfirm = {
                            onDeleteInvoice(inv)
                            showDeleteConfirm = false
                            onBack()
                        },
                        onDismiss = { showDeleteConfirm = false }
                    )
                }
            }

            DetailEntityType.CLIENT -> {
                val client = financeState.clients.firstOrNull { it.id == detailId }
                if (client == null) {
                    MissingDetailCard(cs = cs, onBack = onBack)
                    return@Column
                }
                DetailHeaderCard(
                    title = client.name,
                    subtitle = client.companyName,
                    badge = strings.clientsLabel,
                    leadingContent = {
                        BtpUnifiedModuleIcon(icon = Icons.Outlined.BusinessCenter, isAccentOrange = false, size = 48.dp)
                    }
                )
                DetailAttributesGrid(
                    items = listOf(
                        strings.companyOrgLabel to client.companyName,
                        strings.phoneLabel to client.phone,
                        strings.emailLabel to client.email,
                        strings.addressLabel to client.address,
                        strings.taxIdLabel to client.taxId
                    )
                )
                if (client.notes.isNotBlank()) {
                    DetailNoteCard(title = strings.notesLabel, body = client.notes)
                }
                DetailActionsFooter(
                    cs = cs,
                    canEdit = permissions.canAddExpense,
                    canDelete = permissions.canAddExpense,
                    onBack = onBack,
                    onEdit = { showEditDialog = true },
                    onDelete = { showDeleteConfirm = true }
                )
                if (showEditDialog) {
                    ClientFormDialog(
                        initial = client,
                        onSave = { onSaveClient(it); showEditDialog = false },
                        onDismiss = { showEditDialog = false }
                    )
                }
                if (showDeleteConfirm) {
                    ConfirmDeleteDialog(
                        title = strings.deleteClientTitle,
                        message = "${strings.confirmDeletePrefix} \"${client.name}\"؟",
                        onConfirm = {
                            onDeleteClient(client)
                            showDeleteConfirm = false
                            onBack()
                        },
                        onDismiss = { showDeleteConfirm = false }
                    )
                }
            }

            DetailEntityType.SUPPLIER -> {
                val supplier = financeState.suppliers.firstOrNull { it.id == detailId }
                if (supplier == null) {
                    MissingDetailCard(cs = cs, onBack = onBack)
                    return@Column
                }
                DetailHeaderCard(
                    title = supplier.name,
                    subtitle = supplier.category,
                    badge = strings.suppliersLabel,
                    leadingContent = {
                        BtpUnifiedModuleIcon(icon = Icons.Outlined.LocalShipping, isAccentOrange = true, size = 48.dp)
                    }
                )
                DetailAttributesGrid(
                    items = listOf(
                        strings.supplyFieldLabel to supplier.category,
                        strings.balanceOwedLabel to Formatters.formatMoney(supplier.balanceOwed, currency),
                        strings.phoneLabel to supplier.phone,
                        strings.emailLabel to supplier.email,
                        strings.addressLabel to supplier.address
                    )
                )
                if (supplier.notes.isNotBlank()) {
                    DetailNoteCard(title = strings.notesLabel, body = supplier.notes)
                }
                DetailActionsFooter(
                    cs = cs,
                    canEdit = permissions.canAddExpense,
                    canDelete = permissions.canAddExpense,
                    onBack = onBack,
                    onEdit = { showEditDialog = true },
                    onDelete = { showDeleteConfirm = true }
                )
                if (showEditDialog) {
                    SupplierFormDialog(
                        initial = supplier,
                        onSave = { onSaveSupplier(it); showEditDialog = false },
                        onDismiss = { showEditDialog = false }
                    )
                }
                if (showDeleteConfirm) {
                    ConfirmDeleteDialog(
                        title = strings.deleteSupplierTitle,
                        message = "${strings.confirmDeletePrefix} \"${supplier.name}\"؟",
                        onConfirm = {
                            onDeleteSupplier(supplier)
                            showDeleteConfirm = false
                            onBack()
                        },
                        onDismiss = { showDeleteConfirm = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailHeaderCard(
    title: String,
    subtitle: String,
    badge: String,
    onBadgeClick: (() -> Unit)? = null,
    leadingContent: @Composable () -> Unit,
    extraContent: @Composable () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                leadingContent()
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StatusChip(label = badge, onClick = onBadgeClick)
            }
            extraContent()
        }
    }
}

@Composable
private fun DetailAttributesGrid(items: List<Pair<String, String>>) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= 600.dp) 2 else 1
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items.chunked(columns).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { (label, value) ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = value.ifBlank { "-" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    if (row.size < columns) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailNoteCard(title: String, body: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NavyContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, NavyPrimary.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = NavyPrimary)
            Text(text = body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun DetailActionsFooter(
    cs: CloudStrings,
    canEdit: Boolean,
    canDelete: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val strings = LocalAppStrings.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = onBack,
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            modifier = Modifier.testTag("detail_back_button")
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(cs.backLabel, fontWeight = FontWeight.Bold)
        }
        if (canEdit) {
            Button(
                onClick = onEdit,
                colors = ButtonDefaults.buttonColors(containerColor = AmberSecondary),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("detail_edit_button")
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.edit, fontWeight = FontWeight.Bold)
            }
        }
        if (canDelete) {
            OutlinedButton(
                onClick = onDelete,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.6f)),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                modifier = Modifier.testTag("detail_delete_button")
            ) {
                Icon(Icons.Default.Delete, contentDescription = strings.delete, tint = StatusDanger, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun MissingDetailCard(cs: CloudStrings, onBack: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(cs.detailsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Button(onClick = onBack) {
                Text(cs.backLabel)
            }
        }
    }
}

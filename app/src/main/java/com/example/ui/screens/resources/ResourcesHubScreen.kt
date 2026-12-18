package com.example.ui.screens.resources

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PrecisionManufacturing
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import com.example.core.localization.LocalAppStrings
import com.example.core.security.RolePermissionPolicy
import com.example.core.security.RolePermissions
import com.example.core.util.EquipmentImageArtwork
import com.example.core.util.Formatters
import com.example.data.local.entity.EmployeeEntity
import com.example.data.local.entity.EquipmentEntity
import com.example.data.local.entity.EquipmentMaintenanceLogEntity
import com.example.data.local.entity.EquipmentMovementEntity
import com.example.data.local.entity.MaterialEntity
import com.example.data.local.entity.PayrollBatchEntity
import com.example.data.local.entity.PayrollPaymentEntity
import com.example.data.local.entity.PayrollWorkerItemEntity
import com.example.data.local.entity.PurchaseOrderEntity
import com.example.data.local.entity.StockMovementEntity
import com.example.data.local.entity.VehicleEntity
import com.example.data.local.entity.VehicleTripLogEntity
import com.example.data.local.entity.WarehouseEntity
import com.example.ui.components.BtpBrandEmblem
import com.example.ui.components.BtpSegmentedTabs
import com.example.ui.components.BtpUnifiedModuleIcon
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ItemActionsRow
import com.example.ui.components.SearchAndFilterRow
import com.example.ui.components.StatusChip
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerBg
import com.example.viewmodel.ResourcesUiState

@Composable
fun ResourcesHubScreen(
    uiState: ResourcesUiState,
    selectedSubTab: Int,
    onSubTabChange: (Int) -> Unit,
    currency: String,
    onSearchChange: (String) -> Unit,
    onToggleLowStockOnly: () -> Unit,
    onCycleEmployeeAttendance: (EmployeeEntity) -> Unit,
    onSaveEmployee: (EmployeeEntity) -> Unit,
    onDeleteEmployee: (EmployeeEntity) -> Unit,
    onCycleEquipmentStatus: (EquipmentEntity) -> Unit,
    onSaveEquipment: (EquipmentEntity) -> Unit,
    onDeleteEquipment: (EquipmentEntity) -> Unit,
    onAdjustMaterialStock: (MaterialEntity, Double) -> Unit,
    onSaveMaterial: (MaterialEntity) -> Unit,
    onDeleteMaterial: (MaterialEntity) -> Unit,
    suggestedEquipmentCategories: List<String> = emptyList(),
    currentLanguage: AppLanguage = AppLanguage.AR,
    permissions: RolePermissions = RolePermissionPolicy.permissionsFor("مدير عام"),
    employeesListState: LazyListState = rememberLazyListState(),
    equipmentListState: LazyListState = rememberLazyListState(),
    materialsListState: LazyListState = rememberLazyListState(),
    onOpenEmployeeDetail: (EmployeeEntity) -> Unit = {},
    onOpenEquipmentDetail: (EquipmentEntity) -> Unit = {},
    onOpenMaterialDetail: (MaterialEntity) -> Unit = {},
    // Enterprise HR/Payroll, Warehouses/Workshop, Transport params
    companyName: String = "شركة البنيان",
    currentUserFullName: String = "المدير العام",
    projectNames: List<String> = emptyList(),
    payrollBatches: List<PayrollBatchEntity> = emptyList(),
    payrollItems: List<PayrollWorkerItemEntity> = emptyList(),
    payrollPayments: List<PayrollPaymentEntity> = emptyList(),
    warehouses: List<WarehouseEntity> = emptyList(),
    maintenanceLogs: List<EquipmentMaintenanceLogEntity> = emptyList(),
    equipmentMovements: List<EquipmentMovementEntity> = emptyList(),
    vehicles: List<VehicleEntity> = emptyList(),
    vehicleTrips: List<VehicleTripLogEntity> = emptyList(),
    onGeneratePayrollBatch: (period: String, project: String, dueDate: String, approvedBy: String, currency: String, notes: String) -> Unit = { _, _, _, _, _, _ -> },
    onRecordPayrollPayment: (batch: PayrollBatchEntity, amount: Double, method: String, ref: String, paidBy: String, notes: String) -> Unit = { _, _, _, _, _, _ -> },
    onUpdatePayrollStatus: (PayrollBatchEntity, String) -> Unit = { _, _ -> },
    onSaveWarehouse: (WarehouseEntity) -> Unit = {},
    onSaveVehicle: (VehicleEntity) -> Unit = {},
    onRecordVehicleTrip: (VehicleTripLogEntity) -> Unit = {},
    stockMovements: List<StockMovementEntity> = emptyList(),
    purchaseOrders: List<PurchaseOrderEntity> = emptyList(),
    onRecordStockMovement: (
        materialId: Long,
        movementType: String,
        quantity: Double,
        projectName: String,
        supplierName: String,
        warehouseName: String,
        recordedBy: String,
        notes: String
    ) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onSavePurchaseOrder: (order: PurchaseOrderEntity, recordedBy: String) -> Unit = { _, _ -> },
    onFeedback: (String) -> Unit = {}
) {
    val strings = LocalAppStrings.current
    var editingEmployee by remember { mutableStateOf<EmployeeEntity?>(null) }
    var showEmployeeDialog by remember { mutableStateOf(false) }
    var deletingEmployee by remember { mutableStateOf<EmployeeEntity?>(null) }

    var editingEquipment by remember { mutableStateOf<EquipmentEntity?>(null) }
    var showEquipmentDialog by remember { mutableStateOf(false) }
    var deletingEquipment by remember { mutableStateOf<EquipmentEntity?>(null) }

    var editingMaterial by remember { mutableStateOf<MaterialEntity?>(null) }
    var showMaterialDialog by remember { mutableStateOf(false) }
    var deletingMaterial by remember { mutableStateOf<MaterialEntity?>(null) }

    var showStockMovementDialog by remember { mutableStateOf(false) }
    var showPurchaseOrderDialog by remember { mutableStateOf(false) }

    val activeCount = when (selectedSubTab) {
        0 -> uiState.employees.size
        1 -> uiState.equipment.size
        2 -> uiState.materials.size
        3 -> payrollBatches.size
        4 -> warehouses.size + maintenanceLogs.size
        else -> vehicles.size
    }
    val canCreateCurrent = when (selectedSubTab) {
        0 -> permissions.canAddEmployee
        1 -> permissions.canAddEquipment
        2 -> permissions.canAddEquipment || permissions.canAddProject || permissions.canAddEmployee
        else -> false
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            if (canCreateCurrent) {
                FloatingActionButton(
                    onClick = {
                        when (selectedSubTab) {
                            0 -> {
                                editingEmployee = null
                                showEmployeeDialog = true
                            }
                            1 -> {
                                editingEquipment = null
                                showEquipmentDialog = true
                            }
                            else -> {
                                editingMaterial = null
                                showMaterialDialog = true
                            }
                        }
                    },
                    containerColor = AmberSecondary,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("resources_fab_add")
                ) {
                    Icon(Icons.Default.Add, contentDescription = strings.addNew)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BtpSegmentedTabs(
                    tabs = listOf(
                        strings.tabEmployees,
                        strings.tabEquipment,
                        strings.tabMaterials,
                        "الأجور والمستحقات",
                        "الورشات والمخازن",
                        "النقل والمركبات"
                    ),
                    selectedIndex = selectedSubTab,
                    onSelect = onSubTabChange
                )

                if (selectedSubTab in 0..2) {
                    SearchAndFilterRow(
                        query = uiState.searchQuery,
                        onQueryChange = onSearchChange,
                        placeholder = when (selectedSubTab) {
                            0 -> strings.searchEmployeesHint
                            1 -> strings.searchEquipmentHint
                            else -> strings.searchMaterialsHint
                        }
                    )
                }

            if (selectedSubTab == 2) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = uiState.showLowStockOnly,
                        onClick = onToggleLowStockOnly,
                        label = { Text(strings.lowStockFilterChip) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StatusDanger,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            BoxWithConstraints(modifier = Modifier.weight(1f)) {
                val twoColumns = maxWidth >= 680.dp

                when (selectedSubTab) {
                    0 -> {
                        if (uiState.employees.isEmpty()) {
                            EmptyStateView(
                                icon = Icons.Outlined.Badge,
                                title = strings.emptyEmployeesTitle,
                                subtitle = strings.emptyEmployeesSub,
                                actionLabel = if (permissions.canAddEmployee) strings.addEmployee else null,
                                onAction = if (permissions.canAddEmployee) {
                                    {
                                        editingEmployee = null
                                        showEmployeeDialog = true
                                    }
                                } else null
                            )
                        } else if (twoColumns) {
                            val rows = uiState.employees.chunked(2)
                            LazyColumn(
                                state = employeesListState,
                                contentPadding = PaddingValues(bottom = 84.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(rows, key = { it.first().id }) { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        rowItems.forEach { emp ->
                                            EmployeeCard(
                                                employee = emp,
                                                currency = currency,
                                                canModify = permissions.canAddEmployee,
                                                onClick = { onOpenEmployeeDetail(emp) },
                                                onCycleAttendance = { onCycleEmployeeAttendance(emp) },
                                                onEdit = {
                                                    editingEmployee = emp
                                                    showEmployeeDialog = true
                                                },
                                                onDelete = { deletingEmployee = emp },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                state = employeesListState,
                                contentPadding = PaddingValues(bottom = 84.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(uiState.employees, key = { it.id }) { emp ->
                                    EmployeeCard(
                                        employee = emp,
                                        currency = currency,
                                        canModify = permissions.canAddEmployee,
                                        onClick = { onOpenEmployeeDetail(emp) },
                                        onCycleAttendance = { onCycleEmployeeAttendance(emp) },
                                        onEdit = {
                                            editingEmployee = emp
                                            showEmployeeDialog = true
                                        },
                                        onDelete = { deletingEmployee = emp }
                                    )
                                }
                            }
                        }
                    }
                    1 -> {
                        if (uiState.equipment.isEmpty()) {
                            EmptyStateView(
                                icon = Icons.Outlined.PrecisionManufacturing,
                                title = strings.emptyEquipmentTitle,
                                subtitle = strings.emptyEquipmentSub,
                                actionLabel = if (permissions.canAddEquipment) strings.addEquipment else null,
                                onAction = if (permissions.canAddEquipment) {
                                    {
                                        editingEquipment = null
                                        showEquipmentDialog = true
                                    }
                                } else null
                            )
                        } else if (twoColumns) {
                            val rows = uiState.equipment.chunked(2)
                            LazyColumn(
                                state = equipmentListState,
                                contentPadding = PaddingValues(bottom = 84.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(rows, key = { it.first().id }) { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        rowItems.forEach { eq ->
                                            EquipmentCard(
                                                equipment = eq,
                                                currency = currency,
                                                canModify = permissions.canAddEquipment,
                                                onClick = { onOpenEquipmentDetail(eq) },
                                                onCycleStatus = { onCycleEquipmentStatus(eq) },
                                                onEdit = {
                                                    editingEquipment = eq
                                                    showEquipmentDialog = true
                                                },
                                                onDelete = { deletingEquipment = eq },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                state = equipmentListState,
                                contentPadding = PaddingValues(bottom = 84.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(uiState.equipment, key = { it.id }) { eq ->
                                    EquipmentCard(
                                        equipment = eq,
                                        currency = currency,
                                        canModify = permissions.canAddEquipment,
                                        onClick = { onOpenEquipmentDetail(eq) },
                                        onCycleStatus = { onCycleEquipmentStatus(eq) },
                                        onEdit = {
                                            editingEquipment = eq
                                            showEquipmentDialog = true
                                        },
                                        onDelete = { deletingEquipment = eq }
                                    )
                                }
                            }
                        }
                    }
                    2 -> {
                        val canModifyMaterials = permissions.canAddEquipment || permissions.canAddProject || permissions.canAddEmployee
                        if (uiState.materials.isEmpty()) {
                            EmptyStateView(
                                icon = Icons.Outlined.Inventory2,
                                title = strings.emptyMaterialsTitle,
                                subtitle = strings.emptyMaterialsSub,
                                actionLabel = if (canModifyMaterials) strings.addMaterial else null,
                                onAction = if (canModifyMaterials) {
                                    {
                                        editingMaterial = null
                                        showMaterialDialog = true
                                    }
                                } else null
                            )
                        } else if (twoColumns) {
                            val rows = uiState.materials.chunked(2)
                            LazyColumn(
                                state = materialsListState,
                                contentPadding = PaddingValues(bottom = 84.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item(key = "stock_banner") {
                                    StockControlActionBanner(
                                        materials = uiState.materials,
                                        currency = currency,
                                        canModify = canModifyMaterials,
                                        onOpenMovementDialog = { showStockMovementDialog = true },
                                        onOpenPurchaseOrderDialog = { showPurchaseOrderDialog = true }
                                    )
                                }
                                items(rows, key = { it.first().id }) { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        rowItems.forEach { mat ->
                                            MaterialCard(
                                                material = mat,
                                                currency = currency,
                                                canModify = canModifyMaterials,
                                                onClick = { onOpenMaterialDetail(mat) },
                                                onIncrement = { onAdjustMaterialStock(mat, 1.0) },
                                                onDecrement = { onAdjustMaterialStock(mat, -1.0) },
                                                onEdit = {
                                                    editingMaterial = mat
                                                    showMaterialDialog = true
                                                },
                                                onDelete = { deletingMaterial = mat },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                                item(key = "stock_ledger") {
                                    StockMovementsAndPurchasesCard(
                                        stockMovements = stockMovements,
                                        purchaseOrders = purchaseOrders,
                                        currency = currency
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                state = materialsListState,
                                contentPadding = PaddingValues(bottom = 84.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                item(key = "stock_banner") {
                                    StockControlActionBanner(
                                        materials = uiState.materials,
                                        currency = currency,
                                        canModify = canModifyMaterials,
                                        onOpenMovementDialog = { showStockMovementDialog = true },
                                        onOpenPurchaseOrderDialog = { showPurchaseOrderDialog = true }
                                    )
                                }
                                items(uiState.materials, key = { it.id }) { mat ->
                                    MaterialCard(
                                        material = mat,
                                        currency = currency,
                                        canModify = canModifyMaterials,
                                        onClick = { onOpenMaterialDetail(mat) },
                                        onIncrement = { onAdjustMaterialStock(mat, 1.0) },
                                        onDecrement = { onAdjustMaterialStock(mat, -1.0) },
                                        onEdit = {
                                            editingMaterial = mat
                                            showMaterialDialog = true
                                        },
                                        onDelete = { deletingMaterial = mat }
                                    )
                                }
                                item(key = "stock_ledger") {
                                    StockMovementsAndPurchasesCard(
                                        stockMovements = stockMovements,
                                        purchaseOrders = purchaseOrders,
                                        currency = currency
                                    )
                                }
                            }
                        }
                    }
                    3 -> {
                        PayrollDuesTabSection(
                            batches = payrollBatches,
                            items = payrollItems,
                            payments = payrollPayments,
                            projectNames = projectNames,
                            currency = currency,
                            companyName = companyName,
                            currentUserFullName = currentUserFullName,
                            permissions = permissions,
                            onGenerateBatch = onGeneratePayrollBatch,
                            onRecordPayment = onRecordPayrollPayment,
                            onUpdateStatus = onUpdatePayrollStatus,
                            onFeedback = onFeedback
                        )
                    }
                    4 -> {
                        WarehousesWorkshopMaintenanceTab(
                            equipmentList = uiState.equipment,
                            warehouses = warehouses,
                            maintenanceLogs = maintenanceLogs,
                            movements = equipmentMovements,
                            currency = currency,
                            permissions = permissions,
                            onSaveWarehouse = onSaveWarehouse,
                            onOpenEquipmentDetail = onOpenEquipmentDetail
                        )
                    }
                    else -> {
                        TransportFleetTabSection(
                            vehicles = vehicles,
                            trips = vehicleTrips,
                            projectNames = projectNames,
                            currency = currency,
                            permissions = permissions,
                            onSaveVehicle = onSaveVehicle,
                            onRecordTrip = onRecordVehicleTrip
                        )
                    }
                }
            }
            }
        }
    }

    if (showEmployeeDialog) {
        EmployeeFormDialog(
            initial = editingEmployee,
            onSave = {
                onSaveEmployee(it)
                showEmployeeDialog = false
            },
            onDismiss = { showEmployeeDialog = false }
        )
    }

    if (showEquipmentDialog) {
        EquipmentFormDialog(
            initial = editingEquipment,
            suggestedCategories = suggestedEquipmentCategories,
            currentLanguage = currentLanguage,
            onSave = {
                onSaveEquipment(it)
                showEquipmentDialog = false
            },
            onDismiss = { showEquipmentDialog = false }
        )
    }

    if (showMaterialDialog) {
        MaterialFormDialog(
            initial = editingMaterial,
            onSave = {
                onSaveMaterial(it)
                showMaterialDialog = false
            },
            onDismiss = { showMaterialDialog = false }
        )
    }

    deletingEmployee?.let { e ->
        ConfirmDeleteDialog(
            title = strings.deleteEmployeeTitle,
            message = "${strings.confirmDeletePrefix} \"${e.fullName}\"؟",
            onConfirm = {
                onDeleteEmployee(e)
                deletingEmployee = null
            },
            onDismiss = { deletingEmployee = null }
        )
    }

    deletingEquipment?.let { eq ->
        ConfirmDeleteDialog(
            title = strings.deleteEquipmentTitle,
            message = "${strings.confirmDeletePrefix} \"${eq.name}\"؟",
            onConfirm = {
                onDeleteEquipment(eq)
                deletingEquipment = null
            },
            onDismiss = { deletingEquipment = null }
        )
    }

    deletingMaterial?.let { m ->
        ConfirmDeleteDialog(
            title = strings.deleteMaterialTitle,
            message = "${strings.confirmDeletePrefix} \"${m.name}\"؟",
            onConfirm = {
                onDeleteMaterial(m)
                deletingMaterial = null
            },
            onDismiss = { deletingMaterial = null }
        )
    }

    if (showStockMovementDialog) {
        StockMovementDialog(
            materials = uiState.materials,
            projectNames = projectNames,
            recordedBy = currentUserFullName,
            onSubmit = { matId, type, qty, proj, supp, wh, by, notes ->
                onRecordStockMovement(matId, type, qty, proj, supp, wh, by, notes)
            },
            onDismiss = { showStockMovementDialog = false }
        )
    }

    if (showPurchaseOrderDialog) {
        PurchaseOrderDialog(
            materials = uiState.materials,
            projectNames = projectNames,
            currency = currency,
            onSave = { order ->
                onSavePurchaseOrder(order, currentUserFullName)
            },
            onDismiss = { showPurchaseOrderDialog = false }
        )
    }
}

@Composable
private fun EmployeeCard(
    employee: EmployeeEntity,
    currency: String,
    canModify: Boolean,
    onClick: () -> Unit,
    onCycleAttendance: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("employee_card_${employee.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    BtpUnifiedModuleIcon(
                        icon = Icons.Outlined.Badge,
                        isAccentOrange = false,
                        size = 40.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = employee.fullName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${employee.role} • ${employee.assignedSiteName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                StatusChip(label = employee.attendanceStatus, onClick = onCycleAttendance)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(14.dp), tint = AmberSecondary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(employee.phone, style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        text = "${strings.dailyWageHint} ${Formatters.formatMoney(employee.dailyWage, currency)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = AmberSecondary
                    )
                }
                if (canModify) {
                    ItemActionsRow(onEdit = onEdit, onDelete = onDelete)
                }
            }
        }
    }
}

@Composable
private fun EquipmentCard(
    equipment: EquipmentEntity,
    currency: String,
    canModify: Boolean,
    onClick: () -> Unit,
    onCycleStatus: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("equipment_card_${equipment.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    EquipmentImageArtwork(
                        imageUri = equipment.imageUri,
                        category = equipment.category,
                        name = equipment.name,
                        size = 54.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(equipment.code, style = MaterialTheme.typography.labelSmall, color = AmberSecondary, fontWeight = FontWeight.Bold)
                        Text(
                            text = equipment.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${equipment.category} • ${equipment.assignedSiteName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                StatusChip(label = equipment.status, onClick = onCycleStatus)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${strings.nextMaintenanceLabel} ${equipment.nextMaintenanceDate}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "${strings.hourlyCostLabel} ${Formatters.formatMoney(equipment.hourlyCost, currency)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (canModify) {
                    ItemActionsRow(onEdit = onEdit, onDelete = onDelete)
                }
            }
        }
    }
}

@Composable
private fun MaterialCard(
    material: MaterialEntity,
    currency: String,
    canModify: Boolean,
    onClick: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (material.isLowStock) StatusDanger.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("material_card_${material.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    BtpUnifiedModuleIcon(
                        icon = Icons.Outlined.Inventory2,
                        isAccentOrange = false,
                        isAlert = material.isLowStock,
                        size = 40.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(material.sku, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = material.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${material.supplierName} • ${material.warehouseLocation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (material.isLowStock) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(color = StatusDangerBg, shape = RoundedCornerShape(50)) {
                        Text(
                            text = strings.lowStockBadge,
                            color = StatusDanger,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onDecrement, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.Remove, contentDescription = "-", modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = Formatters.formatQuantity(material.quantityInStock, material.unit),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        IconButton(onClick = onIncrement, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.Add, contentDescription = "+", modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${Formatters.formatMoney(material.unitPrice, currency)} / ${material.unit}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = AmberSecondary
                    )
                    if (canModify) {
                        ItemActionsRow(onEdit = onEdit, onDelete = onDelete)
                    }
                }
            }
        }
    }
}

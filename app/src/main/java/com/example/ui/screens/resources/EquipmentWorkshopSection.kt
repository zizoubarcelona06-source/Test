package com.example.ui.screens.resources

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.security.RolePermissions
import com.example.core.util.BtpDocumentExporter
import com.example.core.util.BtpPrintableDocument
import com.example.core.util.Formatters
import com.example.data.local.entity.BtpConstants
import com.example.data.local.entity.EquipmentEntity
import com.example.data.local.entity.EquipmentMaintenanceLogEntity
import com.example.data.local.entity.EquipmentMovementEntity
import com.example.data.local.entity.WarehouseEntity
import com.example.ui.components.BtpDropdownField
import com.example.ui.components.BtpInputField
import com.example.ui.components.StatusChip
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusWarning

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EquipmentProfileDetailSection(
    equipment: EquipmentEntity,
    currency: String,
    companyName: String,
    projectNames: List<String>,
    warehouses: List<WarehouseEntity>,
    maintenanceLogs: List<EquipmentMaintenanceLogEntity>,
    movements: List<EquipmentMovementEntity>,
    permissions: RolePermissions,
    currentUserFullName: String,
    onSaveExtendedEquipment: (EquipmentEntity, recordPurchaseExpense: Boolean) -> Unit,
    onRecordMaintenance: (EquipmentMaintenanceLogEntity) -> Unit,
    onRecordMovement: (EquipmentMovementEntity) -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    var showFullSpecsDialog by remember { mutableStateOf(false) }
    var showMaintenanceDialog by remember { mutableStateOf(false) }
    var showMovementDialog by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("الملف الفني والمالي للمعدة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                StatusChip(label = equipment.storageState)
            }
            SpecRow("الشركة المصنعة / الموديل", "${equipment.manufacturer.ifBlank { "-" }} ${equipment.model}".trim())
            SpecRow("تاريخ وسعر الشراء", "${equipment.purchaseDate.ifBlank { "-" }} • ${Formatters.formatMoney(equipment.purchasePrice, equipment.currency)}")
            SpecRow("القيمة التقديرية الحالية", Formatters.formatMoney(if (equipment.estimatedValue > 0) equipment.estimatedValue else equipment.purchasePrice, equipment.currency))
            SpecRow("العمر الافتراضي", "${equipment.lifespanYears} سنوات")
            SpecRow("المورد", equipment.supplierName.ifBlank { "-" })
            SpecRow("المكان والمشروع", "${equipment.currentLocation.ifBlank { equipment.assignedSiteName }} • ${equipment.assignedProjectName.ifBlank { "-" }}")
            SpecRow("المسؤول عنها", equipment.custodianName.ifBlank { "-" })
            SpecRow("ساعات العمل والوقود", "${equipment.operatingHours} سا • ${equipment.fuelConsumptionLiters} لتر")
            SpecRow("مصاريف التشغيل / الصيانة", "${Formatters.formatMoney(equipment.operatingCost, currency)} / ${Formatters.formatMoney(equipment.maintenanceCost, currency)}")
            SpecRow("موعد الصيانة القادمة", equipment.nextMaintenanceDate)
        }
    }

    if (permissions.canAddEquipment || permissions.canManageWorkshop) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = { showFullSpecsDialog = true }) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("تحديث المواصفات والشراء")
            }
            Button(onClick = { showMaintenanceDialog = true }) {
                Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("تسجيل صيانة / عطل")
            }
            OutlinedButton(onClick = { showMovementDialog = true }) {
                Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("حركة دخول / خروج / إعارة")
            }
            if (permissions.canExportDocuments) {
                OutlinedButton(onClick = {
                    val doc = BtpPrintableDocument(
                        fileNamePrefix = "Maint_${equipment.code}",
                        companyName = companyName,
                        documentTitle = "تقرير فني وصيانة الآلة",
                        documentNumber = equipment.code,
                        issueDate = Formatters.todayDate(),
                        currency = currency,
                        metadataPairs = listOf(
                            "الآلة" to equipment.name,
                            "التخصص" to equipment.category,
                            "المصنع والموديل" to "${equipment.manufacturer} ${equipment.model}",
                            "الموقع الحالي" to equipment.currentLocation.ifBlank { equipment.assignedSiteName },
                            "الحالة" to "${equipment.status} (${equipment.storageState})",
                            "إجمالي الصيانة" to Formatters.formatMoney(equipment.maintenanceCost, currency)
                        ),
                        tableHeaders = listOf("التاريخ", "نوع الصيانة", "قطع الغيار", "الورشة", "التكلفة"),
                        tableRows = maintenanceLogs.map {
                            listOf(it.entryDate, it.maintenanceType, it.sparePartsUsed.ifBlank { "-" }, it.technicianOrWorkshop, Formatters.formatMoney(it.repairCost, it.currency))
                        },
                        totalAmount = equipment.maintenanceCost
                    )
                    BtpDocumentExporter.generatePdf(context, doc).onSuccess { file ->
                        BtpDocumentExporter.openOrShareFile(context, file, "application/pdf", "تقرير صيانة ${equipment.name}")
                        onFeedback("تم تصدير تقرير الصيانة PDF")
                    }
                }) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = StatusDanger, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تقرير صيانة PDF")
                }
            }
        }
    }

    if (maintenanceLogs.isNotEmpty()) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("سجل الصيانة والإصلاحات (${maintenanceLogs.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                maintenanceLogs.take(8).forEach { m ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${m.entryDate} • ${m.maintenanceType} (${m.technicianOrWorkshop})", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        Text(Formatters.formatMoney(m.repairCost, m.currency), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = StatusDanger)
                    }
                }
            }
        }
    }

    if (movements.isNotEmpty()) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("حركة دخول وخروج الآلة (${movements.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                movements.take(8).forEach { mv ->
                    Text("${mv.movementDate} • ${mv.movementType}: ${mv.fromLocation} ← ${mv.toLocation} (${mv.custodianName})", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    if (showFullSpecsDialog) {
        var manufacturer by remember { mutableStateOf(equipment.manufacturer) }
        var model by remember { mutableStateOf(equipment.model) }
        var purchaseDate by remember { mutableStateOf(equipment.purchaseDate.ifBlank { Formatters.todayDate() }) }
        var purchasePrice by remember { mutableStateOf(equipment.purchasePrice.toLong().toString()) }
        var estimatedVal by remember { mutableStateOf(equipment.estimatedValue.toLong().toString()) }
        var supplier by remember { mutableStateOf(equipment.supplierName) }
        var custodian by remember { mutableStateOf(equipment.custodianName) }
        var project by remember { mutableStateOf(equipment.assignedProjectName.ifBlank { projectNames.firstOrNull().orEmpty() }) }
        var opHours by remember { mutableStateOf(equipment.operatingHours.toString()) }
        var fuel by remember { mutableStateOf(equipment.fuelConsumptionLiters.toString()) }
        var lifespan by remember { mutableStateOf(equipment.lifespanYears.toString()) }
        var storageState by remember { mutableStateOf(equipment.storageState) }
        var recordFinance by remember { mutableStateOf(equipment.purchasePrice == 0.0) }

        AlertDialog(
            onDismissRequest = { showFullSpecsDialog = false },
            title = { Text("البطاقة الشاملة للآلة") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BtpInputField(manufacturer, { manufacturer = it }, "الشركة المصنعة")
                    BtpInputField(model, { model = it }, "الموديل")
                    BtpInputField(purchaseDate, { purchaseDate = it }, "تاريخ الشراء")
                    BtpInputField(purchasePrice, { purchasePrice = it }, "سعر الشراء ($currency)", keyboardType = KeyboardType.Decimal)
                    BtpInputField(estimatedVal, { estimatedVal = it }, "القيمة التقديرية الحالية", keyboardType = KeyboardType.Decimal)
                    BtpInputField(supplier, { supplier = it }, "المورد")
                    if (projectNames.isNotEmpty()) {
                        BtpDropdownField("المشروع العامل فيه", project, projectNames, onOptionSelected = { project = it })
                    } else {
                        BtpInputField(project, { project = it }, "المشروع")
                    }
                    BtpInputField(custodian, { custodian = it }, "المسؤول عنها")
                    BtpDropdownField("حالة التواجد", storageState, BtpConstants.equipmentStorageStates, onOptionSelected = { storageState = it })
                    BtpInputField(opHours, { opHours = it }, "ساعات العمل", keyboardType = KeyboardType.Decimal)
                    BtpInputField(fuel, { fuel = it }, "استهلاك الوقود (لتر)", keyboardType = KeyboardType.Decimal)
                    BtpInputField(lifespan, { lifespan = it }, "العمر الافتراضي (سنوات)", keyboardType = KeyboardType.Number)
                    FilterChip(
                        selected = recordFinance,
                        onClick = { recordFinance = !recordFinance },
                        label = { Text("ربط قيمة الشراء تلقائياً بالمصاريف والسجل المالي") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val pPrice = purchasePrice.toDoubleOrNull() ?: 0.0
                    onSaveExtendedEquipment(
                        equipment.copy(
                            manufacturer = manufacturer.trim(),
                            model = model.trim(),
                            purchaseDate = purchaseDate.trim(),
                            purchasePrice = pPrice,
                            currency = currency,
                            estimatedValue = estimatedVal.toDoubleOrNull() ?: pPrice,
                            supplierName = supplier.trim(),
                            assignedProjectName = project.trim(),
                            custodianName = custodian.trim(),
                            operatingHours = opHours.toDoubleOrNull() ?: equipment.operatingHours,
                            fuelConsumptionLiters = fuel.toDoubleOrNull() ?: equipment.fuelConsumptionLiters,
                            lifespanYears = lifespan.toIntOrNull() ?: equipment.lifespanYears,
                            storageState = storageState
                        ),
                        recordFinance
                    )
                    showFullSpecsDialog = false
                }) { Text("حفظ") }
            },
            dismissButton = { OutlinedButton(onClick = { showFullSpecsDialog = false }) { Text("إلغاء") } }
        )
    }

    if (showMaintenanceDialog) {
        var mType by remember { mutableStateOf(BtpConstants.maintenanceTypes.first()) }
        var fault by remember { mutableStateOf("") }
        var parts by remember { mutableStateOf("") }
        var costText by remember { mutableStateOf("0") }
        var workshop by remember { mutableStateOf(warehouses.firstOrNull { it.type == "ورشة إصلاح" }?.name ?: "ورشة الإصلاح المركزية") }
        var nextDate by remember { mutableStateOf(equipment.nextMaintenanceDate) }
        var mStatus by remember { mutableStateOf("قيد الإصلاح") }

        AlertDialog(
            onDismissRequest = { showMaintenanceDialog = false },
            title = { Text("تسجيل صيانة - ${equipment.name}") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BtpDropdownField("نوع الصيانة", mType, BtpConstants.maintenanceTypes, onOptionSelected = { mType = it })
                    BtpInputField(fault, { fault = it }, "وصف العطل / الفحص", singleLine = false)
                    BtpInputField(parts, { parts = it }, "قطع الغيار المستعملة")
                    BtpInputField(costText, { costText = it }, "تكلفة الإصلاح ($currency)", keyboardType = KeyboardType.Decimal)
                    BtpInputField(workshop, { workshop = it }, "التقني أو الورشة المسؤولة")
                    BtpDropdownField("حالة الصيانة", mStatus, listOf("قيد الإصلاح", "مكتمل", "مجدول"), onOptionSelected = { mStatus = it })
                    BtpInputField(nextDate, { nextDate = it }, "تاريخ الصيانة القادمة")
                }
            },
            confirmButton = {
                Button(onClick = {
                    onRecordMaintenance(
                        EquipmentMaintenanceLogEntity(
                            equipmentId = equipment.id,
                            equipmentName = equipment.name,
                            maintenanceType = mType,
                            faultDescription = fault.trim(),
                            sparePartsUsed = parts.trim(),
                            repairCost = costText.toDoubleOrNull() ?: 0.0,
                            currency = currency,
                            technicianOrWorkshop = workshop.trim(),
                            entryDate = Formatters.todayDate(),
                            exitDate = if (mStatus == "مكتمل") Formatters.todayDate() else "",
                            nextScheduledDate = nextDate.trim(),
                            status = mStatus
                        )
                    )
                    showMaintenanceDialog = false
                }) { Text("حفظ الصيانة") }
            },
            dismissButton = { OutlinedButton(onClick = { showMaintenanceDialog = false }) { Text("إلغاء") } }
        )
    }

    if (showMovementDialog) {
        var mvType by remember { mutableStateOf("خروج") }
        var toLoc by remember { mutableStateOf("") }
        var proj by remember { mutableStateOf(projectNames.firstOrNull().orEmpty()) }
        var custodian by remember { mutableStateOf(equipment.custodianName) }
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showMovementDialog = false },
            title = { Text("حركة دخول / خروج المعدة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BtpDropdownField("نوع الحركة", mvType, listOf("دخول", "خروج", "إعارة", "نقل مشروع", "إرسال للورشة"), onOptionSelected = { mvType = it })
                    BtpInputField(toLoc, { toLoc = it }, "الوجهة (مخزن / ورشة / موقع)")
                    if (projectNames.isNotEmpty()) {
                        BtpDropdownField("المشروع", proj, projectNames, onOptionSelected = { proj = it })
                    }
                    BtpInputField(custodian, { custodian = it }, "المستلم / المسؤول")
                    BtpInputField(notes, { notes = it }, "ملاحظات", singleLine = false)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onRecordMovement(
                        EquipmentMovementEntity(
                            equipmentId = equipment.id,
                            equipmentName = equipment.name,
                            movementType = mvType,
                            fromLocation = equipment.currentLocation.ifBlank { equipment.assignedSiteName },
                            toLocation = toLoc.ifBlank { proj },
                            projectName = proj,
                            custodianName = custodian.ifBlank { currentUserFullName },
                            movementDate = Formatters.todayDate(),
                            notes = notes.trim()
                        )
                    )
                    showMovementDialog = false
                }) { Text("تسجيل الحركة") }
            },
            dismissButton = { OutlinedButton(onClick = { showMovementDialog = false }) { Text("إلغاء") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WarehousesWorkshopMaintenanceTab(
    equipmentList: List<EquipmentEntity>,
    warehouses: List<WarehouseEntity>,
    maintenanceLogs: List<EquipmentMaintenanceLogEntity>,
    movements: List<EquipmentMovementEntity>,
    currency: String,
    permissions: RolePermissions,
    onSaveWarehouse: (WarehouseEntity) -> Unit,
    onOpenEquipmentDetail: (EquipmentEntity) -> Unit
) {
    var stateFilter by remember { mutableStateOf("الكل") }
    var showWarehouseDialog by remember { mutableStateOf(false) }

    val filteredEquipment = remember(equipmentList, stateFilter) {
        when (stateFilter) {
            "في المخزن" -> equipmentList.filter { it.storageState == "في المخزن" }
            "في المشروع" -> equipmentList.filter { it.storageState == "في المشروع" }
            "معطل" -> equipmentList.filter { it.storageState == "معطل" || it.status == "معطل" }
            "معار" -> equipmentList.filter { it.storageState == "معار" || it.status == "معار" }
            "تحتاج إصلاح" -> equipmentList.filter { it.storageState == "في الورشة" || it.status == "صيانة" }
            else -> equipmentList
        }
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Quick warehouse / workshop banner
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = NavyPrimary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("المخازن وورشات الإصلاح (${warehouses.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(
                        text = "في المشاريع: ${equipmentList.count { it.storageState == "في المشروع" }} • في المخازن: ${equipmentList.count { it.storageState == "في المخزن" }} • صيانة/معطل: ${equipmentList.count { it.status == "صيانة" || it.storageState == "معطل" }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
                if (permissions.canManageWarehouse || permissions.canManageWorkshop) {
                    Button(onClick = { showWarehouseDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("مخزن/ورشة")
                    }
                }
            }
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("الكل", "في المخزن", "في المشروع", "معطل", "معار", "تحتاج إصلاح").forEach { tag ->
                FilterChip(
                    selected = stateFilter == tag,
                    onClick = { stateFilter = tag },
                    label = { Text(tag) }
                )
            }
        }

        LazyColumn(contentPadding = PaddingValues(bottom = 84.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(warehouses, key = { "wh_${it.id}" }) { wh ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, AmberSecondary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(
                            imageVector = if (wh.type == "ورشة إصلاح") Icons.Default.Build else Icons.Default.Warehouse,
                            contentDescription = null,
                            tint = AmberSecondary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${wh.name} (${wh.type})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                            Text("${wh.location} • المسؤول: ${wh.managerName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            items(filteredEquipment, key = { "eq_${it.id}" }) { eq ->
                Card(
                    onClick = { onOpenEquipmentDetail(eq) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${eq.name} (${eq.code})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text("${eq.category} • ${eq.currentLocation.ifBlank { eq.assignedSiteName }}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusChip(label = eq.storageState)
                    }
                }
            }

            if (maintenanceLogs.isNotEmpty()) {
                item {
                    Text("أحدث عمليات الصيانة (${maintenanceLogs.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                }
                items(maintenanceLogs.take(6), key = { "mnt_${it.id}" }) { m ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${m.equipmentName} • ${m.maintenanceType}", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                                Text("${m.entryDate} • ${m.technicianOrWorkshop}", style = MaterialTheme.typography.labelSmall)
                            }
                            Text(Formatters.formatMoney(m.repairCost, m.currency), fontWeight = FontWeight.Bold, color = StatusWarning, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            if (movements.isNotEmpty()) {
                item {
                    Text("سجل حركات الدخول والخروج (${movements.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                }
                items(movements.take(5), key = { "mov_${it.id}" }) { mv ->
                    Text("• ${mv.movementDate}: ${mv.equipmentName} (${mv.movementType}) ← ${mv.toLocation}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    if (showWarehouseDialog) {
        var name by remember { mutableStateOf("") }
        var type by remember { mutableStateOf("مخزن") }
        var location by remember { mutableStateOf("") }
        var manager by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showWarehouseDialog = false },
            title = { Text("إضافة مخزن أو ورشة إصلاح") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BtpInputField(name, { name = it }, "الاسم")
                    BtpDropdownField("النوع", type, listOf("مخزن", "ورشة إصلاح"), onOptionSelected = { type = it })
                    BtpInputField(location, { location = it }, "الموقع")
                    BtpInputField(manager, { manager = it }, "المسؤول")
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onSaveWarehouse(WarehouseEntity(name = name.trim(), type = type, location = location.trim(), managerName = manager.trim()))
                        showWarehouseDialog = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { OutlinedButton(onClick = { showWarehouseDialog = false }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
    }
}

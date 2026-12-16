package com.example.ui.screens.resources

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppStrings
import com.example.core.localization.cloudStringsFor
import com.example.core.util.EquipmentImageArtwork
import com.example.core.util.EquipmentPhotoHelper
import com.example.core.util.Formatters
import com.example.data.local.entity.BtpConstants
import com.example.data.local.entity.EmployeeEntity
import com.example.data.local.entity.EquipmentEntity
import com.example.data.local.entity.MaterialEntity
import com.example.ui.components.BtpDropdownField
import com.example.ui.components.BtpInputField
import kotlinx.coroutines.launch

@Composable
fun EmployeeFormDialog(
    initial: EmployeeEntity?,
    onSave: (EmployeeEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    var fullName by remember { mutableStateOf(initial?.fullName ?: "") }
    var role by remember { mutableStateOf(initial?.role ?: BtpConstants.employeeRoles.first()) }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var nationalId by remember { mutableStateOf(initial?.nationalId ?: "") }
    var dailyWage by remember { mutableStateOf(initial?.dailyWage?.toLong()?.toString() ?: "3500") }
    var siteName by remember { mutableStateOf(initial?.assignedSiteName ?: "-") }
    var attendance by remember { mutableStateOf(initial?.attendanceStatus ?: BtpConstants.attendanceStatuses.first()) }
    var hireDate by remember { mutableStateOf(initial?.hireDate ?: Formatters.todayDate()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) strings.newEmployeeTitle else strings.editEmployeeTitle,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BtpInputField(value = fullName, onValueChange = { fullName = it }, label = strings.fullNameLabel)
                BtpDropdownField(
                    label = strings.roleLabel,
                    selectedValue = role,
                    options = BtpConstants.employeeRoles,
                    onOptionSelected = { role = it }
                )
                BtpInputField(value = phone, onValueChange = { phone = it }, label = strings.phoneLabel, keyboardType = KeyboardType.Phone)
                BtpInputField(value = nationalId, onValueChange = { nationalId = it }, label = strings.nationalIdLabel)
                BtpInputField(value = dailyWage, onValueChange = { dailyWage = it }, label = strings.dailyWageLabel, keyboardType = KeyboardType.Number)
                BtpInputField(value = siteName, onValueChange = { siteName = it }, label = strings.assignedSiteLabel)
                BtpDropdownField(
                    label = strings.attendanceStatusLabel,
                    selectedValue = attendance,
                    options = BtpConstants.attendanceStatuses,
                    onOptionSelected = { attendance = it }
                )
                BtpInputField(value = hireDate, onValueChange = { hireDate = it }, label = strings.hireDateLabel)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (fullName.isNotBlank()) {
                        onSave(
                            EmployeeEntity(
                                id = initial?.id ?: 0L,
                                fullName = fullName.trim(),
                                role = role,
                                phone = phone.ifBlank { "-" },
                                nationalId = nationalId.ifBlank { "-" },
                                dailyWage = dailyWage.toDoubleOrNull() ?: 0.0,
                                assignedSiteName = siteName.ifBlank { "-" },
                                attendanceStatus = attendance,
                                hireDate = hireDate,
                                isActive = initial?.isActive ?: true,
                                companyId = initial?.companyId ?: com.example.data.local.entity.DEFAULT_COMPANY_ID,
                                photoUri = initial?.photoUri ?: "",
                                specialty = initial?.specialty ?: "",
                                experienceYears = initial?.experienceYears ?: 0,
                                qualifications = initial?.qualifications ?: "",
                                wageType = initial?.wageType ?: "يومي",
                                hourlyRate = initial?.hourlyRate ?: 0.0,
                                monthlySalary = initial?.monthlySalary ?: 0.0,
                                workedDays = initial?.workedDays ?: 22,
                                workedHours = initial?.workedHours ?: 176.0,
                                lateDays = initial?.lateDays ?: 0,
                                absentDays = initial?.absentDays ?: 0,
                                advancesTotal = initial?.advancesTotal ?: 0.0,
                                bonusesTotal = initial?.bonusesTotal ?: 0.0,
                                deductionsTotal = initial?.deductionsTotal ?: 0.0,
                                debtsBalance = initial?.debtsBalance ?: 0.0,
                                performanceRating = initial?.performanceRating ?: 4.5,
                                disciplineScore = initial?.disciplineScore ?: 95,
                                rewardPoints = initial?.rewardPoints ?: 100,
                                assignedProjectName = initial?.assignedProjectName ?: "",
                                notes = initial?.notes ?: ""
                            )
                        )
                    }
                }
            ) { Text(strings.save) }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
fun EquipmentFormDialog(
    initial: EquipmentEntity?,
    onSave: (EquipmentEntity) -> Unit,
    onDismiss: () -> Unit,
    suggestedCategories: List<String> = emptyList(),
    currentLanguage: AppLanguage = AppLanguage.AR
) {
    val strings = LocalAppStrings.current
    val cs = remember(currentLanguage) { cloudStringsFor(currentLanguage) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val categoryOptions = remember(suggestedCategories) {
        (suggestedCategories + BtpConstants.equipmentCategories).distinct()
    }

    var name by remember { mutableStateOf(initial?.name ?: "") }
    var code by remember { mutableStateOf(initial?.code ?: "EQ-${(100..999).random()}") }
    var category by remember { mutableStateOf(initial?.category ?: categoryOptions.first()) }
    var status by remember { mutableStateOf(initial?.status ?: BtpConstants.equipmentStatuses.first()) }
    var siteName by remember { mutableStateOf(initial?.assignedSiteName ?: "-") }
    var nextMaint by remember { mutableStateOf(initial?.nextMaintenanceDate ?: "2026-12-30") }
    var hourlyCost by remember { mutableStateOf(initial?.hourlyCost?.toLong()?.toString() ?: "3000") }
    var imageUri by remember { mutableStateOf(initial?.imageUri ?: "") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                EquipmentPhotoHelper.savePhotoFromUri(context, uri)?.let { saved ->
                    imageUri = saved
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            coroutineScope.launch {
                EquipmentPhotoHelper.savePhotoFromBitmap(context, bitmap)?.let { saved ->
                    imageUri = saved
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) strings.newEquipmentTitle else strings.editEquipmentTitle,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            EquipmentImageArtwork(
                                imageUri = imageUri,
                                category = category,
                                name = name,
                                size = 72.dp
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = cs.equipmentPhotoTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (imageUri.isNotBlank()) cs.customPhotoActiveHint else cs.autoIllustrationHint,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("equipment_upload_photo_btn")
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(cs.uploadPhotoBtn, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { cameraLauncher.launch(null) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("equipment_take_photo_btn")
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(cs.takePhotoBtn, maxLines = 1)
                            }
                        }
                        if (imageUri.isNotBlank()) {
                            TextButton(
                                onClick = { imageUri = "" },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(cs.resetDefaultPhotoBtn)
                            }
                        }
                    }
                }

                BtpInputField(value = name, onValueChange = { name = it }, label = strings.equipmentNameLabel)
                BtpInputField(value = code, onValueChange = { code = it }, label = strings.serialCodeLabel)
                BtpDropdownField(
                    label = strings.categoryLabel,
                    selectedValue = category,
                    options = categoryOptions,
                    onOptionSelected = { category = it }
                )
                BtpDropdownField(
                    label = strings.operationalStatusLabel,
                    selectedValue = status,
                    options = BtpConstants.equipmentStatuses,
                    onOptionSelected = { status = it }
                )
                BtpInputField(value = siteName, onValueChange = { siteName = it }, label = strings.siteLabel)
                BtpInputField(value = nextMaint, onValueChange = { nextMaint = it }, label = strings.nextMaintenanceLabel)
                BtpInputField(value = hourlyCost, onValueChange = { hourlyCost = it }, label = strings.hourlyCostLabel, keyboardType = KeyboardType.Number)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            EquipmentEntity(
                                id = initial?.id ?: 0L,
                                companyId = initial?.companyId ?: com.example.data.local.entity.DEFAULT_COMPANY_ID,
                                name = name.trim(),
                                code = code.ifBlank { "EQ-01" },
                                category = category,
                                status = status,
                                assignedSiteName = siteName.ifBlank { "-" },
                                nextMaintenanceDate = nextMaint,
                                hourlyCost = hourlyCost.toDoubleOrNull() ?: 0.0,
                                imageUri = imageUri,
                                manufacturer = initial?.manufacturer ?: "",
                                model = initial?.model ?: "",
                                purchaseDate = initial?.purchaseDate ?: "",
                                purchasePrice = initial?.purchasePrice ?: 0.0,
                                currency = initial?.currency ?: "د.ج",
                                supplierName = initial?.supplierName ?: "",
                                currentLocation = initial?.currentLocation ?: siteName.ifBlank { "-" },
                                assignedProjectName = initial?.assignedProjectName ?: "",
                                custodianName = initial?.custodianName ?: "",
                                operatingHours = initial?.operatingHours ?: 0.0,
                                fuelConsumptionLiters = initial?.fuelConsumptionLiters ?: 0.0,
                                operatingCost = initial?.operatingCost ?: 0.0,
                                maintenanceCost = initial?.maintenanceCost ?: 0.0,
                                lifespanYears = initial?.lifespanYears ?: 10,
                                estimatedValue = initial?.estimatedValue ?: 0.0,
                                storageState = initial?.storageState ?: "في المشروع",
                                warehouseId = initial?.warehouseId
                            )
                        )
                    }
                }
            ) { Text(strings.save) }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
fun MaterialFormDialog(
    initial: MaterialEntity?,
    onSave: (MaterialEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var sku by remember { mutableStateOf(initial?.sku ?: "MAT-${(100..999).random()}") }
    var unit by remember { mutableStateOf(initial?.unit ?: BtpConstants.materialUnits.first()) }
    var qty by remember { mutableStateOf(initial?.quantityInStock?.toString() ?: "0") }
    var threshold by remember { mutableStateOf(initial?.minThreshold?.toString() ?: "10") }
    var unitPrice by remember { mutableStateOf(initial?.unitPrice?.toLong()?.toString() ?: "0") }
    var supplier by remember { mutableStateOf(initial?.supplierName ?: "") }
    var warehouse by remember { mutableStateOf(initial?.warehouseLocation ?: "-") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) strings.newMaterialTitle else strings.editMaterialTitle,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BtpInputField(value = name, onValueChange = { name = it }, label = strings.materialNameLabel)
                BtpInputField(value = sku, onValueChange = { sku = it }, label = strings.skuLabel)
                BtpDropdownField(
                    label = strings.unitLabel,
                    selectedValue = unit,
                    options = BtpConstants.materialUnits,
                    onOptionSelected = { unit = it }
                )
                BtpInputField(value = qty, onValueChange = { qty = it }, label = strings.currentQtyLabel, keyboardType = KeyboardType.Decimal)
                BtpInputField(value = threshold, onValueChange = { threshold = it }, label = strings.minThresholdLabel, keyboardType = KeyboardType.Decimal)
                BtpInputField(value = unitPrice, onValueChange = { unitPrice = it }, label = strings.unitPriceLabel, keyboardType = KeyboardType.Decimal)
                BtpInputField(value = supplier, onValueChange = { supplier = it }, label = strings.supplierLabel)
                BtpInputField(value = warehouse, onValueChange = { warehouse = it }, label = strings.warehouseLabel)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            MaterialEntity(
                                id = initial?.id ?: 0L,
                                name = name.trim(),
                                sku = sku.ifBlank { "MAT-00" },
                                unit = unit,
                                quantityInStock = qty.toDoubleOrNull() ?: 0.0,
                                minThreshold = threshold.toDoubleOrNull() ?: 0.0,
                                unitPrice = unitPrice.toDoubleOrNull() ?: 0.0,
                                supplierName = supplier.ifBlank { "-" },
                                warehouseLocation = warehouse.ifBlank { "-" },
                                companyId = initial?.companyId ?: com.example.data.local.entity.DEFAULT_COMPANY_ID
                            )
                        )
                    }
                }
            ) { Text(strings.save) }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

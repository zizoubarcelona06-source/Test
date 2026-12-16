package com.example.ui.screens.resources

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.security.RolePermissions
import com.example.core.util.Formatters
import com.example.data.local.entity.BtpConstants
import com.example.data.local.entity.VehicleEntity
import com.example.data.local.entity.VehicleTripLogEntity
import com.example.ui.components.BtpDropdownField
import com.example.ui.components.BtpInputField
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusChip
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.NavyPrimary

@Composable
fun TransportFleetTabSection(
    vehicles: List<VehicleEntity>,
    trips: List<VehicleTripLogEntity>,
    projectNames: List<String>,
    currency: String,
    permissions: RolePermissions,
    onSaveVehicle: (VehicleEntity) -> Unit,
    onRecordTrip: (VehicleTripLogEntity) -> Unit
) {
    var showAddVehicle by remember { mutableStateOf(false) }
    var editingVehicle by remember { mutableStateOf<VehicleEntity?>(null) }
    var tripVehicle by remember { mutableStateOf<VehicleEntity?>(null) }

    val totalTransportCost = vehicles.sumOf { it.fuelCostTotal + it.maintenanceCostTotal + it.repairCostTotal + it.sparePartsCostTotal }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = NavyPrimary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("أسطول النقل والمركبات (${vehicles.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("إجمالي تكاليف الوقود والصيانة: ${Formatters.formatMoney(totalTransportCost, currency)}", style = MaterialTheme.typography.labelSmall, color = AmberSecondary)
                }
                if (permissions.canManageTransport || permissions.canAddEquipment) {
                    Button(onClick = { editingVehicle = null; showAddVehicle = true }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("إضافة مركبة")
                    }
                }
            }
        }

        if (vehicles.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.DirectionsCar,
                title = "لا توجد مركبات مسجلة",
                subtitle = "سجل شاحنات نقل المواد، حافلات العمال، والسيارات الإدارية",
                actionLabel = if (permissions.canManageTransport) "إضافة مركبة" else null,
                onAction = if (permissions.canManageTransport) { { showAddVehicle = true } } else null
            )
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 84.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(vehicles, key = { it.id }) { v ->
                    val vTrips = trips.filter { it.vehicleId == v.id }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${v.name} (${v.plateNumber})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                                    Text("${v.vehicleType} • السائق: ${v.driverName.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusChip(label = v.status)
                            }
                            Text("المشروع: ${v.assignedProjectName.ifBlank { "-" }} • العداد: ${v.odometerKm.toInt()} كم", style = MaterialTheme.typography.labelSmall)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("الوقود: ${Formatters.formatMoney(v.fuelCostTotal, currency)}", style = MaterialTheme.typography.labelSmall)
                                Text("التأمين: ${Formatters.formatMoney(v.insuranceCost, currency)} (${v.insuranceExpiry})", style = MaterialTheme.typography.labelSmall)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("الصيانة وقطع الغيار: ${Formatters.formatMoney(v.maintenanceCostTotal + v.repairCostTotal + v.sparePartsCostTotal, currency)}", style = MaterialTheme.typography.labelSmall)
                                Text("الرحلات: ${vTrips.size}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }

                            if (permissions.canManageTransport || permissions.canAddEquipment) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { tripVehicle = v },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Route, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("تسجيل رحلة نقل", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = { editingVehicle = v; showAddVehicle = true },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("تعديل المركبة", maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddVehicle) {
        val init = editingVehicle
        var name by remember { mutableStateOf(init?.name ?: "") }
        var plate by remember { mutableStateOf(init?.plateNumber ?: "") }
        var type by remember { mutableStateOf(init?.vehicleType ?: BtpConstants.vehicleTypes.first()) }
        var driver by remember { mutableStateOf(init?.driverName ?: "") }
        var proj by remember { mutableStateOf(init?.assignedProjectName ?: projectNames.firstOrNull().orEmpty()) }
        var purchase by remember { mutableStateOf(init?.purchaseCost?.toLong()?.toString() ?: "0") }
        var insurance by remember { mutableStateOf(init?.insuranceCost?.toLong()?.toString() ?: "0") }
        var insExp by remember { mutableStateOf(init?.insuranceExpiry ?: "2027-06-30") }
        var odo by remember { mutableStateOf(init?.odometerKm?.toLong()?.toString() ?: "0") }

        AlertDialog(
            onDismissRequest = { showAddVehicle = false },
            title = { Text(if (init == null) "إضافة مركبة نقل" else "تعديل بيانات المركبة") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BtpInputField(name, { name = it }, "اسم المركبة / الموديل")
                    BtpInputField(plate, { plate = it }, "رقم الترقيم / اللوحة")
                    BtpDropdownField("نوع المركبة", type, BtpConstants.vehicleTypes, onOptionSelected = { type = it })
                    BtpInputField(driver, { driver = it }, "اسم السائق")
                    if (projectNames.isNotEmpty()) {
                        BtpDropdownField("المشروع المستفيد", proj, projectNames, onOptionSelected = { proj = it })
                    }
                    BtpInputField(purchase, { purchase = it }, "تكلفة الشراء ($currency)", keyboardType = KeyboardType.Decimal)
                    BtpInputField(insurance, { insurance = it }, "تكلفة التأمين ($currency)", keyboardType = KeyboardType.Decimal)
                    BtpInputField(insExp, { insExp = it }, "انتهاء التأمين")
                    BtpInputField(odo, { odo = it }, "عداد الكيلومترات", keyboardType = KeyboardType.Number)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onSaveVehicle(
                            VehicleEntity(
                                id = init?.id ?: 0L,
                                name = name.trim(),
                                plateNumber = plate.ifBlank { "-" },
                                vehicleType = type,
                                driverName = driver.trim(),
                                assignedProjectName = proj.trim(),
                                purchaseCost = purchase.toDoubleOrNull() ?: 0.0,
                                insuranceCost = insurance.toDoubleOrNull() ?: 0.0,
                                insuranceExpiry = insExp.trim(),
                                odometerKm = odo.toDoubleOrNull() ?: 0.0,
                                fuelCostTotal = init?.fuelCostTotal ?: 0.0,
                                maintenanceCostTotal = init?.maintenanceCostTotal ?: 0.0,
                                repairCostTotal = init?.repairCostTotal ?: 0.0,
                                sparePartsCostTotal = init?.sparePartsCostTotal ?: 0.0,
                                currency = currency,
                                companyId = init?.companyId ?: com.example.data.local.entity.DEFAULT_COMPANY_ID
                            )
                        )
                        showAddVehicle = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { OutlinedButton(onClick = { showAddVehicle = false }) { Text("إلغاء") } }
        )
    }

    tripVehicle?.let { v ->
        var origin by remember { mutableStateOf("المخزن المركزي") }
        var dest by remember { mutableStateOf(v.assignedProjectName) }
        var km by remember { mutableStateOf("45") }
        var fuel by remember { mutableStateOf("2500") }
        var exp by remember { mutableStateOf("0") }
        var proj by remember { mutableStateOf(v.assignedProjectName) }

        AlertDialog(
            onDismissRequest = { tripVehicle = null },
            title = { Text("تسجيل رحلة نقل - ${v.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BtpInputField(origin, { origin = it }, "نقطة الانطلاق")
                    BtpInputField(dest, { dest = it }, "الوجهة")
                    if (projectNames.isNotEmpty()) {
                        BtpDropdownField("المشروع المستفيد", proj, projectNames, onOptionSelected = { proj = it })
                    }
                    BtpInputField(km, { km = it }, "المسافة المقطوعة (كم)", keyboardType = KeyboardType.Decimal)
                    BtpInputField(fuel, { fuel = it }, "تكلفة الوقود ($currency)", keyboardType = KeyboardType.Decimal)
                    BtpInputField(exp, { exp = it }, "مصاريف إضافية للرحلة ($currency)", keyboardType = KeyboardType.Decimal)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onRecordTrip(
                        VehicleTripLogEntity(
                            vehicleId = v.id,
                            vehicleName = v.name,
                            date = Formatters.todayDate(),
                            origin = origin.trim(),
                            destination = dest.trim(),
                            projectName = proj.trim(),
                            driverName = v.driverName,
                            distanceKm = km.toDoubleOrNull() ?: 0.0,
                            fuelCost = fuel.toDoubleOrNull() ?: 0.0,
                            tripExpense = exp.toDoubleOrNull() ?: 0.0,
                            currency = currency
                        )
                    )
                    tripVehicle = null
                }) { Text("تسجيل وترحيل للمالية") }
            },
            dismissButton = { OutlinedButton(onClick = { tripVehicle = null }) { Text("إلغاء") } }
        )
    }
}

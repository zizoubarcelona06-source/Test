package com.example.ui.screens.resources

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
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.util.Formatters
import com.example.data.local.entity.BtpConstants
import com.example.data.local.entity.MaterialEntity
import com.example.data.local.entity.PurchaseOrderEntity
import com.example.data.local.entity.StockMovementEntity
import com.example.ui.components.BtpDropdownField
import com.example.ui.components.BtpInputField
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess

@Composable
fun StockControlActionBanner(
    materials: List<MaterialEntity>,
    currency: String,
    canModify: Boolean,
    onOpenMovementDialog: () -> Unit,
    onOpenPurchaseOrderDialog: () -> Unit
) {
    val totalInventoryValue = remember(materials) {
        materials.sumOf { it.quantityInStock * it.unitPrice }
    }
    val lowStockCount = remember(materials) { materials.count { it.isLowStock } }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, AmberSecondary.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "قيمة المخزون الحالية",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = Formatters.formatMoney(totalInventoryValue, currency),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = NavyPrimary
                    )
                }
                Surface(
                    color = if (lowStockCount > 0) StatusDanger.copy(alpha = 0.14f) else StatusSuccess.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (lowStockCount > 0) "$lowStockCount مواد ناقصة" else "المخزون مستقر",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (lowStockCount > 0) StatusDanger else StatusSuccess,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            if (canModify && materials.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenMovementDialog,
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_stock_movement_btn")
                    ) {
                        Icon(Icons.Default.SwapVert, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("حركة مخزون (+/-)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onOpenPurchaseOrderDialog,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_purchase_order_btn")
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = AmberSecondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("طلب شراء وتوريد", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
fun StockMovementsAndPurchasesCard(
    stockMovements: List<StockMovementEntity>,
    purchaseOrders: List<PurchaseOrderEntity>,
    currency: String
) {
    if (stockMovements.isEmpty() && purchaseOrders.isEmpty()) return

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (stockMovements.isNotEmpty()) {
                Text(
                    text = "سجل حركات المخزون الأخيرة (${stockMovements.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                stockMovements.take(6).forEach { mv ->
                    val typeLabel = when (mv.movementType) {
                        "PURCHASE_IN" -> "دخول/شراء (+)"
                        "PROJECT_ISSUE" -> "صرف لمشروع (-)"
                        "RETURN" -> "إرجاع للمخزن (+)"
                        "DAMAGE_LOSS" -> "تلف/فقدان (-)"
                        else -> mv.movementType
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${mv.materialName} • $typeLabel",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${mv.date}${if (mv.projectName.isNotBlank()) " • ${mv.projectName}" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${mv.quantity} ${mv.unit}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (mv.movementType == "PROJECT_ISSUE" || mv.movementType == "DAMAGE_LOSS") StatusDanger else StatusSuccess
                        )
                    }
                }
            }

            if (purchaseOrders.isNotEmpty()) {
                if (stockMovements.isNotEmpty()) HorizontalDivider()
                Text(
                    text = "أوامر الشراء والتوريد (${purchaseOrders.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                purchaseOrders.take(5).forEach { po ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${po.orderNumber} • ${po.materialName} (${po.quantity} ${po.unit})",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${po.supplierName} • ${po.orderDate} • ${po.status}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = Formatters.formatMoney(po.totalAmount, currency),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StockMovementDialog(
    materials: List<MaterialEntity>,
    projectNames: List<String>,
    recordedBy: String,
    onSubmit: (
        materialId: Long,
        movementType: String,
        quantity: Double,
        projectName: String,
        supplierName: String,
        warehouseName: String,
        recordedBy: String,
        notes: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    if (materials.isEmpty()) return
    var selectedMaterial by remember { mutableStateOf(materials.first()) }
    val movementTypes = listOf(
        "PROJECT_ISSUE" to "صرف لمشروع (-)",
        "PURCHASE_IN" to "دخول / توريد (+)",
        "RETURN" to "إرجاع للمخزن (+)",
        "DAMAGE_LOSS" to "تلف / عجز (-)"
    )
    var movementType by remember { mutableStateOf("PROJECT_ISSUE") }
    var quantityText by remember { mutableStateOf("10") }
    var projectName by remember { mutableStateOf(projectNames.firstOrNull().orEmpty()) }
    var supplierName by remember { mutableStateOf(selectedMaterial.supplierName) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تسجيل حركة مخزون", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BtpDropdownField(
                    label = "المادة",
                    selectedValue = selectedMaterial.id.toString(),
                    options = materials.map { it.id.toString() },
                    optionLabel = { idStr ->
                        val m = materials.firstOrNull { it.id.toString() == idStr }
                        if (m != null) "${m.name} (${m.quantityInStock} ${m.unit})" else idStr
                    },
                    onOptionSelected = { idStr ->
                        materials.firstOrNull { it.id.toString() == idStr }?.let {
                            selectedMaterial = it
                            supplierName = it.supplierName
                        }
                    }
                )
                BtpDropdownField(
                    label = "نوع الحركة",
                    selectedValue = movementType,
                    options = movementTypes.map { it.first },
                    optionLabel = { code -> movementTypes.firstOrNull { it.first == code }?.second ?: code },
                    onOptionSelected = { movementType = it }
                )
                BtpInputField(
                    value = quantityText,
                    onValueChange = { quantityText = it },
                    label = "الكمية (${selectedMaterial.unit})",
                    keyboardType = KeyboardType.Decimal
                )
                if (projectNames.isNotEmpty()) {
                    BtpDropdownField(
                        label = "المشروع",
                        selectedValue = projectName,
                        options = listOf("") + projectNames,
                        optionLabel = { it.ifBlank { "بدون مشروع محدد" } },
                        onOptionSelected = { projectName = it }
                    )
                }
                if (movementType == "PURCHASE_IN") {
                    BtpInputField(value = supplierName, onValueChange = { supplierName = it }, label = "المورد")
                }
                BtpInputField(value = notes, onValueChange = { notes = it }, label = "ملاحظات", singleLine = false)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = quantityText.toDoubleOrNull() ?: 0.0
                    if (qty > 0.0) {
                        onSubmit(
                            selectedMaterial.id,
                            movementType,
                            qty,
                            projectName,
                            supplierName,
                            selectedMaterial.warehouseLocation,
                            recordedBy,
                            notes
                        )
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmberSecondary, contentColor = Color.White),
                modifier = Modifier.testTag("confirm_stock_movement_btn")
            ) { Text("تسجيل") }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
fun PurchaseOrderDialog(
    materials: List<MaterialEntity>,
    projectNames: List<String>,
    currency: String,
    onSave: (PurchaseOrderEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedMaterial by remember { mutableStateOf(materials.firstOrNull()) }
    var materialName by remember { mutableStateOf(selectedMaterial?.name ?: "") }
    var unit by remember { mutableStateOf(selectedMaterial?.unit ?: BtpConstants.materialUnits.first()) }
    var quantityText by remember { mutableStateOf("20") }
    var unitPriceText by remember { mutableStateOf(selectedMaterial?.unitPrice?.toLong()?.toString() ?: "500") }
    var supplierName by remember { mutableStateOf(selectedMaterial?.supplierName ?: "") }
    var projectName by remember { mutableStateOf(projectNames.firstOrNull().orEmpty()) }
    var paymentMethod by remember { mutableStateOf(BtpConstants.paymentMethods.first()) }
    var paidAmountText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("طلب شراء وتوريد جديد", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (materials.isNotEmpty()) {
                    BtpDropdownField(
                        label = "مادة من المخزون (اختياري)",
                        selectedValue = selectedMaterial?.id?.toString() ?: "NEW",
                        options = listOf("NEW") + materials.map { it.id.toString() },
                        optionLabel = { idStr ->
                            if (idStr == "NEW") "مادة جديدة"
                            else materials.firstOrNull { it.id.toString() == idStr }?.name ?: idStr
                        },
                        onOptionSelected = { idStr ->
                            val found = materials.firstOrNull { it.id.toString() == idStr }
                            selectedMaterial = found
                            if (found != null) {
                                materialName = found.name
                                unit = found.unit
                                unitPriceText = found.unitPrice.toLong().toString()
                                supplierName = found.supplierName
                            }
                        }
                    )
                }
                BtpInputField(value = materialName, onValueChange = { materialName = it }, label = "اسم المادة / الصنف")
                BtpInputField(value = supplierName, onValueChange = { supplierName = it }, label = "المورد")
                BtpInputField(value = quantityText, onValueChange = { quantityText = it }, label = "الكمية ($unit)", keyboardType = KeyboardType.Decimal)
                BtpInputField(value = unitPriceText, onValueChange = { unitPriceText = it }, label = "سعر الوحدة ($currency)", keyboardType = KeyboardType.Decimal)
                BtpDropdownField(
                    label = "طريقة الدفع",
                    selectedValue = paymentMethod,
                    options = BtpConstants.paymentMethods,
                    onOptionSelected = { paymentMethod = it }
                )
                BtpInputField(value = paidAmountText, onValueChange = { paidAmountText = it }, label = "المبلغ المدفوع (اتركه فارغاً للدفع الكامل)", keyboardType = KeyboardType.Decimal)
                if (projectNames.isNotEmpty()) {
                    BtpDropdownField(
                        label = "المشروع",
                        selectedValue = projectName,
                        options = listOf("") + projectNames,
                        optionLabel = { it.ifBlank { "المخزن المركزي" } },
                        onOptionSelected = { projectName = it }
                    )
                }
                BtpInputField(value = notes, onValueChange = { notes = it }, label = "ملاحظات", singleLine = false)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = quantityText.toDoubleOrNull() ?: 0.0
                    val price = unitPriceText.toDoubleOrNull() ?: 0.0
                    val total = qty * price
                    val paid = paidAmountText.toDoubleOrNull() ?: total
                    if (materialName.isNotBlank() && qty > 0.0) {
                        onSave(
                            PurchaseOrderEntity(
                                orderNumber = "PO-${System.currentTimeMillis() % 100000}",
                                supplierName = supplierName.ifBlank { "مورد عام" },
                                projectName = projectName,
                                materialId = selectedMaterial?.id,
                                materialName = materialName.trim(),
                                quantity = qty,
                                unit = unit,
                                unitPrice = price,
                                totalAmount = total,
                                paidAmount = paid,
                                currency = currency,
                                paymentMethod = paymentMethod,
                                orderDate = Formatters.todayDate(),
                                status = if (paid >= total) "مكتمل" else "مستلم جزئياً",
                                notes = notes
                            )
                        )
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmberSecondary, contentColor = Color.White),
                modifier = Modifier.testTag("confirm_purchase_order_btn")
            ) { Text("اعتماد الطلب") }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

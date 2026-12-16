package com.example.ui.screens.resources

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.outlined.Payments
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.security.RolePermissions
import com.example.core.util.BtpDocumentExporter
import com.example.core.util.BtpPrintableDocument
import com.example.core.util.CurrencyAndWordsHelper
import com.example.core.util.Formatters
import com.example.data.local.entity.BtpConstants
import com.example.data.local.entity.PayrollBatchEntity
import com.example.data.local.entity.PayrollPaymentEntity
import com.example.data.local.entity.PayrollWorkerItemEntity
import com.example.ui.components.BtpDropdownField
import com.example.ui.components.BtpInputField
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusChip
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess

@Composable
fun PayrollDuesTabSection(
    batches: List<PayrollBatchEntity>,
    items: List<PayrollWorkerItemEntity>,
    payments: List<PayrollPaymentEntity>,
    projectNames: List<String>,
    currency: String,
    companyName: String,
    currentUserFullName: String,
    permissions: RolePermissions,
    onGenerateBatch: (period: String, project: String, dueDate: String, approvedBy: String, currency: String, notes: String) -> Unit,
    onRecordPayment: (batch: PayrollBatchEntity, amount: Double, method: String, ref: String, paidBy: String, notes: String) -> Unit,
    onUpdateStatus: (PayrollBatchEntity, String) -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    var showCreateBatchDialog by remember { mutableStateOf(false) }
    var payingBatch by remember { mutableStateOf<PayrollBatchEntity?>(null) }
    var inspectingBatch by remember { mutableStateOf<PayrollBatchEntity?>(null) }
    var statusFilter by remember { mutableStateOf("الكل") }

    val totalDueAll = batches.filter { it.status != "ملغى" }.sumOf { it.netPayable }
    val totalPaidAll = batches.filter { it.status != "ملغى" }.sumOf { it.paidAmount }
    val totalRemainingAll = (totalDueAll - totalPaidAll).coerceAtLeast(0.0)

    val filtered = remember(batches, statusFilter) {
        if (statusFilter == "الكل") batches else batches.filter { it.status == statusFilter }
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Summary Strip
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = NavyPrimary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("إجمالي مستحقات الأجور", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.8f))
                        Text(Formatters.formatMoney(totalDueAll, currency), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("المدفوع: ${Formatters.formatMoney(totalPaidAll, currency)}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF86EFAC))
                        Text("المتبقي: ${Formatters.formatMoney(totalRemainingAll, currency)}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = AmberSecondary)
                    }
                }
                if (permissions.canManagePayroll || permissions.canApproveFinance) {
                    Button(
                        onClick = { showCreateBatchDialog = true },
                        modifier = Modifier.fillMaxWidth().testTag("payroll_generate_batch_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إنشاء كشف مستحقات وأجور تلقائي")
                    }
                }
            }
        }

        // Status filter row
        BtpDropdownField(
            label = "تصفية حسب حالة الدفع",
            selectedValue = statusFilter,
            options = listOf("الكل") + BtpConstants.payrollStatuses,
            onOptionSelected = { statusFilter = it }
        )

        if (filtered.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.Payments,
                title = "لا توجد كشوف مستحقات",
                subtitle = "أنشئ كشف مستحقات العمال لحساب الأجور والخصومات والدفعات تلقائياً",
                actionLabel = if (permissions.canManagePayroll) "إنشاء كشف أجور" else null,
                onAction = if (permissions.canManagePayroll) { { showCreateBatchDialog = true } } else null
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { batch ->
                    val batchItems = items.filter { it.batchId == batch.id }
                    val batchPayments = payments.filter { it.batchId == batch.id }
                    val ratio = if (batch.netPayable > 0) (batch.paidAmount / batch.netPayable).toFloat().coerceIn(0f, 1f) else 0f

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${batch.operationNumber} • ${batch.periodLabel}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                                    Text("${batch.projectName} • ${batch.workersCount} عمال", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusChip(label = batch.status)
                            }

                            LinearProgressIndicator(progress = { ratio }, modifier = Modifier.fillMaxWidth().height(6.dp), color = StatusSuccess)

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("إجمالي الأجور: ${Formatters.formatMoney(batch.totalGrossWages, batch.currency)}", style = MaterialTheme.typography.labelMedium)
                                Text("التسبيقات/الخصم: -${Formatters.formatMoney(batch.totalAdvancesDeducted + batch.totalDeductions, batch.currency)}", style = MaterialTheme.typography.labelMedium, color = StatusDanger)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("الصافي: ${Formatters.formatMoney(batch.netPayable, batch.currency)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = NavyPrimary)
                                Text("المتبقي: ${Formatters.formatMoney(batch.remainingAmount, batch.currency)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = AmberSecondary)
                            }
                            Text("المصادق: ${batch.approvedBy.ifBlank { "بانتظار المصادقة" }} • الاستحقاق: ${batch.dueDate}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (batch.remainingAmount > 0.0 && batch.status != "ملغى" && (permissions.canManagePayroll || permissions.canApproveFinance)) {
                                    Button(
                                        onClick = { payingBatch = batch },
                                        modifier = Modifier.weight(1f).testTag("payroll_pay_btn_${batch.id}")
                                    ) {
                                        Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("تسجيل دفعة", maxLines = 1)
                                    }
                                }
                                OutlinedButton(
                                    onClick = { inspectingBatch = batch },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("التفاصيل (${batchItems.size})", maxLines = 1)
                                }
                            }

                            if (permissions.canExportDocuments) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            val doc = buildPayrollDoc(batch, batchItems, companyName)
                                            BtpDocumentExporter.generatePdf(context, doc).onSuccess { file ->
                                                BtpDocumentExporter.openOrShareFile(context, file, "application/pdf", "كشف مستحقات ${batch.operationNumber}")
                                                onFeedback("تم تصدير كشف المستحقات PDF")
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = StatusDanger, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("PDF", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            BtpDocumentExporter.generateCsvExcel(
                                                context = context,
                                                fileNamePrefix = "Payroll_${batch.operationNumber}",
                                                headers = listOf("العامل", "الوظيفة", "النظام", "الأجر الإجمالي", "التسبيقات", "الخصومات", "الصافي", "المدفوع", "الحالة"),
                                                rows = batchItems.map {
                                                    listOf(
                                                        it.employeeName, it.role, it.wageType,
                                                        it.grossWage.toString(), it.advancesDeducted.toString(),
                                                        it.deductionsAmount.toString(), it.netDue.toString(),
                                                        it.paidAmount.toString(), it.status
                                                    )
                                                }
                                            ).onSuccess { file ->
                                                BtpDocumentExporter.openOrShareFile(context, file, "text/csv", "تصدير Excel ${batch.operationNumber}")
                                                onFeedback("تم تصدير ملف Excel (CSV)")
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.TableChart, contentDescription = null, tint = StatusSuccess, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Excel", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val doc = buildPayrollDoc(batch, batchItems, companyName)
                                            BtpDocumentExporter.generatePdf(context, doc).onSuccess { file ->
                                                BtpDocumentExporter.printPdfFile(context, file, batch.operationNumber)
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("طباعة", maxLines = 1)
                                    }
                                }
                            }
                            if (batchPayments.isNotEmpty()) {
                                Text(
                                    text = "عدد الدفعات المسجلة: ${batchPayments.size} (آخرها: ${batchPayments.first().paymentMethod} - ${Formatters.formatMoney(batchPayments.first().amount, batch.currency)})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusSuccess
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateBatchDialog) {
        var period by remember { mutableStateOf(Formatters.todayDate().take(7)) }
        var proj by remember { mutableStateOf("الكل") }
        var dueDate by remember { mutableStateOf(Formatters.todayDate()) }
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateBatchDialog = false },
            title = { Text("توليد كشف مستحقات العمال") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BtpInputField(period, { period = it }, "الفترة المعنية (مثلاً 2026-12)")
                    BtpDropdownField("المشروع", proj, listOf("الكل") + projectNames, onOptionSelected = { proj = it })
                    BtpInputField(dueDate, { dueDate = it }, "تاريخ الاستحقاق")
                    BtpInputField(notes, { notes = it }, "ملاحظات الكشف", singleLine = false)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onGenerateBatch(period, proj, dueDate, currentUserFullName, currency, notes)
                    showCreateBatchDialog = false
                }) { Text("إنشاء الكشف") }
            },
            dismissButton = { OutlinedButton(onClick = { showCreateBatchDialog = false }) { Text("إلغاء") } }
        )
    }

    payingBatch?.let { batch ->
        var amountText by remember { mutableStateOf(batch.remainingAmount.toLong().toString()) }
        var method by remember { mutableStateOf(BtpConstants.paymentMethods.first()) }
        var ref by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { payingBatch = null },
            title = { Text("تسديد مستحقات ${batch.operationNumber}") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("المبلغ المتبقي: ${Formatters.formatMoney(batch.remainingAmount, batch.currency)}", fontWeight = FontWeight.Bold, color = AmberSecondary)
                    BtpInputField(amountText, { amountText = it }, "مبلغ الدفعة (${batch.currency})", keyboardType = KeyboardType.Decimal)
                    BtpDropdownField("طريقة الدفع", method, BtpConstants.paymentMethods, onOptionSelected = { method = it })
                    BtpInputField(ref, { ref = it }, "رقم الصك / الحوالة / المرجع")
                    BtpInputField(notes, { notes = it }, "ملاحظات", singleLine = false)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    if (amt > 0.0) {
                        onRecordPayment(batch, amt, method, ref, currentUserFullName, notes)
                        payingBatch = null
                    }
                }) { Text("تأكيد الدفع والترحيل للمالية") }
            },
            dismissButton = { OutlinedButton(onClick = { payingBatch = null }) { Text("إلغاء") } }
        )
    }

    inspectingBatch?.let { batch ->
        val batchItems = items.filter { it.batchId == batch.id }
        val batchPayments = payments.filter { it.batchId == batch.id }
        AlertDialog(
            onDismissRequest = { inspectingBatch = null },
            title = { Text("تفاصيل ${batch.operationNumber} (${batch.periodLabel})") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("كشف العمال المستفيدين (${batchItems.size})", fontWeight = FontWeight.Bold)
                    batchItems.forEach { item ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${item.employeeName} (${item.workedDays}ي)", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Text(Formatters.formatMoney(item.netDue, batch.currency), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                    HorizontalDivider()
                    Text("الدفعات المسجلة (${batchPayments.size})", fontWeight = FontWeight.Bold)
                    if (batchPayments.isEmpty()) {
                        Text("لم تُسجل دفعات بعد", style = MaterialTheme.typography.bodySmall)
                    } else {
                        batchPayments.forEach { p ->
                            Text("${p.paymentDate} • ${p.paymentMethod} • ${Formatters.formatMoney(p.amount, p.currency)} (${p.paidBy})", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (permissions.canApproveFinance && batch.status != "مدفوع بالكامل") {
                        HorizontalDivider()
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TextButton(onClick = { onUpdateStatus(batch, "متأخر"); inspectingBatch = null }) { Text("وضع متأخر") }
                            TextButton(onClick = { onUpdateStatus(batch, "ملغى"); inspectingBatch = null }) { Text("إلغاء الكشف", color = StatusDanger) }
                        }
                    }
                }
            },
            confirmButton = { Button(onClick = { inspectingBatch = null }) { Text("إغلاق") } }
        )
    }
}

private fun buildPayrollDoc(
    batch: PayrollBatchEntity,
    items: List<PayrollWorkerItemEntity>,
    companyName: String
): BtpPrintableDocument = BtpPrintableDocument(
    fileNamePrefix = "Payroll_${batch.operationNumber}",
    companyName = companyName,
    documentTitle = "كشف مستحقات وأجور العمال",
    documentNumber = batch.operationNumber,
    issueDate = Formatters.todayDate(),
    currency = batch.currency,
    metadataPairs = listOf(
        "الفترة" to batch.periodLabel,
        "المشروع" to batch.projectName,
        "عدد العمال" to "${batch.workersCount}",
        "الحالة" to batch.status,
        "تاريخ الاستحقاق" to batch.dueDate,
        "المسؤول المصادق" to batch.approvedBy.ifBlank { "-" },
        "المدفوع" to Formatters.formatMoney(batch.paidAmount, batch.currency),
        "المتبقي" to Formatters.formatMoney(batch.remainingAmount, batch.currency)
    ),
    tableHeaders = listOf("العامل", "الوظيفة", "الأجر", "الخصم/السلف", "الصافي"),
    tableRows = items.map {
        listOf(
            it.employeeName,
            it.role,
            Formatters.formatMoney(it.grossWage, batch.currency),
            Formatters.formatMoney(it.advancesDeducted + it.deductionsAmount, batch.currency),
            Formatters.formatMoney(it.netDue, batch.currency)
        )
    },
    totalAmount = batch.netPayable,
    footerNotes = batch.notes
)

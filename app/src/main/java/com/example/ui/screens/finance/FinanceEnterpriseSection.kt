package com.example.ui.screens.finance

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import com.example.data.local.entity.CurrencyRateEntity
import com.example.data.local.entity.FinancialAuditLogEntity
import com.example.data.local.entity.FinancialLedgerEntity
import com.example.data.local.entity.InvoiceEntity
import com.example.ui.components.BtpDropdownField
import com.example.ui.components.BtpInputField
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusChip
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartLedgerTabSection(
    ledger: List<FinancialLedgerEntity>,
    auditLogs: List<FinancialAuditLogEntity>,
    projectNames: List<String>,
    currency: String,
    companyName: String,
    currentUserFullName: String,
    permissions: RolePermissions,
    onPostManualEntry: (
        opType: String, category: String, title: String, amount: Double, currency: String,
        projectName: String, dept: String, beneficiary: String, recordedBy: String,
        method: String, status: String, docRef: String, approveNow: Boolean, notes: String
    ) -> Unit,
    onApproveEntry: (FinancialLedgerEntity) -> Unit,
    onEditWithAudit: (entry: FinancialLedgerEntity, title: String, amount: Double, status: String, reason: String) -> Unit,
    onAttemptDelete: (FinancialLedgerEntity) -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    var categoryFilter by remember { mutableStateOf("الكل") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<FinancialLedgerEntity?>(null) }
    var showAuditDialog by remember { mutableStateOf(false) }

    val filtered = remember(ledger, categoryFilter) {
        if (categoryFilter == "الكل") ledger else ledger.filter { it.category == categoryFilter }
    }

    val totalInflow = ledger.filter { it.operationType == "INCOME" || it.category == "الإيرادات" || it.category == "مستحقات الزبائن" }.sumOf { it.baseAmount }
    val totalOutflow = ledger.filter { it.operationType != "INCOME" && it.category != "الإيرادات" && it.category != "مستحقات الزبائن" }.sumOf { it.baseAmount }
    val netBalance = totalInflow - totalOutflow

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = NavyPrimary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("السجل المالي الذكي الموحد (${ledger.size} عملية)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("الإيرادات: ${Formatters.formatMoney(totalInflow, currency)}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF4ADE80))
                    Text("المخرجات: ${Formatters.formatMoney(totalOutflow, currency)}", style = MaterialTheme.typography.labelSmall, color = AmberSecondary)
                }
                Text(
                    "الصافي: ${CurrencyAndWordsHelper.formatMoneyExplicit(netBalance, currency)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (permissions.canAddExpense || permissions.canApproveFinance) {
                        Button(onClick = { showCreateDialog = true }, modifier = Modifier.testTag("ledger_add_btn")) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("عملية مالية")
                        }
                    }
                    OutlinedButton(onClick = { showAuditDialog = true }) {
                        Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("سجل التعديلات (${auditLogs.size})", color = Color.White)
                    }
                    OutlinedButton(onClick = {
                        val doc = BtpPrintableDocument(
                            fileNamePrefix = "smart_ledger",
                            companyName = companyName,
                            documentTitle = "تقرير السجل المالي الذكي",
                            documentNumber = "LEDGER-${Formatters.todayDate()}",
                            issueDate = Formatters.todayDate(),
                            currency = currency,
                            metadataPairs = listOf("عدد العمليات" to "${filtered.size}", "الإيرادات" to Formatters.formatMoney(totalInflow, currency), "المصروفات" to Formatters.formatMoney(totalOutflow, currency)),
                            tableHeaders = listOf("الرقم", "التاريخ", "الفئة", "البيان", "المبلغ", "الحالة"),
                            tableRows = filtered.map {
                                listOf(it.operationNumber, it.date, it.category, it.title, Formatters.formatMoney(it.amount, it.currency), if (it.isApproved) "معتمد" else "مسودة")
                            },
                            totalAmount = netBalance
                        )
                        BtpDocumentExporter.generatePdf(context, doc).onSuccess {
                            BtpDocumentExporter.openOrShareFile(context, it, "application/pdf", "مشاركة السجل المالي PDF")
                        }.onFailure { onFeedback("خطأ PDF: ${it.message}") }
                    }) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PDF", color = Color.White)
                    }
                    OutlinedButton(onClick = {
                        BtpDocumentExporter.generateCsvExcel(
                            context = context,
                            fileNamePrefix = "smart_ledger_excel",
                            headers = listOf("رقم العملية", "النوع", "الفئة", "البيان", "المبلغ", "العملة", "المشروع", "القسم", "المستفيد", "المسؤول", "التاريخ", "طريقة الدفع", "الحالة", "معتمد"),
                            rows = filtered.map {
                                listOf(it.operationNumber, it.operationType, it.category, it.title, it.amount.toString(), it.currency, it.projectName, it.department, it.beneficiaryOrSupplier, it.recordedBy, it.date, it.paymentMethod, it.paymentStatus, if (it.isApproved) "نعم" else "لا")
                            }
                        ).onSuccess {
                            BtpDocumentExporter.openOrShareFile(context, it, "text/csv", "تصدير السجل إلى Excel")
                        }.onFailure { onFeedback("خطأ CSV: ${it.message}") }
                    }) {
                        Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Excel", color = Color.White)
                    }
                }
            }
        }

        // Category filters
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            (listOf("الكل") + BtpConstants.ledgerOperationTypes).forEach { cat ->
                FilterChip(
                    selected = categoryFilter == cat,
                    onClick = { categoryFilter = cat },
                    label = { Text(cat) }
                )
            }
        }

        if (filtered.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.AccountBalance,
                title = "لا توجد عمليات في هذا التصنيف",
                subtitle = "كل عملية مالية في الأجور أو المعدات أو النقل تُسجل هنا تلقائياً"
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { entry ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, if (entry.isApproved) StatusSuccess.copy(alpha = 0.45f) else AmberSecondary.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${entry.operationNumber} • ${entry.category}", style = MaterialTheme.typography.labelSmall, color = AmberSecondary, fontWeight = FontWeight.Bold)
                                    Text(entry.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${entry.projectName.ifBlank { "عام" }} • ${entry.beneficiaryOrSupplier.ifBlank { "-" }} • ${entry.date}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        CurrencyAndWordsHelper.formatMoneyExplicit(entry.amount, entry.currency),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (entry.operationType == "INCOME") StatusSuccess else NavyPrimary
                                    )
                                    StatusChip(label = if (entry.isApproved) "مصادق" else entry.paymentStatus)
                                }
                            }
                            Text(
                                "بالحروف: ${CurrencyAndWordsHelper.amountToArabicWords(entry.amount, entry.currency)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "الدفع: ${entry.paymentMethod} • المسؤول: ${entry.recordedBy.ifBlank { "-" }} • وثيقة: ${entry.documentRef.ifBlank { "-" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (!entry.isApproved && permissions.canApproveFinance) {
                                    Button(onClick = { onApproveEntry(entry) }) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("اعتماد وقفل الحذف")
                                    }
                                }
                                if (permissions.canEditRecords || permissions.canApproveFinance) {
                                    OutlinedButton(onClick = { editingEntry = entry }) {
                                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("تعديل (بسبب موثق)")
                                    }
                                }
                                OutlinedButton(onClick = {
                                    val receiptDoc = BtpPrintableDocument(
                                        fileNamePrefix = "receipt_${entry.operationNumber}",
                                        companyName = companyName,
                                        documentTitle = "وصل / إثبات عملية مالية",
                                        documentNumber = entry.operationNumber,
                                        issueDate = entry.date,
                                        currency = entry.currency,
                                        metadataPairs = listOf(
                                            "الفئة" to entry.category,
                                            "المشروع" to entry.projectName.ifBlank { "عام" },
                                            "المستفيد/المورد" to entry.beneficiaryOrSupplier.ifBlank { "-" },
                                            "طريقة الدفع" to entry.paymentMethod,
                                            "المسجل" to entry.recordedBy.ifBlank { "-" },
                                            "المصادق" to entry.approvedBy.ifBlank { "بانتظار الاعتماد" }
                                        ),
                                        tableHeaders = listOf("البيان", "الحالة", "المبلغ"),
                                        tableRows = listOf(listOf(entry.title, entry.paymentStatus, Formatters.formatMoney(entry.amount, entry.currency))),
                                        totalAmount = entry.amount,
                                        footerNotes = entry.notes
                                    )
                                    BtpDocumentExporter.generatePdf(context, receiptDoc).onSuccess {
                                        BtpDocumentExporter.openOrShareFile(context, it, "application/pdf", "مشاركة الوصل المالي PDF")
                                    }
                                }) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("وصل PDF")
                                }
                                OutlinedButton(onClick = { onAttemptDelete(entry) }) {
                                    Icon(
                                        imageVector = if (entry.isApproved) Icons.Default.Lock else Icons.Default.DeleteOutline,
                                        contentDescription = null,
                                        tint = if (entry.isApproved) AmberSecondary else StatusDanger,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (entry.isApproved) "محمية" else "حذف", color = if (entry.isApproved) AmberSecondary else StatusDanger)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var category by remember { mutableStateOf(BtpConstants.ledgerOperationTypes.first()) }
        var title by remember { mutableStateOf("") }
        var amount by remember { mutableStateOf("") }
        var entryCurrency by remember { mutableStateOf(currency) }
        var project by remember { mutableStateOf(projectNames.firstOrNull().orEmpty()) }
        var dept by remember { mutableStateOf("الإدارة المالية") }
        var beneficiary by remember { mutableStateOf("") }
        var method by remember { mutableStateOf(BtpConstants.paymentMethods.first()) }
        var status by remember { mutableStateOf("مدفوع") }
        var docRef by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        var approveNow by remember { mutableStateOf(permissions.canApproveFinance) }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("تسجيل عملية في السجل المالي") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BtpDropdownField("نوع / فئة العملية", category, BtpConstants.ledgerOperationTypes, onOptionSelected = { category = it })
                    BtpInputField(title, { title = it }, "وصف العملية المالية")
                    BtpInputField(amount, { amount = it }, "المبلغ", keyboardType = KeyboardType.Decimal)
                    BtpDropdownField("العملة", entryCurrency, listOf("د.ج", "سنتيم", "€", "$", "ر.س", "د.إ", "د.م", "د.ت"), onOptionSelected = { entryCurrency = it })
                    val amtPreview = amount.toDoubleOrNull() ?: 0.0
                    if (amtPreview > 0) {
                        Text(
                            "تفقيط: ${CurrencyAndWordsHelper.amountToArabicWords(amtPreview, entryCurrency)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberSecondary
                        )
                    }
                    if (projectNames.isNotEmpty()) {
                        BtpDropdownField("المشروع", project, listOf("") + projectNames, onOptionSelected = { project = it }, optionLabel = { it.ifBlank { "الشركة / عام" } })
                    }
                    BtpInputField(dept, { dept = it }, "القسم")
                    BtpInputField(beneficiary, { beneficiary = it }, "المستفيد / المورد / الزبون")
                    BtpDropdownField("طريقة الدفع", method, BtpConstants.paymentMethods, onOptionSelected = { method = it })
                    BtpDropdownField("حالة الدفع", status, listOf("مدفوع", "مستحق", "مدفوع جزئياً", "متأخر"), onOptionSelected = { status = it })
                    BtpInputField(docRef, { docRef = it }, "رقم الوثيقة / الفاتورة المرتبطة")
                    BtpInputField(notes, { notes = it }, "ملاحظات", singleLine = false)
                    if (permissions.canApproveFinance) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = approveNow, onCheckedChange = { approveNow = it })
                            Text("اعتماد فوري (يمنع الحذف النهائي)")
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amt = amount.toDoubleOrNull() ?: 0.0
                    if (title.isNotBlank() && amt > 0.0) {
                        val opType = if (category == "الإيرادات" || category == "مستحقات الزبائن") "INCOME" else "EXPENSE"
                        onPostManualEntry(opType, category, title.trim(), amt, entryCurrency, project, dept, beneficiary, currentUserFullName, method, status, docRef, approveNow, notes)
                        showCreateDialog = false
                    }
                }) { Text("تسجيل") }
            },
            dismissButton = { OutlinedButton(onClick = { showCreateDialog = false }) { Text("إلغاء") } }
        )
    }

    editingEntry?.let { entry ->
        var newTitle by remember(entry.id) { mutableStateOf(entry.title) }
        var newAmount by remember(entry.id) { mutableStateOf(entry.amount.toString()) }
        var newStatus by remember(entry.id) { mutableStateOf(entry.paymentStatus) }
        var reason by remember(entry.id) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { editingEntry = null },
            title = { Text("تعديل العملية ${entry.operationNumber}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("التعديل يُسجل إلزامياً في سجل التعديلات الرقابي باسمك وتاريخ التعديل.", style = MaterialTheme.typography.labelSmall, color = AmberSecondary)
                    BtpInputField(newTitle, { newTitle = it }, "البيان")
                    BtpInputField(newAmount, { newAmount = it }, "المبلغ (${entry.currency})", keyboardType = KeyboardType.Decimal)
                    BtpDropdownField("حالة الدفع", newStatus, listOf("مدفوع", "مستحق", "مدفوع جزئياً", "متأخر", "ملغى"), onOptionSelected = { newStatus = it })
                    BtpInputField(reason, { reason = it }, "سبب التعديل (إلزامي)", singleLine = false)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amt = newAmount.toDoubleOrNull() ?: entry.amount
                    if (reason.isNotBlank()) {
                        onEditWithAudit(entry, newTitle, amt, newStatus, reason)
                        editingEntry = null
                    }
                }) { Text("تأكيد التعديل") }
            },
            dismissButton = { OutlinedButton(onClick = { editingEntry = null }) { Text("إلغاء") } }
        )
    }

    if (showAuditDialog) {
        val dateFmt = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US) }
        AlertDialog(
            onDismissRequest = { showAuditDialog = false },
            title = { Text("سجل التعديلات والرقابة المالية") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (auditLogs.isEmpty()) {
                        Text("لا توجد تعديلات مسجلة بعد.")
                    } else {
                        auditLogs.take(40).forEach { log ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("${log.operationNumber} • ${log.actionType}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AmberSecondary)
                                    Text("بواسطة: ${log.modifiedBy} • ${dateFmt.format(Date(log.modifiedAt))}", style = MaterialTheme.typography.labelSmall)
                                    Text("السبب: ${log.reason}", style = MaterialTheme.typography.bodySmall)
                                    if (log.previousSummary.isNotBlank()) {
                                        Text("قبل: ${log.previousSummary} -> بعد: ${log.newSummary}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showAuditDialog = false }) { Text("إغلاق") } }
        )
    }
}

@Composable
fun CurrenciesExchangeTabSection(
    rates: List<CurrencyRateEntity>,
    baseCurrency: String,
    permissions: RolePermissions,
    onSaveRate: (CurrencyRateEntity) -> Unit
) {
    val activeRates = rates.ifEmpty { CurrencyAndWordsHelper.defaultCurrencies }
    var inputAmount by remember { mutableStateOf("10000") }
    var fromCurr by remember { mutableStateOf("DZD") }
    var toCurr by remember { mutableStateOf("CTS") }
    var editingRate by remember { mutableStateOf<CurrencyRateEntity?>(null) }

    val amountNum = inputAmount.toDoubleOrNull() ?: 0.0
    val converted = CurrencyAndWordsHelper.convertAmount(amountNum, fromCurr, toCurr, activeRates)
    val dinarsInCentimes = CurrencyAndWordsHelper.dinarsToCentimes(
        if (fromCurr == "DZD") amountNum else CurrencyAndWordsHelper.convertAmount(amountNum, fromCurr, "DZD", activeRates)
    )

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Explicit Dinar <-> Centime + Multi-Currency Converter
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, AmberSecondary.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CurrencyExchange, contentDescription = null, tint = AmberSecondary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("محول العملات والتفريق الصارم بين الدينار والسنتيم", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                Text("العملة الأساسية للشركة: $baseCurrency  |  1 د.ج = 100 سنتيم", style = MaterialTheme.typography.labelSmall, color = AmberSecondary)
                BtpInputField(inputAmount, { inputAmount = it }, "المبلغ المراد تحويله", keyboardType = KeyboardType.Decimal)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BtpDropdownField("من", fromCurr, activeRates.map { it.code }, onOptionSelected = { fromCurr = it }, modifier = Modifier.weight(1f))
                    BtpDropdownField("إلى", toCurr, activeRates.map { it.code }, onOptionSelected = { toCurr = it }, modifier = Modifier.weight(1f))
                }
                Surface(color = NavyPrimary.copy(alpha = 0.08f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "النتيجة: ${CurrencyAndWordsHelper.formatMoneyExplicit(converted, toCurr)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "المكافئ بالسنتيم الجزائري: $dinarsInCentimes سنتيم",
                            style = MaterialTheme.typography.labelMedium,
                            color = StatusSuccess,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "بالحروف: ${CurrencyAndWordsHelper.amountToArabicWords(converted, toCurr)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(activeRates, key = { it.code }) { rate ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${rate.code} (${rate.symbol}) • ${rate.nameAr}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("1 ${rate.symbol} = ${rate.rateToDzd} د.ج  |  ${rate.source} (${rate.updatedAt})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (permissions.canApproveFinance && rate.code != "DZD" && rate.code != "CTS") {
                            OutlinedButton(onClick = { editingRate = rate }) {
                                Text("تعديل السعر")
                            }
                        }
                    }
                }
            }
        }
    }

    editingRate?.let { rate ->
        var newRate by remember(rate.code) { mutableStateOf(rate.rateToDzd.toString()) }
        var source by remember(rate.code) { mutableStateOf(rate.source) }
        AlertDialog(
            onDismissRequest = { editingRate = null },
            title = { Text("تحديث سعر صرف ${rate.code}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BtpInputField(newRate, { newRate = it }, "سعر الصرف مقابل 1 د.ج", keyboardType = KeyboardType.Decimal)
                    BtpInputField(source, { source = it }, "مصدر السعر")
                }
            },
            confirmButton = {
                Button(onClick = {
                    val v = newRate.toDoubleOrNull()
                    if (v != null && v > 0) {
                        onSaveRate(rate.copy(rateToDzd = v, source = source.trim(), updatedAt = Formatters.todayDate()))
                        editingRate = null
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { OutlinedButton(onClick = { editingRate = null }) { Text("إلغاء") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InvoiceDocumentExportRow(
    invoice: InvoiceEntity,
    companyName: String,
    currency: String,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val doc = BtpPrintableDocument(
        fileNamePrefix = "invoice_${invoice.invoiceNumber}",
        companyName = companyName,
        documentTitle = invoice.type,
        documentNumber = invoice.invoiceNumber,
        issueDate = invoice.issueDate,
        currency = invoice.currency.ifBlank { currency },
        metadataPairs = listOf(
            "الطرف المعني" to invoice.partyName,
            "المشروع" to invoice.projectName,
            "تاريخ الاستحقاق" to invoice.dueDate,
            "حالة الفاتورة" to invoice.status
        ),
        tableHeaders = listOf("رقم الفاتورة", "الإجمالي", "المدفوع", "المتبقي"),
        tableRows = listOf(
            listOf(
                invoice.invoiceNumber,
                Formatters.formatMoney(invoice.totalAmount, invoice.currency.ifBlank { currency }),
                Formatters.formatMoney(invoice.paidAmount, invoice.currency.ifBlank { currency }),
                Formatters.formatMoney(invoice.remainingAmount, invoice.currency.ifBlank { currency })
            )
        ),
        totalAmount = invoice.totalAmount,
        footerNotes = invoice.notes
    )

    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedButton(onClick = {
            BtpDocumentExporter.generatePdf(context, doc).onSuccess {
                BtpDocumentExporter.openOrShareFile(context, it, "application/pdf", "مشاركة الفاتورة PDF")
            }.onFailure { onFeedback("خطأ PDF: ${it.message}") }
        }) {
            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("PDF")
        }
        OutlinedButton(onClick = {
            BtpDocumentExporter.generatePdf(context, doc).onSuccess {
                BtpDocumentExporter.printPdfFile(context, it, "BTP_${invoice.invoiceNumber}")
            }.onFailure { onFeedback("خطأ طباعة: ${it.message}") }
        }) {
            Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("طباعة")
        }
        OutlinedButton(onClick = {
            BtpDocumentExporter.generateCsvExcel(
                context = context,
                fileNamePrefix = "invoice_${invoice.invoiceNumber}",
                headers = listOf("رقم الفاتورة", "النوع", "الطرف", "المشروع", "الإجمالي", "المدفوع", "المتبقي", "الحالة", "الإصدار", "الاستحقاق"),
                rows = listOf(
                    listOf(invoice.invoiceNumber, invoice.type, invoice.partyName, invoice.projectName, invoice.totalAmount.toString(), invoice.paidAmount.toString(), invoice.remainingAmount.toString(), invoice.status, invoice.issueDate, invoice.dueDate)
                )
            ).onSuccess {
                BtpDocumentExporter.openOrShareFile(context, it, "text/csv", "تصدير الفاتورة Excel")
            }.onFailure { onFeedback("خطأ Excel: ${it.message}") }
        }) {
            Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Excel")
        }
    }
}

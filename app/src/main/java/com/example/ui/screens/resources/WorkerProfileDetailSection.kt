package com.example.ui.screens.resources

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.core.util.EquipmentPhotoHelper
import com.example.core.util.Formatters
import com.example.data.local.entity.BtpConstants
import com.example.data.local.entity.EmployeeEntity
import com.example.data.local.entity.PayrollWorkerItemEntity
import com.example.data.local.entity.WorkerAttendanceLogEntity
import com.example.data.local.entity.WorkerTransactionEntity
import com.example.ui.components.BtpDropdownField
import com.example.ui.components.BtpInputField
import com.example.ui.components.StatusChip
import com.example.ui.screens.topbar.UriThumbnailImage
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusSuccess
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkerProfileDetailSection(
    employee: EmployeeEntity,
    currency: String,
    companyName: String,
    projectNames: List<String>,
    attendanceLogs: List<WorkerAttendanceLogEntity>,
    transactions: List<WorkerTransactionEntity>,
    payrollHistory: List<PayrollWorkerItemEntity>,
    permissions: RolePermissions,
    currentUserFullName: String,
    onUpdateEmployee: (EmployeeEntity) -> Unit,
    onRecordAttendance: (status: String, hours: Double, overtime: Double, notes: String) -> Unit,
    onRecordTransaction: (type: String, amount: Double, desc: String, newProj: String, newSite: String, rewardDelta: Int, rating: Double) -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showAttendanceDialog by remember { mutableStateOf(false) }
    var showTxDialogType by remember { mutableStateOf<String?>(null) }
    var showWageConfigDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                EquipmentPhotoHelper.savePhotoFromUri(context, uri, dirName = "workers")?.let { saved ->
                    onUpdateEmployee(employee.copy(photoUri = saved))
                    onFeedback("تم تحديث صورة العامل")
                }
            }
        }
    }

    // Worker Header & Photo Card
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = CircleShape,
                    color = NavyPrimary.copy(alpha = 0.12f),
                    border = BorderStroke(1.5.dp, AmberSecondary),
                    modifier = Modifier.size(68.dp)
                ) {
                    if (employee.photoUri.isNotBlank()) {
                        UriThumbnailImage(
                            uriString = employee.photoUri,
                            contentDescription = employee.fullName,
                            modifier = Modifier.size(68.dp).clip(CircleShape)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Badge,
                            contentDescription = employee.fullName,
                            tint = NavyPrimary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = employee.fullName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${employee.role}${if (employee.specialty.isNotBlank()) " • ${employee.specialty}" else ""}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusChip(label = employee.attendanceStatus)
                        Surface(
                            color = AmberSecondary.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = AmberSecondary, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "${employee.performanceRating}/5 • ${employee.rewardPoints} نقطة",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = AmberSecondary
                                )
                            }
                        }
                    }
                }
            }

            if (permissions.canManageHR || permissions.canAddEmployee) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("صورة العامل", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showWageConfigDialog = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.AttachMoney, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("إعداد الأجر والخبرة", maxLines = 1)
                    }
                }
            }
        }
    }

    // Compensation & Attendance Summary Card
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("البيانات المهنية والأجور والمستحقات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            ProfileRow("التخصص والخبرة", "${employee.specialty.ifBlank { employee.role }} (${employee.experienceYears} سنوات)")
            ProfileRow("المؤهلات", employee.qualifications.ifBlank { "شهادة تأهيل مهني" })
            ProfileRow("المشروع / الورشة", "${employee.assignedProjectName.ifBlank { "-" }} • ${employee.assignedSiteName}")
            ProfileRow("تاريخ بداية العمل", employee.hireDate)
            ProfileRow("نظام الأجر", "${employee.wageType} (${Formatters.formatMoney(employee.dailyWage, currency)}/يوم)")
            ProfileRow("الأيام والساعات", "${employee.workedDays} يوم • ${employee.workedHours.toInt()} ساعة | تأخر: ${employee.lateDays} | غياب: ${employee.absentDays}")
            ProfileRow("الراتب التقديري الإجمالي", CurrencyAndWordsHelper.formatMoneyExplicit(employee.estimatedMonthlyGross, currency))
            ProfileRow("التسبيقات والخصومات والديون", "-${Formatters.formatMoney(employee.advancesTotal + employee.deductionsTotal + employee.debtsBalance, currency)}")
            ProfileRow("المكافآت", "+${Formatters.formatMoney(employee.bonusesTotal, currency)}")
            HorizontalDivider()
            ProfileRow("صافي المستحق التقديري", CurrencyAndWordsHelper.formatMoneyExplicit(employee.estimatedNetPayable, currency), highlight = true)
            Text(
                text = CurrencyAndWordsHelper.amountToArabicWords(employee.estimatedNetPayable, currency),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            ProfileRow("نسبة الانضباط", "${employee.disciplineScore}%")
        }
    }

    // Quick HR Actions
    if (permissions.canManageHR || permissions.canAddEmployee) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { showAttendanceDialog = true },
                modifier = Modifier.testTag("worker_log_attendance_btn")
            ) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("تسجيل حضور/غياب")
            }
            OutlinedButton(onClick = { showTxDialogType = "ADVANCE" }) { Text("تسبيق / سلفة") }
            OutlinedButton(onClick = { showTxDialogType = "BONUS" }) { Text("مكافأة ونقاط") }
            OutlinedButton(onClick = { showTxDialogType = "DEDUCTION" }) { Text("خصم / دين") }
            OutlinedButton(onClick = { showTxDialogType = "TRANSFER" }) {
                Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("نقل بين المشاريع")
            }
            OutlinedButton(onClick = { showTxDialogType = "REVIEW" }) { Text("تقييم الأداء") }
        }
    }

    // PDF Payslip Export & Print
    if (permissions.canExportDocuments || permissions.canPrintDocuments) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    val doc = buildWorkerPayslipDoc(employee, companyName, currency)
                    BtpDocumentExporter.generatePdf(context, doc).onSuccess { file ->
                        BtpDocumentExporter.openOrShareFile(context, file, "application/pdf", "مشاركة كشف راتب ${employee.fullName}")
                        onFeedback("تم إنشاء كشف الراتب PDF بنجاح")
                    }.onFailure {
                        onFeedback("تعذر إنشاء PDF: ${it.message}")
                    }
                },
                modifier = Modifier.weight(1f).testTag("worker_export_pdf_btn")
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = StatusDanger, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("كشف راتب PDF")
            }
            OutlinedButton(
                onClick = {
                    val doc = buildWorkerPayslipDoc(employee, companyName, currency)
                    BtpDocumentExporter.generatePdf(context, doc).onSuccess { file ->
                        BtpDocumentExporter.printPdfFile(context, file, "Payslip-${employee.fullName}")
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("طباعة الكشف")
            }
        }
    }

    // Attendance Log History
    if (attendanceLogs.isNotEmpty()) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("سجل الحضور والساعات (${attendanceLogs.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                attendanceLogs.take(8).forEach { log ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${log.date} • ${log.status}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text("${log.hoursWorked} سا (+${log.overtimeHours} إضافي)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    // Transactions & Transfers & Payments History
    if (transactions.isNotEmpty() || payrollHistory.isNotEmpty()) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("السجل المالي والمدفوعات والتنقلات", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                payrollHistory.take(5).forEach { pay ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("كشف أجور #${pay.batchId} (${pay.status})", style = MaterialTheme.typography.bodySmall, color = StatusSuccess)
                        Text(Formatters.formatMoney(pay.netDue, currency), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
                transactions.take(10).forEach { tx ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${tx.date} • ${txLabel(tx.type)}: ${tx.description}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        if (tx.amount > 0.0) {
                            Text(Formatters.formatMoney(tx.amount, currency), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Attendance Dialog
    if (showAttendanceDialog) {
        var attStatus by remember { mutableStateOf("حاضر") }
        var hoursText by remember { mutableStateOf("8") }
        var overtimeText by remember { mutableStateOf("0") }
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAttendanceDialog = false },
            title = { Text("تسجيل الحضور اليومي - ${employee.fullName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BtpDropdownField("الحالة", attStatus, BtpConstants.attendanceStatuses, onOptionSelected = { attStatus = it })
                    BtpInputField(hoursText, { hoursText = it }, "ساعات العمل", keyboardType = KeyboardType.Decimal)
                    BtpInputField(overtimeText, { overtimeText = it }, "ساعات إضافية", keyboardType = KeyboardType.Decimal)
                    BtpInputField(notes, { notes = it }, "ملاحظات", singleLine = false)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onRecordAttendance(
                        attStatus,
                        hoursText.toDoubleOrNull() ?: 8.0,
                        overtimeText.toDoubleOrNull() ?: 0.0,
                        notes
                    )
                    showAttendanceDialog = false
                }) { Text("حفظ") }
            },
            dismissButton = { OutlinedButton(onClick = { showAttendanceDialog = false }) { Text("إلغاء") } }
        )
    }

    // Transaction / Transfer / Review Dialog
    showTxDialogType?.let { type ->
        var amountText by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var targetProject by remember { mutableStateOf(employee.assignedProjectName.ifBlank { projectNames.firstOrNull().orEmpty() }) }
        var targetSite by remember { mutableStateOf(employee.assignedSiteName) }
        var ratingText by remember { mutableStateOf(employee.performanceRating.toString()) }
        var pointsText by remember { mutableStateOf("20") }

        AlertDialog(
            onDismissRequest = { showTxDialogType = null },
            title = { Text("${txLabel(type)} - ${employee.fullName}") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (type == "TRANSFER") {
                        if (projectNames.isNotEmpty()) {
                            BtpDropdownField("المشروع الجديد", targetProject, projectNames, onOptionSelected = { targetProject = it })
                        } else {
                            BtpInputField(targetProject, { targetProject = it }, "المشروع الجديد")
                        }
                        BtpInputField(targetSite, { targetSite = it }, "الورشة الجديدة")
                    } else if (type == "REVIEW") {
                        BtpInputField(ratingText, { ratingText = it }, "تقييم الأداء (من 1 إلى 5)", keyboardType = KeyboardType.Decimal)
                        BtpInputField(pointsText, { pointsText = it }, "نقاط التحفيز المضافة", keyboardType = KeyboardType.Number)
                    } else {
                        BtpInputField(amountText, { amountText = it }, "المبلغ ($currency)", keyboardType = KeyboardType.Decimal)
                        if (type == "BONUS") {
                            BtpInputField(pointsText, { pointsText = it }, "نقاط مكافأة إضافية", keyboardType = KeyboardType.Number)
                        }
                    }
                    BtpInputField(desc, { desc = it }, "البيان / السبب", singleLine = false)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    val pts = pointsText.toIntOrNull() ?: 0
                    val rat = ratingText.toDoubleOrNull() ?: employee.performanceRating
                    onRecordTransaction(
                        type,
                        amt,
                        desc.ifBlank { txLabel(type) },
                        targetProject,
                        targetSite,
                        pts,
                        rat
                    )
                    showTxDialogType = null
                }) { Text("تأكيد") }
            },
            dismissButton = { OutlinedButton(onClick = { showTxDialogType = null }) { Text("إلغاء") } }
        )
    }

    // Wage & Professional Profile Config Dialog
    if (showWageConfigDialog) {
        var specialty by remember { mutableStateOf(employee.specialty) }
        var expYears by remember { mutableStateOf(employee.experienceYears.toString()) }
        var qualif by remember { mutableStateOf(employee.qualifications) }
        var wageType by remember { mutableStateOf(employee.wageType) }
        var dailyWage by remember { mutableStateOf(employee.dailyWage.toLong().toString()) }
        var hourlyRate by remember { mutableStateOf(employee.hourlyRate.toLong().toString()) }
        var monthlySalary by remember { mutableStateOf(employee.monthlySalary.toLong().toString()) }
        var proj by remember { mutableStateOf(employee.assignedProjectName) }

        AlertDialog(
            onDismissRequest = { showWageConfigDialog = false },
            title = { Text("تحديث الملف المهني والأجور") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BtpInputField(specialty, { specialty = it }, "التخصص الدقيق")
                    BtpInputField(expYears, { expYears = it }, "سنوات الخبرة", keyboardType = KeyboardType.Number)
                    BtpInputField(qualif, { qualif = it }, "المؤهلات والشهادات")
                    BtpDropdownField("نظام احتساب الأجر", wageType, BtpConstants.wageTypes, onOptionSelected = { wageType = it })
                    BtpInputField(dailyWage, { dailyWage = it }, "الأجر اليومي ($currency)", keyboardType = KeyboardType.Decimal)
                    BtpInputField(hourlyRate, { hourlyRate = it }, "أجر الساعة ($currency)", keyboardType = KeyboardType.Decimal)
                    BtpInputField(monthlySalary, { monthlySalary = it }, "الراتب الشهري ($currency)", keyboardType = KeyboardType.Decimal)
                    if (projectNames.isNotEmpty()) {
                        BtpDropdownField("المشروع المرتبط", proj, projectNames, onOptionSelected = { proj = it })
                    } else {
                        BtpInputField(proj, { proj = it }, "المشروع المرتبط")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateEmployee(
                        employee.copy(
                            specialty = specialty.trim(),
                            experienceYears = expYears.toIntOrNull() ?: employee.experienceYears,
                            qualifications = qualif.trim(),
                            wageType = wageType,
                            dailyWage = dailyWage.toDoubleOrNull() ?: employee.dailyWage,
                            hourlyRate = hourlyRate.toDoubleOrNull() ?: employee.hourlyRate,
                            monthlySalary = monthlySalary.toDoubleOrNull() ?: employee.monthlySalary,
                            assignedProjectName = proj.trim()
                        )
                    )
                    showWageConfigDialog = false
                }) { Text("حفظ التحديثات") }
            },
            dismissButton = { OutlinedButton(onClick = { showWageConfigDialog = false }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun ProfileRow(label: String, value: String, highlight: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (highlight) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = if (highlight) NavyPrimary else MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun txLabel(type: String): String = when (type) {
    "ADVANCE" -> "تسبيق / سلفة"
    "BONUS" -> "مكافأة"
    "DEDUCTION" -> "خصم"
    "DEBT" -> "دين"
    "TRANSFER" -> "نقل مشروع/ورشة"
    "REVIEW" -> "تقييم أداء"
    else -> "عملية"
}

private fun buildWorkerPayslipDoc(
    employee: EmployeeEntity,
    companyName: String,
    currency: String
): BtpPrintableDocument = BtpPrintableDocument(
    fileNamePrefix = "Payslip_${employee.id}",
    companyName = companyName,
    documentTitle = "كشف راتب ومستحقات عامل",
    documentNumber = "EMP-${employee.id}-${Formatters.todayDate().replace("-", "")}",
    issueDate = Formatters.todayDate(),
    currency = currency,
    metadataPairs = listOf(
        "الاسم الكامل" to employee.fullName,
        "المنصب والتخصص" to "${employee.role} ${employee.specialty}".trim(),
        "المشروع / الورشة" to "${employee.assignedProjectName.ifBlank { "-" }} / ${employee.assignedSiteName}",
        "نظام الأجر" to employee.wageType,
        "أيام / ساعات العمل" to "${employee.workedDays} يوم / ${employee.workedHours.toInt()} سا",
        "تاريخ البداية" to employee.hireDate
    ),
    tableHeaders = listOf("البيان", "النوع", "المبلغ"),
    tableRows = listOf(
        listOf("الأجر الإجمالي المحتسب", "استحقاق", Formatters.formatMoney(employee.estimatedMonthlyGross, currency)),
        listOf("المكافآت والتحفيز", "إضافة", Formatters.formatMoney(employee.bonusesTotal, currency)),
        listOf("التسبيقات والسلف", "اقتطاع", "-${Formatters.formatMoney(employee.advancesTotal, currency)}"),
        listOf("الخصومات والغياب", "اقتطاع", "-${Formatters.formatMoney(employee.deductionsTotal, currency)}"),
        listOf("الديون المتبقية", "اقتطاع", "-${Formatters.formatMoney(employee.debtsBalance, currency)}")
    ),
    totalAmount = employee.estimatedNetPayable,
    footerNotes = "تقييم الأداء: ${employee.performanceRating}/5 | نقاط التحفيز: ${employee.rewardPoints}"
)

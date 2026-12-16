package com.example.ui.screens.reports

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.security.RolePermissionPolicy
import com.example.core.security.RolePermissions
import com.example.core.util.BackupRestoreManager
import com.example.core.util.BackupSummary
import com.example.core.util.BtpDocumentExporter
import com.example.core.util.BtpPrintableDocument
import com.example.core.util.CurrencyAndWordsHelper
import com.example.core.util.Formatters
import com.example.data.local.entity.BtpConstants
import com.example.data.local.entity.EquipmentEntity
import com.example.data.local.entity.EquipmentMaintenanceLogEntity
import com.example.data.local.entity.FinancialLedgerEntity
import com.example.data.local.entity.PayrollBatchEntity
import com.example.data.local.entity.ProjectEntity
import com.example.data.local.entity.SupplierEntity
import com.example.data.local.entity.VehicleEntity
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusSuccess
import com.example.viewmodel.ReportsUiState
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportsEnterpriseComparisonsCard(
    reportsState: ReportsUiState,
    projects: List<ProjectEntity>,
    equipment: List<EquipmentEntity>,
    maintenanceLogs: List<EquipmentMaintenanceLogEntity>,
    vehicles: List<VehicleEntity>,
    payrollBatches: List<PayrollBatchEntity>,
    suppliers: List<SupplierEntity>,
    ledger: List<FinancialLedgerEntity>,
    currency: String,
    companyName: String,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current

    val supplierDebts = suppliers.sumOf { it.balanceOwed }
    val ledgerDebts = ledger.filter { it.category == "الديون" && it.paymentStatus != "مدفوع" }.sumOf { it.baseAmount }
    val totalDebts = supplierDebts + ledgerDebts
    val payrollDue = payrollBatches.filter { it.status != "ملغى" }.sumOf { it.remainingAmount }
    val transportCosts = vehicles.sumOf { it.fuelCostTotal + it.maintenanceCostTotal + it.repairCostTotal + it.sparePartsCostTotal }
    val maintenanceCosts = maintenanceLogs.sumOf { it.repairCost } + equipment.sumOf { it.maintenanceCost }
    val availableEquip = equipment.count { it.status == "في الخدمة" || it.status == "متاح" }
    val faultyOrRepairEquip = equipment.count { it.status == "معطل" || it.status == "صيانة" }

    val deptTotals = ledger.groupBy { it.department.ifBlank { it.category } }
        .map { (dept, list) -> dept to list.sumOf { it.baseAmount } }
        .sortedByDescending { it.second }

    val laborTotal = payrollBatches.filter { it.status != "ملغى" }.sumOf { it.netPayable }
    val equipmentTotalCost = maintenanceCosts + equipment.sumOf { it.operatingCost }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Executive KPIs across Finance, Payroll, Fleet, Maintenance & Debts
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, NavyPrimary.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CompareArrows, contentDescription = null, tint = AmberSecondary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("مؤشرات القيادة الشاملة والمقارنات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                MetricLine("الديون والمستحقات على الشركة", Formatters.formatMoney(totalDebts, currency), StatusDanger)
                MetricLine("مستحقات الأجور المتبقية للعمال", Formatters.formatMoney(payrollDue, currency), AmberSecondary)
                MetricLine("مصاريف النقل والوقود والأسطول", Formatters.formatMoney(transportCosts, currency), NavyPrimary)
                MetricLine("تكاليف الصيانة والإصلاح", Formatters.formatMoney(maintenanceCosts, currency), StatusInfo)
                MetricLine("الآلات الجاهزة مقابل المعطلة/الصيانة", "$availableEquip متاحة / $faultyOrRepairEquip معطلة أو صيانة", StatusSuccess)
                MetricLine("تنبيهات نقص المخزون", "${reportsState.lowStockCount} مواد تحت الحد الأدنى", if (reportsState.lowStockCount > 0) StatusDanger else StatusSuccess)

                HorizontalDivider()
                Text("مقارنة: تكاليف العمال مقابل تكاليف الآلات", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                val maxPair = maxOf(laborTotal, equipmentTotalCost, 1.0)
                CompareBar("أجور العمال", laborTotal, maxPair, currency, NavyPrimary)
                CompareBar("صيانة وتشغيل الآلات", equipmentTotalCost, maxPair, currency, AmberSecondary)

                if (projects.size >= 2) {
                    HorizontalDivider()
                    Text("مقارنة مشروع مقابل مشروع (الميزانية vs المصروف)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    val maxProj = projects.maxOf { maxOf(it.budget, it.spentAmount) }.coerceAtLeast(1.0)
                    projects.take(4).forEach { p ->
                        CompareBar("${p.name} (${p.progressPercent}%)", p.spentAmount, maxProj, currency, StatusSuccess)
                    }
                }

                if (deptTotals.isNotEmpty()) {
                    HorizontalDivider()
                    Text("مقارنة قسم مقابل قسم", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    val maxDept = deptTotals.first().second.coerceAtLeast(1.0)
                    deptTotals.take(5).forEach { (dept, amt) ->
                        CompareBar(dept, amt, maxDept, currency, StatusInfo)
                    }
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = {
                        val doc = BtpPrintableDocument(
                            fileNamePrefix = "executive_report",
                            companyName = companyName,
                            documentTitle = "التقرير التنفيذي الموحد والمقارنات",
                            documentNumber = "REP-${Formatters.todayDate()}",
                            issueDate = Formatters.todayDate(),
                            currency = currency,
                            metadataPairs = listOf(
                                "إجمالي المشاريع" to "${reportsState.totalProjects}",
                                "الديون" to Formatters.formatMoney(totalDebts, currency),
                                "الأجور المتبقية" to Formatters.formatMoney(payrollDue, currency),
                                "تكلفة النقل" to Formatters.formatMoney(transportCosts, currency),
                                "تكلفة الصيانة" to Formatters.formatMoney(maintenanceCosts, currency),
                                "المعدات" to "$availableEquip جاهز / $faultyOrRepairEquip صيانة"
                            ),
                            tableHeaders = listOf("المشروع", "الميزانية", "المصروف", "الإنجاز"),
                            tableRows = projects.map {
                                listOf(it.name, Formatters.formatMoney(it.budget, currency), Formatters.formatMoney(it.spentAmount, currency), "${it.progressPercent}%")
                            },
                            totalAmount = reportsState.totalCollected - reportsState.totalExpenses
                        )
                        BtpDocumentExporter.generatePdf(context, doc).onSuccess {
                            BtpDocumentExporter.openOrShareFile(context, it, "application/pdf", "مشاركة التقرير التنفيذي PDF")
                        }.onFailure { onFeedback("خطأ PDF: ${it.message}") }
                    }) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("تقرير PDF")
                    }
                    OutlinedButton(onClick = {
                        BtpDocumentExporter.generateCsvExcel(
                            context = context,
                            fileNamePrefix = "projects_comparison",
                            headers = listOf("الكود", "المشروع", "الميزانية", "المصروف", "الإيرادات", "الإنجاز%", "الحالة"),
                            rows = projects.map {
                                listOf(it.code, it.name, it.budget.toString(), it.spentAmount.toString(), it.revenueAmount.toString(), it.progressPercent.toString(), it.status)
                            }
                        ).onSuccess {
                            BtpDocumentExporter.openOrShareFile(context, it, "text/csv", "تصدير المقارنات Excel")
                        }.onFailure { onFeedback("خطأ CSV: ${it.message}") }
                    }) {
                        Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Excel")
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricLine(label: String, value: String, color: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun CompareBar(label: String, value: Double, maxValue: Double, currency: String, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text(CurrencyAndWordsHelper.formatMoneyExplicit(value, currency), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { (value / maxValue).toFloat().coerceIn(0.03f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BackupRestoreAndRbacSection(
    permissions: RolePermissions,
    currentRole: String,
    onCreateBackup: (onDone: (Result<BackupSummary>) -> Unit) -> Unit,
    onRestoreBackup: (File) -> Unit
) {
    val context = LocalContext.current
    var backupRefreshKey by remember { mutableStateOf(0) }
    val localBackups = remember(backupRefreshKey) { BackupRestoreManager.listLocalBackups(context) }
    val dateFmt = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 8-Role RBAC Permissions Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = AmberSecondary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("مصفوفة الصلاحيات الـ 8 (دورك: ${RolePermissionPolicy.normalizeRole(currentRole)})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                BtpConstants.userRoles.forEach { roleName ->
                    val p = RolePermissionPolicy.permissionsFor(roleName)
                    val caps = buildList {
                        if (p.canViewFinance) add("مالية")
                        if (p.canApproveFinance) add("اعتماد")
                        if (p.canManageHR || p.canManagePayroll) add("موارد/أجور")
                        if (p.canManageWarehouse) add("مخازن")
                        if (p.canManageWorkshop) add("ورشة")
                        if (p.canManageTransport) add("نقل")
                        if (p.canDeleteRecords) add("حذف")
                        if (p.canBackupRestore) add("نسخ احتياطي")
                    }.joinToString(" • ").ifBlank { "مشاهدة وتبليغ أعطال" }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(roleName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = NavyPrimary)
                        Text(caps, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Offline JSON Backup & Restore
        if (permissions.canBackupRestore || permissions.canManageUsers) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("النسخ الاحتياطي والاسترجاع الكامل (بدون إنترنت)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("حفظ واستعادة المشاريع والعمال والمعدات والمالية بصيغة JSON", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(onClick = {
                            onCreateBackup { backupRefreshKey++ }
                        }) {
                            Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("نسخة الآن")
                        }
                    }

                    if (localBackups.isEmpty()) {
                        Text("لا توجد نسخ احتياطية محلية محفوظة بعد.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        localBackups.take(5).forEach { file ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(file.name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        Text("${dateFmt.format(Date(file.lastModified()))} • ${(file.length() / 1024).coerceAtLeast(1)} KB", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(onClick = { onRestoreBackup(file) }) {
                                            Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("استعادة")
                                        }
                                        OutlinedButton(onClick = {
                                            BtpDocumentExporter.openOrShareFile(context, file, "application/json", "مشاركة النسخة الاحتياطية")
                                        }) {
                                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

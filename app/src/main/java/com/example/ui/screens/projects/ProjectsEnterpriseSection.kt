package com.example.ui.screens.projects

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.security.RolePermissions
import com.example.core.util.BtpDocumentExporter
import com.example.core.util.BtpPrintableDocument
import com.example.core.util.CurrencyAndWordsHelper
import com.example.core.util.EquipmentPhotoHelper
import com.example.core.util.Formatters
import com.example.data.local.entity.BtpConstants
import com.example.data.local.entity.EmployeeEntity
import com.example.data.local.entity.EquipmentEntity
import com.example.data.local.entity.ExpenseEntity
import com.example.data.local.entity.InvoiceEntity
import com.example.data.local.entity.ProjectEntity
import com.example.data.local.entity.ProjectTenderEntity
import com.example.data.local.entity.ScheduleTaskEntity
import com.example.data.local.entity.SiteDailyLogEntity
import com.example.data.local.entity.SiteEntity
import com.example.ui.components.BtpDropdownField
import com.example.ui.components.BtpInputField
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ItemActionsRow
import com.example.ui.components.StatusChip
import com.example.ui.screens.topbar.UriThumbnailImage
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusSuccess
import kotlinx.coroutines.launch

@Composable
fun SiteDailyLogsTabSection(
    dailyLogs: List<SiteDailyLogEntity>,
    sites: List<SiteEntity>,
    projects: List<ProjectEntity>,
    currentUserFullName: String,
    permissions: RolePermissions,
    onSaveLog: (SiteDailyLogEntity) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showAddDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = NavyPrimary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "المتابعة اليومية للورشات والتقارير المصورة (${dailyLogs.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "توثيق التقدم اليومي، حالة الطقس، العمال الحاضرون، وصور الميدان",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                if (permissions.canAddProject || permissions.canEditRecords) {
                    Button(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("تقرير يومي")
                    }
                }
            }
        }

        if (dailyLogs.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.Today,
                title = "لا توجد تقارير يومية للورشات",
                subtitle = "أضف تقريراً يومياً لتوثيق تقدم الأشغال بالصور"
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(dailyLogs, key = { it.id }) { log ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(log.siteName.ifBlank { log.projectName }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${log.projectName} • ${log.date} • الطقس: ${log.weather}", style = MaterialTheme.typography.labelSmall, color = AmberSecondary)
                                }
                                StatusChip(label = "إنجاز ${log.progressPercent}%")
                            }
                            if (log.photoUri.isNotBlank()) {
                                UriThumbnailImage(
                                    uriString = log.photoUri,
                                    contentDescription = log.siteName,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }
                            Text(log.summary, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "العمال الحاضرون: ${log.workersPresent} • حرره: ${log.authorName.ifBlank { "-" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        val siteNames = sites.map { it.name }.ifEmpty { listOf("الورشة الرئيسية") }
        val projNames = projects.map { it.name }.ifEmpty { listOf("مشروع عام") }
        var selectedSite by remember { mutableStateOf(siteNames.first()) }
        var selectedProj by remember { mutableStateOf(projNames.first()) }
        var weather by remember { mutableStateOf("مشمس") }
        var workers by remember { mutableStateOf("18") }
        var progress by remember { mutableStateOf("50") }
        var summary by remember { mutableStateOf("") }
        var photoUri by remember { mutableStateOf("") }

        val photoPicker = rememberLauncherForActivityResult(
            ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) {
                scope.launch {
                    EquipmentPhotoHelper.savePhotoFromUri(context, uri, dirName = "sites")?.let {
                        photoUri = it
                    }
                }
            }
        }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("تقرير متابعة يومي للورشة") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BtpDropdownField("المشروع", selectedProj, projNames, onOptionSelected = { selectedProj = it })
                    BtpDropdownField("الورشة / الموقع", selectedSite, siteNames, onOptionSelected = { selectedSite = it })
                    BtpDropdownField("حالة الطقس", weather, listOf("مشمس", "غائم", "ممطر", "رياح قوية"), onOptionSelected = { weather = it })
                    BtpInputField(workers, { workers = it }, "عدد العمال الحاضرين", keyboardType = KeyboardType.Number)
                    BtpInputField(progress, { progress = it }, "نسبة التقدم (%)", keyboardType = KeyboardType.Number)
                    BtpInputField(summary, { summary = it }, "ملخص الأشغال المنجزة والملاحظات", singleLine = false)
                    OutlinedButton(
                        onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (photoUri.isBlank()) "إرفاق صورة التقدم من الورشة" else "تم إرفاق صورة بنجاح")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val matchedSite = sites.firstOrNull { it.name == selectedSite }
                    onSaveLog(
                        SiteDailyLogEntity(
                            siteId = matchedSite?.id,
                            siteName = selectedSite,
                            projectName = selectedProj,
                            date = Formatters.todayDate(),
                            weather = weather,
                            workersPresent = workers.toIntOrNull() ?: 0,
                            progressPercent = (progress.toIntOrNull() ?: 0).coerceIn(0, 100),
                            summary = summary.trim().ifBlank { "متابعة ميدانية منتظمة للأشغال" },
                            photoUri = photoUri,
                            authorName = currentUserFullName
                        )
                    )
                    showAddDialog = false
                }) { Text("حفظ التقرير") }
            },
            dismissButton = { OutlinedButton(onClick = { showAddDialog = false }) { Text("إلغاء") } }
        )
    }
}

@Composable
fun GanttTimelineTabSection(
    projects: List<ProjectEntity>,
    tasks: List<ScheduleTaskEntity>,
    onToggleTaskComplete: (ScheduleTaskEntity) -> Unit
) {
    var selectedProject by remember { mutableStateOf("الكل") }
    val filteredTasks = remember(tasks, selectedProject) {
        if (selectedProject == "الكل") tasks else tasks.filter { it.projectName == selectedProject }
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = NavyPrimary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("الجدول الزمني Gantt لتقدم المشاريع والمهام", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                Text(
                    "مكتمل: ${filteredTasks.count { it.isCompleted }} / ${filteredTasks.size} مهمة",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberSecondary
                )
            }
        }

        if (projects.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (listOf("الكل") + projects.map { it.name }).forEach { pName ->
                    val selected = selectedProject == pName
                    Surface(
                        color = if (selected) AmberSecondary else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, if (selected) AmberSecondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier.padding(vertical = 2.dp),
                        onClick = { selectedProject = pName }
                    ) {
                        Text(
                            text = pName,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (filteredTasks.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.Timeline,
                title = "لا توجد مهام لعرض مخطط Gantt",
                subtitle = "أضف مهام في تبويب الجدول لتظهر أشرطة التنفيذ الزمنية هنا"
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredTasks, key = { it.id }) { task ->
                    val pct = if (task.isCompleted) 100 else task.progress.coerceIn(5, 95)
                    val barColor = when {
                        task.isCompleted -> StatusSuccess
                        task.priority == "عالية" -> StatusDanger
                        else -> AmberSecondary
                    }
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Checkbox(checked = task.isCompleted, onCheckedChange = { onToggleTaskComplete(task) })
                                    Column {
                                        Text(task.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("${task.projectName} • ${task.assignedTeam}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                StatusChip(label = "$pct%")
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("البداية: ${task.startDate}", style = MaterialTheme.typography.labelSmall)
                                Text("الاستحقاق: ${task.dueDate}", style = MaterialTheme.typography.labelSmall, color = barColor)
                            }
                            // Visual Gantt Bar Track
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(14.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                val fraction = (pct / 100f).coerceIn(0.08f, 1f)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction)
                                        .height(14.dp)
                                        .clip(CircleShape)
                                        .background(barColor)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProjectTendersTabSection(
    tenders: List<ProjectTenderEntity>,
    currency: String,
    permissions: RolePermissions,
    onSaveTender: (ProjectTenderEntity) -> Unit,
    onDeleteTender: (ProjectTenderEntity) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ProjectTenderEntity?>(null) }

    val wonTotal = tenders.filter { it.status == "صفقة فائزة" }.sumOf { it.offeredPrice }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = NavyPrimary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("الصفقات والعروض والأسعار (${tenders.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("الصفقات الفائزة: ${Formatters.formatMoney(wonTotal, currency)}", style = MaterialTheme.typography.labelSmall, color = AmberSecondary)
                }
                if (permissions.canAddProject || permissions.canEditRecords) {
                    Button(onClick = { editing = null; showDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("صفقة / عرض")
                    }
                }
            }
        }

        if (tenders.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.Gavel,
                title = "لا توجد صفقات أو عروض أسعار",
                subtitle = "سجّل العروض المالية والتقنية وتكاليفها التقديرية وهوامش الربح"
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(tenders, key = { it.id }) { tender ->
                    val margin = tender.offeredPrice - tender.estimatedCost
                    val marginPct = if (tender.offeredPrice > 0) (margin / tender.offeredPrice * 100.0) else 0.0
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tender.tenderNumber, style = MaterialTheme.typography.labelSmall, color = AmberSecondary, fontWeight = FontWeight.Bold)
                                    Text(tender.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${tender.clientName} • ${tender.submissionDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusChip(label = tender.status)
                            }
                            HorizontalDivider()
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("سعر العرض: ${Formatters.formatMoney(tender.offeredPrice, tender.currency)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                Text("التكلفة: ${Formatters.formatMoney(tender.estimatedCost, tender.currency)}", style = MaterialTheme.typography.labelMedium)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "الهامش التقديري: ${Formatters.formatMoney(margin, tender.currency)} (${String.format("%.1f", marginPct)}%)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (margin >= 0) StatusSuccess else StatusDanger,
                                    fontWeight = FontWeight.Bold
                                )
                                if (permissions.canAddProject) {
                                    ItemActionsRow(
                                        onEdit = { editing = tender; showDialog = true },
                                        onDelete = { onDeleteTender(tender) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        var number by remember { mutableStateOf(editing?.tenderNumber ?: "TND-2026-${(10..99).random()}") }
        var title by remember { mutableStateOf(editing?.title ?: "") }
        var client by remember { mutableStateOf(editing?.clientName ?: "") }
        var offered by remember { mutableStateOf(editing?.offeredPrice?.toString() ?: "") }
        var cost by remember { mutableStateOf(editing?.estimatedCost?.toString() ?: "") }
        var status by remember { mutableStateOf(editing?.status ?: BtpConstants.tenderStatuses.first()) }
        var notes by remember { mutableStateOf(editing?.notes ?: "") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (editing == null) "إضافة صفقة / عرض سعر" else "تعديل الصفقة") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BtpInputField(number, { number = it }, "رقم الصفقة / العرض")
                    BtpInputField(title, { title = it }, "موضوع الصفقة")
                    BtpInputField(client, { client = it }, "العميل / الهيئة صاحبة المشروع")
                    BtpInputField(offered, { offered = it }, "قيمة العرض ($currency)", keyboardType = KeyboardType.Decimal)
                    BtpInputField(cost, { cost = it }, "التكلفة التقديرية ($currency)", keyboardType = KeyboardType.Decimal)
                    BtpDropdownField("الحالة", status, BtpConstants.tenderStatuses, onOptionSelected = { status = it })
                    BtpInputField(notes, { notes = it }, "ملاحظات", singleLine = false)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onSaveTender(
                            (editing ?: ProjectTenderEntity(
                                tenderNumber = number.trim(),
                                title = title.trim(),
                                clientName = client.trim(),
                                submissionDate = Formatters.todayDate(),
                                currency = currency
                            )).copy(
                                tenderNumber = number.trim(),
                                title = title.trim(),
                                clientName = client.trim(),
                                offeredPrice = offered.toDoubleOrNull() ?: 0.0,
                                estimatedCost = cost.toDoubleOrNull() ?: 0.0,
                                status = status,
                                notes = notes.trim()
                            )
                        )
                        showDialog = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { OutlinedButton(onClick = { showDialog = false }) { Text("إلغاء") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProjectProfitLossCard(
    project: ProjectEntity,
    currency: String,
    companyName: String,
    employees: List<EmployeeEntity>,
    equipment: List<EquipmentEntity>,
    expenses: List<ExpenseEntity>,
    invoices: List<InvoiceEntity>,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val projWorkers = employees.filter { it.assignedProjectName == project.name || it.assignedSiteName.contains(project.name, true) }
    val projEquip = equipment.filter { it.assignedProjectName == project.name || it.assignedSiteName.contains(project.name, true) }
    val projExpenses = expenses.filter { it.projectName == project.name }.sumOf { it.baseAmount }
    val projInvoicesCollected = invoices.filter { it.projectName == project.name && (it.type == "فاتورة عميل" || it.type == "فاتورة بيع") }.sumOf { it.paidAmount }
    val totalRevenue = maxOf(project.revenueAmount, projInvoicesCollected)
    val totalSpent = maxOf(project.spentAmount, projExpenses)
    val netPL = totalRevenue - totalSpent

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, AmberSecondary.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("الوضعية المالية والموارد المرتبطة بالمشروع", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (project.contractValue > 0) {
                Text("قيمة العقد: ${Formatters.formatMoney(project.contractValue, currency)}", style = MaterialTheme.typography.bodySmall)
            }
            if (project.managerName.isNotBlank()) {
                Text("المسؤول عن المشروع: ${project.managerName}", style = MaterialTheme.typography.bodySmall)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("الإيرادات المحصلة: ${Formatters.formatMoney(totalRevenue, currency)}", style = MaterialTheme.typography.labelMedium, color = StatusSuccess, fontWeight = FontWeight.Bold)
                Text("المصاريف: ${Formatters.formatMoney(totalSpent, currency)}", style = MaterialTheme.typography.labelMedium, color = StatusDanger, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "صافي الربح / الخسارة: ${CurrencyAndWordsHelper.formatMoneyExplicit(netPL, currency)}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = if (netPL >= 0) StatusSuccess else StatusDanger
            )
            Text(
                text = "المرتبط بالمشروع: ${projWorkers.size} عامل • ${projEquip.size} آلة ومعدة",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val buildDoc = {
                    BtpPrintableDocument(
                        fileNamePrefix = "project_${project.code}",
                        companyName = companyName,
                        documentTitle = "تقرير مشروع وعقد: ${project.name}",
                        documentNumber = project.code,
                        issueDate = Formatters.todayDate(),
                        currency = currency,
                        metadataPairs = listOf(
                            "المشروع" to project.name,
                            "العميل" to project.clientName,
                            "الموقع" to project.location,
                            "المسؤول" to project.managerName.ifBlank { "-" },
                            "قيمة العقد" to Formatters.formatMoney(if (project.contractValue > 0) project.contractValue else project.budget, currency),
                            "الإنجاز" to "${project.progressPercent}%"
                        ),
                        tableHeaders = listOf("البند", "القيمة"),
                        tableRows = listOf(
                            listOf("الميزانية المقدرة", Formatters.formatMoney(project.budget, currency)),
                            listOf("الإيرادات المحصلة", Formatters.formatMoney(totalRevenue, currency)),
                            listOf("إجمالي المصاريف", Formatters.formatMoney(totalSpent, currency)),
                            listOf("صافي الأرباح / الخسائر", Formatters.formatMoney(netPL, currency)),
                            listOf("العمال المرتبطون", "${projWorkers.size}"),
                            listOf("الآلات والمعدات", "${projEquip.size}")
                        ),
                        totalAmount = netPL
                    )
                }
                Button(onClick = {
                    BtpDocumentExporter.generatePdf(context, buildDoc()).onSuccess { file ->
                        BtpDocumentExporter.openOrShareFile(context, file, "application/pdf", "مشاركة تقرير المشروع PDF")
                    }.onFailure { onFeedback("فشل إنشاء PDF: ${it.message}") }
                }) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تقرير PDF")
                }
                OutlinedButton(onClick = {
                    BtpDocumentExporter.generatePdf(context, buildDoc()).onSuccess { file ->
                        BtpDocumentExporter.printPdfFile(context, file, "BTP_${project.code}")
                    }.onFailure { onFeedback("تعذرت الطباعة: ${it.message}") }
                }) {
                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("طباعة")
                }
            }
        }
    }
}

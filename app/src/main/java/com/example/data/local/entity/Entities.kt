package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

const val DEFAULT_COMPANY_ID = "comp_default_btp"

object BtpConstants {
    val userRoles = listOf(
        "المدير العام",
        "مدير المشروع",
        "المحاسب",
        "مسؤول الموارد البشرية",
        "مسؤول المخازن",
        "مسؤول المعدات",
        "مسؤول الورشة",
        "العامل"
    )
    val projectStatuses = listOf("قيد التنفيذ", "مخطط", "متوقف", "مكتمل")
    val siteStatuses = listOf("نشط", "صيانة", "مغلق")
    val safetyStatuses = listOf("آمن", "تنبيه", "طارئ")
    val employeeRoles = listOf(
        "مهندس مدني", "مراقب ورشة", "رئيس بناء", "سائق آليات",
        "كهربائي", "سباك", "نجار", "حداد ولحام", "تقني تبريد وتكييف", "عامل متخصص"
    )
    val attendanceStatuses = listOf("حاضر", "غائب", "متأخر", "إجازة")
    val wageTypes = listOf("يومي", "ساعي", "شهري")
    val payrollStatuses = listOf("مستحق", "مدفوع جزئياً", "مدفوع بالكامل", "متأخر", "ملغى")
    val equipmentCategories = listOf(
        "معدات البناء والأشغال العمومية",
        "معدات الكهرباء",
        "معدات السباكة",
        "معدات التدفئة والتبريد",
        "معدات النجارة",
        "معدات التلحيم",
        "معدات الطرق",
        "معدات الري والسقي",
        "الأجهزة التقنية والقياس",
        "الأدوات اليدوية والكهربائية",
        "معدات الورشات والمصانع",
        "حفارة", "رافعة", "شاحنة", "جرار", "خلاطة", "ضاغط هوائي",
        "محول كهربائي", "مولد كهربائي", "مضخة مياه", "برج اتصالات"
    )
    val equipmentStatuses = listOf("في الخدمة", "صيانة", "متاح", "معطل", "معار")
    val equipmentStorageStates = listOf("في المشروع", "في المخزن", "معطل", "معار", "في الورشة")
    val maintenanceTypes = listOf("صيانة دورية", "صيانة وقائية", "صيانة تصحيحية")
    val vehicleTypes = listOf(
        "شاحنة نقل المواد",
        "شاحنة صغيرة",
        "سيارة إدارية",
        "حافلة",
        "مركبة نقل العمال",
        "معدة نقل ثقيلة"
    )
    val materialUnits = listOf("طن", "كيس", "م³", "متر", "قطعة", "لتر")
    val expenseCategories = listOf(
        "أجور العمال",
        "شراء المعدات",
        "صيانة المعدات",
        "شراء مواد البناء",
        "النقل والوقود",
        "كراء المعدات",
        "مصاريف الورشات",
        "فواتير الموردين",
        "الضرائب والرسوم",
        "مصاريف إدارية",
        "مواد بناء", "أجور عمال", "وقود وصيانة", "نقل"
    )
    val ledgerOperationTypes = listOf(
        "الإيرادات",
        "المصاريف",
        "أجور العمال",
        "شراء المعدات",
        "صيانة المعدات",
        "شراء مواد البناء",
        "النقل والوقود",
        "كراء المعدات",
        "مصاريف الورشات",
        "فواتير الموردين",
        "مستحقات الزبائن",
        "الديون",
        "الضرائب والرسوم",
        "الأرباح والخسائر"
    )
    val paymentMethods = listOf("نقداً", "صك", "تحويل بنكي", "دفع إلكتروني")
    val invoiceTypes = listOf("فاتورة عميل", "فاتورة مورد", "فاتورة شراء", "فاتورة بيع")
    val invoiceStatuses = listOf("مدفوعة", "مدفوعة جزئياً", "غير مدفوعة", "متأخرة", "ملغاة")
    val supplierCategories = listOf("خرسانة وإسمنت", "حديد وصلب", "معدات وآليات", "كهرباء وسباكة", "نقل ولوجستيك", "قطع غيار")
    val taskPriorities = listOf("عالية", "متوسطة", "منخفضة")
    val tenderStatuses = listOf("قيد الدراسة", "عرض مقدم", "صفقة فائزة", "مرفوض")
}

@Entity(tableName = "company_workspaces")
data class CompanyWorkspaceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val sectorCode: String = "BTP",
    val customSectorTitle: String = "",
    val customSectorTagline: String = "",
    val currencySymbol: String = "د.ج",
    val inviteCode: String = "",
    val isCloudLinked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val enabledModulesCsv: String = "",
    val logoUri: String = "",
    val phone: String = "",
    val address: String = ""
)

@Entity(tableName = "custom_sectors")
data class CustomSectorEntity(
    @PrimaryKey val code: String,
    val displayName: String,
    val tagline: String = "",
    val baseTemplateCode: String = "BTP",
    val primaryColorHex: String = "#0E459C",
    val accentColorHex: String = "#F59E0B",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val username: String,
    val phone: String = "",
    val role: String,
    val passwordHash: String,
    val salt: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val lastLoginAt: Long? = null,
    val preferredLanguageCode: String = "ar",
    val branchName: String = "المقر الرئيسي",
    val avatarUri: String = "",
    val rewardPoints: Int = 120,
    val companyId: String = DEFAULT_COMPANY_ID,
    val assignedProjectName: String = "",
    val recoveryHint: String = ""
)

@Entity(tableName = "clients")
data class ClientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val companyName: String,
    val phone: String,
    val email: String,
    val address: String,
    val taxId: String,
    val notes: String = "",
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "suppliers")
data class SupplierEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val phone: String,
    val email: String,
    val address: String,
    val balanceOwed: Double = 0.0,
    val notes: String = "",
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val name: String,
    val clientName: String,
    val location: String,
    val budget: Double,
    val spentAmount: Double = 0.0,
    val startDate: String,
    val endDate: String,
    val progressPercent: Int = 0,
    val status: String = "قيد التنفيذ",
    val description: String = "",
    val companyId: String = DEFAULT_COMPANY_ID,
    val contractValue: Double = 0.0,
    val managerName: String = "",
    val revenueAmount: Double = 0.0,
    val sectorTag: String = ""
)

@Entity(tableName = "sites")
data class SiteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long? = null,
    val projectName: String,
    val name: String,
    val address: String,
    val supervisorName: String,
    val workerCount: Int = 0,
    val safetyStatus: String = "آمن",
    val status: String = "نشط",
    val dailyNote: String = "",
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "employees")
data class EmployeeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val role: String,
    val phone: String,
    val nationalId: String,
    val dailyWage: Double,
    val assignedSiteName: String,
    val attendanceStatus: String = "حاضر",
    val hireDate: String,
    val isActive: Boolean = true,
    val companyId: String = DEFAULT_COMPANY_ID,
    val photoUri: String = "",
    val specialty: String = "",
    val experienceYears: Int = 0,
    val qualifications: String = "",
    val wageType: String = "يومي", // يومي | ساعي | شهري
    val hourlyRate: Double = 0.0,
    val monthlySalary: Double = 0.0,
    val workedDays: Int = 22,
    val workedHours: Double = 176.0,
    val lateDays: Int = 0,
    val absentDays: Int = 0,
    val advancesTotal: Double = 0.0,
    val bonusesTotal: Double = 0.0,
    val deductionsTotal: Double = 0.0,
    val debtsBalance: Double = 0.0,
    val performanceRating: Double = 4.5,
    val disciplineScore: Int = 95,
    val rewardPoints: Int = 100,
    val assignedProjectName: String = "",
    val notes: String = "",
    val professionalCode: String = "",
    val endDate: String = "",
    val diplomaPhotoUrisCsv: String = "",
    val projectHistoryCsv: String = ""
) {
    val estimatedMonthlyGross: Double
        get() = when (wageType) {
            "ساعي" -> workedHours * (if (hourlyRate > 0.0) hourlyRate else dailyWage / 8.0)
            "شهري" -> if (monthlySalary > 0.0) monthlySalary else dailyWage * 26.0
            else -> workedDays * dailyWage
        }

    val estimatedNetPayable: Double
        get() = (estimatedMonthlyGross + bonusesTotal - advancesTotal - deductionsTotal - debtsBalance).coerceAtLeast(0.0)
}

@Entity(tableName = "equipment")
data class EquipmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val code: String,
    val category: String,
    val status: String = "في الخدمة",
    val assignedSiteName: String,
    val nextMaintenanceDate: String,
    val hourlyCost: Double = 0.0,
    val imageUri: String = "",
    val companyId: String = DEFAULT_COMPANY_ID,
    val manufacturer: String = "",
    val model: String = "",
    val purchaseDate: String = "",
    val purchasePrice: Double = 0.0,
    val currency: String = "د.ج",
    val supplierName: String = "",
    val currentLocation: String = "",
    val assignedProjectName: String = "",
    val custodianName: String = "",
    val operatingHours: Double = 0.0,
    val fuelConsumptionLiters: Double = 0.0,
    val operatingCost: Double = 0.0,
    val maintenanceCost: Double = 0.0,
    val lifespanYears: Int = 10,
    val estimatedValue: Double = 0.0,
    val storageState: String = "في المشروع", // في المشروع | في المخزن | معطل | معار | في الورشة
    val warehouseId: Long? = null
)

@Entity(tableName = "materials")
data class MaterialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val sku: String,
    val unit: String,
    val quantityInStock: Double,
    val minThreshold: Double,
    val unitPrice: Double,
    val supplierName: String,
    val warehouseLocation: String,
    val companyId: String = DEFAULT_COMPANY_ID
) {
    val isLowStock: Boolean
        get() = quantityInStock <= minThreshold
}

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val amount: Double,
    val date: String,
    val projectName: String,
    val paymentMethod: String,
    val notes: String = "",
    val companyId: String = DEFAULT_COMPANY_ID,
    val currency: String = "د.ج",
    val exchangeRate: Double = 1.0,
    val baseAmount: Double = amount,
    val department: String = "",
    val beneficiary: String = "",
    val recordedBy: String = "",
    val status: String = "مصادق",
    val ledgerEntryId: Long? = null,
    val sourceRefKey: String = ""
)

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNumber: String,
    val type: String, // فاتورة عميل | فاتورة مورد | فاتورة شراء | فاتورة بيع
    val partyName: String,
    val projectName: String,
    val totalAmount: Double,
    val paidAmount: Double = 0.0,
    val issueDate: String,
    val dueDate: String,
    val status: String, // مدفوعة | مدفوعة جزئياً | غير مدفوعة | متأخرة | ملغاة
    val companyId: String = DEFAULT_COMPANY_ID,
    val currency: String = "د.ج",
    val exchangeRate: Double = 1.0,
    val baseAmount: Double = totalAmount,
    val taxAmount: Double = 0.0,
    val approvedBy: String = "",
    val notes: String = ""
) {
    val remainingAmount: Double
        get() = (totalAmount - paidAmount).coerceAtLeast(0.0)
}

@Entity(tableName = "schedule_tasks")
data class ScheduleTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val projectName: String,
    val siteName: String,
    val assignedTeam: String,
    val startDate: String,
    val dueDate: String,
    val priority: String = "متوسطة",
    val isCompleted: Boolean = false,
    val progress: Int = 0,
    val assignedToUserId: Long? = null,
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "chat_channels")
data class ChatChannelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val channelType: String, // DIRECT | PROJECT | SITE | ANNOUNCEMENT
    val projectName: String = "",
    val participantIdsCsv: String = "",
    val lastMessagePreview: String = "",
    val lastMessageAt: Long = System.currentTimeMillis(),
    val unreadCount: Int = 0,
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val channelId: Long,
    val senderUserId: Long,
    val senderName: String,
    val senderRole: String,
    val content: String,
    val attachmentType: String = "NONE", // NONE | IMAGE | DOCUMENT | AUDIO
    val attachmentName: String = "",
    val attachmentUri: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val syncStatus: String = "PENDING", // SYNCED | PENDING | SYNCING | ERROR
    val companyId: String = DEFAULT_COMPANY_ID,
    val deliveryStatus: String = "SENT",
    val durationSec: Int = 0
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String, // CHAT, ATTENDANCE, LEAVE, REWARDS, EQUIPMENT, INVENTORY, APPROVALS, PROJECTS, FINANCE, TASKS, ADMIN_SECURITY
    val title: String,
    val message: String,
    val targetTab: String = "DASHBOARD",
    val targetSubTab: Int = 0,
    val relatedEntityId: Long? = null,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val audience: String = "ALL", // ALL | FINANCE | ADMIN
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "notification_preferences")
data class NotificationPreferenceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val category: String,
    val enabled: Boolean = true
)

@Entity(tableName = "user_session_devices")
data class UserSessionDeviceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val deviceName: String,
    val deviceModel: String,
    val locationLabel: String = "",
    val lastActiveAt: Long = System.currentTimeMillis(),
    val isCurrentDevice: Boolean = false,
    val isActive: Boolean = true,
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "equipment_faults")
data class EquipmentFaultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val equipmentName: String,
    val siteName: String,
    val severity: String = "عالية",
    val description: String,
    val reportedByUserId: Long,
    val reportedByName: String,
    val createdAt: Long = System.currentTimeMillis(),
    val status: String = "مفتوح",
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "sync_outbox")
data class SyncOutboxEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entityType: String,
    val entityId: Long,
    val operation: String, // CREATE | UPDATE | DELETE | MESSAGE
    val payloadSummary: String,
    val createdAt: Long = System.currentTimeMillis(),
    val status: String = "PENDING", // PENDING | SYNCING | SYNCED | ERROR
    val retryCount: Int = 0,
    val lastError: String = ""
)

@Entity(
    tableName = "cloud_sync_map",
    primaryKeys = ["entityType", "localId"]
)
data class CloudSyncMapEntity(
    val entityType: String,
    val localId: Long,
    val cloudId: String,
    val companyId: String,
    val syncedRemote: Boolean = false,
    val lastSyncedAt: Long = System.currentTimeMillis()
)

package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

const val DEFAULT_COMPANY_ID = "comp_default_btp"

object BtpConstants {
    val userRoles = listOf("مدير عام", "مدير مشاريع", "محاسب مالي", "مهندس موقع")
    val projectStatuses = listOf("قيد التنفيذ", "مخطط", "متوقف", "مكتمل")
    val siteStatuses = listOf("نشط", "صيانة", "مغلق")
    val safetyStatuses = listOf("آمن", "تنبيه", "طارئ")
    val employeeRoles = listOf("مهندس مدني", "مراقب ورشة", "رئيس بناء", "سائق آليات", "كهربائي", "عامل متخصص")
    val attendanceStatuses = listOf("حاضر", "غائب", "إجازة")
    val equipmentCategories = listOf(
        "حفارة", "رافعة", "شاحنة", "جرار", "خلاطة", "ضاغط هوائي",
        "محول كهربائي", "مولد كهربائي", "مضخة مياه", "برج اتصالات"
    )
    val equipmentStatuses = listOf("في الخدمة", "صيانة", "متاح")
    val materialUnits = listOf("طن", "كيس", "م³", "متر", "قطعة", "لتر")
    val expenseCategories = listOf("مواد بناء", "أجور عمال", "وقود وصيانة", "نقل", "مصاريف إدارية")
    val paymentMethods = listOf("نقداً", "تحويل بنكي", "شيك")
    val invoiceTypes = listOf("فاتورة عميل", "فاتورة مورد")
    val invoiceStatuses = listOf("مدفوعة", "مدفوعة جزئياً", "غير مدفوعة", "متأخرة")
    val supplierCategories = listOf("خرسانة وإسمنت", "حديد وصلب", "معدات وآليات", "كهرباء وسباكة", "نقل ولوجستيك")
    val taskPriorities = listOf("عالية", "متوسطة", "منخفضة")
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
    val createdAt: Long = System.currentTimeMillis()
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
    val rewardPoints: Int = 120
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
    val companyId: String = DEFAULT_COMPANY_ID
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
    val companyId: String = DEFAULT_COMPANY_ID
)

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
    val companyId: String = DEFAULT_COMPANY_ID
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
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNumber: String,
    val type: String, // فاتورة عميل | فاتورة مورد
    val partyName: String,
    val projectName: String,
    val totalAmount: Double,
    val paidAmount: Double = 0.0,
    val issueDate: String,
    val dueDate: String,
    val status: String, // مدفوعة | مدفوعة جزئياً | غير مدفوعة | متأخرة
    val companyId: String = DEFAULT_COMPANY_ID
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
    val attachmentType: String = "NONE", // NONE | IMAGE | DOCUMENT
    val attachmentName: String = "",
    val attachmentUri: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val syncStatus: String = "PENDING" // SYNCED | PENDING | SYNCING | ERROR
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
    val isActive: Boolean = true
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

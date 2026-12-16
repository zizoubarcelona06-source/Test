package com.example.core.security

data class RolePermissions(
    val roleName: String = "العامل",
    val canViewFinance: Boolean,
    val canAddExpense: Boolean,
    val canAddProject: Boolean,
    val canAddEmployee: Boolean,
    val canAddEquipment: Boolean,
    val canReportFault: Boolean,
    val canCreateTask: Boolean,
    val canSendMessage: Boolean,
    val canPostAnnouncement: Boolean,
    val canManageUsers: Boolean,
    // Granular enterprise permissions
    val canEditRecords: Boolean = false,
    val canDeleteRecords: Boolean = false,
    val canApproveFinance: Boolean = false,
    val canExportDocuments: Boolean = true,
    val canPrintDocuments: Boolean = true,
    val canManageHR: Boolean = false,
    val canManagePayroll: Boolean = false,
    val canManageWarehouse: Boolean = false,
    val canManageWorkshop: Boolean = false,
    val canManageTransport: Boolean = false,
    val canBackupRestore: Boolean = false,
    val allowedNotificationCategories: Set<String>
)

object RolePermissionPolicy {

    val allNotificationCategories = listOf(
        "CHAT",
        "ATTENDANCE",
        "LEAVE",
        "REWARDS",
        "EQUIPMENT",
        "INVENTORY",
        "APPROVALS",
        "PROJECTS",
        "FINANCE",
        "TASKS",
        "ADMIN_SECURITY"
    )

    fun normalizeRole(role: String?): String = when (role?.trim()) {
        "مدير عام", "المدير العام" -> "المدير العام"
        "مدير مشاريع", "مدير المشروع" -> "مدير المشروع"
        "محاسب مالي", "المحاسب" -> "المحاسب"
        "مسؤول الموارد البشرية" -> "مسؤول الموارد البشرية"
        "مسؤول المخازن" -> "مسؤول المخازن"
        "مسؤول المعدات" -> "مسؤول المعدات"
        "مسؤول الورشة", "مهندس موقع" -> "مسؤول الورشة"
        "العامل" -> "العامل"
        else -> "مسؤول الورشة"
    }

    fun permissionsFor(role: String?): RolePermissions {
        return when (normalizeRole(role)) {
            "المدير العام" -> RolePermissions(
                roleName = "المدير العام",
                canViewFinance = true,
                canAddExpense = true,
                canAddProject = true,
                canAddEmployee = true,
                canAddEquipment = true,
                canReportFault = true,
                canCreateTask = true,
                canSendMessage = true,
                canPostAnnouncement = true,
                canManageUsers = true,
                canEditRecords = true,
                canDeleteRecords = true,
                canApproveFinance = true,
                canExportDocuments = true,
                canPrintDocuments = true,
                canManageHR = true,
                canManagePayroll = true,
                canManageWarehouse = true,
                canManageWorkshop = true,
                canManageTransport = true,
                canBackupRestore = true,
                allowedNotificationCategories = allNotificationCategories.toSet()
            )
            "مدير المشروع" -> RolePermissions(
                roleName = "مدير المشروع",
                canViewFinance = true,
                canAddExpense = false,
                canAddProject = true,
                canAddEmployee = true,
                canAddEquipment = true,
                canReportFault = true,
                canCreateTask = true,
                canSendMessage = true,
                canPostAnnouncement = true,
                canManageUsers = false,
                canEditRecords = true,
                canDeleteRecords = false,
                canApproveFinance = false,
                canExportDocuments = true,
                canPrintDocuments = true,
                canManageHR = true,
                canManagePayroll = false,
                canManageWarehouse = true,
                canManageWorkshop = true,
                canManageTransport = true,
                canBackupRestore = false,
                allowedNotificationCategories = setOf(
                    "CHAT", "ATTENDANCE", "LEAVE", "REWARDS", "EQUIPMENT", "INVENTORY", "APPROVALS", "PROJECTS", "TASKS"
                )
            )
            "المحاسب" -> RolePermissions(
                roleName = "المحاسب",
                canViewFinance = true,
                canAddExpense = true,
                canAddProject = false,
                canAddEmployee = false,
                canAddEquipment = false,
                canReportFault = false,
                canCreateTask = true,
                canSendMessage = true,
                canPostAnnouncement = false,
                canManageUsers = false,
                canEditRecords = true,
                canDeleteRecords = false,
                canApproveFinance = true,
                canExportDocuments = true,
                canPrintDocuments = true,
                canManageHR = false,
                canManagePayroll = true,
                canManageWarehouse = false,
                canManageWorkshop = false,
                canManageTransport = false,
                canBackupRestore = false,
                allowedNotificationCategories = setOf(
                    "CHAT", "REWARDS", "APPROVALS", "PROJECTS", "FINANCE", "TASKS"
                )
            )
            "مسؤول الموارد البشرية" -> RolePermissions(
                roleName = "مسؤول الموارد البشرية",
                canViewFinance = true,
                canAddExpense = false,
                canAddProject = false,
                canAddEmployee = true,
                canAddEquipment = false,
                canReportFault = false,
                canCreateTask = true,
                canSendMessage = true,
                canPostAnnouncement = true,
                canManageUsers = false,
                canEditRecords = true,
                canDeleteRecords = false,
                canApproveFinance = true,
                canExportDocuments = true,
                canPrintDocuments = true,
                canManageHR = true,
                canManagePayroll = true,
                canManageWarehouse = false,
                canManageWorkshop = false,
                canManageTransport = false,
                canBackupRestore = false,
                allowedNotificationCategories = setOf(
                    "CHAT", "ATTENDANCE", "LEAVE", "REWARDS", "APPROVALS", "TASKS"
                )
            )
            "مسؤول المخازن" -> RolePermissions(
                roleName = "مسؤول المخازن",
                canViewFinance = false,
                canAddExpense = false,
                canAddProject = false,
                canAddEmployee = false,
                canAddEquipment = true,
                canReportFault = true,
                canCreateTask = true,
                canSendMessage = true,
                canPostAnnouncement = false,
                canManageUsers = false,
                canEditRecords = true,
                canDeleteRecords = false,
                canApproveFinance = false,
                canExportDocuments = true,
                canPrintDocuments = true,
                canManageHR = false,
                canManagePayroll = false,
                canManageWarehouse = true,
                canManageWorkshop = false,
                canManageTransport = false,
                canBackupRestore = false,
                allowedNotificationCategories = setOf(
                    "CHAT", "EQUIPMENT", "INVENTORY", "TASKS"
                )
            )
            "مسؤول المعدات" -> RolePermissions(
                roleName = "مسؤول المعدات",
                canViewFinance = false,
                canAddExpense = false,
                canAddProject = false,
                canAddEmployee = false,
                canAddEquipment = true,
                canReportFault = true,
                canCreateTask = true,
                canSendMessage = true,
                canPostAnnouncement = false,
                canManageUsers = false,
                canEditRecords = true,
                canDeleteRecords = false,
                canApproveFinance = false,
                canExportDocuments = true,
                canPrintDocuments = true,
                canManageHR = false,
                canManagePayroll = false,
                canManageWarehouse = true,
                canManageWorkshop = true,
                canManageTransport = true,
                canBackupRestore = false,
                allowedNotificationCategories = setOf(
                    "CHAT", "EQUIPMENT", "INVENTORY", "PROJECTS", "TASKS"
                )
            )
            "العامل" -> RolePermissions(
                roleName = "العامل",
                canViewFinance = false,
                canAddExpense = false,
                canAddProject = false,
                canAddEmployee = false,
                canAddEquipment = false,
                canReportFault = true,
                canCreateTask = false,
                canSendMessage = true,
                canPostAnnouncement = false,
                canManageUsers = false,
                canEditRecords = false,
                canDeleteRecords = false,
                canApproveFinance = false,
                canExportDocuments = false,
                canPrintDocuments = false,
                canManageHR = false,
                canManagePayroll = false,
                canManageWarehouse = false,
                canManageWorkshop = false,
                canManageTransport = false,
                canBackupRestore = false,
                allowedNotificationCategories = setOf("CHAT", "ATTENDANCE", "LEAVE", "REWARDS", "TASKS")
            )
            else -> RolePermissions( // مسؤول الورشة / مهندس موقع
                roleName = "مسؤول الورشة",
                canViewFinance = false,
                canAddExpense = false,
                canAddProject = false,
                canAddEmployee = true,
                canAddEquipment = true,
                canReportFault = true,
                canCreateTask = true,
                canSendMessage = true,
                canPostAnnouncement = false,
                canManageUsers = false,
                canEditRecords = true,
                canDeleteRecords = false,
                canApproveFinance = false,
                canExportDocuments = true,
                canPrintDocuments = true,
                canManageHR = true,
                canManagePayroll = false,
                canManageWarehouse = true,
                canManageWorkshop = true,
                canManageTransport = true,
                canBackupRestore = false,
                allowedNotificationCategories = setOf(
                    "CHAT", "ATTENDANCE", "LEAVE", "REWARDS", "EQUIPMENT", "INVENTORY", "PROJECTS", "TASKS"
                )
            )
        }
    }
}

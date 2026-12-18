package com.example.core.sector

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.core.localization.AppLanguage
import com.example.core.security.RolePermissions
import com.example.data.local.entity.CompanyWorkspaceEntity

enum class VeltronModuleKey(
    val id: String,
    val accentColor: Color,
    val icon: ImageVector
) {
    HOME("HOME", Color(0xFF0A2A57), Icons.Default.Home),
    PROJECTS("PROJECTS", Color(0xFF0E459C), Icons.Default.Construction),
    HR("HR", Color(0xFF7C3AED), Icons.Default.Badge),
    WORKERS("WORKERS", Color(0xFF2563EB), Icons.Default.Groups),
    FINANCE("FINANCE", Color(0xFF16A34A), Icons.Default.AccountBalance),
    ACCOUNTING("ACCOUNTING", Color(0xFF0D9488), Icons.Default.Calculate),
    STOCK("STOCK", Color(0xFFD97706), Icons.Default.Inventory2),
    EQUIPMENT("EQUIPMENT", Color(0xFFFF7A00), Icons.Default.Engineering),
    TRANSPORT("TRANSPORT", Color(0xFF9333EA), Icons.Default.LocalShipping),
    MAINTENANCE("MAINTENANCE", Color(0xFF0F766E), Icons.Default.Build),
    PURCHASES("PURCHASES", Color(0xFFEA580C), Icons.Default.ShoppingCart),
    SUPPLIERS("SUPPLIERS", Color(0xFF0369A1), Icons.Default.Storefront),
    CLIENTS("CLIENTS", Color(0xFF1D4ED8), Icons.Default.Handshake),
    INVOICES("INVOICES", Color(0xFFE11D48), Icons.Default.ReceiptLong),
    REPORTS("REPORTS", Color(0xFF4F46E5), Icons.Default.PieChart),
    MESSAGES("MESSAGES", Color(0xFF0284C7), Icons.Default.Chat);

    fun label(language: AppLanguage): String = when (this) {
        HOME -> when (language) {
            AppLanguage.AR -> "الرئيسية"
            AppLanguage.FR -> "Accueil"
            else -> "Home"
        }
        PROJECTS -> when (language) {
            AppLanguage.AR -> "المشاريع"
            AppLanguage.FR -> "Projets"
            else -> "Projects"
        }
        HR -> when (language) {
            AppLanguage.AR -> "الموارد البشرية"
            AppLanguage.FR -> "Ressources humaines"
            else -> "Human Resources"
        }
        WORKERS -> when (language) {
            AppLanguage.AR -> "العمال"
            AppLanguage.FR -> "Employés"
            else -> "Workers"
        }
        FINANCE -> when (language) {
            AppLanguage.AR -> "المالية"
            AppLanguage.FR -> "Finances"
            else -> "Finances"
        }
        ACCOUNTING -> when (language) {
            AppLanguage.AR -> "المحاسبة"
            AppLanguage.FR -> "Comptabilité"
            else -> "Accounting"
        }
        STOCK -> when (language) {
            AppLanguage.AR -> "المخازن والمخزون"
            AppLanguage.FR -> "Stocks"
            else -> "Inventory & Stock"
        }
        EQUIPMENT -> when (language) {
            AppLanguage.AR -> "العتاد والمعدات"
            AppLanguage.FR -> "Matériel"
            else -> "Equipment"
        }
        TRANSPORT -> when (language) {
            AppLanguage.AR -> "النقل"
            AppLanguage.FR -> "Transport"
            else -> "Transport"
        }
        MAINTENANCE -> when (language) {
            AppLanguage.AR -> "الصيانة"
            AppLanguage.FR -> "Maintenance"
            else -> "Maintenance"
        }
        PURCHASES -> when (language) {
            AppLanguage.AR -> "المشتريات"
            AppLanguage.FR -> "Achats"
            else -> "Purchases"
        }
        SUPPLIERS -> when (language) {
            AppLanguage.AR -> "الموردون"
            AppLanguage.FR -> "Fournisseurs"
            else -> "Suppliers"
        }
        CLIENTS -> when (language) {
            AppLanguage.AR -> "الزبائن"
            AppLanguage.FR -> "Clients"
            else -> "Clients"
        }
        INVOICES -> when (language) {
            AppLanguage.AR -> "الفواتير"
            AppLanguage.FR -> "Factures"
            else -> "Invoices"
        }
        REPORTS -> when (language) {
            AppLanguage.AR -> "التقارير"
            AppLanguage.FR -> "Rapports"
            else -> "Reports"
        }
        MESSAGES -> when (language) {
            AppLanguage.AR -> "المحادثات"
            AppLanguage.FR -> "Messages"
            else -> "Messages"
        }
    }

    fun subtitle(language: AppLanguage): String = when (this) {
        HOME -> if (language == AppLanguage.AR) "نظرة شاملة على الشركة" else if (language == AppLanguage.FR) "Vue globale" else "Company Overview"
        PROJECTS -> if (language == AppLanguage.AR) "تتبع الأشغال والورشات" else if (language == AppLanguage.FR) "Suivi des chantiers" else "Sites & Progress"
        HR -> if (language == AppLanguage.AR) "الأجور والحضور والوثائق" else if (language == AppLanguage.FR) "Paie & Documents" else "Payroll & Docs"
        WORKERS -> if (language == AppLanguage.AR) "ملفات العمال والمكافآت" else if (language == AppLanguage.FR) "Dossiers ouvriers" else "Worker Profiles"
        FINANCE -> if (language == AppLanguage.AR) "الخزينة والمصاريف" else if (language == AppLanguage.FR) "Trésorerie & Dépenses" else "Cash & Expenses"
        ACCOUNTING -> if (language == AppLanguage.AR) "القيود والرقابة المالية" else if (language == AppLanguage.FR) "Grand livre & Audit" else "Ledger & Audit"
        STOCK -> if (language == AppLanguage.AR) "حركة المواد والمخازن" else if (language == AppLanguage.FR) "Entrées & Sorties" else "Stock Ledger"
        EQUIPMENT -> if (language == AppLanguage.AR) "الآلات والأدوات التقنية" else if (language == AppLanguage.FR) "Parc machines" else "Machines & Tools"
        TRANSPORT -> if (language == AppLanguage.AR) "الأسطول والرحلات" else if (language == AppLanguage.FR) "Flotte & Trajets" else "Fleet & Trips"
        MAINTENANCE -> if (language == AppLanguage.AR) "الإصلاح والورشات" else if (language == AppLanguage.FR) "Interventions & Atelier" else "Repairs & Care"
        PURCHASES -> if (language == AppLanguage.AR) "طلبات الشراء والتوريد" else if (language == AppLanguage.FR) "Commandes d'achat" else "Procurement"
        SUPPLIERS -> if (language == AppLanguage.AR) "شركاء التوريد والديون" else if (language == AppLanguage.FR) "Partenaires & Soldes" else "Vendors"
        CLIENTS -> if (language == AppLanguage.AR) "العقود والتحصيل" else if (language == AppLanguage.FR) "Contrats clients" else "Client Accounts"
        INVOICES -> if (language == AppLanguage.AR) "الفواتير والمستخلصات" else if (language == AppLanguage.FR) "Facturation & Paiements" else "Billing"
        REPORTS -> if (language == AppLanguage.AR) "التحليل والملخصات" else if (language == AppLanguage.FR) "Analyses & PDF" else "KPI & Exports"
        MESSAGES -> if (language == AppLanguage.AR) "غرف العمل والاتصال" else if (language == AppLanguage.FR) "Messagerie interne" else "Team Channels"
    }
}

object VeltronModuleRegistry {

    /**
     * Returns default enabled module keys tailored to the company's activity sector so
     * unrelated operational modules are hidden unless explicitly enabled by Admin.
     */
    fun defaultModulesForSector(sectorCode: String?): Set<VeltronModuleKey> {
        val sector = IndustrySector.fromCode(sectorCode) ?: IndustrySector.BTP
        return when (sector) {
            IndustrySector.BTP, IndustrySector.URBAN -> VeltronModuleKey.entries.toSet()
            IndustrySector.ELECTRICITY -> setOf(
                VeltronModuleKey.HOME,
                VeltronModuleKey.PROJECTS,
                VeltronModuleKey.HR,
                VeltronModuleKey.WORKERS,
                VeltronModuleKey.FINANCE,
                VeltronModuleKey.ACCOUNTING,
                VeltronModuleKey.STOCK,
                VeltronModuleKey.EQUIPMENT,
                VeltronModuleKey.MAINTENANCE,
                VeltronModuleKey.PURCHASES,
                VeltronModuleKey.SUPPLIERS,
                VeltronModuleKey.CLIENTS,
                VeltronModuleKey.INVOICES,
                VeltronModuleKey.REPORTS,
                VeltronModuleKey.MESSAGES
            )
            IndustrySector.TRANSPORT -> setOf(
                VeltronModuleKey.HOME,
                VeltronModuleKey.PROJECTS,
                VeltronModuleKey.HR,
                VeltronModuleKey.WORKERS,
                VeltronModuleKey.FINANCE,
                VeltronModuleKey.ACCOUNTING,
                VeltronModuleKey.TRANSPORT,
                VeltronModuleKey.MAINTENANCE,
                VeltronModuleKey.PURCHASES,
                VeltronModuleKey.SUPPLIERS,
                VeltronModuleKey.CLIENTS,
                VeltronModuleKey.INVOICES,
                VeltronModuleKey.REPORTS,
                VeltronModuleKey.MESSAGES
            )
            IndustrySector.MAINTENANCE -> setOf(
                VeltronModuleKey.HOME,
                VeltronModuleKey.HR,
                VeltronModuleKey.WORKERS,
                VeltronModuleKey.FINANCE,
                VeltronModuleKey.STOCK,
                VeltronModuleKey.EQUIPMENT,
                VeltronModuleKey.MAINTENANCE,
                VeltronModuleKey.PURCHASES,
                VeltronModuleKey.SUPPLIERS,
                VeltronModuleKey.CLIENTS,
                VeltronModuleKey.INVOICES,
                VeltronModuleKey.REPORTS,
                VeltronModuleKey.MESSAGES
            )
            IndustrySector.WATER, IndustrySector.HYDRAULICS, IndustrySector.TELECOM -> setOf(
                VeltronModuleKey.HOME,
                VeltronModuleKey.PROJECTS,
                VeltronModuleKey.HR,
                VeltronModuleKey.WORKERS,
                VeltronModuleKey.FINANCE,
                VeltronModuleKey.ACCOUNTING,
                VeltronModuleKey.STOCK,
                VeltronModuleKey.EQUIPMENT,
                VeltronModuleKey.MAINTENANCE,
                VeltronModuleKey.CLIENTS,
                VeltronModuleKey.INVOICES,
                VeltronModuleKey.REPORTS,
                VeltronModuleKey.MESSAGES
            )
        }
    }

    fun defaultCsvForSector(sectorCode: String?): String =
        defaultModulesForSector(sectorCode).joinToString(",") { it.id }

    fun parseCsv(csv: String): Set<VeltronModuleKey> {
        if (csv.isBlank()) return emptySet()
        val parsed = csv.split(",")
            .mapNotNull { token -> VeltronModuleKey.entries.firstOrNull { it.id.equals(token.trim(), ignoreCase = true) } }
            .toMutableSet()
        parsed.add(VeltronModuleKey.HOME)
        parsed.add(VeltronModuleKey.MESSAGES)
        return parsed
    }

    fun resolveCompanyModules(workspace: CompanyWorkspaceEntity?): Set<VeltronModuleKey> {
        if (workspace == null) return VeltronModuleKey.entries.toSet()
        val custom = parseCsv(workspace.enabledModulesCsv)
        return if (custom.isNotEmpty()) custom else defaultModulesForSector(workspace.sectorCode)
    }

    fun isPermittedByRole(key: VeltronModuleKey, perms: RolePermissions): Boolean = when (key) {
        VeltronModuleKey.HOME, VeltronModuleKey.MESSAGES -> true
        VeltronModuleKey.FINANCE, VeltronModuleKey.ACCOUNTING, VeltronModuleKey.INVOICES ->
            perms.canViewFinance
        VeltronModuleKey.HR -> perms.canManageHR || perms.canManagePayroll || perms.canManageUsers
        VeltronModuleKey.WORKERS -> perms.canManageHR || perms.canAddEmployee || perms.canCreateTask || perms.canManageUsers
        VeltronModuleKey.STOCK -> perms.canManageWarehouse || perms.canViewFinance || perms.canAddProject
        VeltronModuleKey.EQUIPMENT -> perms.canAddEquipment || perms.canReportFault || perms.canManageWorkshop
        VeltronModuleKey.TRANSPORT -> perms.canManageTransport || perms.canManageUsers || perms.canAddProject
        VeltronModuleKey.MAINTENANCE -> perms.canManageWorkshop || perms.canReportFault || perms.canAddEquipment
        VeltronModuleKey.PURCHASES -> perms.canManageWarehouse || perms.canViewFinance || perms.canAddExpense
        VeltronModuleKey.SUPPLIERS, VeltronModuleKey.CLIENTS ->
            perms.canViewFinance || perms.canAddProject || perms.canManageWarehouse
        VeltronModuleKey.PROJECTS, VeltronModuleKey.REPORTS ->
            perms.roleName != "العامل"
    }

    fun visibleModulesFor(
        workspace: CompanyWorkspaceEntity?,
        perms: RolePermissions
    ): List<VeltronModuleKey> {
        val companyEnabled = resolveCompanyModules(workspace)
        return VeltronModuleKey.entries.filter { key ->
            key in companyEnabled && isPermittedByRole(key, perms)
        }
    }
}

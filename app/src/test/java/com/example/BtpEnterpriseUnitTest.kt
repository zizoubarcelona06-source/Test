package com.example

import com.example.core.sector.VeltronModuleKey
import com.example.core.sector.VeltronModuleRegistry
import com.example.core.security.RolePermissionPolicy
import com.example.core.update.AppUpdateHelper
import com.example.core.update.RemoteReleaseInfo
import com.example.core.util.CurrencyAndWordsHelper
import com.example.data.local.entity.CompanyWorkspaceEntity
import com.example.data.local.entity.EmployeeEntity
import com.example.data.local.entity.InvoiceEntity
import com.example.data.local.entity.PayrollBatchEntity
import com.example.data.local.entity.PayrollWorkerItemEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BtpEnterpriseUnitTest {

    @Test
    fun currency_dinar_and_centimes_never_mix() {
        assertEquals(100_000L, CurrencyAndWordsHelper.dinarsToCentimes(1000.0))
        assertEquals(1000.0, CurrencyAndWordsHelper.centimesToDinars(100_000L), 0.001)

        val dzdFormatted = CurrencyAndWordsHelper.formatMoneyExplicit(12500.0, "د.ج")
        assertTrue(dzdFormatted.contains("12,500 د.ج"))
        assertFalse(dzdFormatted.contains("سنتيم"))

        val dzdWithSub = CurrencyAndWordsHelper.formatMoneyExplicit(12500.50, "DZD")
        assertTrue(dzdWithSub.contains("12,500 د.ج"))
        assertTrue(dzdWithSub.contains("50 سنتيم"))

        val ctsFormatted = CurrencyAndWordsHelper.formatMoneyExplicit(25000.0, "سنتيم")
        assertEquals("25,000 سنتيم", ctsFormatted)
    }

    @Test
    fun currency_conversion_and_arabic_words_work() {
        val rates = CurrencyAndWordsHelper.defaultCurrencies
        val dzdToCts = CurrencyAndWordsHelper.convertAmount(500.0, "DZD", "CTS", rates)
        assertEquals(50_000.0, dzdToCts, 0.01)

        val eurToDzd = CurrencyAndWordsHelper.convertAmount(100.0, "EUR", "DZD", rates)
        assertEquals(14_500.0, eurToDzd, 0.01)

        val words = CurrencyAndWordsHelper.amountToArabicWords(2500.0, "د.ج")
        assertTrue(words.contains("ألفان"))
        assertTrue(words.contains("خمسمائة"))
        assertTrue(words.contains("ديناراً جزائرياً"))
    }

    @Test
    fun rbac_roles_and_legacy_aliases_enforce_least_privilege() {
        assertEquals("المدير العام", RolePermissionPolicy.normalizeRole("مدير عام"))
        assertEquals("مدير المشروع", RolePermissionPolicy.normalizeRole("مدير مشاريع"))
        assertEquals("المحاسب", RolePermissionPolicy.normalizeRole("محاسب مالي"))
        assertEquals("مسؤول الورشة", RolePermissionPolicy.normalizeRole("مهندس موقع"))

        val admin = RolePermissionPolicy.permissionsFor("المدير العام")
        assertTrue(admin.canManageUsers)
        assertTrue(admin.canApproveFinance)
        assertTrue(admin.canBackupRestore)
        assertTrue(admin.canManagePayroll)

        val accountant = RolePermissionPolicy.permissionsFor("المحاسب")
        assertTrue(accountant.canViewFinance)
        assertTrue(accountant.canApproveFinance)
        assertTrue(accountant.canManagePayroll)
        assertFalse(accountant.canManageUsers)
        assertFalse(accountant.canBackupRestore)

        val storekeeper = RolePermissionPolicy.permissionsFor("مسؤول المخازن")
        assertTrue(storekeeper.canManageWarehouse)
        assertFalse(storekeeper.canViewFinance)
        assertFalse(storekeeper.canManagePayroll)

        val worker = RolePermissionPolicy.permissionsFor("العامل")
        assertTrue(worker.canReportFault)
        assertTrue(worker.canSendMessage)
        assertFalse(worker.canViewFinance)
        assertFalse(worker.canEditRecords)
        assertFalse(worker.canDeleteRecords)
    }

    @Test
    fun employee_wage_modes_and_net_payable_calculate_accurately() {
        val dailyWorker = EmployeeEntity(
            fullName = "أحمد بن علي",
            role = "بناء",
            phone = "0550000001",
            nationalId = "1001",
            dailyWage = 3000.0,
            assignedSiteName = "ورشة 1",
            hireDate = "2026-01-01",
            wageType = "يومي",
            workedDays = 22,
            advancesTotal = 10000.0,
            bonusesTotal = 5000.0,
            deductionsTotal = 2000.0
        )
        assertEquals(66000.0, dailyWorker.estimatedMonthlyGross, 0.01)
        assertEquals(59000.0, dailyWorker.estimatedNetPayable, 0.01)

        val hourlyWorker = dailyWorker.copy(
            wageType = "ساعي",
            workedHours = 160.0,
            hourlyRate = 500.0,
            advancesTotal = 0.0,
            bonusesTotal = 0.0,
            deductionsTotal = 0.0
        )
        assertEquals(80000.0, hourlyWorker.estimatedMonthlyGross, 0.01)

        val monthlyWorker = dailyWorker.copy(
            wageType = "شهري",
            monthlySalary = 75000.0,
            advancesTotal = 90000.0
        )
        assertEquals(75000.0, monthlyWorker.estimatedMonthlyGross, 0.01)
        assertEquals(0.0, monthlyWorker.estimatedNetPayable, 0.01)
    }

    @Test
    fun payroll_and_invoice_remaining_amounts_never_go_negative() {
        val batch = PayrollBatchEntity(
            operationNumber = "PAY-2026-0001",
            periodLabel = "2026-12",
            netPayable = 150_000.0,
            paidAmount = 60_000.0,
            dueDate = "2026-12-30"
        )
        assertEquals(90_000.0, batch.remainingAmount, 0.01)

        val item = PayrollWorkerItemEntity(
            batchId = 1L,
            employeeId = 1L,
            employeeName = "سعيد",
            role = "كهربائي",
            netDue = 45_000.0,
            paidAmount = 50_000.0
        )
        assertEquals(0.0, item.remainingAmount, 0.01)

        val invoice = InvoiceEntity(
            invoiceNumber = "INV-101",
            type = "فاتورة عميل",
            partyName = "شركة الأفق",
            projectName = "مجمع الياسمين",
            totalAmount = 500_000.0,
            paidAmount = 200_000.0,
            issueDate = "2026-12-01",
            dueDate = "2026-12-31",
            status = "مدفوعة جزئياً"
        )
        assertEquals(300_000.0, invoice.remainingAmount, 0.01)
    }

    @Test
    fun app_update_helper_normalizes_urls_and_compares_versions() {
        assertEquals(
            "https://api.github.com/repos/zizou/BtpManager/releases/latest",
            AppUpdateHelper.normalizeFeedUrl("zizou/BtpManager")
        )
        assertEquals(
            "https://api.github.com/repos/zizou/BtpManager/releases/latest",
            AppUpdateHelper.normalizeFeedUrl("https://github.com/zizou/BtpManager")
        )
        assertEquals("", AppUpdateHelper.normalizeFeedUrl("http://insecure.example.com/version.json"))
        assertTrue(AppUpdateHelper.isSafeExternalUrl("https://github.com/zizou/BtpManager/releases"))
        assertFalse(AppUpdateHelper.isSafeExternalUrl("javascript:alert(1)"))

        assertTrue(AppUpdateHelper.compareSemver("v2.1.0", "2.0") > 0)
        assertEquals(0, AppUpdateHelper.compareSemver("v2.0", "2.0.0"))
        assertTrue(AppUpdateHelper.compareSemver("1.9", "2.0") < 0)

        val release = RemoteReleaseInfo(
            versionCode = 3,
            versionName = "2.1",
            changelog = "تحديث",
            downloadUrl = "https://github.com/zizou/BtpManager/releases/download/v2.1/app.apk",
            releasePageUrl = "https://github.com/zizou/BtpManager/releases/tag/v2.1"
        )
        assertTrue(AppUpdateHelper.isUpdateAvailable(release, currentVersionCode = 2, currentVersionName = "2.0"))
        assertFalse(AppUpdateHelper.isUpdateAvailable(release.copy(versionCode = 2, versionName = "2.0"), currentVersionCode = 2, currentVersionName = "2.0"))
    }

    @Test
    fun veltron_module_registry_hides_unrelated_sector_modules_and_enforces_rbac() {
        val adminPerms = RolePermissionPolicy.permissionsFor("المدير العام")
        val workerPerms = RolePermissionPolicy.permissionsFor("العامل")

        val transportWorkspace = CompanyWorkspaceEntity(
            id = "comp_trp",
            name = "نقل سريع",
            sectorCode = "TRANSPORT",
            enabledModulesCsv = VeltronModuleRegistry.defaultCsvForSector("TRANSPORT")
        )
        val transportModules = VeltronModuleRegistry.visibleModulesFor(transportWorkspace, adminPerms)
        assertTrue(VeltronModuleKey.TRANSPORT in transportModules)
        assertFalse(VeltronModuleKey.STOCK in transportModules)
        assertFalse(VeltronModuleKey.EQUIPMENT in transportModules)

        val electricityWorkspace = CompanyWorkspaceEntity(
            id = "comp_elec",
            name = "كهرباء الجنوب",
            sectorCode = "ELECTRICITY",
            enabledModulesCsv = VeltronModuleRegistry.defaultCsvForSector("ELECTRICITY")
        )
        val elecAdminModules = VeltronModuleRegistry.visibleModulesFor(electricityWorkspace, adminPerms)
        assertTrue(VeltronModuleKey.EQUIPMENT in elecAdminModules)
        assertFalse(VeltronModuleKey.TRANSPORT in elecAdminModules)

        val elecWorkerModules = VeltronModuleRegistry.visibleModulesFor(electricityWorkspace, workerPerms)
        assertTrue(VeltronModuleKey.HOME in elecWorkerModules)
        assertTrue(VeltronModuleKey.MESSAGES in elecWorkerModules)
        assertFalse(VeltronModuleKey.FINANCE in elecWorkerModules)
        assertFalse(VeltronModuleKey.ACCOUNTING in elecWorkerModules)
        assertFalse(VeltronModuleKey.INVOICES in elecWorkerModules)
    }
}

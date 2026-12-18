package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance_logs")
data class WorkerAttendanceLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val employeeId: Long,
    val employeeName: String,
    val date: String,
    val status: String = "حاضر", // حاضر | غائب | متأخر | إجازة
    val hoursWorked: Double = 8.0,
    val overtimeHours: Double = 0.0,
    val siteName: String = "",
    val projectName: String = "",
    val notes: String = "",
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "worker_transactions")
data class WorkerTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val employeeId: Long,
    val employeeName: String,
    val type: String, // ADVANCE | BONUS | DEDUCTION | DEBT | TRANSFER | REVIEW | PAYMENT
    val amount: Double = 0.0,
    val currency: String = "د.ج",
    val date: String,
    val description: String,
    val projectName: String = "",
    val siteName: String = "",
    val approvedBy: String = "",
    val rewardPointsDelta: Int = 0,
    val ratingScore: Double = 0.0,
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "payroll_batches")
data class PayrollBatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val operationNumber: String, // PAY-2026-0001
    val periodLabel: String, // e.g. 2026-12 أو 2026-12-01..15
    val projectName: String = "",
    val workersCount: Int = 0,
    val totalGrossWages: Double = 0.0,
    val totalAdvancesDeducted: Double = 0.0,
    val totalDeductions: Double = 0.0,
    val totalBonuses: Double = 0.0,
    val netPayable: Double = 0.0,
    val paidAmount: Double = 0.0,
    val currency: String = "د.ج",
    val dueDate: String,
    val approvedBy: String = "",
    val approvedAt: Long? = null,
    val status: String = "مستحق", // مستحق | مدفوع جزئياً | مدفوع بالكامل | متأخر | ملغى
    val notes: String = "",
    val ledgerLinked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val companyId: String = DEFAULT_COMPANY_ID
) {
    val remainingAmount: Double
        get() = (netPayable - paidAmount).coerceAtLeast(0.0)
}

@Entity(tableName = "payroll_items")
data class PayrollWorkerItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val batchId: Long,
    val employeeId: Long,
    val employeeName: String,
    val role: String,
    val wageType: String = "يومي",
    val baseRate: Double = 0.0,
    val workedDays: Int = 0,
    val workedHours: Double = 0.0,
    val grossWage: Double = 0.0,
    val advancesDeducted: Double = 0.0,
    val deductionsAmount: Double = 0.0,
    val bonusesAmount: Double = 0.0,
    val netDue: Double = 0.0,
    val paidAmount: Double = 0.0,
    val status: String = "مستحق",
    val companyId: String = DEFAULT_COMPANY_ID
) {
    val remainingAmount: Double
        get() = (netDue - paidAmount).coerceAtLeast(0.0)
}

@Entity(tableName = "payroll_payments")
data class PayrollPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val batchId: Long,
    val operationNumber: String,
    val amount: Double,
    val currency: String = "د.ج",
    val paymentMethod: String, // نقداً | صك | تحويل بنكي | دفع إلكتروني
    val referenceNumber: String = "",
    val paymentDate: String,
    val paidBy: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "equipment_maintenance_logs")
data class EquipmentMaintenanceLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val equipmentId: Long,
    val equipmentName: String,
    val maintenanceType: String, // صيانة دورية | صيانة وقائية | صيانة تصحيحية
    val faultDescription: String = "",
    val sparePartsUsed: String = "",
    val repairCost: Double = 0.0,
    val currency: String = "د.ج",
    val technicianOrWorkshop: String = "",
    val entryDate: String,
    val exitDate: String = "",
    val nextScheduledDate: String = "",
    val status: String = "قيد الإصلاح", // قيد الإصلاح | مكتمل | مجدول
    val notes: String = "",
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "warehouses")
data class WarehouseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String = "مخزن", // مخزن | ورشة إصلاح
    val location: String = "",
    val managerName: String = "",
    val capacityNote: String = "",
    val isActive: Boolean = true,
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "equipment_movements")
data class EquipmentMovementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val equipmentId: Long,
    val equipmentName: String,
    val movementType: String, // دخول | خروج | إعارة | نقل مشروع | إرسال للورشة
    val fromLocation: String = "",
    val toLocation: String = "",
    val projectName: String = "",
    val custodianName: String = "",
    val movementDate: String,
    val notes: String = "",
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val plateNumber: String,
    val vehicleType: String, // شاحنة نقل المواد | شاحنة صغيرة | سيارة إدارية | حافلة | مركبة نقل العمال | معدة نقل ثقيلة
    val brandModel: String = "",
    val driverName: String = "",
    val assignedProjectName: String = "",
    val status: String = "في الخدمة",
    val purchaseCost: Double = 0.0,
    val insuranceCost: Double = 0.0,
    val insuranceExpiry: String = "",
    val fuelCostTotal: Double = 0.0,
    val maintenanceCostTotal: Double = 0.0,
    val repairCostTotal: Double = 0.0,
    val sparePartsCostTotal: Double = 0.0,
    val odometerKm: Double = 0.0,
    val currency: String = "د.ج",
    val notes: String = "",
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "vehicle_trip_logs")
data class VehicleTripLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val vehicleName: String,
    val date: String,
    val origin: String = "",
    val destination: String = "",
    val projectName: String = "",
    val driverName: String = "",
    val distanceKm: Double = 0.0,
    val fuelCost: Double = 0.0,
    val tripExpense: Double = 0.0,
    val tripRevenueOrCost: Double = 0.0,
    val currency: String = "د.ج",
    val notes: String = "",
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "site_daily_logs")
data class SiteDailyLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val siteId: Long? = null,
    val siteName: String = "",
    val projectName: String = "",
    val date: String,
    val weather: String = "مشمس",
    val workersPresent: Int = 0,
    val progressPercent: Int = 0,
    val summary: String,
    val photoUri: String = "",
    val authorName: String = "",
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "project_tenders")
data class ProjectTenderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tenderNumber: String,
    val title: String,
    val clientName: String,
    val offeredPrice: Double = 0.0,
    val estimatedCost: Double = 0.0,
    val currency: String = "د.ج",
    val status: String = "قيد الدراسة", // قيد الدراسة | عرض مقدم | صفقة فائزة | مرفوض
    val submissionDate: String,
    val notes: String = "",
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "financial_ledger")
data class FinancialLedgerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val operationNumber: String, // OP-2026-0001
    val operationType: String, // INCOME | EXPENSE | PAYROLL | ASSET_PURCHASE | MAINTENANCE | TRANSPORT | DEBT | TAX
    val category: String,
    val title: String,
    val amount: Double,
    val currency: String = "د.ج",
    val exchangeRate: Double = 1.0,
    val baseAmount: Double = amount,
    val projectName: String = "",
    val department: String = "",
    val beneficiaryOrSupplier: String = "",
    val recordedBy: String = "",
    val approvedBy: String = "",
    val date: String,
    val paymentMethod: String = "نقداً",
    val paymentStatus: String = "مدفوع",
    val documentRef: String = "",
    val isApproved: Boolean = false,
    val sourceKey: String = "", // prevents duplicate financial calculations (e.g. EXPENSE:12, PAYROLL_PAY:5)
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "financial_audit_logs")
data class FinancialAuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ledgerId: Long,
    val operationNumber: String,
    val actionType: String, // CREATE | UPDATE | APPROVE | PAYMENT | BLOCKED_DELETE
    val modifiedBy: String,
    val modifiedAt: Long = System.currentTimeMillis(),
    val reason: String,
    val previousSummary: String = "",
    val newSummary: String = "",
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "currency_rates")
data class CurrencyRateEntity(
    @PrimaryKey val code: String, // DZD, EUR, USD, SAR, MAD, TND, AED, GBP
    val nameAr: String,
    val symbol: String,
    val rateToDzd: Double,
    val source: String = "البنك المركزي / سعر مرجعي",
    val updatedAt: String
)

@Entity(tableName = "stock_movements")
data class StockMovementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val materialId: Long,
    val materialName: String,
    val movementType: String, // PURCHASE_IN | PROJECT_ISSUE | RETURN | DAMAGE_LOSS
    val quantity: Double,
    val unit: String,
    val unitPrice: Double = 0.0,
    val totalValue: Double = quantity * unitPrice,
    val projectName: String = "",
    val supplierName: String = "",
    val warehouseName: String = "",
    val date: String,
    val recordedBy: String = "",
    val notes: String = "",
    val ledgerLinked: Boolean = false,
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "purchase_orders")
data class PurchaseOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderNumber: String,
    val supplierName: String,
    val projectName: String = "",
    val materialId: Long? = null,
    val materialName: String,
    val quantity: Double,
    val unit: String = "قطعة",
    val unitPrice: Double,
    val totalAmount: Double = quantity * unitPrice,
    val paidAmount: Double = 0.0,
    val currency: String = "د.ج",
    val paymentMethod: String = "نقداً",
    val orderDate: String,
    val status: String = "مكتمل", // مكتمل | مستلم جزئياً | قيد الانتظار | ملغى
    val notes: String = "",
    val companyId: String = DEFAULT_COMPANY_ID
)

@Entity(tableName = "professional_document_requests")
data class ProfessionalDocumentRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val requestNumber: String,
    val employeeId: Long,
    val employeeName: String,
    val professionalCode: String = "",
    val documentType: String, // شهادة العمل | شهادة الأجر | كشف الراتب | شهادة الخبرة | شهادة العمل في مشروع | شهادة العمل عند انتهاء العلاقة المهنية
    val projectName: String = "",
    val status: String = "قيد المراجعة", // قيد المراجعة | مصادق عليه | مرفوض
    val requestedBy: String = "",
    val requestedAt: Long = System.currentTimeMillis(),
    val approvedBy: String = "",
    val approvedAt: Long? = null,
    val rejectionReason: String = "",
    val pdfFilePath: String = "",
    val notes: String = "",
    val companyId: String = DEFAULT_COMPANY_ID
)


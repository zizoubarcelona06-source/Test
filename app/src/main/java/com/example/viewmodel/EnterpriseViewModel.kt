package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.util.BackupRestoreManager
import com.example.core.util.BackupSummary
import com.example.core.util.Formatters
import com.example.data.local.BtpDatabase
import com.example.data.local.entity.CurrencyRateEntity
import com.example.data.local.entity.EmployeeEntity
import com.example.data.local.entity.EquipmentEntity
import com.example.data.local.entity.EquipmentMaintenanceLogEntity
import com.example.data.local.entity.EquipmentMovementEntity
import com.example.data.local.entity.FinancialAuditLogEntity
import com.example.data.local.entity.FinancialLedgerEntity
import com.example.data.local.entity.PayrollBatchEntity
import com.example.data.local.entity.PayrollPaymentEntity
import com.example.data.local.entity.PayrollWorkerItemEntity
import com.example.data.local.entity.ProfessionalDocumentRequestEntity
import com.example.data.local.entity.ProjectTenderEntity
import com.example.data.local.entity.PurchaseOrderEntity
import com.example.data.local.entity.SiteDailyLogEntity
import com.example.data.local.entity.StockMovementEntity
import com.example.data.local.entity.VehicleEntity
import com.example.data.local.entity.VehicleTripLogEntity
import com.example.data.local.entity.WarehouseEntity
import com.example.data.local.entity.WorkerAttendanceLogEntity
import com.example.data.local.entity.WorkerTransactionEntity
import com.example.data.repository.BtpRepository
import com.example.data.repository.ExtendedOperationsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class EnterpriseViewModel(
    private val baseRepository: BtpRepository,
    private val extendedRepo: ExtendedOperationsRepository,
    private val db: BtpDatabase
) : ViewModel() {

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    val attendanceLogs: StateFlow<List<WorkerAttendanceLogEntity>> = extendedRepo.attendanceLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workerTransactions: StateFlow<List<WorkerTransactionEntity>> = extendedRepo.workerTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val payrollBatches: StateFlow<List<PayrollBatchEntity>> = extendedRepo.payrollBatches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val payrollItems: StateFlow<List<PayrollWorkerItemEntity>> = extendedRepo.payrollItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val payrollPayments: StateFlow<List<PayrollPaymentEntity>> = extendedRepo.payrollPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val maintenanceLogs: StateFlow<List<EquipmentMaintenanceLogEntity>> = extendedRepo.maintenanceLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val warehouses: StateFlow<List<WarehouseEntity>> = extendedRepo.warehouses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val equipmentMovements: StateFlow<List<EquipmentMovementEntity>> = extendedRepo.equipmentMovements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vehicles: StateFlow<List<VehicleEntity>> = extendedRepo.vehicles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vehicleTrips: StateFlow<List<VehicleTripLogEntity>> = extendedRepo.vehicleTrips
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val siteDailyLogs: StateFlow<List<SiteDailyLogEntity>> = extendedRepo.siteDailyLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val projectTenders: StateFlow<List<ProjectTenderEntity>> = extendedRepo.projectTenders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val financialLedger: StateFlow<List<FinancialLedgerEntity>> = extendedRepo.financialLedger
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val financialAuditLogs: StateFlow<List<FinancialAuditLogEntity>> = extendedRepo.financialAuditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currencyRates: StateFlow<List<CurrencyRateEntity>> = extendedRepo.currencyRates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stockMovements: StateFlow<List<StockMovementEntity>> = extendedRepo.stockMovements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val purchaseOrders: StateFlow<List<PurchaseOrderEntity>> = extendedRepo.purchaseOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val documentRequests: StateFlow<List<ProfessionalDocumentRequestEntity>> = extendedRepo.documentRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    // --- HR & Payroll ---
    fun recordAttendance(
        employee: EmployeeEntity,
        status: String,
        hoursWorked: Double,
        overtimeHours: Double = 0.0,
        notes: String = ""
    ) {
        viewModelScope.launch {
            extendedRepo.recordWorkerAttendance(
                employee = employee,
                status = status,
                hoursWorked = hoursWorked,
                overtimeHours = overtimeHours,
                notes = notes
            )
            _feedbackMessage.value = "تم تسجيل $status لـ ${employee.fullName}"
        }
    }

    fun recordWorkerTransaction(
        employee: EmployeeEntity,
        type: String,
        amount: Double,
        description: String,
        newProjectName: String = employee.assignedProjectName,
        newSiteName: String = employee.assignedSiteName,
        approvedBy: String = "",
        rewardPointsDelta: Int = 0,
        ratingScore: Double = employee.performanceRating
    ) {
        viewModelScope.launch {
            extendedRepo.recordWorkerTransaction(
                employee = employee,
                type = type,
                amount = amount,
                description = description,
                newProjectName = newProjectName,
                newSiteName = newSiteName,
                approvedBy = approvedBy,
                rewardPointsDelta = rewardPointsDelta,
                ratingScore = ratingScore
            )
            _feedbackMessage.value = "تم تحديث ملف العامل ${employee.fullName}"
        }
    }

    fun generatePayrollBatch(
        periodLabel: String,
        projectFilter: String,
        dueDate: String,
        approvedBy: String,
        currency: String,
        notes: String = ""
    ) {
        viewModelScope.launch {
            val res = extendedRepo.generatePayrollBatch(
                periodLabel = periodLabel,
                projectFilter = projectFilter,
                dueDate = dueDate,
                approvedBy = approvedBy,
                currency = currency,
                notes = notes
            )
            _feedbackMessage.value = res.fold(
                onSuccess = { "تم إنشاء كشف المستحقات ${it.operationNumber} (${it.workersCount} عمال)" },
                onFailure = { it.message ?: "تعذر إنشاء كشف الأجور" }
            )
        }
    }

    fun recordPayrollPayment(
        batch: PayrollBatchEntity,
        amount: Double,
        paymentMethod: String,
        referenceNumber: String,
        paidBy: String,
        notes: String = ""
    ) {
        viewModelScope.launch {
            val res = extendedRepo.recordPayrollPayment(
                batch = batch,
                amount = amount,
                paymentMethod = paymentMethod,
                referenceNumber = referenceNumber,
                paidBy = paidBy,
                notes = notes
            )
            _feedbackMessage.value = res.fold(
                onSuccess = { "تم تسجيل دفعة بمبلغ $amount ${batch.currency} (الحالة: ${it.status})" },
                onFailure = { it.message ?: "فشل تسجيل الدفعة" }
            )
        }
    }

    fun updatePayrollStatus(batch: PayrollBatchEntity, status: String) {
        viewModelScope.launch {
            extendedRepo.updatePayrollBatchStatus(batch, status)
            _feedbackMessage.value = "تم تحديث حالة المستحق إلى: $status"
        }
    }

    // --- Equipment, Maintenance, Warehouses ---
    fun saveEquipmentWithFinance(
        equipment: EquipmentEntity,
        recordPurchaseExpense: Boolean,
        recordedBy: String
    ) {
        viewModelScope.launch {
            extendedRepo.saveEquipmentWithAutoFinance(equipment, recordPurchaseExpense, recordedBy)
            _feedbackMessage.value = if (recordPurchaseExpense && equipment.purchasePrice > 0) {
                "تم حفظ الآلة وتسجيل قيمتها في السجل المالي والمصاريف تلقائياً"
            } else {
                "تم حفظ بيانات الآلة بنجاح"
            }
        }
    }

    fun recordMaintenance(log: EquipmentMaintenanceLogEntity, recordedBy: String) {
        viewModelScope.launch {
            extendedRepo.recordEquipmentMaintenance(log, recordedBy)
            _feedbackMessage.value = "تم تسجيل عملية ${log.maintenanceType} لـ ${log.equipmentName}"
        }
    }

    fun saveWarehouse(warehouse: WarehouseEntity) {
        viewModelScope.launch {
            extendedRepo.saveWarehouse(warehouse)
            _feedbackMessage.value = "تم حفظ ${warehouse.type}: ${warehouse.name}"
        }
    }

    fun recordMovement(movement: EquipmentMovementEntity) {
        viewModelScope.launch {
            extendedRepo.recordEquipmentMovement(movement)
            _feedbackMessage.value = "تم تسجيل حركة (${movement.movementType}) لـ ${movement.equipmentName}"
        }
    }

    // --- Transport & Vehicles ---
    fun saveVehicle(vehicle: VehicleEntity) {
        viewModelScope.launch {
            extendedRepo.saveVehicle(vehicle)
            _feedbackMessage.value = "تم حفظ المركبة: ${vehicle.name}"
        }
    }

    fun deleteVehicle(vehicle: VehicleEntity) {
        viewModelScope.launch {
            extendedRepo.deleteVehicle(vehicle)
        }
    }

    fun recordVehicleTrip(trip: VehicleTripLogEntity, recordedBy: String) {
        viewModelScope.launch {
            extendedRepo.recordVehicleTrip(trip, recordedBy)
            _feedbackMessage.value = "تم تسجيل الرحلة وتحديث عداد المسافة والمصاريف المالية"
        }
    }

    // --- Projects: Daily Logs & Tenders ---
    fun saveSiteDailyLog(log: SiteDailyLogEntity) {
        viewModelScope.launch {
            extendedRepo.saveSiteDailyLog(log)
            _feedbackMessage.value = "تم حفظ التقرير اليومي للورشة (${log.date})"
        }
    }

    fun saveProjectTender(tender: ProjectTenderEntity) {
        viewModelScope.launch {
            extendedRepo.saveProjectTender(tender)
            _feedbackMessage.value = "تم حفظ الصفقة/العرض ${tender.tenderNumber}"
        }
    }

    fun deleteProjectTender(tender: ProjectTenderEntity) {
        viewModelScope.launch {
            extendedRepo.deleteProjectTender(tender)
        }
    }

    // --- Smart Ledger, Audit & Currencies ---
    fun postManualLedgerEntry(
        operationType: String,
        category: String,
        title: String,
        amount: Double,
        currency: String,
        projectName: String,
        department: String,
        beneficiary: String,
        recordedBy: String,
        paymentMethod: String,
        paymentStatus: String,
        documentRef: String,
        approveNow: Boolean,
        notes: String
    ) {
        viewModelScope.launch {
            val saved = extendedRepo.postToLedger(
                operationType = operationType,
                category = category,
                title = title,
                amount = amount,
                currency = currency,
                projectName = projectName,
                department = department,
                beneficiary = beneficiary,
                recordedBy = recordedBy,
                approvedBy = if (approveNow) recordedBy else "",
                date = Formatters.todayDate(),
                paymentMethod = paymentMethod,
                paymentStatus = paymentStatus,
                documentRef = documentRef,
                isApproved = approveNow,
                notes = notes
            )
            _feedbackMessage.value = "تم تسجيل العملية المالية رقم ${saved.operationNumber}"
        }
    }

    fun approveLedgerEntry(entry: FinancialLedgerEntity, approverName: String) {
        viewModelScope.launch {
            extendedRepo.approveLedgerEntry(entry, approverName)
            _feedbackMessage.value = "تمت المصادقة على ${entry.operationNumber} وحمايتها من الحذف"
        }
    }

    fun editLedgerEntryWithAudit(
        entry: FinancialLedgerEntity,
        newTitle: String,
        newAmount: Double,
        newPaymentStatus: String,
        modifiedBy: String,
        reason: String
    ) {
        viewModelScope.launch {
            val res = extendedRepo.updateLedgerEntryWithAudit(
                entry, newTitle, newAmount, newPaymentStatus, modifiedBy, reason
            )
            _feedbackMessage.value = res.fold(
                onSuccess = { "تم تعديل ${entry.operationNumber} وتوثيق السبب في سجل التعديلات" },
                onFailure = { it.message ?: "تعذر التعديل" }
            )
        }
    }

    fun attemptDeleteLedger(entry: FinancialLedgerEntity, actorName: String) {
        viewModelScope.launch {
            val res = extendedRepo.attemptDeleteLedgerEntry(entry, actorName)
            _feedbackMessage.value = res.fold(
                onSuccess = { "تم حذف المسودة غير المعتمدة" },
                onFailure = { it.message ?: "لا يمكن حذف عملية معتمدة" }
            )
        }
    }

    fun saveCurrencyRate(rate: CurrencyRateEntity) {
        viewModelScope.launch {
            extendedRepo.saveCurrencyRate(rate)
            _feedbackMessage.value = "تم تحديث سعر صرف ${rate.code} (${rate.rateToDzd} د.ج)"
        }
    }

    fun createJsonBackup(context: Context, onComplete: (Result<BackupSummary>) -> Unit) {
        viewModelScope.launch {
            val cid = baseRepository.activeCompanyId.value
            val res = BackupRestoreManager.createFullJsonBackup(context, db, cid)
            res.onSuccess {
                _feedbackMessage.value = "تم إنشاء نسخة احتياطية كاملة (${it.totalRecords} سجل)"
            }.onFailure {
                _feedbackMessage.value = "فشل النسخ الاحتياطي: ${it.message}"
            }
            onComplete(res)
        }
    }

    fun restoreJsonBackup(file: File) {
        viewModelScope.launch {
            val res = BackupRestoreManager.restoreFromBackupFile(db, file)
            _feedbackMessage.value = res.fold(
                onSuccess = { "تم استرجاع $it سجل من النسخة الاحتياطية بنجاح" },
                onFailure = { "فشلت الاستعادة: ${it.message}" }
            )
        }
    }

    // --- Stock Movements Ledger, Purchases & Worker Professional Documents ---
    fun recordStockMovement(
        materialId: Long,
        movementType: String,
        quantity: Double,
        projectName: String = "",
        supplierName: String = "",
        warehouseName: String = "",
        recordedBy: String = "",
        notes: String = ""
    ) {
        viewModelScope.launch {
            val res = extendedRepo.recordStockMovement(
                materialId = materialId,
                movementType = movementType,
                quantity = quantity,
                projectName = projectName,
                supplierName = supplierName,
                warehouseName = warehouseName,
                recordedBy = recordedBy,
                notes = notes
            )
            _feedbackMessage.value = res.fold(
                onSuccess = { "تم تسجيل حركة المخزون (${it.materialName}: ${it.quantity} ${it.unit})" },
                onFailure = { it.message ?: "تعذر تسجيل حركة المخزون" }
            )
        }
    }

    fun savePurchaseOrder(order: PurchaseOrderEntity, recordedBy: String) {
        viewModelScope.launch {
            extendedRepo.savePurchaseOrder(order, recordedBy)
            _feedbackMessage.value = "تم تسجيل طلب الشراء (${order.materialName}) وتحديث المخزون والمالية"
        }
    }

    fun submitDocumentRequest(
        employee: EmployeeEntity,
        documentType: String,
        projectName: String,
        requestedBy: String,
        notes: String = "",
        autoApprove: Boolean = false,
        approverName: String = ""
    ) {
        viewModelScope.launch {
            val saved = extendedRepo.submitDocumentRequest(
                employee = employee,
                documentType = documentType,
                projectName = projectName,
                requestedBy = requestedBy,
                notes = notes,
                autoApprove = autoApprove,
                approverName = approverName
            )
            _feedbackMessage.value = if (autoApprove) {
                "تم إصدار والمصادقة على ${saved.documentType} رقم ${saved.requestNumber}"
            } else {
                "تم إرسال طلب ${saved.documentType} رقم ${saved.requestNumber} للإدارة"
            }
        }
    }

    fun approveDocumentRequest(
        request: ProfessionalDocumentRequestEntity,
        approverName: String,
        pdfPath: String = ""
    ) {
        viewModelScope.launch {
            extendedRepo.approveDocumentRequest(request, approverName, pdfPath)
            _feedbackMessage.value = "تمت المصادقة على الوثيقة ${request.requestNumber}"
        }
    }

    fun rejectDocumentRequest(
        request: ProfessionalDocumentRequestEntity,
        approverName: String,
        reason: String
    ) {
        viewModelScope.launch {
            extendedRepo.rejectDocumentRequest(request, approverName, reason)
            _feedbackMessage.value = "تم رفض الطلب ${request.requestNumber}"
        }
    }
}

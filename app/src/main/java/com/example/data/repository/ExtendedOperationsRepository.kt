package com.example.data.repository

import com.example.core.util.CurrencyAndWordsHelper
import com.example.core.util.Formatters
import com.example.data.local.BtpDatabase
import com.example.data.local.entity.CurrencyRateEntity
import com.example.data.local.entity.DEFAULT_COMPANY_ID
import com.example.data.local.entity.EmployeeEntity
import com.example.data.local.entity.EquipmentEntity
import com.example.data.local.entity.EquipmentMaintenanceLogEntity
import com.example.data.local.entity.EquipmentMovementEntity
import com.example.data.local.entity.ExpenseEntity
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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class ExtendedOperationsRepository(
    private val db: BtpDatabase,
    private val activeCompanyId: StateFlow<String>,
    private val onSyncRecord: suspend (entityType: String, entityId: Long, op: String, summary: String) -> Unit
) {

    // Reactive streams scoped to active company
    val attendanceLogs: Flow<List<WorkerAttendanceLogEntity>> = activeCompanyId.flatMapLatest {
        db.workerAttendanceDao().observeByCompany(it)
    }
    val workerTransactions: Flow<List<WorkerTransactionEntity>> = activeCompanyId.flatMapLatest {
        db.workerTransactionDao().observeByCompany(it)
    }
    val payrollBatches: Flow<List<PayrollBatchEntity>> = activeCompanyId.flatMapLatest {
        db.payrollBatchDao().observeByCompany(it)
    }
    val payrollItems: Flow<List<PayrollWorkerItemEntity>> = activeCompanyId.flatMapLatest {
        db.payrollWorkerItemDao().observeByCompany(it)
    }
    val payrollPayments: Flow<List<PayrollPaymentEntity>> = activeCompanyId.flatMapLatest {
        db.payrollPaymentDao().observeByCompany(it)
    }
    val maintenanceLogs: Flow<List<EquipmentMaintenanceLogEntity>> = activeCompanyId.flatMapLatest {
        db.equipmentMaintenanceDao().observeByCompany(it)
    }
    val warehouses: Flow<List<WarehouseEntity>> = activeCompanyId.flatMapLatest {
        db.warehouseDao().observeByCompany(it)
    }
    val equipmentMovements: Flow<List<EquipmentMovementEntity>> = activeCompanyId.flatMapLatest {
        db.equipmentMovementDao().observeByCompany(it)
    }
    val vehicles: Flow<List<VehicleEntity>> = activeCompanyId.flatMapLatest {
        db.vehicleDao().observeByCompany(it)
    }
    val vehicleTrips: Flow<List<VehicleTripLogEntity>> = activeCompanyId.flatMapLatest {
        db.vehicleTripLogDao().observeByCompany(it)
    }
    val siteDailyLogs: Flow<List<SiteDailyLogEntity>> = activeCompanyId.flatMapLatest {
        db.siteDailyLogDao().observeByCompany(it)
    }
    val projectTenders: Flow<List<ProjectTenderEntity>> = activeCompanyId.flatMapLatest {
        db.projectTenderDao().observeByCompany(it)
    }
    val financialLedger: Flow<List<FinancialLedgerEntity>> = activeCompanyId.flatMapLatest {
        db.financialLedgerDao().observeByCompany(it)
    }
    val financialAuditLogs: Flow<List<FinancialAuditLogEntity>> = activeCompanyId.flatMapLatest {
        db.financialAuditLogDao().observeByCompany(it)
    }
    val currencyRates: Flow<List<CurrencyRateEntity>> = db.currencyRateDao().observeAll()

    val stockMovements: Flow<List<StockMovementEntity>> = activeCompanyId.flatMapLatest {
        db.stockMovementDao().observeByCompany(it)
    }
    val purchaseOrders: Flow<List<PurchaseOrderEntity>> = activeCompanyId.flatMapLatest {
        db.purchaseOrderDao().observeByCompany(it)
    }
    val documentRequests: Flow<List<ProfessionalDocumentRequestEntity>> = activeCompanyId.flatMapLatest {
        db.professionalDocumentRequestDao().observeByCompany(it)
    }

    fun observeAttendanceForEmployee(employeeId: Long): Flow<List<WorkerAttendanceLogEntity>> =
        db.workerAttendanceDao().observeForEmployee(employeeId)

    fun observeTransactionsForEmployee(employeeId: Long): Flow<List<WorkerTransactionEntity>> =
        db.workerTransactionDao().observeForEmployee(employeeId)

    fun observePayrollItemsForEmployee(employeeId: Long): Flow<List<PayrollWorkerItemEntity>> =
        db.payrollWorkerItemDao().observeForEmployee(employeeId)

    fun observeMaintenanceForEquipment(equipmentId: Long): Flow<List<EquipmentMaintenanceLogEntity>> =
        db.equipmentMaintenanceDao().observeForEquipment(equipmentId)

    fun observeMovementsForEquipment(equipmentId: Long): Flow<List<EquipmentMovementEntity>> =
        db.equipmentMovementDao().observeForEquipment(equipmentId)

    fun observeTripsForVehicle(vehicleId: Long): Flow<List<VehicleTripLogEntity>> =
        db.vehicleTripLogDao().observeForVehicle(vehicleId)

    private suspend fun nextOperationNumber(prefix: String): String {
        val cid = activeCompanyId.value
        val count = when (prefix) {
            "PAY" -> db.payrollBatchDao().countByCompany(cid) + 1
            else -> db.financialLedgerDao().countByCompany(cid) + 1
        }
        val year = Formatters.todayDate().take(4).ifBlank { "2026" }
        return String.format(Locale.US, "%s-%s-%04d", prefix, year, count)
    }

    // -------------------------------------------------------------------------
    // HR: Attendance, Advances, Bonuses, Deductions, Transfers, Reviews
    // -------------------------------------------------------------------------
    suspend fun recordWorkerAttendance(
        employee: EmployeeEntity,
        status: String,
        hoursWorked: Double,
        overtimeHours: Double = 0.0,
        date: String = Formatters.todayDate(),
        notes: String = ""
    ) {
        val cid = employee.companyId.ifBlank { activeCompanyId.value }
        val id = db.workerAttendanceDao().insert(
            WorkerAttendanceLogEntity(
                employeeId = employee.id,
                employeeName = employee.fullName,
                date = date,
                status = status,
                hoursWorked = hoursWorked,
                overtimeHours = overtimeHours,
                siteName = employee.assignedSiteName,
                projectName = employee.assignedProjectName,
                notes = notes.trim(),
                companyId = cid
            )
        )
        val updated = when (status) {
            "حاضر" -> employee.copy(
                attendanceStatus = status,
                workedDays = employee.workedDays + 1,
                workedHours = employee.workedHours + hoursWorked + overtimeHours,
                disciplineScore = (employee.disciplineScore + 1).coerceAtMost(100)
            )
            "متأخر" -> employee.copy(
                attendanceStatus = status,
                workedDays = employee.workedDays + 1,
                workedHours = employee.workedHours + hoursWorked,
                lateDays = employee.lateDays + 1,
                disciplineScore = (employee.disciplineScore - 2).coerceAtLeast(0)
            )
            "غائب" -> employee.copy(
                attendanceStatus = status,
                absentDays = employee.absentDays + 1,
                disciplineScore = (employee.disciplineScore - 4).coerceAtLeast(0)
            )
            else -> employee.copy(attendanceStatus = status)
        }
        db.employeeDao().update(updated)
        onSyncRecord("ATTENDANCE", id, "CREATE", "${employee.fullName}: $status")
    }

    suspend fun recordWorkerTransaction(
        employee: EmployeeEntity,
        type: String, // ADVANCE | BONUS | DEDUCTION | DEBT | TRANSFER | REVIEW
        amount: Double,
        description: String,
        newProjectName: String = employee.assignedProjectName,
        newSiteName: String = employee.assignedSiteName,
        approvedBy: String = "",
        rewardPointsDelta: Int = 0,
        ratingScore: Double = employee.performanceRating,
        currency: String = "د.ج",
        date: String = Formatters.todayDate(),
        postAdvanceToLedger: Boolean = true
    ) {
        val cid = employee.companyId.ifBlank { activeCompanyId.value }
        val txId = db.workerTransactionDao().insert(
            WorkerTransactionEntity(
                employeeId = employee.id,
                employeeName = employee.fullName,
                type = type,
                amount = amount,
                currency = currency,
                date = date,
                description = description.trim(),
                projectName = newProjectName,
                siteName = newSiteName,
                approvedBy = approvedBy,
                rewardPointsDelta = rewardPointsDelta,
                ratingScore = ratingScore,
                companyId = cid
            )
        )

        val updatedEmployee = when (type) {
            "ADVANCE" -> employee.copy(advancesTotal = employee.advancesTotal + amount)
            "BONUS" -> employee.copy(
                bonusesTotal = employee.bonusesTotal + amount,
                rewardPoints = (employee.rewardPoints + rewardPointsDelta.coerceAtLeast(10))
            )
            "DEDUCTION" -> employee.copy(
                deductionsTotal = employee.deductionsTotal + amount,
                disciplineScore = (employee.disciplineScore - 3).coerceAtLeast(0)
            )
            "DEBT" -> employee.copy(debtsBalance = employee.debtsBalance + amount)
            "TRANSFER" -> employee.copy(
                assignedProjectName = newProjectName,
                assignedSiteName = newSiteName
            )
            "REVIEW" -> employee.copy(
                performanceRating = ratingScore.coerceIn(1.0, 5.0),
                rewardPoints = (employee.rewardPoints + rewardPointsDelta).coerceAtLeast(0)
            )
            else -> employee
        }
        db.employeeDao().update(updatedEmployee)

        if (type == "ADVANCE" && amount > 0.0 && postAdvanceToLedger) {
            postToLedgerInternal(
                operationType = "PAYROLL",
                category = "أجور العمال",
                title = "تسبيق/سلفة عامل: ${employee.fullName}",
                amount = amount,
                currency = currency,
                projectName = employee.assignedProjectName.ifBlank { employee.assignedSiteName },
                department = "الموارد البشرية",
                beneficiary = employee.fullName,
                recordedBy = approvedBy.ifBlank { "المسؤول" },
                approvedBy = approvedBy,
                date = date,
                paymentMethod = "نقداً",
                paymentStatus = "مدفوع",
                documentRef = "ADV-$txId",
                isApproved = approvedBy.isNotBlank(),
                sourceKey = "WORKER_ADVANCE:$txId",
                notes = description,
                companyId = cid
            )
        }
        onSyncRecord("WORKER_TX", txId, "CREATE", "${employee.fullName} ($type)")
    }

    // -------------------------------------------------------------------------
    // Payroll Batches & Multi-Installment Payments
    // -------------------------------------------------------------------------
    suspend fun generatePayrollBatch(
        periodLabel: String,
        projectFilter: String,
        dueDate: String,
        approvedBy: String,
        currency: String,
        notes: String = ""
    ): Result<PayrollBatchEntity> {
        val cid = activeCompanyId.value
        val allEmployees = db.employeeDao().getAllByCompany(cid).filter { it.isActive }
        val targeted = if (projectFilter.isBlank() || projectFilter == "الكل") {
            allEmployees
        } else {
            allEmployees.filter {
                it.assignedProjectName.equals(projectFilter, ignoreCase = true) ||
                    it.assignedSiteName.equals(projectFilter, ignoreCase = true)
            }
        }
        if (targeted.isEmpty()) {
            return Result.failure(IllegalStateException("لا يوجد عمال نشطون في النطاق المحدد"))
        }

        val opNum = nextOperationNumber("PAY")
        val targetPeriod = periodLabel.trim().ifBlank { Formatters.todayDate().take(7) }
        val existingBatches = db.payrollBatchDao().getAll()
            .filter { it.companyId == cid && it.periodLabel == targetPeriod && it.status != "ملغى" }
        val alreadyBilledEmployeeIds = existingBatches.flatMap { batch ->
            db.payrollWorkerItemDao().getForBatch(batch.id).map { it.employeeId }
        }.toSet()

        val itemsDraft = targeted.map { emp ->
            val gross = emp.estimatedMonthlyGross
            val alreadyBilledInPeriod = emp.id in alreadyBilledEmployeeIds
            val adv = if (alreadyBilledInPeriod) 0.0 else emp.advancesTotal
            val ded = if (alreadyBilledInPeriod) 0.0 else emp.deductionsTotal
            val bon = if (alreadyBilledInPeriod) 0.0 else emp.bonusesTotal
            val net = (gross + bon - adv - ded).coerceAtLeast(0.0)
            val rate = when (emp.wageType) {
                "ساعي" -> if (emp.hourlyRate > 0.0) emp.hourlyRate else emp.dailyWage / 8.0
                "شهري" -> if (emp.monthlySalary > 0.0) emp.monthlySalary else emp.dailyWage * 26.0
                else -> emp.dailyWage
            }
            PayrollWorkerItemEntity(
                batchId = 0L,
                employeeId = emp.id,
                employeeName = emp.fullName,
                role = emp.role,
                wageType = emp.wageType,
                baseRate = rate,
                workedDays = emp.workedDays,
                workedHours = emp.workedHours,
                grossWage = gross,
                advancesDeducted = adv,
                deductionsAmount = ded,
                bonusesAmount = bon,
                netDue = net,
                paidAmount = 0.0,
                status = "مستحق",
                companyId = cid
            )
        }

        val batch = PayrollBatchEntity(
            operationNumber = opNum,
            periodLabel = periodLabel.trim().ifBlank { Formatters.todayDate().take(7) },
            projectName = projectFilter.ifBlank { "كافة المشاريع" },
            workersCount = itemsDraft.size,
            totalGrossWages = itemsDraft.sumOf { it.grossWage },
            totalAdvancesDeducted = itemsDraft.sumOf { it.advancesDeducted },
            totalDeductions = itemsDraft.sumOf { it.deductionsAmount },
            totalBonuses = itemsDraft.sumOf { it.bonusesAmount },
            netPayable = itemsDraft.sumOf { it.netDue },
            paidAmount = 0.0,
            currency = currency.ifBlank { "د.ج" },
            dueDate = dueDate.ifBlank { Formatters.todayDate() },
            approvedBy = approvedBy.trim(),
            approvedAt = if (approvedBy.isNotBlank()) System.currentTimeMillis() else null,
            status = "مستحق",
            notes = notes.trim(),
            ledgerLinked = false,
            companyId = cid
        )

        val batchId = db.payrollBatchDao().insert(batch)
        val savedBatch = batch.copy(id = batchId)
        db.payrollWorkerItemDao().insertAll(itemsDraft.map { it.copy(batchId = batchId) })
        onSyncRecord("PAYROLL_BATCH", batchId, "CREATE", "$opNum (${itemsDraft.size} عامل)")
        return Result.success(savedBatch)
    }

    suspend fun recordPayrollPayment(
        batch: PayrollBatchEntity,
        amount: Double,
        paymentMethod: String,
        referenceNumber: String,
        paidBy: String,
        paymentDate: String = Formatters.todayDate(),
        notes: String = ""
    ): Result<PayrollBatchEntity> {
        if (batch.status == "ملغى") {
            return Result.failure(IllegalStateException("لا يمكن تسديد كشف مستحقات ملغى"))
        }
        val remaining = batch.remainingAmount
        if (amount <= 0.0) {
            return Result.failure(IllegalArgumentException("مبلغ الدفع يجب أن يكون أكبر من صفر"))
        }
        val effectiveAmount = amount.coerceAtMost(remaining.coerceAtLeast(amount))
        val cid = batch.companyId.ifBlank { activeCompanyId.value }

        val paymentId = db.payrollPaymentDao().insert(
            PayrollPaymentEntity(
                batchId = batch.id,
                operationNumber = batch.operationNumber,
                amount = effectiveAmount,
                currency = batch.currency,
                paymentMethod = paymentMethod,
                referenceNumber = referenceNumber.trim(),
                paymentDate = paymentDate,
                paidBy = paidBy.trim(),
                notes = notes.trim(),
                companyId = cid
            )
        )

        val newPaid = (batch.paidAmount + effectiveAmount).coerceAtMost(batch.netPayable)
        val newStatus = when {
            newPaid >= batch.netPayable && batch.netPayable > 0.0 -> "مدفوع بالكامل"
            newPaid > 0.0 -> "مدفوع جزئياً"
            else -> batch.status
        }
        val updatedBatch = batch.copy(
            paidAmount = newPaid,
            status = newStatus,
            approvedBy = batch.approvedBy.ifBlank { paidBy },
            ledgerLinked = true
        )
        db.payrollBatchDao().update(updatedBatch)

        // Update individual worker items proportionally and record worker payment history
        val items = db.payrollWorkerItemDao().getForBatch(batch.id)
        val totalRemainingItems = items.sumOf { it.remainingAmount }
        if (totalRemainingItems > 0.0) {
            val ratio = (effectiveAmount / totalRemainingItems).coerceIn(0.0, 1.0)
            items.forEach { item ->
                val itemShare = (item.remainingAmount * ratio)
                val itemPaid = (item.paidAmount + itemShare).coerceAtMost(item.netDue)
                val itemStatus = if (itemPaid >= item.netDue - 0.5) "مدفوع بالكامل" else if (itemPaid > 0.0) "مدفوع جزئياً" else item.status
                db.payrollWorkerItemDao().update(item.copy(paidAmount = itemPaid, status = itemStatus))

                if (newStatus == "مدفوع بالكامل") {
                    db.employeeDao().getById(item.employeeId)?.let { emp ->
                        db.employeeDao().update(
                            emp.copy(
                                advancesTotal = 0.0,
                                bonusesTotal = 0.0,
                                deductionsTotal = 0.0
                            )
                        )
                    }
                }
            }
        }

        // Auto-post to Expense + Central Financial Ledger (duplicate-safe via sourceKey)
        val sourceKey = "PAYROLL_PAY:$paymentId"
        val ledgerEntry = postToLedgerInternal(
            operationType = "PAYROLL",
            category = "أجور العمال",
            title = "دفع مستحقات العمال (${batch.operationNumber} - ${batch.periodLabel})",
            amount = effectiveAmount,
            currency = batch.currency,
            projectName = batch.projectName,
            department = "الموارد البشرية والأجور",
            beneficiary = "${batch.workersCount} عمال",
            recordedBy = paidBy.ifBlank { "المحاسب" },
            approvedBy = batch.approvedBy.ifBlank { paidBy },
            date = paymentDate,
            paymentMethod = paymentMethod,
            paymentStatus = newStatus,
            documentRef = referenceNumber.ifBlank { batch.operationNumber },
            isApproved = true,
            sourceKey = sourceKey,
            notes = notes,
            companyId = cid
        )

        val rates = db.currencyRateDao().getAll()
        val exRate = CurrencyAndWordsHelper.resolveRateToDzd(batch.currency, rates)
        db.expenseDao().insert(
            ExpenseEntity(
                title = "أجور العمال - ${batch.operationNumber} (${batch.periodLabel})",
                category = "أجور العمال",
                amount = effectiveAmount,
                date = paymentDate,
                projectName = batch.projectName.ifBlank { "-" },
                paymentMethod = paymentMethod,
                notes = notes.ifBlank { "دفعة مستحقات (${batch.workersCount} عمال)" },
                companyId = cid,
                currency = batch.currency,
                exchangeRate = exRate,
                baseAmount = effectiveAmount * exRate,
                department = "الموارد البشرية",
                beneficiary = "${batch.workersCount} عمال",
                recordedBy = paidBy,
                status = "مصادق",
                ledgerEntryId = ledgerEntry.id,
                sourceRefKey = sourceKey
            )
        )

        // Update matching project spentAmount
        recalculateProjectSpent(batch.projectName, effectiveAmount * exRate, cid)
        onSyncRecord("PAYROLL_PAYMENT", paymentId, "CREATE", "${batch.operationNumber}: $effectiveAmount ${batch.currency}")
        return Result.success(updatedBatch)
    }

    suspend fun updatePayrollBatchStatus(batch: PayrollBatchEntity, newStatus: String) {
        db.payrollBatchDao().update(batch.copy(status = newStatus))
        onSyncRecord("PAYROLL_BATCH", batch.id, "UPDATE", "${batch.operationNumber} -> $newStatus")
    }

    // -------------------------------------------------------------------------
    // Equipment, Maintenance, Warehouses & Movements
    // -------------------------------------------------------------------------
    suspend fun saveEquipmentWithAutoFinance(
        equipment: EquipmentEntity,
        recordPurchaseExpense: Boolean,
        recordedBy: String
    ): Long {
        val cid = activeCompanyId.value
        val isCreate = equipment.id == 0L
        val scoped = if (isCreate) equipment.copy(companyId = cid) else equipment
        val eqId = if (isCreate) db.equipmentDao().insert(scoped) else {
            db.equipmentDao().update(scoped)
            scoped.id
        }

        if (recordPurchaseExpense && scoped.purchasePrice > 0.0) {
            val sourceKey = "EQUIP_BUY:$eqId"
            if (db.financialLedgerDao().getBySourceKey(sourceKey, cid) == null) {
                val rates = db.currencyRateDao().getAll()
                val exRate = CurrencyAndWordsHelper.resolveRateToDzd(scoped.currency, rates)
                val ledger = postToLedgerInternal(
                    operationType = "ASSET_PURCHASE",
                    category = "شراء المعدات",
                    title = "شراء آلة/معدة: ${scoped.name} (${scoped.code})",
                    amount = scoped.purchasePrice,
                    currency = scoped.currency,
                    projectName = scoped.assignedProjectName.ifBlank { scoped.assignedSiteName },
                    department = "المعدات والعتاد",
                    beneficiary = scoped.supplierName.ifBlank { "مورد المعدات" },
                    recordedBy = recordedBy,
                    approvedBy = recordedBy,
                    date = scoped.purchaseDate.ifBlank { Formatters.todayDate() },
                    paymentMethod = "تحويل بنكي",
                    paymentStatus = "مدفوع",
                    documentRef = scoped.code,
                    isApproved = true,
                    sourceKey = sourceKey,
                    notes = "${scoped.manufacturer} ${scoped.model}".trim(),
                    companyId = cid
                )
                db.expenseDao().insert(
                    ExpenseEntity(
                        title = "شراء معدة: ${scoped.name}",
                        category = "شراء المعدات",
                        amount = scoped.purchasePrice,
                        date = scoped.purchaseDate.ifBlank { Formatters.todayDate() },
                        projectName = scoped.assignedProjectName.ifBlank { "-" },
                        paymentMethod = "تحويل بنكي",
                        notes = "${scoped.manufacturer} ${scoped.model}",
                        companyId = cid,
                        currency = scoped.currency,
                        exchangeRate = exRate,
                        baseAmount = scoped.purchasePrice * exRate,
                        department = "المعدات",
                        beneficiary = scoped.supplierName,
                        recordedBy = recordedBy,
                        status = "مصادق",
                        ledgerEntryId = ledger.id,
                        sourceRefKey = sourceKey
                    )
                )
                recalculateProjectSpent(scoped.assignedProjectName, scoped.purchasePrice * exRate, cid)
            }
        }
        onSyncRecord("EQUIPMENT", eqId, if (isCreate) "CREATE" else "UPDATE", scoped.name)
        return eqId
    }

    suspend fun recordEquipmentMaintenance(
        log: EquipmentMaintenanceLogEntity,
        recordedBy: String
    ): Long {
        val cid = activeCompanyId.value
        val isCreate = log.id == 0L
        val scoped = if (isCreate) log.copy(companyId = cid) else log
        val logId = if (isCreate) db.equipmentMaintenanceDao().insert(scoped) else {
            db.equipmentMaintenanceDao().update(scoped)
            scoped.id
        }

        db.equipmentDao().getById(scoped.equipmentId)?.let { eq ->
            val newStatus = if (scoped.status == "مكتمل") "في الخدمة" else "صيانة"
            val newStorage = if (scoped.status == "مكتمل") "في المشروع" else "في الورشة"
            val nextDate = scoped.nextScheduledDate.ifBlank { eq.nextMaintenanceDate }
            db.equipmentDao().update(
                eq.copy(
                    status = newStatus,
                    storageState = newStorage,
                    maintenanceCost = eq.maintenanceCost + if (isCreate) scoped.repairCost else 0.0,
                    nextMaintenanceDate = nextDate
                )
            )
        }

        if (scoped.repairCost > 0.0) {
            val sourceKey = "EQUIP_MAINT:$logId"
            if (db.financialLedgerDao().getBySourceKey(sourceKey, cid) == null) {
                val rates = db.currencyRateDao().getAll()
                val exRate = CurrencyAndWordsHelper.resolveRateToDzd(scoped.currency, rates)
                val ledger = postToLedgerInternal(
                    operationType = "MAINTENANCE",
                    category = "صيانة المعدات",
                    title = "${scoped.maintenanceType}: ${scoped.equipmentName}",
                    amount = scoped.repairCost,
                    currency = scoped.currency,
                    projectName = "-",
                    department = "ورشة الصيانة",
                    beneficiary = scoped.technicianOrWorkshop.ifBlank { "ورشة الإصلاح" },
                    recordedBy = recordedBy,
                    approvedBy = recordedBy,
                    date = scoped.entryDate,
                    paymentMethod = "نقداً",
                    paymentStatus = "مدفوع",
                    documentRef = "MNT-$logId",
                    isApproved = true,
                    sourceKey = sourceKey,
                    notes = scoped.sparePartsUsed,
                    companyId = cid
                )
                db.expenseDao().insert(
                    ExpenseEntity(
                        title = "${scoped.maintenanceType} - ${scoped.equipmentName}",
                        category = "صيانة المعدات",
                        amount = scoped.repairCost,
                        date = scoped.entryDate,
                        projectName = "-",
                        paymentMethod = "نقداً",
                        notes = scoped.sparePartsUsed,
                        companyId = cid,
                        currency = scoped.currency,
                        exchangeRate = exRate,
                        baseAmount = scoped.repairCost * exRate,
                        department = "ورشة الصيانة",
                        beneficiary = scoped.technicianOrWorkshop,
                        recordedBy = recordedBy,
                        status = "مصادق",
                        ledgerEntryId = ledger.id,
                        sourceRefKey = sourceKey
                    )
                )
            }
        }
        onSyncRecord("EQUIP_MAINT", logId, "CREATE", "${scoped.equipmentName} (${scoped.maintenanceType})")
        return logId
    }

    suspend fun saveWarehouse(warehouse: WarehouseEntity) {
        val cid = activeCompanyId.value
        val isCreate = warehouse.id == 0L
        val scoped = if (isCreate) warehouse.copy(companyId = cid) else warehouse
        val id = if (isCreate) db.warehouseDao().insert(scoped) else {
            db.warehouseDao().update(scoped)
            scoped.id
        }
        onSyncRecord("WAREHOUSE", id, if (isCreate) "CREATE" else "UPDATE", scoped.name)
    }

    suspend fun recordEquipmentMovement(movement: EquipmentMovementEntity) {
        val cid = activeCompanyId.value
        val scoped = movement.copy(companyId = cid)
        val movId = db.equipmentMovementDao().insert(scoped)
        db.equipmentDao().getById(scoped.equipmentId)?.let { eq ->
            val newStorageState = when (scoped.movementType) {
                "دخول" -> "في المخزن"
                "إعارة" -> "معار"
                "إرسال للورشة" -> "في الورشة"
                else -> "في المشروع"
            }
            val newStatus = if (scoped.movementType == "إرسال للورشة") "صيانة" else if (scoped.movementType == "إعارة") "معار" else "في الخدمة"
            db.equipmentDao().update(
                eq.copy(
                    storageState = newStorageState,
                    status = newStatus,
                    currentLocation = scoped.toLocation,
                    assignedProjectName = scoped.projectName.ifBlank { eq.assignedProjectName },
                    assignedSiteName = scoped.toLocation.ifBlank { eq.assignedSiteName },
                    custodianName = scoped.custodianName.ifBlank { eq.custodianName }
                )
            )
        }
        onSyncRecord("EQUIP_MOVEMENT", movId, "CREATE", "${scoped.equipmentName}: ${scoped.movementType}")
    }

    // -------------------------------------------------------------------------
    // Transport & Vehicles
    // -------------------------------------------------------------------------
    suspend fun saveVehicle(vehicle: VehicleEntity) {
        val cid = activeCompanyId.value
        val isCreate = vehicle.id == 0L
        val scoped = if (isCreate) vehicle.copy(companyId = cid) else vehicle
        val id = if (isCreate) db.vehicleDao().insert(scoped) else {
            db.vehicleDao().update(scoped)
            scoped.id
        }
        onSyncRecord("VEHICLE", id, if (isCreate) "CREATE" else "UPDATE", scoped.name)
    }

    suspend fun deleteVehicle(vehicle: VehicleEntity) {
        db.vehicleDao().delete(vehicle)
        onSyncRecord("VEHICLE", vehicle.id, "DELETE", vehicle.name)
    }

    suspend fun recordVehicleTrip(trip: VehicleTripLogEntity, recordedBy: String) {
        val cid = activeCompanyId.value
        val scoped = trip.copy(companyId = cid)
        val tripId = db.vehicleTripLogDao().insert(scoped)
        db.vehicleDao().getById(scoped.vehicleId)?.let { v ->
            db.vehicleDao().update(
                v.copy(
                    odometerKm = v.odometerKm + scoped.distanceKm,
                    fuelCostTotal = v.fuelCostTotal + scoped.fuelCost,
                    maintenanceCostTotal = v.maintenanceCostTotal + scoped.tripExpense
                )
            )
        }
        val totalTripCost = scoped.fuelCost + scoped.tripExpense
        if (totalTripCost > 0.0) {
            val sourceKey = "VEHICLE_TRIP:$tripId"
            val rates = db.currencyRateDao().getAll()
            val exRate = CurrencyAndWordsHelper.resolveRateToDzd(scoped.currency, rates)
            val ledger = postToLedgerInternal(
                operationType = "TRANSPORT",
                category = "النقل والوقود",
                title = "رحلة نقل (${scoped.vehicleName}): ${scoped.origin} ← ${scoped.destination}",
                amount = totalTripCost,
                currency = scoped.currency,
                projectName = scoped.projectName,
                department = "النقل واللوجستيك",
                beneficiary = scoped.driverName.ifBlank { "النقل" },
                recordedBy = recordedBy,
                approvedBy = recordedBy,
                date = scoped.date,
                paymentMethod = "نقداً",
                paymentStatus = "مدفوع",
                documentRef = "TRP-$tripId",
                isApproved = true,
                sourceKey = sourceKey,
                notes = "${scoped.distanceKm} كم",
                companyId = cid
            )
            db.expenseDao().insert(
                ExpenseEntity(
                    title = "نقل ووقود: ${scoped.vehicleName} (${scoped.destination})",
                    category = "النقل والوقود",
                    amount = totalTripCost,
                    date = scoped.date,
                    projectName = scoped.projectName.ifBlank { "-" },
                    paymentMethod = "نقداً",
                    notes = "${scoped.distanceKm} كم",
                    companyId = cid,
                    currency = scoped.currency,
                    exchangeRate = exRate,
                    baseAmount = totalTripCost * exRate,
                    department = "النقل",
                    beneficiary = scoped.driverName,
                    recordedBy = recordedBy,
                    status = "مصادق",
                    ledgerEntryId = ledger.id,
                    sourceRefKey = sourceKey
                )
            )
            recalculateProjectSpent(scoped.projectName, totalTripCost * exRate, cid)
        }
        onSyncRecord("VEHICLE_TRIP", tripId, "CREATE", scoped.vehicleName)
    }

    // -------------------------------------------------------------------------
    // Projects Daily Logs & Tenders
    // -------------------------------------------------------------------------
    suspend fun saveSiteDailyLog(log: SiteDailyLogEntity) {
        val cid = activeCompanyId.value
        val scoped = log.copy(companyId = cid)
        val id = db.siteDailyLogDao().insert(scoped)
        if (scoped.projectName.isNotBlank()) {
            db.projectDao().getAllByCompany(cid)
                .firstOrNull { it.name.equals(scoped.projectName, ignoreCase = true) }
                ?.let { proj ->
                    if (scoped.progressPercent in 1..100 && scoped.progressPercent > proj.progressPercent) {
                        db.projectDao().update(proj.copy(progressPercent = scoped.progressPercent))
                    }
                }
        }
        onSyncRecord("SITE_DAILY_LOG", id, "CREATE", "${scoped.projectName}: ${scoped.date}")
    }

    suspend fun saveProjectTender(tender: ProjectTenderEntity) {
        val cid = activeCompanyId.value
        val isCreate = tender.id == 0L
        val scoped = if (isCreate) tender.copy(companyId = cid) else tender
        val id = if (isCreate) db.projectTenderDao().insert(scoped) else {
            db.projectTenderDao().update(scoped)
            scoped.id
        }
        onSyncRecord("TENDER", id, if (isCreate) "CREATE" else "UPDATE", scoped.title)
    }

    suspend fun deleteProjectTender(tender: ProjectTenderEntity) {
        db.projectTenderDao().delete(tender)
        onSyncRecord("TENDER", tender.id, "DELETE", tender.title)
    }

    // -------------------------------------------------------------------------
    // Central Financial Ledger, Immutable Protection, Audit Trail & Currencies
    // -------------------------------------------------------------------------
    suspend fun postToLedger(
        operationType: String,
        category: String,
        title: String,
        amount: Double,
        currency: String,
        projectName: String,
        department: String,
        beneficiary: String,
        recordedBy: String,
        approvedBy: String,
        date: String,
        paymentMethod: String,
        paymentStatus: String,
        documentRef: String,
        isApproved: Boolean,
        notes: String = ""
    ): FinancialLedgerEntity {
        return postToLedgerInternal(
            operationType = operationType,
            category = category,
            title = title,
            amount = amount,
            currency = currency,
            projectName = projectName,
            department = department,
            beneficiary = beneficiary,
            recordedBy = recordedBy,
            approvedBy = approvedBy,
            date = date,
            paymentMethod = paymentMethod,
            paymentStatus = paymentStatus,
            documentRef = documentRef,
            isApproved = isApproved,
            sourceKey = "",
            notes = notes,
            companyId = activeCompanyId.value
        )
    }

    private suspend fun postToLedgerInternal(
        operationType: String,
        category: String,
        title: String,
        amount: Double,
        currency: String,
        projectName: String,
        department: String,
        beneficiary: String,
        recordedBy: String,
        approvedBy: String,
        date: String,
        paymentMethod: String,
        paymentStatus: String,
        documentRef: String,
        isApproved: Boolean,
        sourceKey: String,
        notes: String,
        companyId: String
    ): FinancialLedgerEntity {
        if (sourceKey.isNotBlank()) {
            db.financialLedgerDao().getBySourceKey(sourceKey, companyId)?.let { return it }
        }
        val rates = db.currencyRateDao().getAll()
        val rateToDzd = CurrencyAndWordsHelper.resolveRateToDzd(currency, rates)
        val opNum = nextOperationNumber("OP")
        val entry = FinancialLedgerEntity(
            operationNumber = opNum,
            operationType = operationType,
            category = category,
            title = title.trim(),
            amount = amount,
            currency = currency.ifBlank { "د.ج" },
            exchangeRate = rateToDzd,
            baseAmount = amount * rateToDzd,
            projectName = projectName.ifBlank { "-" },
            department = department.ifBlank { category },
            beneficiaryOrSupplier = beneficiary.ifBlank { "-" },
            recordedBy = recordedBy.ifBlank { "النظام" },
            approvedBy = approvedBy,
            date = date.ifBlank { Formatters.todayDate() },
            paymentMethod = paymentMethod,
            paymentStatus = paymentStatus,
            documentRef = documentRef,
            isApproved = isApproved,
            sourceKey = sourceKey,
            notes = notes,
            companyId = companyId
        )
        val id = db.financialLedgerDao().insert(entry)
        val saved = entry.copy(id = id)
        db.financialAuditLogDao().insert(
            FinancialAuditLogEntity(
                ledgerId = id,
                operationNumber = opNum,
                actionType = "CREATE",
                modifiedBy = recordedBy.ifBlank { "النظام" },
                reason = "تسجيل عملية مالية جديدة ($category)",
                previousSummary = "",
                newSummary = "$title: $amount $currency",
                companyId = companyId
            )
        )
        onSyncRecord("FINANCIAL_LEDGER", id, "CREATE", "$opNum - $title")
        return saved
    }

    suspend fun approveLedgerEntry(entry: FinancialLedgerEntity, approverName: String) {
        if (entry.isApproved) return
        val updated = entry.copy(isApproved = true, approvedBy = approverName.trim())
        db.financialLedgerDao().update(updated)
        db.financialAuditLogDao().insert(
            FinancialAuditLogEntity(
                ledgerId = entry.id,
                operationNumber = entry.operationNumber,
                actionType = "APPROVE",
                modifiedBy = approverName.trim(),
                reason = "اعتماد العملية المالية وإغلاق الحذف النهائي",
                previousSummary = "غير معتمد",
                newSummary = "معتمد من: $approverName",
                companyId = entry.companyId
            )
        )
    }

    suspend fun updateLedgerEntryWithAudit(
        entry: FinancialLedgerEntity,
        newTitle: String,
        newAmount: Double,
        newPaymentStatus: String,
        modifiedBy: String,
        reason: String
    ): Result<Unit> {
        if (reason.isBlank()) {
            return Result.failure(IllegalArgumentException("يجب كتابة سبب التعديل في السجل الرقابي"))
        }
        val prevSummary = "${entry.title} | ${entry.amount} ${entry.currency} | ${entry.paymentStatus}"
        val updated = entry.copy(
            title = newTitle.trim(),
            amount = newAmount,
            baseAmount = newAmount * entry.exchangeRate,
            paymentStatus = newPaymentStatus
        )
        db.financialLedgerDao().update(updated)
        db.financialAuditLogDao().insert(
            FinancialAuditLogEntity(
                ledgerId = entry.id,
                operationNumber = entry.operationNumber,
                actionType = "UPDATE",
                modifiedBy = modifiedBy,
                reason = reason.trim(),
                previousSummary = prevSummary,
                newSummary = "${updated.title} | ${updated.amount} ${updated.currency} | ${updated.paymentStatus}",
                companyId = entry.companyId
            )
        )
        return Result.success(Unit)
    }

    suspend fun attemptDeleteLedgerEntry(entry: FinancialLedgerEntity, actorName: String): Result<Unit> {
        if (entry.isApproved) {
            db.financialAuditLogDao().insert(
                FinancialAuditLogEntity(
                    ledgerId = entry.id,
                    operationNumber = entry.operationNumber,
                    actionType = "BLOCKED_DELETE",
                    modifiedBy = actorName,
                    reason = "محاولة حذف عملية مالية معتمدة (مرفوضة آلياً)",
                    previousSummary = "${entry.operationNumber}: ${entry.amount} ${entry.currency}",
                    newSummary = "محمية من الحذف",
                    companyId = entry.companyId
                )
            )
            return Result.failure(IllegalStateException("لا يسمح النظام بحذف العمليات المالية المعتمدة نهائياً"))
        }
        val deleted = db.financialLedgerDao().deleteIfNotApproved(entry.id)
        return if (deleted > 0) Result.success(Unit)
        else Result.failure(IllegalStateException("تعذر حذف العملية"))
    }

    suspend fun saveCurrencyRate(rate: CurrencyRateEntity) {
        db.currencyRateDao().upsert(rate)
    }

    private suspend fun recalculateProjectSpent(projectName: String, deltaDzd: Double, companyId: String) {
        if (projectName.isBlank() || projectName == "-" || deltaDzd <= 0.0) return
        val match = db.projectDao().getAllByCompany(companyId)
            .firstOrNull { it.name.equals(projectName, ignoreCase = true) } ?: return
        db.projectDao().update(match.copy(spentAmount = match.spentAmount + deltaDzd))
    }

    // -------------------------------------------------------------------------
    // Stock Movements Ledger, Purchases & Professional Worker Documents
    // -------------------------------------------------------------------------
    suspend fun recordStockMovement(
        materialId: Long,
        movementType: String, // PURCHASE_IN | PROJECT_ISSUE | RETURN | DAMAGE_LOSS
        quantity: Double,
        projectName: String = "",
        supplierName: String = "",
        warehouseName: String = "",
        recordedBy: String = "",
        notes: String = "",
        date: String = Formatters.todayDate()
    ): Result<StockMovementEntity> {
        if (quantity <= 0.0) {
            return Result.failure(IllegalArgumentException("الكمية يجب أن تكون أكبر من صفر"))
        }
        val mat = db.materialDao().getById(materialId)
            ?: return Result.failure(IllegalStateException("المادة غير موجودة"))
        val cid = mat.companyId.ifBlank { activeCompanyId.value }

        val isOutgoing = movementType == "PROJECT_ISSUE" || movementType == "DAMAGE_LOSS"
        if (isOutgoing && mat.quantityInStock < quantity) {
            return Result.failure(IllegalStateException("الكمية المطلوبة ($quantity) تتجاوز المتوفر في المخزون (${mat.quantityInStock})"))
        }
        val newBalance = if (isOutgoing) mat.quantityInStock - quantity else mat.quantityInStock + quantity
        db.materialDao().update(mat.copy(quantityInStock = newBalance))

        val totalVal = quantity * mat.unitPrice
        val movement = StockMovementEntity(
            materialId = mat.id,
            materialName = mat.name,
            movementType = movementType,
            quantity = quantity,
            unit = mat.unit,
            unitPrice = mat.unitPrice,
            totalValue = totalVal,
            projectName = projectName.trim(),
            supplierName = supplierName.ifBlank { mat.supplierName },
            warehouseName = warehouseName.ifBlank { mat.warehouseLocation },
            date = date,
            recordedBy = recordedBy.trim(),
            notes = notes.trim(),
            ledgerLinked = totalVal > 0.0 && (movementType == "PROJECT_ISSUE" || movementType == "PURCHASE_IN"),
            companyId = cid
        )
        val movId = db.stockMovementDao().insert(movement)
        val saved = movement.copy(id = movId)

        if (movementType == "PROJECT_ISSUE" && projectName.isNotBlank() && totalVal > 0.0) {
            val sourceKey = "STOCK_ISSUE:$movId"
            postToLedgerInternal(
                operationType = "EXPENSE",
                category = "شراء مواد البناء",
                title = "صرف مخزني لمشروع ($projectName): ${mat.name} ($quantity ${mat.unit})",
                amount = totalVal,
                currency = "د.ج",
                projectName = projectName,
                department = "المخازن والمخزون",
                beneficiary = projectName,
                recordedBy = recordedBy.ifBlank { "مسؤول المخازن" },
                approvedBy = recordedBy,
                date = date,
                paymentMethod = "مخزون",
                paymentStatus = "مصروف داخلي",
                documentRef = "STK-$movId",
                isApproved = true,
                sourceKey = sourceKey,
                notes = notes,
                companyId = cid
            )
            recalculateProjectSpent(projectName, totalVal, cid)
        }
        onSyncRecord("STOCK_MOVEMENT", movId, "CREATE", "${mat.name} ($movementType: $quantity)")
        return Result.success(saved)
    }

    suspend fun savePurchaseOrder(
        order: PurchaseOrderEntity,
        recordedBy: String
    ): Long {
        val cid = activeCompanyId.value
        val isCreate = order.id == 0L
        val opNum = if (order.orderNumber.isBlank()) {
            val count = db.purchaseOrderDao().countByCompany(cid) + 1
            String.format(Locale.US, "PO-%s-%04d", Formatters.todayDate().take(4).ifBlank { "2026" }, count)
        } else order.orderNumber

        val computedTotal = order.quantity * order.unitPrice
        val scoped = order.copy(
            orderNumber = opNum,
            totalAmount = computedTotal,
            companyId = cid
        )
        val poId = if (isCreate) db.purchaseOrderDao().insert(scoped) else {
            db.purchaseOrderDao().update(scoped)
            scoped.id
        }

        if (isCreate && scoped.status == "مكتمل") {
            val matId = scoped.materialId
            if (matId != null) {
                recordStockMovement(
                    materialId = matId,
                    movementType = "PURCHASE_IN",
                    quantity = scoped.quantity,
                    projectName = scoped.projectName,
                    supplierName = scoped.supplierName,
                    recordedBy = recordedBy,
                    notes = "طلب شراء رقم $opNum",
                    date = scoped.orderDate
                )
            }
            if (computedTotal > 0.0) {
                val sourceKey = "PURCHASE:$poId"
                val ledger = postToLedgerInternal(
                    operationType = "EXPENSE",
                    category = "المشتريات",
                    title = "شراء (${scoped.materialName} × ${scoped.quantity}) — ${scoped.supplierName}",
                    amount = computedTotal,
                    currency = scoped.currency,
                    projectName = scoped.projectName,
                    department = "المشتريات",
                    beneficiary = scoped.supplierName,
                    recordedBy = recordedBy,
                    approvedBy = recordedBy,
                    date = scoped.orderDate,
                    paymentMethod = scoped.paymentMethod,
                    paymentStatus = if (scoped.paidAmount >= computedTotal) "مدفوع" else "مدفوع جزئياً",
                    documentRef = opNum,
                    isApproved = true,
                    sourceKey = sourceKey,
                    notes = scoped.notes,
                    companyId = cid
                )
                val rates = db.currencyRateDao().getAll()
                val exRate = CurrencyAndWordsHelper.resolveRateToDzd(scoped.currency, rates)
                db.expenseDao().insert(
                    ExpenseEntity(
                        title = "مشتريات $opNum: ${scoped.materialName}",
                        category = "شراء مواد البناء",
                        amount = computedTotal,
                        date = scoped.orderDate,
                        projectName = scoped.projectName.ifBlank { "-" },
                        paymentMethod = scoped.paymentMethod,
                        notes = scoped.notes,
                        companyId = cid,
                        currency = scoped.currency,
                        exchangeRate = exRate,
                        baseAmount = computedTotal * exRate,
                        department = "المشتريات",
                        beneficiary = scoped.supplierName,
                        recordedBy = recordedBy,
                        status = "مصادق",
                        ledgerEntryId = ledger.id,
                        sourceRefKey = sourceKey
                    )
                )
            }
        }
        onSyncRecord("PURCHASE_ORDER", poId, if (isCreate) "CREATE" else "UPDATE", "$opNum - ${scoped.materialName}")
        return poId
    }

    suspend fun submitDocumentRequest(
        employee: EmployeeEntity,
        documentType: String,
        projectName: String,
        requestedBy: String,
        notes: String = "",
        autoApprove: Boolean = false,
        approverName: String = ""
    ): ProfessionalDocumentRequestEntity {
        val cid = employee.companyId.ifBlank { activeCompanyId.value }
        val count = db.professionalDocumentRequestDao().countByCompany(cid) + 1
        val reqNum = String.format(Locale.US, "DOC-%s-%04d", Formatters.todayDate().take(4).ifBlank { "2026" }, count)
        val empCode = employee.professionalCode.ifBlank { "EMP-${1000 + employee.id}" }
        val status = if (autoApprove) "مصادق عليه" else "قيد المراجعة"
        val now = System.currentTimeMillis()
        val req = ProfessionalDocumentRequestEntity(
            requestNumber = reqNum,
            employeeId = employee.id,
            employeeName = employee.fullName,
            professionalCode = empCode,
            documentType = documentType,
            projectName = projectName.ifBlank { employee.assignedProjectName },
            status = status,
            requestedBy = requestedBy.ifBlank { employee.fullName },
            requestedAt = now,
            approvedBy = if (autoApprove) approverName.ifBlank { requestedBy } else "",
            approvedAt = if (autoApprove) now else null,
            notes = notes.trim(),
            companyId = cid
        )
        val id = db.professionalDocumentRequestDao().insert(req)
        val saved = req.copy(id = id)
        onSyncRecord("DOC_REQUEST", id, "CREATE", "$reqNum ($documentType - ${employee.fullName})")
        return saved
    }

    suspend fun approveDocumentRequest(
        request: ProfessionalDocumentRequestEntity,
        approverName: String,
        pdfPath: String = ""
    ): ProfessionalDocumentRequestEntity {
        val updated = request.copy(
            status = "مصادق عليه",
            approvedBy = approverName.trim(),
            approvedAt = System.currentTimeMillis(),
            pdfFilePath = pdfPath.ifBlank { request.pdfFilePath }
        )
        db.professionalDocumentRequestDao().update(updated)
        onSyncRecord("DOC_REQUEST", request.id, "UPDATE", "${request.requestNumber} APPROVED")
        return updated
    }

    suspend fun rejectDocumentRequest(
        request: ProfessionalDocumentRequestEntity,
        approverName: String,
        reason: String
    ): ProfessionalDocumentRequestEntity {
        val updated = request.copy(
            status = "مرفوض",
            approvedBy = approverName.trim(),
            approvedAt = System.currentTimeMillis(),
            rejectionReason = reason.trim()
        )
        db.professionalDocumentRequestDao().update(updated)
        onSyncRecord("DOC_REQUEST", request.id, "UPDATE", "${request.requestNumber} REJECTED")
        return updated
    }
}

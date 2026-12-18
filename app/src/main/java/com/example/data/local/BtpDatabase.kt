package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.ChatChannelDao
import com.example.data.local.dao.CloudSyncMapDao
import com.example.data.local.dao.ChatMessageDao
import com.example.data.local.dao.ClientDao
import com.example.data.local.dao.CompanyWorkspaceDao
import com.example.data.local.dao.CustomSectorDao
import com.example.data.local.dao.EmployeeDao
import com.example.data.local.dao.EquipmentDao
import com.example.data.local.dao.EquipmentFaultDao
import com.example.data.local.dao.ExpenseDao
import com.example.data.local.dao.InvoiceDao
import com.example.data.local.dao.MaterialDao
import com.example.data.local.dao.NotificationDao
import com.example.data.local.dao.NotificationPreferenceDao
import com.example.data.local.dao.ProjectDao
import com.example.data.local.dao.ScheduleTaskDao
import com.example.data.local.dao.SiteDao
import com.example.data.local.dao.SupplierDao
import com.example.data.local.dao.SyncOutboxDao
import com.example.data.local.dao.UserAccountDao
import com.example.data.local.dao.UserSessionDeviceDao
import com.example.data.local.entity.ChatChannelEntity
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.local.entity.CloudSyncMapEntity
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.CompanyWorkspaceEntity
import com.example.data.local.entity.CustomSectorEntity
import com.example.data.local.entity.DEFAULT_COMPANY_ID
import com.example.data.local.entity.EmployeeEntity
import com.example.data.local.entity.EquipmentEntity
import com.example.data.local.entity.EquipmentFaultEntity
import com.example.data.local.entity.ExpenseEntity
import com.example.data.local.entity.InvoiceEntity
import com.example.data.local.entity.MaterialEntity
import com.example.data.local.entity.NotificationEntity
import com.example.data.local.entity.NotificationPreferenceEntity
import com.example.data.local.entity.ProjectEntity
import com.example.data.local.entity.ScheduleTaskEntity
import com.example.data.local.entity.SiteEntity
import com.example.data.local.entity.SupplierEntity
import com.example.data.local.dao.CurrencyRateDao
import com.example.data.local.dao.EquipmentMaintenanceDao
import com.example.data.local.dao.EquipmentMovementDao
import com.example.data.local.dao.FinancialAuditLogDao
import com.example.data.local.dao.FinancialLedgerDao
import com.example.data.local.dao.PayrollBatchDao
import com.example.data.local.dao.PayrollPaymentDao
import com.example.data.local.dao.PayrollWorkerItemDao
import com.example.data.local.dao.ProfessionalDocumentRequestDao
import com.example.data.local.dao.ProjectTenderDao
import com.example.data.local.dao.PurchaseOrderDao
import com.example.data.local.dao.SiteDailyLogDao
import com.example.data.local.dao.StockMovementDao
import com.example.data.local.dao.VehicleDao
import com.example.data.local.dao.VehicleTripLogDao
import com.example.data.local.dao.WarehouseDao
import com.example.data.local.dao.WorkerAttendanceDao
import com.example.data.local.dao.WorkerTransactionDao
import com.example.data.local.entity.CurrencyRateEntity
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
import com.example.data.local.entity.SyncOutboxEntity
import com.example.data.local.entity.UserAccountEntity
import com.example.data.local.entity.UserSessionDeviceEntity
import com.example.data.local.entity.VehicleEntity
import com.example.data.local.entity.VehicleTripLogEntity
import com.example.data.local.entity.WarehouseEntity
import com.example.data.local.entity.WorkerAttendanceLogEntity
import com.example.data.local.entity.WorkerTransactionEntity

@Database(
    entities = [
        CompanyWorkspaceEntity::class,
        CustomSectorEntity::class,
        UserAccountEntity::class,
        ClientEntity::class,
        SupplierEntity::class,
        ProjectEntity::class,
        SiteEntity::class,
        EmployeeEntity::class,
        EquipmentEntity::class,
        MaterialEntity::class,
        ExpenseEntity::class,
        InvoiceEntity::class,
        ScheduleTaskEntity::class,
        ChatChannelEntity::class,
        ChatMessageEntity::class,
        NotificationEntity::class,
        NotificationPreferenceEntity::class,
        UserSessionDeviceEntity::class,
        EquipmentFaultEntity::class,
        SyncOutboxEntity::class,
        CloudSyncMapEntity::class,
        WorkerAttendanceLogEntity::class,
        WorkerTransactionEntity::class,
        PayrollBatchEntity::class,
        PayrollWorkerItemEntity::class,
        PayrollPaymentEntity::class,
        EquipmentMaintenanceLogEntity::class,
        WarehouseEntity::class,
        EquipmentMovementEntity::class,
        VehicleEntity::class,
        VehicleTripLogEntity::class,
        SiteDailyLogEntity::class,
        ProjectTenderEntity::class,
        FinancialLedgerEntity::class,
        FinancialAuditLogEntity::class,
        CurrencyRateEntity::class,
        StockMovementEntity::class,
        PurchaseOrderEntity::class,
        ProfessionalDocumentRequestEntity::class
    ],
    version = 7,
    exportSchema = false
)
abstract class BtpDatabase : RoomDatabase() {
    abstract fun companyWorkspaceDao(): CompanyWorkspaceDao
    abstract fun customSectorDao(): CustomSectorDao
    abstract fun userAccountDao(): UserAccountDao
    abstract fun clientDao(): ClientDao
    abstract fun supplierDao(): SupplierDao
    abstract fun projectDao(): ProjectDao
    abstract fun siteDao(): SiteDao
    abstract fun employeeDao(): EmployeeDao
    abstract fun equipmentDao(): EquipmentDao
    abstract fun materialDao(): MaterialDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun invoiceDao(): InvoiceDao
    abstract fun scheduleTaskDao(): ScheduleTaskDao
    abstract fun chatChannelDao(): ChatChannelDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun notificationDao(): NotificationDao
    abstract fun notificationPreferenceDao(): NotificationPreferenceDao
    abstract fun userSessionDeviceDao(): UserSessionDeviceDao
    abstract fun equipmentFaultDao(): EquipmentFaultDao
    abstract fun syncOutboxDao(): SyncOutboxDao
    abstract fun cloudSyncMapDao(): CloudSyncMapDao
    abstract fun workerAttendanceDao(): WorkerAttendanceDao
    abstract fun workerTransactionDao(): WorkerTransactionDao
    abstract fun payrollBatchDao(): PayrollBatchDao
    abstract fun payrollWorkerItemDao(): PayrollWorkerItemDao
    abstract fun payrollPaymentDao(): PayrollPaymentDao
    abstract fun equipmentMaintenanceDao(): EquipmentMaintenanceDao
    abstract fun warehouseDao(): WarehouseDao
    abstract fun equipmentMovementDao(): EquipmentMovementDao
    abstract fun vehicleDao(): VehicleDao
    abstract fun vehicleTripLogDao(): VehicleTripLogDao
    abstract fun siteDailyLogDao(): SiteDailyLogDao
    abstract fun projectTenderDao(): ProjectTenderDao
    abstract fun financialLedgerDao(): FinancialLedgerDao
    abstract fun financialAuditLogDao(): FinancialAuditLogDao
    abstract fun currencyRateDao(): CurrencyRateDao
    abstract fun stockMovementDao(): StockMovementDao
    abstract fun purchaseOrderDao(): PurchaseOrderDao
    abstract fun professionalDocumentRequestDao(): ProfessionalDocumentRequestDao

    companion object {
        @Volatile
        private var INSTANCE: BtpDatabase? = null

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN preferredLanguageCode TEXT NOT NULL DEFAULT 'ar'")
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN branchName TEXT NOT NULL DEFAULT 'المقر الرئيسي'")
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN avatarUri TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN rewardPoints INTEGER NOT NULL DEFAULT 120")

                db.execSQL("ALTER TABLE schedule_tasks ADD COLUMN assignedToUserId INTEGER")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS chat_channels (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        channelType TEXT NOT NULL,
                        projectName TEXT NOT NULL,
                        participantIdsCsv TEXT NOT NULL,
                        lastMessagePreview TEXT NOT NULL,
                        lastMessageAt INTEGER NOT NULL,
                        unreadCount INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS chat_messages (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        channelId INTEGER NOT NULL,
                        senderUserId INTEGER NOT NULL,
                        senderName TEXT NOT NULL,
                        senderRole TEXT NOT NULL,
                        content TEXT NOT NULL,
                        attachmentType TEXT NOT NULL,
                        attachmentName TEXT NOT NULL,
                        attachmentUri TEXT NOT NULL,
                        timestamp INTEGER NOT NULL,
                        isRead INTEGER NOT NULL,
                        syncStatus TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS notifications (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        category TEXT NOT NULL,
                        title TEXT NOT NULL,
                        message TEXT NOT NULL,
                        targetTab TEXT NOT NULL,
                        targetSubTab INTEGER NOT NULL,
                        relatedEntityId INTEGER,
                        isRead INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        audience TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS notification_preferences (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId INTEGER NOT NULL,
                        category TEXT NOT NULL,
                        enabled INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS user_session_devices (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId INTEGER NOT NULL,
                        deviceName TEXT NOT NULL,
                        deviceModel TEXT NOT NULL,
                        locationLabel TEXT NOT NULL,
                        lastActiveAt INTEGER NOT NULL,
                        isCurrentDevice INTEGER NOT NULL,
                        isActive INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS equipment_faults (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        equipmentName TEXT NOT NULL,
                        siteName TEXT NOT NULL,
                        severity TEXT NOT NULL,
                        description TEXT NOT NULL,
                        reportedByUserId INTEGER NOT NULL,
                        reportedByName TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        status TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS sync_outbox (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        entityType TEXT NOT NULL,
                        entityId INTEGER NOT NULL,
                        operation TEXT NOT NULL,
                        payloadSummary TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        retryCount INTEGER NOT NULL,
                        lastError TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS cloud_sync_map (
                        entityType TEXT NOT NULL,
                        localId INTEGER NOT NULL,
                        cloudId TEXT NOT NULL,
                        companyId TEXT NOT NULL,
                        syncedRemote INTEGER NOT NULL,
                        lastSyncedAt INTEGER NOT NULL,
                        PRIMARY KEY(entityType, localId)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS company_workspaces (
                        id TEXT NOT NULL,
                        name TEXT NOT NULL,
                        sectorCode TEXT NOT NULL,
                        customSectorTitle TEXT NOT NULL,
                        customSectorTagline TEXT NOT NULL,
                        currencySymbol TEXT NOT NULL,
                        inviteCode TEXT NOT NULL,
                        isCloudLinked INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS custom_sectors (
                        code TEXT NOT NULL,
                        displayName TEXT NOT NULL,
                        tagline TEXT NOT NULL,
                        baseTemplateCode TEXT NOT NULL,
                        primaryColorHex TEXT NOT NULL,
                        accentColorHex TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        PRIMARY KEY(code)
                    )
                    """.trimIndent()
                )
                val companyTables = listOf(
                    "clients", "suppliers", "projects", "sites", "employees",
                    "equipment", "materials", "expenses", "invoices",
                    "schedule_tasks", "chat_channels", "notifications", "equipment_faults"
                )
                companyTables.forEach { table ->
                    db.execSQL(
                        "ALTER TABLE $table ADD COLUMN companyId TEXT NOT NULL DEFAULT '$DEFAULT_COMPANY_ID'"
                    )
                }
                db.execSQL("ALTER TABLE equipment ADD COLUMN imageUri TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Extend existing tables safely without data loss
                db.execSQL("ALTER TABLE projects ADD COLUMN contractValue REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE projects ADD COLUMN managerName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE projects ADD COLUMN revenueAmount REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE projects ADD COLUMN sectorTag TEXT NOT NULL DEFAULT ''")

                db.execSQL("ALTER TABLE employees ADD COLUMN photoUri TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE employees ADD COLUMN specialty TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE employees ADD COLUMN experienceYears INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE employees ADD COLUMN qualifications TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE employees ADD COLUMN wageType TEXT NOT NULL DEFAULT 'يومي'")
                db.execSQL("ALTER TABLE employees ADD COLUMN hourlyRate REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE employees ADD COLUMN monthlySalary REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE employees ADD COLUMN workedDays INTEGER NOT NULL DEFAULT 22")
                db.execSQL("ALTER TABLE employees ADD COLUMN workedHours REAL NOT NULL DEFAULT 176.0")
                db.execSQL("ALTER TABLE employees ADD COLUMN lateDays INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE employees ADD COLUMN absentDays INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE employees ADD COLUMN advancesTotal REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE employees ADD COLUMN bonusesTotal REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE employees ADD COLUMN deductionsTotal REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE employees ADD COLUMN debtsBalance REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE employees ADD COLUMN performanceRating REAL NOT NULL DEFAULT 4.5")
                db.execSQL("ALTER TABLE employees ADD COLUMN disciplineScore INTEGER NOT NULL DEFAULT 95")
                db.execSQL("ALTER TABLE employees ADD COLUMN rewardPoints INTEGER NOT NULL DEFAULT 100")
                db.execSQL("ALTER TABLE employees ADD COLUMN assignedProjectName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE employees ADD COLUMN notes TEXT NOT NULL DEFAULT ''")

                db.execSQL("ALTER TABLE equipment ADD COLUMN manufacturer TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE equipment ADD COLUMN model TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE equipment ADD COLUMN purchaseDate TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE equipment ADD COLUMN purchasePrice REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE equipment ADD COLUMN currency TEXT NOT NULL DEFAULT 'د.ج'")
                db.execSQL("ALTER TABLE equipment ADD COLUMN supplierName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE equipment ADD COLUMN currentLocation TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE equipment ADD COLUMN assignedProjectName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE equipment ADD COLUMN custodianName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE equipment ADD COLUMN operatingHours REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE equipment ADD COLUMN fuelConsumptionLiters REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE equipment ADD COLUMN operatingCost REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE equipment ADD COLUMN maintenanceCost REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE equipment ADD COLUMN lifespanYears INTEGER NOT NULL DEFAULT 10")
                db.execSQL("ALTER TABLE equipment ADD COLUMN estimatedValue REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE equipment ADD COLUMN storageState TEXT NOT NULL DEFAULT 'في المشروع'")
                db.execSQL("ALTER TABLE equipment ADD COLUMN warehouseId INTEGER")

                db.execSQL("ALTER TABLE expenses ADD COLUMN currency TEXT NOT NULL DEFAULT 'د.ج'")
                db.execSQL("ALTER TABLE expenses ADD COLUMN exchangeRate REAL NOT NULL DEFAULT 1.0")
                db.execSQL("ALTER TABLE expenses ADD COLUMN baseAmount REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE expenses ADD COLUMN department TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE expenses ADD COLUMN beneficiary TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE expenses ADD COLUMN recordedBy TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE expenses ADD COLUMN status TEXT NOT NULL DEFAULT 'مصادق'")
                db.execSQL("ALTER TABLE expenses ADD COLUMN ledgerEntryId INTEGER")
                db.execSQL("ALTER TABLE expenses ADD COLUMN sourceRefKey TEXT NOT NULL DEFAULT ''")
                db.execSQL("UPDATE expenses SET baseAmount = amount WHERE baseAmount = 0.0")

                db.execSQL("ALTER TABLE invoices ADD COLUMN currency TEXT NOT NULL DEFAULT 'د.ج'")
                db.execSQL("ALTER TABLE invoices ADD COLUMN exchangeRate REAL NOT NULL DEFAULT 1.0")
                db.execSQL("ALTER TABLE invoices ADD COLUMN baseAmount REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE invoices ADD COLUMN taxAmount REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE invoices ADD COLUMN approvedBy TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE invoices ADD COLUMN notes TEXT NOT NULL DEFAULT ''")
                db.execSQL("UPDATE invoices SET baseAmount = totalAmount WHERE baseAmount = 0.0")

                // Create new tables
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS attendance_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        employeeId INTEGER NOT NULL,
                        employeeName TEXT NOT NULL,
                        date TEXT NOT NULL,
                        status TEXT NOT NULL,
                        hoursWorked REAL NOT NULL,
                        overtimeHours REAL NOT NULL,
                        siteName TEXT NOT NULL,
                        projectName TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        companyId TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS worker_transactions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        employeeId INTEGER NOT NULL,
                        employeeName TEXT NOT NULL,
                        type TEXT NOT NULL,
                        amount REAL NOT NULL,
                        currency TEXT NOT NULL,
                        date TEXT NOT NULL,
                        description TEXT NOT NULL,
                        projectName TEXT NOT NULL,
                        siteName TEXT NOT NULL,
                        approvedBy TEXT NOT NULL,
                        rewardPointsDelta INTEGER NOT NULL,
                        ratingScore REAL NOT NULL,
                        companyId TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS payroll_batches (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        operationNumber TEXT NOT NULL,
                        periodLabel TEXT NOT NULL,
                        projectName TEXT NOT NULL,
                        workersCount INTEGER NOT NULL,
                        totalGrossWages REAL NOT NULL,
                        totalAdvancesDeducted REAL NOT NULL,
                        totalDeductions REAL NOT NULL,
                        totalBonuses REAL NOT NULL,
                        netPayable REAL NOT NULL,
                        paidAmount REAL NOT NULL,
                        currency TEXT NOT NULL,
                        dueDate TEXT NOT NULL,
                        approvedBy TEXT NOT NULL,
                        approvedAt INTEGER,
                        status TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        ledgerLinked INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        companyId TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS payroll_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        batchId INTEGER NOT NULL,
                        employeeId INTEGER NOT NULL,
                        employeeName TEXT NOT NULL,
                        role TEXT NOT NULL,
                        wageType TEXT NOT NULL,
                        baseRate REAL NOT NULL,
                        workedDays INTEGER NOT NULL,
                        workedHours REAL NOT NULL,
                        grossWage REAL NOT NULL,
                        advancesDeducted REAL NOT NULL,
                        deductionsAmount REAL NOT NULL,
                        bonusesAmount REAL NOT NULL,
                        netDue REAL NOT NULL,
                        paidAmount REAL NOT NULL,
                        status TEXT NOT NULL,
                        companyId TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS payroll_payments (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        batchId INTEGER NOT NULL,
                        operationNumber TEXT NOT NULL,
                        amount REAL NOT NULL,
                        currency TEXT NOT NULL,
                        paymentMethod TEXT NOT NULL,
                        referenceNumber TEXT NOT NULL,
                        paymentDate TEXT NOT NULL,
                        paidBy TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        companyId TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS equipment_maintenance_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        equipmentId INTEGER NOT NULL,
                        equipmentName TEXT NOT NULL,
                        maintenanceType TEXT NOT NULL,
                        faultDescription TEXT NOT NULL,
                        sparePartsUsed TEXT NOT NULL,
                        repairCost REAL NOT NULL,
                        currency TEXT NOT NULL,
                        technicianOrWorkshop TEXT NOT NULL,
                        entryDate TEXT NOT NULL,
                        exitDate TEXT NOT NULL,
                        nextScheduledDate TEXT NOT NULL,
                        status TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        companyId TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS warehouses (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        type TEXT NOT NULL,
                        location TEXT NOT NULL,
                        managerName TEXT NOT NULL,
                        capacityNote TEXT NOT NULL,
                        isActive INTEGER NOT NULL,
                        companyId TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS equipment_movements (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        equipmentId INTEGER NOT NULL,
                        equipmentName TEXT NOT NULL,
                        movementType TEXT NOT NULL,
                        fromLocation TEXT NOT NULL,
                        toLocation TEXT NOT NULL,
                        projectName TEXT NOT NULL,
                        custodianName TEXT NOT NULL,
                        movementDate TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        companyId TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS vehicles (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        plateNumber TEXT NOT NULL,
                        vehicleType TEXT NOT NULL,
                        brandModel TEXT NOT NULL,
                        driverName TEXT NOT NULL,
                        assignedProjectName TEXT NOT NULL,
                        status TEXT NOT NULL,
                        purchaseCost REAL NOT NULL,
                        insuranceCost REAL NOT NULL,
                        insuranceExpiry TEXT NOT NULL,
                        fuelCostTotal REAL NOT NULL,
                        maintenanceCostTotal REAL NOT NULL,
                        repairCostTotal REAL NOT NULL,
                        sparePartsCostTotal REAL NOT NULL,
                        odometerKm REAL NOT NULL,
                        currency TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        companyId TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS vehicle_trip_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        vehicleId INTEGER NOT NULL,
                        vehicleName TEXT NOT NULL,
                        date TEXT NOT NULL,
                        origin TEXT NOT NULL,
                        destination TEXT NOT NULL,
                        projectName TEXT NOT NULL,
                        driverName TEXT NOT NULL,
                        distanceKm REAL NOT NULL,
                        fuelCost REAL NOT NULL,
                        tripExpense REAL NOT NULL,
                        tripRevenueOrCost REAL NOT NULL,
                        currency TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        companyId TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS site_daily_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        siteId INTEGER,
                        siteName TEXT NOT NULL,
                        projectName TEXT NOT NULL,
                        date TEXT NOT NULL,
                        weather TEXT NOT NULL,
                        workersPresent INTEGER NOT NULL,
                        progressPercent INTEGER NOT NULL,
                        summary TEXT NOT NULL,
                        photoUri TEXT NOT NULL,
                        authorName TEXT NOT NULL,
                        companyId TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS project_tenders (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        tenderNumber TEXT NOT NULL,
                        title TEXT NOT NULL,
                        clientName TEXT NOT NULL,
                        offeredPrice REAL NOT NULL,
                        estimatedCost REAL NOT NULL,
                        currency TEXT NOT NULL,
                        status TEXT NOT NULL,
                        submissionDate TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        companyId TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS financial_ledger (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        operationNumber TEXT NOT NULL,
                        operationType TEXT NOT NULL,
                        category TEXT NOT NULL,
                        title TEXT NOT NULL,
                        amount REAL NOT NULL,
                        currency TEXT NOT NULL,
                        exchangeRate REAL NOT NULL,
                        baseAmount REAL NOT NULL,
                        projectName TEXT NOT NULL,
                        department TEXT NOT NULL,
                        beneficiaryOrSupplier TEXT NOT NULL,
                        recordedBy TEXT NOT NULL,
                        approvedBy TEXT NOT NULL,
                        date TEXT NOT NULL,
                        paymentMethod TEXT NOT NULL,
                        paymentStatus TEXT NOT NULL,
                        documentRef TEXT NOT NULL,
                        isApproved INTEGER NOT NULL,
                        sourceKey TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        companyId TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS financial_audit_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        ledgerId INTEGER NOT NULL,
                        operationNumber TEXT NOT NULL,
                        actionType TEXT NOT NULL,
                        modifiedBy TEXT NOT NULL,
                        modifiedAt INTEGER NOT NULL,
                        reason TEXT NOT NULL,
                        previousSummary TEXT NOT NULL,
                        newSummary TEXT NOT NULL,
                        companyId TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS currency_rates (
                        code TEXT NOT NULL,
                        nameAr TEXT NOT NULL,
                        symbol TEXT NOT NULL,
                        rateToDzd REAL NOT NULL,
                        source TEXT NOT NULL,
                        updatedAt TEXT NOT NULL,
                        PRIMARY KEY(code)
                    )
                    """.trimIndent()
                )
            }
        }

        private fun addColumnIfMissing(
            db: SupportSQLiteDatabase,
            table: String,
            column: String,
            definition: String
        ) {
            var exists = false
            db.query("PRAGMA table_info($table)").use { cursor ->
                val nameIdx = cursor.getColumnIndex("name")
                while (cursor.moveToNext()) {
                    if (nameIdx >= 0 && cursor.getString(nameIdx).equals(column, ignoreCase = true)) {
                        exists = true
                        break
                    }
                }
            }
            if (!exists) {
                db.execSQL("ALTER TABLE $table ADD COLUMN $column $definition")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addColumnIfMissing(db, "company_workspaces", "enabledModulesCsv", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "company_workspaces", "logoUri", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "company_workspaces", "phone", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "company_workspaces", "address", "TEXT NOT NULL DEFAULT ''")

                addColumnIfMissing(db, "user_accounts", "companyId", "TEXT NOT NULL DEFAULT '$DEFAULT_COMPANY_ID'")
                addColumnIfMissing(db, "user_accounts", "assignedProjectName", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "user_accounts", "recoveryHint", "TEXT NOT NULL DEFAULT ''")

                addColumnIfMissing(db, "employees", "professionalCode", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "employees", "endDate", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "employees", "diplomaPhotoUrisCsv", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "employees", "projectHistoryCsv", "TEXT NOT NULL DEFAULT ''")
                db.execSQL("UPDATE employees SET professionalCode = 'EMP-' || id WHERE professionalCode = ''")

                addColumnIfMissing(db, "chat_messages", "companyId", "TEXT NOT NULL DEFAULT '$DEFAULT_COMPANY_ID'")
                addColumnIfMissing(db, "chat_messages", "deliveryStatus", "TEXT NOT NULL DEFAULT 'SENT'")
                addColumnIfMissing(db, "chat_messages", "durationSec", "INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    UPDATE chat_messages
                    SET companyId = COALESCE(
                        (SELECT c.companyId FROM chat_channels c WHERE c.id = chat_messages.channelId LIMIT 1),
                        '$DEFAULT_COMPANY_ID'
                    )
                    """.trimIndent()
                )

                addColumnIfMissing(db, "user_session_devices", "companyId", "TEXT NOT NULL DEFAULT '$DEFAULT_COMPANY_ID'")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS stock_movements (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        materialId INTEGER NOT NULL,
                        materialName TEXT NOT NULL,
                        movementType TEXT NOT NULL,
                        quantity REAL NOT NULL,
                        unit TEXT NOT NULL,
                        unitPrice REAL NOT NULL,
                        totalValue REAL NOT NULL,
                        projectName TEXT NOT NULL,
                        supplierName TEXT NOT NULL,
                        warehouseName TEXT NOT NULL,
                        date TEXT NOT NULL,
                        recordedBy TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        ledgerLinked INTEGER NOT NULL,
                        companyId TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS purchase_orders (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        orderNumber TEXT NOT NULL,
                        supplierName TEXT NOT NULL,
                        projectName TEXT NOT NULL,
                        materialId INTEGER,
                        materialName TEXT NOT NULL,
                        quantity REAL NOT NULL,
                        unit TEXT NOT NULL,
                        unitPrice REAL NOT NULL,
                        totalAmount REAL NOT NULL,
                        paidAmount REAL NOT NULL,
                        currency TEXT NOT NULL,
                        paymentMethod TEXT NOT NULL,
                        orderDate TEXT NOT NULL,
                        status TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        companyId TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS professional_document_requests (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        requestNumber TEXT NOT NULL,
                        employeeId INTEGER NOT NULL,
                        employeeName TEXT NOT NULL,
                        professionalCode TEXT NOT NULL,
                        documentType TEXT NOT NULL,
                        projectName TEXT NOT NULL,
                        status TEXT NOT NULL,
                        requestedBy TEXT NOT NULL,
                        requestedAt INTEGER NOT NULL,
                        approvedBy TEXT NOT NULL,
                        approvedAt INTEGER,
                        rejectionReason TEXT NOT NULL,
                        pdfFilePath TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        companyId TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): BtpDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BtpDatabase::class.java,
                    "btp_manager_offline.db"
                )
                    .addMigrations(
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7
                    )
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

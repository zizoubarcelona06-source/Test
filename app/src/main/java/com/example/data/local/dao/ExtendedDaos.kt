package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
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
import com.example.data.local.entity.VehicleEntity
import com.example.data.local.entity.VehicleTripLogEntity
import com.example.data.local.entity.WarehouseEntity
import com.example.data.local.entity.WorkerAttendanceLogEntity
import com.example.data.local.entity.WorkerTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkerAttendanceDao {
    @Query("SELECT * FROM attendance_logs WHERE companyId = :companyId ORDER BY date DESC, id DESC")
    fun observeByCompany(companyId: String): Flow<List<WorkerAttendanceLogEntity>>

    @Query("SELECT * FROM attendance_logs WHERE employeeId = :employeeId ORDER BY date DESC, id DESC")
    fun observeForEmployee(employeeId: Long): Flow<List<WorkerAttendanceLogEntity>>

    @Query("SELECT * FROM attendance_logs ORDER BY id ASC")
    suspend fun getAll(): List<WorkerAttendanceLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: WorkerAttendanceLogEntity): Long

    @Delete
    suspend fun delete(log: WorkerAttendanceLogEntity)
}

@Dao
interface WorkerTransactionDao {
    @Query("SELECT * FROM worker_transactions WHERE companyId = :companyId ORDER BY date DESC, id DESC")
    fun observeByCompany(companyId: String): Flow<List<WorkerTransactionEntity>>

    @Query("SELECT * FROM worker_transactions WHERE employeeId = :employeeId ORDER BY date DESC, id DESC")
    fun observeForEmployee(employeeId: Long): Flow<List<WorkerTransactionEntity>>

    @Query("SELECT * FROM worker_transactions ORDER BY id ASC")
    suspend fun getAll(): List<WorkerTransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tx: WorkerTransactionEntity): Long

    @Delete
    suspend fun delete(tx: WorkerTransactionEntity)
}

@Dao
interface PayrollBatchDao {
    @Query("SELECT * FROM payroll_batches WHERE companyId = :companyId ORDER BY createdAt DESC, id DESC")
    fun observeByCompany(companyId: String): Flow<List<PayrollBatchEntity>>

    @Query("SELECT * FROM payroll_batches WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): PayrollBatchEntity?

    @Query("SELECT COUNT(*) FROM payroll_batches WHERE companyId = :companyId")
    suspend fun countByCompany(companyId: String): Int

    @Query("SELECT * FROM payroll_batches ORDER BY id ASC")
    suspend fun getAll(): List<PayrollBatchEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(batch: PayrollBatchEntity): Long

    @Update
    suspend fun update(batch: PayrollBatchEntity)

    @Delete
    suspend fun delete(batch: PayrollBatchEntity)
}

@Dao
interface PayrollWorkerItemDao {
    @Query("SELECT * FROM payroll_items WHERE companyId = :companyId ORDER BY id DESC")
    fun observeByCompany(companyId: String): Flow<List<PayrollWorkerItemEntity>>

    @Query("SELECT * FROM payroll_items WHERE batchId = :batchId ORDER BY id ASC")
    fun observeForBatch(batchId: Long): Flow<List<PayrollWorkerItemEntity>>

    @Query("SELECT * FROM payroll_items WHERE batchId = :batchId ORDER BY id ASC")
    suspend fun getForBatch(batchId: Long): List<PayrollWorkerItemEntity>

    @Query("SELECT * FROM payroll_items WHERE employeeId = :employeeId ORDER BY id DESC")
    fun observeForEmployee(employeeId: Long): Flow<List<PayrollWorkerItemEntity>>

    @Query("SELECT * FROM payroll_items ORDER BY id ASC")
    suspend fun getAll(): List<PayrollWorkerItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PayrollWorkerItemEntity>)

    @Update
    suspend fun update(item: PayrollWorkerItemEntity)
}

@Dao
interface PayrollPaymentDao {
    @Query("SELECT * FROM payroll_payments WHERE companyId = :companyId ORDER BY createdAt DESC, id DESC")
    fun observeByCompany(companyId: String): Flow<List<PayrollPaymentEntity>>

    @Query("SELECT * FROM payroll_payments WHERE batchId = :batchId ORDER BY createdAt DESC, id DESC")
    fun observeForBatch(batchId: Long): Flow<List<PayrollPaymentEntity>>

    @Query("SELECT * FROM payroll_payments WHERE batchId = :batchId ORDER BY createdAt DESC")
    suspend fun getForBatch(batchId: Long): List<PayrollPaymentEntity>

    @Query("SELECT * FROM payroll_payments ORDER BY id ASC")
    suspend fun getAll(): List<PayrollPaymentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(payment: PayrollPaymentEntity): Long
}

@Dao
interface EquipmentMaintenanceDao {
    @Query("SELECT * FROM equipment_maintenance_logs WHERE companyId = :companyId ORDER BY entryDate DESC, id DESC")
    fun observeByCompany(companyId: String): Flow<List<EquipmentMaintenanceLogEntity>>

    @Query("SELECT * FROM equipment_maintenance_logs WHERE equipmentId = :equipmentId ORDER BY entryDate DESC, id DESC")
    fun observeForEquipment(equipmentId: Long): Flow<List<EquipmentMaintenanceLogEntity>>

    @Query("SELECT * FROM equipment_maintenance_logs ORDER BY id ASC")
    suspend fun getAll(): List<EquipmentMaintenanceLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: EquipmentMaintenanceLogEntity): Long

    @Update
    suspend fun update(log: EquipmentMaintenanceLogEntity)

    @Delete
    suspend fun delete(log: EquipmentMaintenanceLogEntity)
}

@Dao
interface WarehouseDao {
    @Query("SELECT * FROM warehouses WHERE companyId = :companyId ORDER BY id ASC")
    fun observeByCompany(companyId: String): Flow<List<WarehouseEntity>>

    @Query("SELECT COUNT(*) FROM warehouses WHERE companyId = :companyId")
    suspend fun countByCompany(companyId: String): Int

    @Query("SELECT * FROM warehouses ORDER BY id ASC")
    suspend fun getAll(): List<WarehouseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(warehouse: WarehouseEntity): Long

    @Update
    suspend fun update(warehouse: WarehouseEntity)

    @Delete
    suspend fun delete(warehouse: WarehouseEntity)
}

@Dao
interface EquipmentMovementDao {
    @Query("SELECT * FROM equipment_movements WHERE companyId = :companyId ORDER BY movementDate DESC, id DESC")
    fun observeByCompany(companyId: String): Flow<List<EquipmentMovementEntity>>

    @Query("SELECT * FROM equipment_movements WHERE equipmentId = :equipmentId ORDER BY movementDate DESC, id DESC")
    fun observeForEquipment(equipmentId: Long): Flow<List<EquipmentMovementEntity>>

    @Query("SELECT * FROM equipment_movements ORDER BY id ASC")
    suspend fun getAll(): List<EquipmentMovementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(movement: EquipmentMovementEntity): Long
}

@Dao
interface VehicleDao {
    @Query("SELECT * FROM vehicles WHERE companyId = :companyId ORDER BY id DESC")
    fun observeByCompany(companyId: String): Flow<List<VehicleEntity>>

    @Query("SELECT COUNT(*) FROM vehicles WHERE companyId = :companyId")
    suspend fun countByCompany(companyId: String): Int

    @Query("SELECT * FROM vehicles WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): VehicleEntity?

    @Query("SELECT * FROM vehicles ORDER BY id ASC")
    suspend fun getAll(): List<VehicleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vehicle: VehicleEntity): Long

    @Update
    suspend fun update(vehicle: VehicleEntity)

    @Delete
    suspend fun delete(vehicle: VehicleEntity)
}

@Dao
interface VehicleTripLogDao {
    @Query("SELECT * FROM vehicle_trip_logs WHERE companyId = :companyId ORDER BY date DESC, id DESC")
    fun observeByCompany(companyId: String): Flow<List<VehicleTripLogEntity>>

    @Query("SELECT * FROM vehicle_trip_logs WHERE vehicleId = :vehicleId ORDER BY date DESC, id DESC")
    fun observeForVehicle(vehicleId: Long): Flow<List<VehicleTripLogEntity>>

    @Query("SELECT * FROM vehicle_trip_logs ORDER BY id ASC")
    suspend fun getAll(): List<VehicleTripLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(trip: VehicleTripLogEntity): Long
}

@Dao
interface SiteDailyLogDao {
    @Query("SELECT * FROM site_daily_logs WHERE companyId = :companyId ORDER BY date DESC, id DESC")
    fun observeByCompany(companyId: String): Flow<List<SiteDailyLogEntity>>

    @Query("SELECT * FROM site_daily_logs ORDER BY id ASC")
    suspend fun getAll(): List<SiteDailyLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: SiteDailyLogEntity): Long

    @Delete
    suspend fun delete(log: SiteDailyLogEntity)
}

@Dao
interface ProjectTenderDao {
    @Query("SELECT * FROM project_tenders WHERE companyId = :companyId ORDER BY submissionDate DESC, id DESC")
    fun observeByCompany(companyId: String): Flow<List<ProjectTenderEntity>>

    @Query("SELECT * FROM project_tenders ORDER BY id ASC")
    suspend fun getAll(): List<ProjectTenderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tender: ProjectTenderEntity): Long

    @Update
    suspend fun update(tender: ProjectTenderEntity)

    @Delete
    suspend fun delete(tender: ProjectTenderEntity)
}

@Dao
interface FinancialLedgerDao {
    @Query("SELECT * FROM financial_ledger WHERE companyId = :companyId ORDER BY date DESC, id DESC")
    fun observeByCompany(companyId: String): Flow<List<FinancialLedgerEntity>>

    @Query("SELECT * FROM financial_ledger WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): FinancialLedgerEntity?

    @Query("SELECT * FROM financial_ledger WHERE sourceKey = :sourceKey AND companyId = :companyId LIMIT 1")
    suspend fun getBySourceKey(sourceKey: String, companyId: String): FinancialLedgerEntity?

    @Query("SELECT COUNT(*) FROM financial_ledger WHERE companyId = :companyId")
    suspend fun countByCompany(companyId: String): Int

    @Query("SELECT * FROM financial_ledger ORDER BY id ASC")
    suspend fun getAll(): List<FinancialLedgerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: FinancialLedgerEntity): Long

    @Update
    suspend fun update(entry: FinancialLedgerEntity)

    @Query("DELETE FROM financial_ledger WHERE id = :id AND isApproved = 0")
    suspend fun deleteIfNotApproved(id: Long): Int
}

@Dao
interface FinancialAuditLogDao {
    @Query("SELECT * FROM financial_audit_logs WHERE companyId = :companyId ORDER BY modifiedAt DESC, id DESC")
    fun observeByCompany(companyId: String): Flow<List<FinancialAuditLogEntity>>

    @Query("SELECT * FROM financial_audit_logs ORDER BY id ASC")
    suspend fun getAll(): List<FinancialAuditLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: FinancialAuditLogEntity): Long
}

@Dao
interface CurrencyRateDao {
    @Query("SELECT * FROM currency_rates ORDER BY code ASC")
    fun observeAll(): Flow<List<CurrencyRateEntity>>

    @Query("SELECT * FROM currency_rates WHERE code = :code OR symbol = :code LIMIT 1")
    suspend fun findByCodeOrSymbol(code: String): CurrencyRateEntity?

    @Query("SELECT * FROM currency_rates ORDER BY code ASC")
    suspend fun getAll(): List<CurrencyRateEntity>

    @Query("SELECT COUNT(*) FROM currency_rates")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(rate: CurrencyRateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(rates: List<CurrencyRateEntity>)
}

@Dao
interface StockMovementDao {
    @Query("SELECT * FROM stock_movements WHERE companyId = :companyId ORDER BY date DESC, id DESC")
    fun observeByCompany(companyId: String): Flow<List<StockMovementEntity>>

    @Query("SELECT * FROM stock_movements WHERE materialId = :materialId ORDER BY date DESC, id DESC")
    fun observeForMaterial(materialId: Long): Flow<List<StockMovementEntity>>

    @Query("SELECT * FROM stock_movements WHERE companyId = :companyId ORDER BY id ASC")
    suspend fun getAllByCompany(companyId: String): List<StockMovementEntity>

    @Query("SELECT * FROM stock_movements ORDER BY id ASC")
    suspend fun getAll(): List<StockMovementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(movement: StockMovementEntity): Long

    @Delete
    suspend fun delete(movement: StockMovementEntity)
}

@Dao
interface PurchaseOrderDao {
    @Query("SELECT * FROM purchase_orders WHERE companyId = :companyId ORDER BY orderDate DESC, id DESC")
    fun observeByCompany(companyId: String): Flow<List<PurchaseOrderEntity>>

    @Query("SELECT COUNT(*) FROM purchase_orders WHERE companyId = :companyId")
    suspend fun countByCompany(companyId: String): Int

    @Query("SELECT * FROM purchase_orders WHERE companyId = :companyId ORDER BY id ASC")
    suspend fun getAllByCompany(companyId: String): List<PurchaseOrderEntity>

    @Query("SELECT * FROM purchase_orders ORDER BY id ASC")
    suspend fun getAll(): List<PurchaseOrderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(order: PurchaseOrderEntity): Long

    @Update
    suspend fun update(order: PurchaseOrderEntity)

    @Delete
    suspend fun delete(order: PurchaseOrderEntity)
}

@Dao
interface ProfessionalDocumentRequestDao {
    @Query("SELECT * FROM professional_document_requests WHERE companyId = :companyId ORDER BY requestedAt DESC, id DESC")
    fun observeByCompany(companyId: String): Flow<List<ProfessionalDocumentRequestEntity>>

    @Query("SELECT * FROM professional_document_requests WHERE employeeId = :employeeId ORDER BY requestedAt DESC, id DESC")
    fun observeForEmployee(employeeId: Long): Flow<List<ProfessionalDocumentRequestEntity>>

    @Query("SELECT * FROM professional_document_requests WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ProfessionalDocumentRequestEntity?

    @Query("SELECT COUNT(*) FROM professional_document_requests WHERE companyId = :companyId")
    suspend fun countByCompany(companyId: String): Int

    @Query("SELECT * FROM professional_document_requests WHERE companyId = :companyId ORDER BY id ASC")
    suspend fun getAllByCompany(companyId: String): List<ProfessionalDocumentRequestEntity>

    @Query("SELECT * FROM professional_document_requests ORDER BY id ASC")
    suspend fun getAll(): List<ProfessionalDocumentRequestEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(req: ProfessionalDocumentRequestEntity): Long

    @Update
    suspend fun update(req: ProfessionalDocumentRequestEntity)

    @Delete
    suspend fun delete(req: ProfessionalDocumentRequestEntity)
}

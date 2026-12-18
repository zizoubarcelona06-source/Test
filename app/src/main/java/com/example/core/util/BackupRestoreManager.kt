package com.example.core.util

import android.content.Context
import com.example.data.local.BtpDatabase
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.CompanyWorkspaceEntity
import com.example.data.local.entity.CurrencyRateEntity
import com.example.data.local.entity.EmployeeEntity
import com.example.data.local.entity.EquipmentEntity
import com.example.data.local.entity.EquipmentMaintenanceLogEntity
import com.example.data.local.entity.ExpenseEntity
import com.example.data.local.entity.FinancialLedgerEntity
import com.example.data.local.entity.InvoiceEntity
import com.example.data.local.entity.MaterialEntity
import com.example.data.local.entity.PayrollBatchEntity
import com.example.data.local.entity.ProjectEntity
import com.example.data.local.entity.ProjectTenderEntity
import com.example.data.local.entity.ScheduleTaskEntity
import com.example.data.local.entity.SiteDailyLogEntity
import com.example.data.local.entity.SiteEntity
import com.example.data.local.entity.SupplierEntity
import com.example.data.local.entity.VehicleEntity
import com.example.data.local.entity.WarehouseEntity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class BackupSummary(
    val file: File,
    val totalRecords: Int,
    val createdAt: Long
)

object BackupRestoreManager {

    private fun backupsDir(context: Context): File =
        File(context.filesDir, "backups").apply { if (!exists()) mkdirs() }

    suspend fun createFullJsonBackup(context: Context, db: BtpDatabase, companyId: String): Result<BackupSummary> {
        return try {
            val root = JSONObject()
            root.put("format", "VELTRON_MANAGER_BACKUP_V7")
            val now = System.currentTimeMillis()
            root.put("createdAt", now)
            root.put("companyId", companyId)

            var count = 0

            val wsArr = JSONArray()
            db.companyWorkspaceDao().getAll().forEach { w ->
                wsArr.put(
                    JSONObject()
                        .put("id", w.id)
                        .put("name", w.name)
                        .put("sectorCode", w.sectorCode)
                        .put("currencySymbol", w.currencySymbol)
                        .put("enabledModulesCsv", w.enabledModulesCsv)
                )
                count++
            }
            root.put("workspaces", wsArr)

            val projArr = JSONArray()
            db.projectDao().getAllByCompany(companyId).forEach { p ->
                projArr.put(
                    JSONObject()
                        .put("code", p.code)
                        .put("name", p.name)
                        .put("clientName", p.clientName)
                        .put("location", p.location)
                        .put("budget", p.budget)
                        .put("spentAmount", p.spentAmount)
                        .put("contractValue", p.contractValue)
                        .put("revenueAmount", p.revenueAmount)
                        .put("managerName", p.managerName)
                        .put("startDate", p.startDate)
                        .put("endDate", p.endDate)
                        .put("progressPercent", p.progressPercent)
                        .put("status", p.status)
                        .put("description", p.description)
                        .put("companyId", p.companyId)
                )
                count++
            }
            root.put("projects", projArr)

            val empArr = JSONArray()
            db.employeeDao().getAllByCompany(companyId).forEach { e ->
                empArr.put(
                    JSONObject()
                        .put("fullName", e.fullName)
                        .put("role", e.role)
                        .put("phone", e.phone)
                        .put("nationalId", e.nationalId)
                        .put("dailyWage", e.dailyWage)
                        .put("wageType", e.wageType)
                        .put("hourlyRate", e.hourlyRate)
                        .put("monthlySalary", e.monthlySalary)
                        .put("workedDays", e.workedDays)
                        .put("workedHours", e.workedHours)
                        .put("advancesTotal", e.advancesTotal)
                        .put("bonusesTotal", e.bonusesTotal)
                        .put("deductionsTotal", e.deductionsTotal)
                        .put("debtsBalance", e.debtsBalance)
                        .put("assignedSiteName", e.assignedSiteName)
                        .put("assignedProjectName", e.assignedProjectName)
                        .put("attendanceStatus", e.attendanceStatus)
                        .put("hireDate", e.hireDate)
                        .put("specialty", e.specialty)
                        .put("experienceYears", e.experienceYears)
                        .put("qualifications", e.qualifications)
                        .put("rewardPoints", e.rewardPoints)
                        .put("companyId", e.companyId)
                )
                count++
            }
            root.put("employees", empArr)

            val eqArr = JSONArray()
            db.equipmentDao().getAllByCompany(companyId).forEach { eq ->
                eqArr.put(
                    JSONObject()
                        .put("name", eq.name)
                        .put("code", eq.code)
                        .put("category", eq.category)
                        .put("status", eq.status)
                        .put("storageState", eq.storageState)
                        .put("assignedSiteName", eq.assignedSiteName)
                        .put("assignedProjectName", eq.assignedProjectName)
                        .put("nextMaintenanceDate", eq.nextMaintenanceDate)
                        .put("hourlyCost", eq.hourlyCost)
                        .put("manufacturer", eq.manufacturer)
                        .put("model", eq.model)
                        .put("purchasePrice", eq.purchasePrice)
                        .put("estimatedValue", eq.estimatedValue)
                        .put("companyId", eq.companyId)
                )
                count++
            }
            root.put("equipment", eqArr)

            val matArr = JSONArray()
            db.materialDao().getAllByCompany(companyId).forEach { m ->
                matArr.put(
                    JSONObject()
                        .put("name", m.name)
                        .put("sku", m.sku)
                        .put("unit", m.unit)
                        .put("quantityInStock", m.quantityInStock)
                        .put("minThreshold", m.minThreshold)
                        .put("unitPrice", m.unitPrice)
                        .put("supplierName", m.supplierName)
                        .put("warehouseLocation", m.warehouseLocation)
                        .put("companyId", m.companyId)
                )
                count++
            }
            root.put("materials", matArr)

            val expArr = JSONArray()
            db.expenseDao().getAllByCompany(companyId).forEach { ex ->
                expArr.put(
                    JSONObject()
                        .put("title", ex.title)
                        .put("category", ex.category)
                        .put("amount", ex.amount)
                        .put("currency", ex.currency)
                        .put("exchangeRate", ex.exchangeRate)
                        .put("baseAmount", ex.baseAmount)
                        .put("date", ex.date)
                        .put("projectName", ex.projectName)
                        .put("paymentMethod", ex.paymentMethod)
                        .put("notes", ex.notes)
                        .put("sourceRefKey", ex.sourceRefKey)
                        .put("companyId", ex.companyId)
                )
                count++
            }
            root.put("expenses", expArr)

            val invArr = JSONArray()
            db.invoiceDao().getAllByCompany(companyId).forEach { inv ->
                invArr.put(
                    JSONObject()
                        .put("invoiceNumber", inv.invoiceNumber)
                        .put("type", inv.type)
                        .put("partyName", inv.partyName)
                        .put("projectName", inv.projectName)
                        .put("totalAmount", inv.totalAmount)
                        .put("paidAmount", inv.paidAmount)
                        .put("issueDate", inv.issueDate)
                        .put("dueDate", inv.dueDate)
                        .put("status", inv.status)
                        .put("currency", inv.currency)
                        .put("companyId", inv.companyId)
                )
                count++
            }
            root.put("invoices", invArr)

            val vehArr = JSONArray()
            db.vehicleDao().getAll().filter { it.companyId == companyId }.forEach { v ->
                vehArr.put(
                    JSONObject()
                        .put("name", v.name)
                        .put("plateNumber", v.plateNumber)
                        .put("vehicleType", v.vehicleType)
                        .put("driverName", v.driverName)
                        .put("assignedProjectName", v.assignedProjectName)
                        .put("purchaseCost", v.purchaseCost)
                        .put("fuelCostTotal", v.fuelCostTotal)
                        .put("odometerKm", v.odometerKm)
                        .put("companyId", v.companyId)
                )
                count++
            }
            root.put("vehicles", vehArr)

            val stockArr = JSONArray()
            db.stockMovementDao().getAllByCompany(companyId).forEach { sm ->
                stockArr.put(
                    JSONObject()
                        .put("materialName", sm.materialName)
                        .put("movementType", sm.movementType)
                        .put("quantity", sm.quantity)
                        .put("unit", sm.unit)
                        .put("totalValue", sm.totalValue)
                        .put("projectName", sm.projectName)
                        .put("date", sm.date)
                )
                count++
            }
            root.put("stockMovements", stockArr)

            val poArr = JSONArray()
            db.purchaseOrderDao().getAllByCompany(companyId).forEach { po ->
                poArr.put(
                    JSONObject()
                        .put("orderNumber", po.orderNumber)
                        .put("supplierName", po.supplierName)
                        .put("materialName", po.materialName)
                        .put("quantity", po.quantity)
                        .put("totalAmount", po.totalAmount)
                        .put("orderDate", po.orderDate)
                        .put("status", po.status)
                )
                count++
            }
            root.put("purchaseOrders", poArr)

            val file = File(backupsDir(context), "veltron_backup_${companyId}_${now}.json")
            file.writeText(root.toString(2), Charsets.UTF_8)
            Result.success(BackupSummary(file = file, totalRecords = count, createdAt = now))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun listLocalBackups(context: Context): List<File> =
        backupsDir(context).listFiles()
            ?.filter { it.isFile && it.extension.equals("json", true) }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()

    suspend fun restoreFromBackupFile(db: BtpDatabase, file: File): Result<Int> {
        return try {
            val root = JSONObject(file.readText(Charsets.UTF_8))
            val cid = root.optString("companyId").ifBlank { com.example.data.local.entity.DEFAULT_COMPANY_ID }
            var restored = 0

            val existingProjCodes = db.projectDao().getAllByCompany(cid).map { it.code }.toHashSet()
            root.optJSONArray("projects")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val code = o.optString("code")
                    if (code !in existingProjCodes) {
                        db.projectDao().insert(
                            ProjectEntity(
                                code = code,
                                name = o.optString("name"),
                                clientName = o.optString("clientName"),
                                location = o.optString("location"),
                                budget = o.optDouble("budget", 0.0),
                                spentAmount = o.optDouble("spentAmount", 0.0),
                                contractValue = o.optDouble("contractValue", 0.0),
                                revenueAmount = o.optDouble("revenueAmount", 0.0),
                                managerName = o.optString("managerName"),
                                startDate = o.optString("startDate"),
                                endDate = o.optString("endDate"),
                                progressPercent = o.optInt("progressPercent", 0),
                                status = o.optString("status", "قيد التنفيذ"),
                                description = o.optString("description"),
                                companyId = cid
                            )
                        )
                        restored++
                    }
                }
            }

            val existingEmpNames = db.employeeDao().getAllByCompany(cid).map { "${it.fullName}|${it.phone}" }.toHashSet()
            root.optJSONArray("employees")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val key = "${o.optString("fullName")}|${o.optString("phone")}"
                    if (key !in existingEmpNames) {
                        db.employeeDao().insert(
                            EmployeeEntity(
                                fullName = o.optString("fullName"),
                                role = o.optString("role"),
                                phone = o.optString("phone"),
                                nationalId = o.optString("nationalId"),
                                dailyWage = o.optDouble("dailyWage", 0.0),
                                wageType = o.optString("wageType", "يومي"),
                                hourlyRate = o.optDouble("hourlyRate", 0.0),
                                monthlySalary = o.optDouble("monthlySalary", 0.0),
                                workedDays = o.optInt("workedDays", 22),
                                workedHours = o.optDouble("workedHours", 176.0),
                                advancesTotal = o.optDouble("advancesTotal", 0.0),
                                bonusesTotal = o.optDouble("bonusesTotal", 0.0),
                                deductionsTotal = o.optDouble("deductionsTotal", 0.0),
                                debtsBalance = o.optDouble("debtsBalance", 0.0),
                                assignedSiteName = o.optString("assignedSiteName", "-"),
                                assignedProjectName = o.optString("assignedProjectName"),
                                attendanceStatus = o.optString("attendanceStatus", "حاضر"),
                                hireDate = o.optString("hireDate"),
                                specialty = o.optString("specialty"),
                                experienceYears = o.optInt("experienceYears", 0),
                                qualifications = o.optString("qualifications"),
                                rewardPoints = o.optInt("rewardPoints", 100),
                                companyId = cid
                            )
                        )
                        restored++
                    }
                }
            }

            Result.success(restored)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

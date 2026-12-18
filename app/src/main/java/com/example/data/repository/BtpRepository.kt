package com.example.data.repository

import com.example.core.sector.VeltronModuleRegistry
import com.example.core.security.SecurityUtils
import com.example.data.local.BtpDatabase
import com.example.data.local.DatabaseSeeder
import com.example.data.local.entity.ChatChannelEntity
import com.example.data.local.entity.ChatMessageEntity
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
import com.example.data.local.entity.SyncOutboxEntity
import com.example.data.local.entity.UserAccountEntity
import com.example.data.local.entity.UserSessionDeviceEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import java.util.UUID

sealed class AuthResult {
    data class Success(val user: UserAccountEntity) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

@OptIn(ExperimentalCoroutinesApi::class)
class BtpRepository(
    private val db: BtpDatabase,
    var onOutboxChanged: (() -> Unit)? = null
) {

    private val _activeCompanyId = MutableStateFlow(DEFAULT_COMPANY_ID)
    val activeCompanyId: StateFlow<String> = _activeCompanyId.asStateFlow()

    val companyWorkspaces: Flow<List<CompanyWorkspaceEntity>> = db.companyWorkspaceDao().observeAll()
    val customSectors: Flow<List<CustomSectorEntity>> = db.customSectorDao().observeAll()

    fun setActiveCompanyId(companyId: String) {
        val target = companyId.trim().ifBlank { DEFAULT_COMPANY_ID }
        if (_activeCompanyId.value != target) {
            _activeCompanyId.value = target
        }
    }

    suspend fun upsertCompanyWorkspace(workspace: CompanyWorkspaceEntity) {
        db.companyWorkspaceDao().upsert(workspace)
    }

    suspend fun getCompanyWorkspace(companyId: String): CompanyWorkspaceEntity? =
        db.companyWorkspaceDao().getById(companyId)

    suspend fun updateWorkspaceModules(companyId: String, enabledModulesCsv: String) {
        val ws = db.companyWorkspaceDao().getById(companyId) ?: return
        db.companyWorkspaceDao().upsert(ws.copy(enabledModulesCsv = enabledModulesCsv))
    }

    suspend fun createLocalCompanyWithSector(
        name: String,
        sectorCode: String,
        currencySymbol: String,
        customSectorTitle: String = "",
        customSectorTagline: String = "",
        seedSampleData: Boolean = true,
        phone: String = "",
        address: String = ""
    ): CompanyWorkspaceEntity {
        val id = "comp_local_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val resolvedSectorCode = if (customSectorTitle.isNotBlank()) {
            val createdSector = addCustomSector(
                displayName = customSectorTitle,
                tagline = customSectorTagline,
                baseTemplateCode = sectorCode.ifBlank { "BTP" }
            )
            createdSector.code
        } else {
            sectorCode.ifBlank { "BTP" }
        }
        val ws = CompanyWorkspaceEntity(
            id = id,
            name = name.trim().ifBlank { "شركة جديدة" },
            sectorCode = resolvedSectorCode,
            customSectorTitle = customSectorTitle.trim(),
            customSectorTagline = customSectorTagline.trim(),
            currencySymbol = currencySymbol.trim().ifBlank { "د.ج" },
            inviteCode = "",
            isCloudLinked = false,
            enabledModulesCsv = VeltronModuleRegistry.defaultCsvForSector(resolvedSectorCode),
            phone = phone.trim(),
            address = address.trim()
        )
        db.companyWorkspaceDao().upsert(ws)
        if (seedSampleData) {
            DatabaseSeeder.seedStarterDataForSectorCompany(
                db = db,
                companyId = id,
                sectorCode = resolvedSectorCode,
                companyName = ws.name
            )
        }
        DatabaseSeeder.ensureEnterpriseSeedData(db, id)
        if (db.chatChannelDao().countByCompany(id) == 0) {
            db.chatChannelDao().insert(
                ChatChannelEntity(
                    name = "الإدارة العامة - ${ws.name}",
                    channelType = "ANNOUNCEMENT",
                    projectName = ws.name,
                    lastMessagePreview = "مرحباً بكم في مساحة الشركة المستقلة",
                    companyId = id
                )
            )
        }
        _activeCompanyId.value = id
        return ws
    }

    suspend fun createCompanyWithAdmin(
        companyName: String,
        sectorCode: String,
        currencySymbol: String,
        adminFullName: String,
        adminPhone: String,
        adminPassword: String,
        recoveryHint: String = "",
        customSectorTitle: String = "",
        customSectorTagline: String = "",
        seedSampleData: Boolean = true
    ): Result<Pair<CompanyWorkspaceEntity, UserAccountEntity>> {
        val cleanPhone = normalizeDigits(adminPhone).trim().replace(" ", "").replace("-", "")
        val cleanPass = normalizeDigits(adminPassword)
        val cleanName = adminFullName.trim()
        if (companyName.isBlank() || cleanName.isBlank() || cleanPhone.length < 8 || cleanPass.length < 4) {
            return Result.failure(IllegalArgumentException("ERR_CREATE_USER_FIELDS"))
        }
        val baseUsername = "mgr_${cleanPhone.takeLast(8)}"
        if (db.userAccountDao().getByPhoneOrUsername(cleanPhone) != null) {
            return Result.failure(IllegalArgumentException("ERR_USER_EXISTS"))
        }
        val ws = createLocalCompanyWithSector(
            name = companyName,
            sectorCode = sectorCode,
            currencySymbol = currencySymbol,
            customSectorTitle = customSectorTitle,
            customSectorTagline = customSectorTagline,
            seedSampleData = seedSampleData,
            phone = cleanPhone
        )
        val salt = SecurityUtils.generateSalt()
        val hash = SecurityUtils.hashPassword(cleanPass, salt)
        val uniqueUsername = if (db.userAccountDao().getByUsername(baseUsername) == null) {
            baseUsername
        } else {
            "${baseUsername}_${System.currentTimeMillis() % 1000}"
        }
        val adminId = db.userAccountDao().insert(
            UserAccountEntity(
                fullName = cleanName,
                username = uniqueUsername,
                phone = cleanPhone,
                role = "المدير العام",
                passwordHash = hash,
                salt = salt,
                isActive = true,
                branchName = ws.name,
                companyId = ws.id,
                recoveryHint = recoveryHint.trim(),
                lastLoginAt = System.currentTimeMillis()
            )
        )
        val adminUser = db.userAccountDao().getById(adminId)
            ?: return Result.failure(IllegalStateException("ERR_GENERIC_AUTH"))
        recordSyncOperation("COMPANY", adminId, "CREATE", "${ws.name} • Admin: $cleanName")
        return Result.success(ws to adminUser)
    }

    suspend fun addCustomSector(
        displayName: String,
        tagline: String = "",
        baseTemplateCode: String = "BTP"
    ): CustomSectorEntity {
        val cleanName = displayName.trim().ifBlank { "تخصص مخصص" }
        val code = "CUSTOM_${UUID.randomUUID().toString().replace("-", "").take(8).uppercase()}"
        val entity = CustomSectorEntity(
            code = code,
            displayName = cleanName,
            tagline = tagline.trim(),
            baseTemplateCode = baseTemplateCode
        )
        db.customSectorDao().upsert(entity)
        return entity
    }

    suspend fun seedSectorStarterDataIfEmpty(companyId: String, sectorCode: String, companyName: String) {
        DatabaseSeeder.seedStarterDataForSectorCompany(db, companyId, sectorCode, companyName)
    }

    // Initialization / Seeding
    suspend fun initializeOfflineData() {
        DatabaseSeeder.ensureInitialDataSeeded(db)
    }

    suspend fun resetSampleData() {
        DatabaseSeeder.resetAndSeedSampleData(db, _activeCompanyId.value)
    }

    // Users & Auth (strictly scoped by active companyId in UI management)
    val users: Flow<List<UserAccountEntity>> = _activeCompanyId.flatMapLatest { cid ->
        db.userAccountDao().observeByCompany(cid)
    }

    private fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
                in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    suspend fun authenticate(phoneOrUsername: String, password: String): AuthResult {
        DatabaseSeeder.ensureUsersSeeded(db)
        val trimmedRaw = phoneOrUsername.trim()
        val normalized = normalizeDigits(trimmedRaw).replace(" ", "").replace("-", "")
        val normalizedPass = normalizeDigits(password)
        val account = db.userAccountDao().getByPhoneOrUsername(normalized)
            ?: db.userAccountDao().observeAll().first().firstOrNull {
                it.fullName.trim().equals(trimmedRaw, ignoreCase = true)
            }
            ?: return AuthResult.Error("رقم الهاتف أو كلمة المرور غير صحيحة")
        if (!account.isActive) {
            return AuthResult.Error("هذا الحساب معطل حالياً، يرجى مراجعة المدير")
        }
        val valid = SecurityUtils.verifyPassword(password, account.salt, account.passwordHash) ||
            (normalizedPass != password && SecurityUtils.verifyPassword(normalizedPass, account.salt, account.passwordHash))
        if (!valid) {
            return AuthResult.Error("رقم الهاتف أو كلمة المرور غير صحيحة")
        }
        val targetCompanyId = account.companyId.ifBlank { DEFAULT_COMPANY_ID }
        val updated = account.copy(
            lastLoginAt = System.currentTimeMillis(),
            companyId = targetCompanyId
        )
        db.userAccountDao().update(updated)
        _activeCompanyId.value = targetCompanyId
        return AuthResult.Success(updated)
    }

    suspend fun recoverPassword(
        phoneOrUsername: String,
        verificationFullNameOrHint: String,
        newPassword: String
    ): Result<UserAccountEntity> {
        val cleanedId = normalizeDigits(phoneOrUsername.trim()).replace(" ", "").replace("-", "")
        val cleanedVerify = verificationFullNameOrHint.trim()
        val cleanedPass = normalizeDigits(newPassword)
        if (cleanedId.isBlank() || cleanedVerify.isBlank() || cleanedPass.length < 4) {
            return Result.failure(IllegalArgumentException("ERR_RECOVERY_INVALID"))
        }
        val user = db.userAccountDao().getByPhoneOrUsername(cleanedId)
            ?: return Result.failure(IllegalArgumentException("ERR_RECOVERY_NOT_FOUND"))
        val nameMatch = user.fullName.trim().equals(cleanedVerify, ignoreCase = true)
        val hintMatch = user.recoveryHint.isNotBlank() &&
            user.recoveryHint.trim().equals(cleanedVerify, ignoreCase = true)
        if (!nameMatch && !hintMatch) {
            return Result.failure(IllegalArgumentException("ERR_RECOVERY_MISMATCH"))
        }
        val newSalt = SecurityUtils.generateSalt()
        val newHash = SecurityUtils.hashPassword(cleanedPass, newSalt)
        val updated = user.copy(passwordHash = newHash, salt = newSalt)
        db.userAccountDao().update(updated)
        recordSyncOperation("USER_SECURITY", user.id, "UPDATE", "Password recovered: ${user.username}")
        return Result.success(updated)
    }

    suspend fun getUserById(id: Long): UserAccountEntity? = db.userAccountDao().getById(id)

    suspend fun createUser(
        fullName: String,
        username: String,
        phone: String,
        role: String,
        password: String,
        companyId: String = _activeCompanyId.value,
        assignedProjectName: String = "",
        recoveryHint: String = ""
    ): Result<Long> {
        val cleanUsername = username.trim()
        val cleanPhone = normalizeDigits(phone).trim().replace(" ", "").replace("-", "")
        val cleanPass = normalizeDigits(password)
        val targetCid = companyId.ifBlank { DEFAULT_COMPANY_ID }
        if (db.userAccountDao().getByPhoneOrUsername(cleanPhone) != null ||
            db.userAccountDao().getByUsername(cleanUsername) != null
        ) {
            return Result.failure(IllegalArgumentException("رقم الهاتف أو اسم المستخدم مسجل مسبقاً"))
        }
        val salt = SecurityUtils.generateSalt()
        val hash = SecurityUtils.hashPassword(cleanPass, salt)
        val id = db.userAccountDao().insert(
            UserAccountEntity(
                fullName = fullName.trim(),
                username = cleanUsername,
                phone = cleanPhone,
                role = role,
                passwordHash = hash,
                salt = salt,
                isActive = true,
                companyId = targetCid,
                assignedProjectName = assignedProjectName.trim(),
                recoveryHint = recoveryHint.trim()
            )
        )
        recordSyncOperation("USER", id, "CREATE", "${fullName.trim()} ($role)")
        return Result.success(id)
    }

    suspend fun changePassword(userId: Long, newPassword: String) {
        val user = db.userAccountDao().getById(userId) ?: return
        val newSalt = SecurityUtils.generateSalt()
        val newHash = SecurityUtils.hashPassword(newPassword, newSalt)
        db.userAccountDao().update(user.copy(passwordHash = newHash, salt = newSalt))
        recordSyncOperation("USER_SECURITY", userId, "UPDATE", user.username)
    }

    suspend fun verifyAndChangePassword(
        userId: Long,
        currentPassword: String,
        newPassword: String
    ): Result<Unit> {
        val user = db.userAccountDao().getById(userId)
            ?: return Result.failure(IllegalStateException("User not found"))
        if (!SecurityUtils.verifyPassword(currentPassword, user.salt, user.passwordHash)) {
            return Result.failure(IllegalArgumentException("ERR_WRONG_CURRENT_PASSWORD"))
        }
        if (newPassword.length < 4) {
            return Result.failure(IllegalArgumentException("ERR_SHORT_PASSWORD"))
        }
        val newSalt = SecurityUtils.generateSalt()
        val newHash = SecurityUtils.hashPassword(newPassword, newSalt)
        db.userAccountDao().update(user.copy(passwordHash = newHash, salt = newSalt))
        recordSyncOperation("USER_SECURITY", userId, "UPDATE", user.username)
        return Result.success(Unit)
    }

    suspend fun updateUserLanguage(userId: Long, langCode: String): UserAccountEntity? {
        db.userAccountDao().updatePreferredLanguage(userId, langCode)
        recordSyncOperation("USER_PREFS", userId, "UPDATE", "lang=$langCode")
        return db.userAccountDao().getById(userId)
    }

    suspend fun updateUserProfile(
        userId: Long,
        fullName: String,
        branchName: String,
        avatarUri: String
    ): UserAccountEntity? {
        db.userAccountDao().updateProfile(userId, fullName.trim(), branchName.trim(), avatarUri)
        recordSyncOperation("USER_PROFILE", userId, "UPDATE", fullName.trim())
        return db.userAccountDao().getById(userId)
    }

    suspend fun toggleUserActive(user: UserAccountEntity) {
        db.userAccountDao().update(user.copy(isActive = !user.isActive))
        recordSyncOperation("USER", user.id, "UPDATE", "${user.username}: active=${!user.isActive}")
    }

    // Active Devices / Sessions
    fun observeUserDevices(userId: Long): Flow<List<UserSessionDeviceEntity>> =
        db.userSessionDeviceDao().observeForUser(userId)

    suspend fun registerCurrentDeviceSession(
        userId: Long,
        deviceName: String,
        deviceModel: String
    ) {
        val count = db.userSessionDeviceDao().countForUser(userId)
        if (count == 0) {
            db.userSessionDeviceDao().insert(
                UserSessionDeviceEntity(
                    userId = userId,
                    deviceName = deviceName,
                    deviceModel = deviceModel,
                    locationLabel = "المقر / الميدان",
                    lastActiveAt = System.currentTimeMillis(),
                    isCurrentDevice = true,
                    isActive = true
                )
            )
            db.userSessionDeviceDao().insert(
                UserSessionDeviceEntity(
                    userId = userId,
                    deviceName = "Samsung Galaxy Tab S9 (المكتب)",
                    deviceModel = "Tablet • Android 14",
                    locationLabel = "المكتب الهندسي",
                    lastActiveAt = System.currentTimeMillis() - 86_400_000L,
                    isCurrentDevice = false,
                    isActive = true
                )
            )
        }
    }

    suspend fun revokeDeviceSession(deviceId: Long) {
        db.userSessionDeviceDao().revokeDevice(deviceId)
        recordSyncOperation("DEVICE_SESSION", deviceId, "UPDATE", "Revoke device #$deviceId")
    }

    // Projects (scoped to active company)
    val projects: Flow<List<ProjectEntity>> = _activeCompanyId.flatMapLatest { cid ->
        db.projectDao().observeByCompany(cid)
    }
    suspend fun saveProject(project: ProjectEntity) {
        val isCreate = project.id == 0L
        val scoped = if (isCreate) project.copy(companyId = _activeCompanyId.value) else project
        val id = if (isCreate) db.projectDao().insert(scoped) else {
            db.projectDao().update(scoped)
            scoped.id
        }
        recordSyncOperation("PROJECT", id, if (isCreate) "CREATE" else "UPDATE", scoped.name)
    }
    suspend fun deleteProject(project: ProjectEntity) {
        db.projectDao().delete(project)
        recordSyncOperation("PROJECT", project.id, "DELETE", project.name)
    }

    // Sites
    val sites: Flow<List<SiteEntity>> = _activeCompanyId.flatMapLatest { cid ->
        db.siteDao().observeByCompany(cid)
    }
    suspend fun saveSite(site: SiteEntity) {
        val isCreate = site.id == 0L
        val scoped = if (isCreate) site.copy(companyId = _activeCompanyId.value) else site
        val id = if (isCreate) db.siteDao().insert(scoped) else {
            db.siteDao().update(scoped)
            scoped.id
        }
        recordSyncOperation("SITE", id, if (isCreate) "CREATE" else "UPDATE", scoped.name)
    }
    suspend fun deleteSite(site: SiteEntity) {
        db.siteDao().delete(site)
        recordSyncOperation("SITE", site.id, "DELETE", site.name)
    }

    // Schedule Tasks
    val scheduleTasks: Flow<List<ScheduleTaskEntity>> = _activeCompanyId.flatMapLatest { cid ->
        db.scheduleTaskDao().observeByCompany(cid)
    }
    suspend fun saveScheduleTask(task: ScheduleTaskEntity) {
        val isCreate = task.id == 0L
        val cid = _activeCompanyId.value
        val scoped = if (isCreate) task.copy(companyId = cid) else task
        val id = if (isCreate) db.scheduleTaskDao().insert(scoped) else {
            db.scheduleTaskDao().update(scoped)
            scoped.id
        }
        recordSyncOperation("TASK", id, if (isCreate) "CREATE" else "UPDATE", scoped.title)
        if (isCreate) {
            db.notificationDao().insert(
                NotificationEntity(
                    category = "TASKS",
                    title = scoped.title,
                    message = "${scoped.projectName} • ${scoped.dueDate}",
                    targetTab = "PROJECTS",
                    targetSubTab = 2,
                    relatedEntityId = id,
                    isRead = false,
                    audience = "ALL",
                    companyId = cid
                )
            )
        }
    }
    suspend fun updateScheduleTaskProgress(task: ScheduleTaskEntity, newProgress: Int) {
        val clamped = newProgress.coerceIn(0, 100)
        val completed = clamped >= 100
        db.scheduleTaskDao().update(
            task.copy(progress = clamped, isCompleted = completed)
        )
        recordSyncOperation("TASK", task.id, "UPDATE", "${task.title} ($clamped%)")
    }
    suspend fun deleteScheduleTask(task: ScheduleTaskEntity) {
        db.scheduleTaskDao().delete(task)
        recordSyncOperation("TASK", task.id, "DELETE", task.title)
    }

    // Employees
    val employees: Flow<List<EmployeeEntity>> = _activeCompanyId.flatMapLatest { cid ->
        db.employeeDao().observeByCompany(cid)
    }
    suspend fun saveEmployee(employee: EmployeeEntity) {
        val isCreate = employee.id == 0L
        val scoped = if (isCreate) employee.copy(companyId = _activeCompanyId.value) else employee
        val id = if (isCreate) {
            val insertedId = db.employeeDao().insert(scoped)
            if (scoped.professionalCode.isBlank()) {
                db.employeeDao().update(
                    scoped.copy(
                        id = insertedId,
                        professionalCode = "EMP-${1000 + insertedId}"
                    )
                )
            }
            insertedId
        } else {
            val withCode = if (scoped.professionalCode.isBlank()) {
                scoped.copy(professionalCode = "EMP-${1000 + scoped.id}")
            } else scoped
            db.employeeDao().update(withCode)
            withCode.id
        }
        recordSyncOperation("EMPLOYEE", id, if (isCreate) "CREATE" else "UPDATE", scoped.fullName)
    }
    suspend fun deleteEmployee(employee: EmployeeEntity) {
        db.employeeDao().delete(employee)
        recordSyncOperation("EMPLOYEE", employee.id, "DELETE", employee.fullName)
    }

    // Equipment & Fault Reporting
    val equipment: Flow<List<EquipmentEntity>> = _activeCompanyId.flatMapLatest { cid ->
        db.equipmentDao().observeByCompany(cid)
    }
    val equipmentFaults: Flow<List<EquipmentFaultEntity>> = _activeCompanyId.flatMapLatest { cid ->
        db.equipmentFaultDao().observeByCompany(cid)
    }

    suspend fun saveEquipment(item: EquipmentEntity) {
        val isCreate = item.id == 0L
        val scoped = if (isCreate) item.copy(companyId = _activeCompanyId.value) else item
        val id = if (isCreate) db.equipmentDao().insert(scoped) else {
            db.equipmentDao().update(scoped)
            scoped.id
        }
        recordSyncOperation("EQUIPMENT", id, if (isCreate) "CREATE" else "UPDATE", scoped.name)
    }
    suspend fun deleteEquipment(item: EquipmentEntity) {
        db.equipmentDao().delete(item)
        recordSyncOperation("EQUIPMENT", item.id, "DELETE", item.name)
    }

    suspend fun reportEquipmentFault(
        equipmentName: String,
        siteName: String,
        severity: String,
        description: String,
        reporter: UserAccountEntity
    ): Long {
        val cid = _activeCompanyId.value
        val faultId = db.equipmentFaultDao().insert(
            EquipmentFaultEntity(
                equipmentName = equipmentName.trim(),
                siteName = siteName.trim(),
                severity = severity,
                description = description.trim(),
                reportedByUserId = reporter.id,
                reportedByName = reporter.fullName,
                companyId = cid
            )
        )
        // Put matching equipment into maintenance status automatically within active company
        val companyEquipment = db.equipmentDao().observeByCompany(cid).first()
        companyEquipment.firstOrNull {
            it.name.equals(equipmentName.trim(), ignoreCase = true) ||
                equipmentName.contains(it.code, ignoreCase = true)
        }?.let { eq ->
            db.equipmentDao().update(eq.copy(status = "صيانة"))
        }
        db.notificationDao().insert(
            NotificationEntity(
                category = "EQUIPMENT",
                title = "${equipmentName.trim()} ($severity)",
                message = "${reporter.fullName}: ${description.trim()}",
                targetTab = "RESOURCES",
                targetSubTab = 1,
                relatedEntityId = faultId,
                isRead = false,
                audience = "ALL",
                companyId = cid
            )
        )
        recordSyncOperation("EQUIPMENT_FAULT", faultId, "CREATE", "${equipmentName.trim()} - $severity")
        return faultId
    }

    // Materials
    val materials: Flow<List<MaterialEntity>> = _activeCompanyId.flatMapLatest { cid ->
        db.materialDao().observeByCompany(cid)
    }
    suspend fun saveMaterial(material: MaterialEntity) {
        val isCreate = material.id == 0L
        val scoped = if (isCreate) material.copy(companyId = _activeCompanyId.value) else material
        val id = if (isCreate) db.materialDao().insert(scoped) else {
            db.materialDao().update(scoped)
            scoped.id
        }
        recordSyncOperation("MATERIAL", id, if (isCreate) "CREATE" else "UPDATE", scoped.name)
    }
    suspend fun deleteMaterial(material: MaterialEntity) {
        db.materialDao().delete(material)
        recordSyncOperation("MATERIAL", material.id, "DELETE", material.name)
    }

    // Expenses
    val expenses: Flow<List<ExpenseEntity>> = _activeCompanyId.flatMapLatest { cid ->
        db.expenseDao().observeByCompany(cid)
    }
    suspend fun saveExpense(expense: ExpenseEntity) {
        val isCreate = expense.id == 0L
        val scoped = if (isCreate) expense.copy(companyId = _activeCompanyId.value) else expense
        val id = if (isCreate) db.expenseDao().insert(scoped) else {
            db.expenseDao().update(scoped)
            scoped.id
        }
        recordSyncOperation("EXPENSE", id, if (isCreate) "CREATE" else "UPDATE", scoped.title)
    }
    suspend fun deleteExpense(expense: ExpenseEntity) {
        db.expenseDao().delete(expense)
        recordSyncOperation("EXPENSE", expense.id, "DELETE", expense.title)
    }

    // Invoices
    val invoices: Flow<List<InvoiceEntity>> = _activeCompanyId.flatMapLatest { cid ->
        db.invoiceDao().observeByCompany(cid)
    }
    suspend fun saveInvoice(invoice: InvoiceEntity) {
        val isCreate = invoice.id == 0L
        val scoped = if (isCreate) invoice.copy(companyId = _activeCompanyId.value) else invoice
        val id = if (isCreate) db.invoiceDao().insert(scoped) else {
            db.invoiceDao().update(scoped)
            scoped.id
        }
        recordSyncOperation("INVOICE", id, if (isCreate) "CREATE" else "UPDATE", scoped.invoiceNumber)
    }
    suspend fun recordInvoicePayment(invoice: InvoiceEntity, addedAmount: Double) {
        val newPaid = (invoice.paidAmount + addedAmount).coerceIn(0.0, invoice.totalAmount)
        val newStatus = when {
            newPaid >= invoice.totalAmount -> "مدفوعة"
            newPaid > 0.0 -> "مدفوعة جزئياً"
            else -> "غير مدفوعة"
        }
        db.invoiceDao().update(invoice.copy(paidAmount = newPaid, status = newStatus))
        recordSyncOperation("INVOICE", invoice.id, "UPDATE", "${invoice.invoiceNumber} ($newStatus)")
    }
    suspend fun deleteInvoice(invoice: InvoiceEntity) {
        db.invoiceDao().delete(invoice)
        recordSyncOperation("INVOICE", invoice.id, "DELETE", invoice.invoiceNumber)
    }

    // Clients
    val clients: Flow<List<ClientEntity>> = _activeCompanyId.flatMapLatest { cid ->
        db.clientDao().observeByCompany(cid)
    }
    suspend fun saveClient(client: ClientEntity) {
        val isCreate = client.id == 0L
        val scoped = if (isCreate) client.copy(companyId = _activeCompanyId.value) else client
        val id = if (isCreate) db.clientDao().insert(scoped) else {
            db.clientDao().update(scoped)
            scoped.id
        }
        recordSyncOperation("CLIENT", id, if (isCreate) "CREATE" else "UPDATE", scoped.name)
    }
    suspend fun deleteClient(client: ClientEntity) {
        db.clientDao().delete(client)
        recordSyncOperation("CLIENT", client.id, "DELETE", client.name)
    }

    // Suppliers
    val suppliers: Flow<List<SupplierEntity>> = _activeCompanyId.flatMapLatest { cid ->
        db.supplierDao().observeByCompany(cid)
    }
    suspend fun saveSupplier(supplier: SupplierEntity) {
        val isCreate = supplier.id == 0L
        val scoped = if (isCreate) supplier.copy(companyId = _activeCompanyId.value) else supplier
        val id = if (isCreate) db.supplierDao().insert(scoped) else {
            db.supplierDao().update(scoped)
            scoped.id
        }
        recordSyncOperation("SUPPLIER", id, if (isCreate) "CREATE" else "UPDATE", scoped.name)
    }
    suspend fun deleteSupplier(supplier: SupplierEntity) {
        db.supplierDao().delete(supplier)
        recordSyncOperation("SUPPLIER", supplier.id, "DELETE", supplier.name)
    }

    // VELTRON Chat (strictly scoped per companyId)
    val chatChannels: Flow<List<ChatChannelEntity>> = _activeCompanyId.flatMapLatest { cid ->
        db.chatChannelDao().observeByCompany(cid)
    }
    val allChatMessages: Flow<List<ChatMessageEntity>> = _activeCompanyId.flatMapLatest { cid ->
        db.chatMessageDao().observeByCompany(cid)
    }

    fun observeChannelMessages(channelId: Long): Flow<List<ChatMessageEntity>> =
        db.chatMessageDao().observeForChannel(channelId)

    suspend fun sendChatMessage(
        channelId: Long,
        sender: UserAccountEntity,
        content: String,
        attachmentType: String = "NONE",
        attachmentName: String = "",
        attachmentUri: String = "",
        durationSec: Int = 0
    ): Long {
        val now = System.currentTimeMillis()
        val cid = _activeCompanyId.value
        val preview = when {
            content.isNotBlank() -> content.trim()
            attachmentName.isNotBlank() -> attachmentName
            else -> attachmentType
        }
        val msgId = db.chatMessageDao().insert(
            ChatMessageEntity(
                channelId = channelId,
                senderUserId = sender.id,
                senderName = sender.fullName,
                senderRole = sender.role,
                content = content.trim(),
                attachmentType = attachmentType,
                attachmentName = attachmentName,
                attachmentUri = attachmentUri,
                timestamp = now,
                isRead = true,
                syncStatus = "PENDING",
                companyId = cid,
                deliveryStatus = "SENT",
                durationSec = durationSec
            )
        )
        db.chatChannelDao().updateLastMessage(
            channelId = channelId,
            preview = preview,
            timestamp = now,
            unreadCount = 0
        )
        recordSyncOperation("CHAT_MESSAGE", msgId, "MESSAGE", "${sender.fullName}: ${preview.take(40)}")
        return msgId
    }

    suspend fun createChatChannel(
        name: String,
        channelType: String,
        projectName: String = "",
        participantIdsCsv: String = ""
    ): Long {
        val id = db.chatChannelDao().insert(
            ChatChannelEntity(
                name = name.trim(),
                channelType = channelType,
                projectName = projectName.trim(),
                participantIdsCsv = participantIdsCsv,
                lastMessagePreview = "",
                lastMessageAt = System.currentTimeMillis(),
                unreadCount = 0,
                companyId = _activeCompanyId.value
            )
        )
        recordSyncOperation("CHAT_CHANNEL", id, "CREATE", name.trim())
        return id
    }

    suspend fun markChannelRead(channelId: Long) {
        db.chatChannelDao().markChannelRead(channelId)
        db.chatMessageDao().markChannelMessagesRead(channelId)
    }

    suspend fun markAllChannelsRead() {
        val cid = _activeCompanyId.value
        db.chatChannelDao().markAllReadByCompany(cid)
        db.chatMessageDao().markAllMessagesReadByCompany(cid)
    }

    // Notifications & Preferences (strictly scoped per companyId)
    val notifications: Flow<List<NotificationEntity>> = _activeCompanyId.flatMapLatest { cid ->
        db.notificationDao().observeByCompany(cid)
    }

    fun observeNotificationPreferences(userId: Long): Flow<List<NotificationPreferenceEntity>> =
        db.notificationPreferenceDao().observeForUser(userId)

    suspend fun markNotificationRead(id: Long) {
        db.notificationDao().markRead(id)
    }

    suspend fun markAllNotificationsRead() {
        db.notificationDao().markAllReadByCompany(_activeCompanyId.value)
    }

    suspend fun setNotificationPreference(userId: Long, category: String, enabled: Boolean) {
        val existing = db.notificationPreferenceDao().getPreference(userId, category)
        if (existing == null) {
            db.notificationPreferenceDao().insert(
                NotificationPreferenceEntity(
                    userId = userId,
                    category = category,
                    enabled = enabled
                )
            )
        } else {
            db.notificationPreferenceDao().update(existing.copy(enabled = enabled))
        }
        recordSyncOperation("NOTIF_PREF", userId, "UPDATE", "$category=$enabled")
    }

    // Sync Outbox
    val syncOutbox: Flow<List<SyncOutboxEntity>> = db.syncOutboxDao().observeAll()

    suspend fun recordSyncOperation(
        entityType: String,
        entityId: Long,
        operation: String,
        summary: String
    ) {
        db.syncOutboxDao().insert(
            SyncOutboxEntity(
                entityType = entityType,
                entityId = entityId,
                operation = operation,
                payloadSummary = summary,
                status = "PENDING"
            )
        )
        onOutboxChanged?.invoke()
    }
}

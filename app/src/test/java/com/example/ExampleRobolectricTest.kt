package com.example

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.core.localization.AppLanguage
import com.example.core.localization.cloudStringsFor
import com.example.core.localization.stringsFor
import com.example.core.navigation.BtpBackOutcome
import com.example.core.navigation.BtpNavOutcome
import com.example.core.navigation.BtpNavigationController
import com.example.core.navigation.DetailEntityType
import com.example.core.navigation.NavRoute
import com.example.core.navigation.buildBreadcrumbs
import com.example.core.sector.CustomSectorSpec
import com.example.core.sector.IndustrySector
import com.example.core.sector.SectorCatalog
import com.example.core.security.RolePermissionPolicy
import com.example.core.security.SecurityUtils
import com.example.data.local.BtpDatabase
import com.example.data.local.entity.DEFAULT_COMPANY_ID
import com.example.data.local.entity.EmployeeEntity
import com.example.data.local.entity.EquipmentEntity
import com.example.data.local.entity.MaterialEntity
import com.example.data.local.entity.ProjectEntity
import com.example.data.repository.AuthResult
import com.example.data.repository.BtpRepository
import com.example.data.repository.ExtendedOperationsRepository
import com.example.ui.screens.dashboard.BtpDestinationTab
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches Veltron Manager`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Veltron Manager", appName)
    }

    @Test
    fun `password hashing verifies correctly`() {
        val salt = SecurityUtils.generateSalt()
        val hash = SecurityUtils.hashPassword("123456", salt)
        assertTrue(SecurityUtils.verifyPassword("123456", salt, hash))
        assertFalse(SecurityUtils.verifyPassword("wrong", salt, hash))
    }

    @Test
    fun `offline room database seeds and authenticates by phone and username`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, BtpDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = BtpRepository(db)
            repo.initializeOfflineData()

            val adminByPhone = repo.authenticate("0550 00 00 01", "123456")
            assertTrue(adminByPhone is AuthResult.Success)
            assertEquals("مدير عام", (adminByPhone as AuthResult.Success).user.role)

            val engineerByPhone = repo.authenticate("0550000002", "123456")
            assertTrue(engineerByPhone is AuthResult.Success)

            val invalid = repo.authenticate("0550000001", "000000")
            assertTrue(invalid is AuthResult.Error)

            val initialProjects = repo.projects.first()
            assertTrue(initialProjects.isNotEmpty())

            repo.saveProject(
                ProjectEntity(
                    code = "PRJ-TEST",
                    name = "مشروع تجريبي",
                    clientName = "عميل",
                    location = "الجزائر",
                    budget = 500000.0,
                    startDate = "2026-11-19",
                    endDate = "2027-01-01"
                )
            )
            val updatedProjects = repo.projects.first()
            assertEquals(initialProjects.size + 1, updatedProjects.size)
        } finally {
            db.close()
        }
    }

    @Test
    fun `all 9 requested languages plus existing load with non-blank topbar strings and RTL direction`() {
        val requiredCodes = listOf("ar", "fr", "en", "es", "de", "it", "pt", "tr", "zh")
        requiredCodes.forEach { code ->
            val lang = AppLanguage.fromCode(code)
            assertEquals(code, lang.code)
            val strings = stringsFor(lang)
            assertTrue(strings.loginButton.isNotBlank())
            assertTrue(strings.projectsHubTitle.isNotBlank())
            assertTrue(strings.translateTerm("قيد التنفيذ").isNotBlank())
            assertTrue(strings.authErrorText("ERR_INVALID_CREDENTIALS").isNotBlank())
            assertTrue(strings.topBar.chatTitle.isNotBlank())
            assertTrue(strings.topBar.notificationsTitle.isNotBlank())
            assertTrue(strings.topBar.syncStatusTitle.isNotBlank())
            assertTrue(strings.topBar.tasksCenterTitle.isNotBlank())
            assertTrue(strings.topBar.quickActionsTitle.isNotBlank())
            assertTrue(strings.topBar.globalSearchTitle.isNotBlank())
        }
        assertTrue(AppLanguage.AR.isRtl)
        assertFalse(AppLanguage.FR.isRtl)
        assertFalse(AppLanguage.EN.isRtl)
        assertFalse(AppLanguage.PT.isRtl)
        assertFalse(AppLanguage.ZH.isRtl)
    }

    @Test
    fun `per-user language preference persists independently without affecting other users`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, BtpDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = BtpRepository(db)
            repo.initializeOfflineData()

            val admin = (repo.authenticate("admin", "123456") as AuthResult.Success).user
            val engineer = (repo.authenticate("engineer", "123456") as AuthResult.Success).user

            repo.updateUserLanguage(admin.id, "es")
            repo.updateUserLanguage(engineer.id, "pt")

            val reloadedAdmin = repo.getUserById(admin.id)!!
            val reloadedEngineer = repo.getUserById(engineer.id)!!

            assertEquals("es", reloadedAdmin.preferredLanguageCode)
            assertEquals("pt", reloadedEngineer.preferredLanguageCode)
        } finally {
            db.close()
        }
    }

    @Test
    fun `btp chat sends messages with attachments and queues offline sync outbox`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, BtpDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = BtpRepository(db)
            repo.initializeOfflineData()

            val engineer = (repo.authenticate("engineer", "123456") as AuthResult.Success).user
            val channels = repo.chatChannels.first()
            assertTrue(channels.isNotEmpty())
            val channel = channels.first()

            repo.sendChatMessage(
                channelId = channel.id,
                sender = engineer,
                content = "تم رفع تقرير الفحص",
                attachmentType = "DOCUMENT",
                attachmentName = "Inspection_SiteB.pdf",
                attachmentUri = "content://docs/inspection.pdf"
            )

            val msgs = repo.observeChannelMessages(channel.id).first()
            assertTrue(msgs.any { it.content == "تم رفع تقرير الفحص" && it.attachmentName == "Inspection_SiteB.pdf" })

            repo.markChannelRead(channel.id)
            val updatedChannel = repo.chatChannels.first().first { it.id == channel.id }
            assertEquals(0, updatedChannel.unreadCount)

            val outbox = repo.syncOutbox.first()
            assertTrue(outbox.any { it.entityType == "CHAT_MESSAGE" && it.operation == "MESSAGE" && it.status == "PENDING" })
        } finally {
            db.close()
        }
    }

    @Test
    fun `role permissions isolate finance and admin security and persist notification preferences`() = runTest {
        val adminPerms = RolePermissionPolicy.permissionsFor("مدير عام")
        val engPerms = RolePermissionPolicy.permissionsFor("مهندس موقع")

        assertTrue(adminPerms.canViewFinance)
        assertTrue(adminPerms.canPostAnnouncement)
        assertTrue("FINANCE" in adminPerms.allowedNotificationCategories)
        assertTrue("ADMIN_SECURITY" in adminPerms.allowedNotificationCategories)

        assertFalse(engPerms.canViewFinance)
        assertFalse(engPerms.canAddExpense)
        assertFalse(engPerms.canPostAnnouncement)
        assertFalse("FINANCE" in engPerms.allowedNotificationCategories)
        assertFalse("ADMIN_SECURITY" in engPerms.allowedNotificationCategories)

        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, BtpDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = BtpRepository(db)
            repo.initializeOfflineData()
            val engineer = (repo.authenticate("engineer", "123456") as AuthResult.Success).user

            repo.setNotificationPreference(engineer.id, "EQUIPMENT", false)
            val prefs = repo.observeNotificationPreferences(engineer.id).first()
            assertEquals(false, prefs.first { it.category == "EQUIPMENT" }.enabled)
        } finally {
            db.close()
        }
    }

    @Test
    fun `equipment fault report updates status creates notification and device session revoke works`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, BtpDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = BtpRepository(db)
            repo.initializeOfflineData()
            val engineer = (repo.authenticate("engineer", "123456") as AuthResult.Success).user

            repo.reportEquipmentFault(
                equipmentName = "حفارة هيدروليكية CAT 320",
                siteName = "ورشة المقطع الكيلومتري 14",
                severity = "عالية",
                description = "تسرب زيت هيدروليك من الذراع الرئيسي",
                reporter = engineer
            )

            val equipment = repo.equipment.first().first { it.name == "حفارة هيدروليكية CAT 320" }
            assertEquals("صيانة", equipment.status)

            val notifications = repo.notifications.first()
            assertTrue(notifications.any { it.category == "EQUIPMENT" && it.message.contains("تسرب زيت") })

            repo.registerCurrentDeviceSession(engineer.id, "Pixel 9 Pro", "Android 15")
            val devices = repo.observeUserDevices(engineer.id).first()
            assertTrue(devices.size >= 2)
            val secondary = devices.first { !it.isCurrentDevice }
            repo.revokeDeviceSession(secondary.id)
            val updatedDevices = repo.observeUserDevices(engineer.id).first()
            assertFalse(updatedDevices.first { it.id == secondary.id }.isActive)
        } finally {
            db.close()
        }
    }

    @Test
    fun `non destructive migration 2 to 3 preserves existing data and creates top bar tables`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_test_btp.db"
        context.deleteDatabase(dbName)

        // Create a v2 schema database manually and insert sample records
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(2) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS user_accounts (
                                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                fullName TEXT NOT NULL,
                                username TEXT NOT NULL,
                                phone TEXT NOT NULL,
                                role TEXT NOT NULL,
                                passwordHash TEXT NOT NULL,
                                salt TEXT NOT NULL,
                                isActive INTEGER NOT NULL,
                                createdAt INTEGER NOT NULL,
                                lastLoginAt INTEGER
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS schedule_tasks (
                                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                title TEXT NOT NULL,
                                projectName TEXT NOT NULL,
                                siteName TEXT NOT NULL,
                                assignedTeam TEXT NOT NULL,
                                startDate TEXT NOT NULL,
                                dueDate TEXT NOT NULL,
                                priority TEXT NOT NULL,
                                isCompleted INTEGER NOT NULL,
                                progress INTEGER NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            "INSERT INTO user_accounts (fullName, username, phone, role, passwordHash, salt, isActive, createdAt) VALUES ('Legacy User', 'legacy', '0550998877', 'مدير عام', 'hash', 'salt', 1, 1000)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        val rawDb = helper.writableDatabase
        BtpDatabase.MIGRATION_2_3.migrate(rawDb)

        val cursor = rawDb.query("SELECT fullName, preferredLanguageCode, branchName, rewardPoints FROM user_accounts WHERE username = 'legacy'")
        assertTrue(cursor.moveToFirst())
        assertEquals("Legacy User", cursor.getString(0))
        assertEquals("ar", cursor.getString(1))
        assertNotNull(cursor.getString(2))
        assertEquals(120, cursor.getInt(3))
        cursor.close()

        val chatCursor = rawDb.query("SELECT COUNT(*) FROM chat_channels")
        assertTrue(chatCursor.moveToFirst())
        assertEquals(0, chatCursor.getInt(0))
        chatCursor.close()

        rawDb.close()
        helper.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun `sector catalog adapts banners emblems modules and equipment illustrations across all sectors and custom sectors`() {
        IndustrySector.entries.forEach { sector ->
            val profile = SectorCatalog.resolve(sector.code, AppLanguage.AR)
            assertEquals(sector.code, profile.code)
            assertFalse(profile.isCustom)
            assertEquals(16, profile.moduleTitles.size)
            assertTrue(profile.heroTagline.isNotBlank())
            assertTrue(profile.suggestedEquipmentCategories.isNotEmpty())
        }

        val custom = CustomSectorSpec(
            code = "CUSTOM_SOLAR",
            displayName = "الطاقة الشمسية",
            tagline = "مشاريع الألواح الشمسية والربط",
            baseTemplateCode = "ELECTRICITY"
        )
        val customProfile = SectorCatalog.resolve("CUSTOM_SOLAR", AppLanguage.AR, custom)
        assertTrue(customProfile.isCustom)
        assertEquals("الطاقة الشمسية", customProfile.displayName)
        assertEquals(R.drawable.img_sector_electricity, customProfile.heroBannerRes)

        assertEquals(R.drawable.ic_eq_excavator, SectorCatalog.resolveEquipmentDrawableRes("حفارة", "CAT 320"))
        assertEquals(R.drawable.ic_eq_transformer, SectorCatalog.resolveEquipmentDrawableRes("محول كهربائي", "220kV"))
        assertEquals(R.drawable.ic_eq_pump, SectorCatalog.resolveEquipmentDrawableRes("مضخة مياه", "KSB"))
        assertEquals(R.drawable.ic_eq_telecom_rig, SectorCatalog.resolveEquipmentDrawableRes("برج اتصالات", "5G"))
    }

    @Test
    fun `multi-company workspace registration isolates projects and equipment per company`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, BtpDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = BtpRepository(db)
            repo.initializeOfflineData()

            val defaultProjects = repo.projects.first()
            assertTrue(defaultProjects.isNotEmpty())

            val elecWorkspace = repo.createLocalCompanyWithSector(
                name = "شركة الكهرباء الحديثة",
                sectorCode = "ELECTRICITY",
                currencySymbol = "د.ج"
            )
            val elecProjects = repo.projects.first()
            assertTrue(elecProjects.isNotEmpty())
            assertTrue(elecProjects.all { it.companyId == elecWorkspace.id })

            repo.saveEquipment(
                EquipmentEntity(
                    name = "محول 60/220 ك.ف",
                    code = "TRF-220",
                    category = "محول كهربائي",
                    assignedSiteName = "محطة الشرق",
                    nextMaintenanceDate = "2026-12-30",
                    imageUri = "file:///equipment_photos/trf.jpg"
                )
            )
            val elecEquip = repo.equipment.first()
            assertTrue(elecEquip.any { it.code == "TRF-220" && it.companyId == elecWorkspace.id && it.imageUri.contains("trf.jpg") })

            // Switch back to default company — previous data intact and isolated
            repo.setActiveCompanyId(DEFAULT_COMPANY_ID)
            val restoredDefaultEquip = repo.equipment.first()
            assertFalse(restoredDefaultEquip.any { it.code == "TRF-220" })
            assertEquals(defaultProjects.size, repo.projects.first().size)
        } finally {
            db.close()
        }
    }

    @Test
    fun `non destructive migration 4 to 5 adds multi-company columns and equipment imageUri preserving records`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_4_5_btp.db"
        context.deleteDatabase(dbName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(4) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        val tables = listOf(
                            "user_accounts" to "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, fullName TEXT NOT NULL, username TEXT NOT NULL, phone TEXT NOT NULL, role TEXT NOT NULL, branchName TEXT NOT NULL, preferredLanguageCode TEXT NOT NULL, avatarUri TEXT NOT NULL, rewardPoints INTEGER NOT NULL, passwordHash TEXT NOT NULL, salt TEXT NOT NULL, isActive INTEGER NOT NULL, createdAt INTEGER NOT NULL, lastLoginAt INTEGER",
                            "projects" to "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, code TEXT NOT NULL, name TEXT NOT NULL, clientName TEXT NOT NULL, location TEXT NOT NULL, budget REAL NOT NULL, spentAmount REAL NOT NULL, startDate TEXT NOT NULL, endDate TEXT NOT NULL, progressPercent INTEGER NOT NULL, status TEXT NOT NULL, description TEXT NOT NULL",
                            "sites" to "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, projectName TEXT NOT NULL, name TEXT NOT NULL, address TEXT NOT NULL, supervisorName TEXT NOT NULL, workerCount INTEGER NOT NULL, safetyStatus TEXT NOT NULL, status TEXT NOT NULL, dailyNote TEXT NOT NULL",
                            "schedule_tasks" to "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, projectName TEXT NOT NULL, siteName TEXT NOT NULL, assignedTeam TEXT NOT NULL, startDate TEXT NOT NULL, dueDate TEXT NOT NULL, priority TEXT NOT NULL, isCompleted INTEGER NOT NULL, progress INTEGER NOT NULL",
                            "employees" to "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, fullName TEXT NOT NULL, role TEXT NOT NULL, phone TEXT NOT NULL, nationalId TEXT NOT NULL, dailyWage REAL NOT NULL, assignedSiteName TEXT NOT NULL, attendanceStatus TEXT NOT NULL, hireDate TEXT NOT NULL, isActive INTEGER NOT NULL",
                            "equipment" to "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, code TEXT NOT NULL, category TEXT NOT NULL, status TEXT NOT NULL, assignedSiteName TEXT NOT NULL, nextMaintenanceDate TEXT NOT NULL, hourlyCost REAL NOT NULL",
                            "materials" to "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, sku TEXT NOT NULL, unit TEXT NOT NULL, quantityInStock REAL NOT NULL, minThreshold REAL NOT NULL, unitPrice REAL NOT NULL, supplierName TEXT NOT NULL, warehouseLocation TEXT NOT NULL",
                            "expenses" to "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, category TEXT NOT NULL, amount REAL NOT NULL, date TEXT NOT NULL, projectName TEXT NOT NULL, paymentMethod TEXT NOT NULL, notes TEXT NOT NULL",
                            "invoices" to "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, invoiceNumber TEXT NOT NULL, type TEXT NOT NULL, partyName TEXT NOT NULL, projectName TEXT NOT NULL, totalAmount REAL NOT NULL, paidAmount REAL NOT NULL, issueDate TEXT NOT NULL, dueDate TEXT NOT NULL, status TEXT NOT NULL",
                            "clients" to "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, companyName TEXT NOT NULL, phone TEXT NOT NULL, email TEXT NOT NULL, address TEXT NOT NULL, taxId TEXT NOT NULL, notes TEXT NOT NULL",
                            "suppliers" to "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, category TEXT NOT NULL, phone TEXT NOT NULL, email TEXT NOT NULL, address TEXT NOT NULL, balanceOwed REAL NOT NULL, notes TEXT NOT NULL",
                            "chat_channels" to "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, channelType TEXT NOT NULL, projectName TEXT NOT NULL, participantIdsCsv TEXT NOT NULL, lastMessagePreview TEXT NOT NULL, lastMessageAt INTEGER NOT NULL, unreadCount INTEGER NOT NULL",
                            "chat_messages" to "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, channelId INTEGER NOT NULL, senderUserId INTEGER NOT NULL, senderName TEXT NOT NULL, senderRole TEXT NOT NULL, content TEXT NOT NULL, attachmentType TEXT NOT NULL, attachmentName TEXT NOT NULL, attachmentUri TEXT NOT NULL, timestamp INTEGER NOT NULL, isRead INTEGER NOT NULL",
                            "notifications" to "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, category TEXT NOT NULL, title TEXT NOT NULL, message TEXT NOT NULL, targetTab TEXT NOT NULL, targetSubTab INTEGER NOT NULL, relatedEntityId INTEGER, isRead INTEGER NOT NULL, createdAt INTEGER NOT NULL, audience TEXT NOT NULL",
                            "equipment_faults" to "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, equipmentName TEXT NOT NULL, siteName TEXT NOT NULL, severity TEXT NOT NULL, description TEXT NOT NULL, reportedByUserId INTEGER NOT NULL, reportedByName TEXT NOT NULL, createdAt INTEGER NOT NULL, status TEXT NOT NULL",
                            "sync_outbox" to "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, entityType TEXT NOT NULL, entityId INTEGER NOT NULL, operation TEXT NOT NULL, payloadSummary TEXT NOT NULL, createdAt INTEGER NOT NULL, status TEXT NOT NULL, retryCount INTEGER NOT NULL, lastError TEXT NOT NULL"
                        )
                        tables.forEach { (table, cols) ->
                            db.execSQL("CREATE TABLE IF NOT EXISTS $table ($cols)")
                        }
                        db.execSQL(
                            "INSERT INTO equipment (name, code, category, status, assignedSiteName, nextMaintenanceDate, hourlyCost) VALUES ('Legacy Crane', 'EQ-99', 'رافعة', 'في الخدمة', 'Site A', '2026-12-30', 5000.0)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        val rawDb = helper.writableDatabase
        BtpDatabase.MIGRATION_4_5.migrate(rawDb)

        val eqCursor = rawDb.query("SELECT name, companyId, imageUri FROM equipment WHERE code = 'EQ-99'")
        assertTrue(eqCursor.moveToFirst())
        assertEquals("Legacy Crane", eqCursor.getString(0))
        assertEquals(DEFAULT_COMPANY_ID, eqCursor.getString(1))
        assertEquals("", eqCursor.getString(2))
        eqCursor.close()

        val wsCursor = rawDb.query("SELECT COUNT(*) FROM company_workspaces")
        assertTrue(wsCursor.moveToFirst())
        wsCursor.close()

        rawDb.close()
        helper.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun `navigation history stack returns to previously visited screens and triggers exit confirm at root home`() {
        val adminPerms = RolePermissionPolicy.permissionsFor("مدير عام")
        val nav = BtpNavigationController()

        assertTrue(nav.currentRoute.isRootHome)
        // Pressing Back on Home prompts exit confirmation instead of exiting silently
        assertTrue(nav.popBack(adminPerms) is BtpBackOutcome.ConfirmAppExit)

        // Navigate: Home -> Projects -> Project #42 -> Resources(subTab=0) -> Employee #7
        assertEquals(BtpNavOutcome.Navigated, nav.navigateToTab(BtpDestinationTab.PROJECTS, 0, adminPerms))
        assertEquals(
            BtpNavOutcome.Navigated,
            nav.openDetail(BtpDestinationTab.PROJECTS, 0, DetailEntityType.PROJECT, 42L, "طريق الهضاب", adminPerms)
        )
        assertEquals(BtpNavOutcome.Navigated, nav.navigateToTab(BtpDestinationTab.RESOURCES, 0, adminPerms))
        assertEquals(
            BtpNavOutcome.Navigated,
            nav.openDetail(BtpDestinationTab.RESOURCES, 0, DetailEntityType.EMPLOYEE, 7L, "أحمد بن علي", adminPerms)
        )

        // Back pops in exact reverse order
        val back1 = nav.popBack(adminPerms) as BtpBackOutcome.NavigatedBack
        assertEquals(BtpDestinationTab.RESOURCES, back1.destination.tab)
        assertFalse(back1.destination.isDetail)

        val back2 = nav.popBack(adminPerms) as BtpBackOutcome.NavigatedBack
        assertEquals(DetailEntityType.PROJECT, back2.destination.detailType)
        assertEquals(42L, back2.destination.detailId)

        val back3 = nav.popBack(adminPerms) as BtpBackOutcome.NavigatedBack
        assertEquals(BtpDestinationTab.PROJECTS, back3.destination.tab)
        assertFalse(back3.destination.isDetail)

        val back4 = nav.popBack(adminPerms) as BtpBackOutcome.NavigatedBack
        assertTrue(back4.destination.isRootHome)

        assertTrue(nav.popBack(adminPerms) is BtpBackOutcome.ConfirmAppExit)
    }

    @Test
    fun `navigation respects RBAC forward blocks and skips unauthorized history entries on back and permission change`() {
        val adminPerms = RolePermissionPolicy.permissionsFor("مدير عام")
        val engineerPerms = RolePermissionPolicy.permissionsFor("مهندس موقع")
        val nav = BtpNavigationController()

        // Forward blocked for site engineer into Finance module or Finance detail
        val financeAttempt = nav.navigateToTab(BtpDestinationTab.FINANCE, 1, engineerPerms)
        assertTrue(financeAttempt is BtpNavOutcome.AccessDenied)
        assertTrue(nav.currentRoute.isRootHome)

        val invoiceDetailAttempt = nav.openDetail(
            BtpDestinationTab.FINANCE, 1, DetailEntityType.INVOICE, 9L, "INV-009", engineerPerms
        )
        assertTrue(invoiceDetailAttempt is BtpNavOutcome.AccessDenied)

        // If admin navigated Home -> Projects -> Finance -> Reports and role downgrades to engineer:
        nav.navigateToTab(BtpDestinationTab.PROJECTS, 0, adminPerms)
        nav.navigateToTab(BtpDestinationTab.FINANCE, 0, adminPerms)
        nav.navigateToTab(BtpDestinationTab.REPORTS, 0, adminPerms)

        // Popping back with engineer permissions must skip restricted FINANCE route and land on PROJECTS
        val skippedBack = nav.popBack(engineerPerms) as BtpBackOutcome.NavigatedBack
        assertEquals(BtpDestinationTab.PROJECTS, skippedBack.destination.tab)

        // Sanitize also removes Finance when Finance is currently open during a role switch
        nav.navigateToTab(BtpDestinationTab.FINANCE, 0, adminPerms)
        assertTrue(nav.sanitizeForPermissions(engineerPerms))
        assertEquals(BtpDestinationTab.PROJECTS, nav.currentRoute.tab)
    }

    @Test
    fun `breadcrumbs reflect module hierarchy and trim history on breadcrumb tap`() {
        val adminPerms = RolePermissionPolicy.permissionsFor("مدير عام")
        val strings = stringsFor(AppLanguage.EN)
        val cs = cloudStringsFor(AppLanguage.EN)
        val sector = SectorCatalog.resolve("BTP", AppLanguage.EN)
        val nav = BtpNavigationController()

        nav.navigateToTab(BtpDestinationTab.FINANCE, 2, adminPerms)
        nav.openDetail(
            tab = BtpDestinationTab.FINANCE,
            subTab = 2,
            detailType = DetailEntityType.SUPPLIER,
            detailId = 15L,
            detailLabel = "Cement Co.",
            permissions = adminPerms,
            partnerTypeTab = 1
        )

        val crumbs = buildBreadcrumbs(nav.currentRoute, strings, cs, sector)
        assertEquals(4, crumbs.size)
        assertEquals("Home", crumbs[0].label)
        assertEquals("Cement Co.", crumbs.last().label)
        assertTrue(crumbs.last().isCurrent)
        assertFalse(crumbs[2].isCurrent)

        // Tapping Partners segment navigates back cleanly to Suppliers partner tab
        assertEquals(BtpNavOutcome.Navigated, nav.navigateViaBreadcrumb(crumbs[2].targetRoute, adminPerms))
        assertFalse(nav.currentRoute.isDetail)
        assertEquals(BtpDestinationTab.FINANCE, nav.currentRoute.tab)
        assertEquals(2, nav.currentRoute.subTab)
        assertEquals(1, nav.currentRoute.partnerTypeTab)
    }

    @Test
    fun `non destructive migration 6 to 7 preserves existing records and backfills EMP codes and companyId`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_6_7_veltron.db"
        context.deleteDatabase(dbName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(6) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS user_accounts (
                                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                companyId TEXT NOT NULL,
                                fullName TEXT NOT NULL,
                                username TEXT NOT NULL,
                                phone TEXT NOT NULL,
                                role TEXT NOT NULL,
                                branchName TEXT NOT NULL,
                                preferredLanguageCode TEXT NOT NULL,
                                avatarUri TEXT NOT NULL,
                                rewardPoints INTEGER NOT NULL,
                                passwordHash TEXT NOT NULL,
                                salt TEXT NOT NULL,
                                isActive INTEGER NOT NULL,
                                createdAt INTEGER NOT NULL,
                                lastLoginAt INTEGER
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS company_workspaces (
                                id TEXT PRIMARY KEY NOT NULL,
                                name TEXT NOT NULL,
                                sectorCode TEXT NOT NULL,
                                customSectorTitle TEXT NOT NULL,
                                customSectorTagline TEXT NOT NULL,
                                currencySymbol TEXT NOT NULL,
                                inviteCode TEXT NOT NULL,
                                isCloudSynced INTEGER NOT NULL,
                                ownerUid TEXT NOT NULL,
                                createdAt INTEGER NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS employees (
                                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                companyId TEXT NOT NULL,
                                fullName TEXT NOT NULL,
                                role TEXT NOT NULL,
                                phone TEXT NOT NULL,
                                nationalId TEXT NOT NULL,
                                dailyWage REAL NOT NULL,
                                assignedSiteName TEXT NOT NULL,
                                attendanceStatus TEXT NOT NULL,
                                hireDate TEXT NOT NULL,
                                isActive INTEGER NOT NULL,
                                photoUri TEXT NOT NULL,
                                specialty TEXT NOT NULL,
                                experienceYears INTEGER NOT NULL,
                                qualifications TEXT NOT NULL,
                                wageType TEXT NOT NULL,
                                hourlyRate REAL NOT NULL,
                                monthlySalary REAL NOT NULL,
                                workedDays INTEGER NOT NULL,
                                workedHours REAL NOT NULL,
                                overtimeHours REAL NOT NULL,
                                advancesTotal REAL NOT NULL,
                                debtsTotal REAL NOT NULL,
                                bonusesTotal REAL NOT NULL,
                                deductionsTotal REAL NOT NULL,
                                performanceRating REAL NOT NULL,
                                rewardPoints INTEGER NOT NULL,
                                assignedProjectName TEXT NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS chat_channels (
                                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                companyId TEXT NOT NULL,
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
                                isRead INTEGER NOT NULL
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
                            INSERT INTO employees (
                                companyId, fullName, role, phone, nationalId, dailyWage,
                                assignedSiteName, attendanceStatus, hireDate, isActive,
                                photoUri, specialty, experienceYears, qualifications,
                                wageType, hourlyRate, monthlySalary, workedDays,
                                workedHours, overtimeHours, advancesTotal, debtsTotal,
                                bonusesTotal, deductionsTotal, performanceRating, rewardPoints, assignedProjectName
                            ) VALUES (
                                '$DEFAULT_COMPANY_ID', 'كريم بناء', 'بناء', '0550112233', '1990', 3000.0,
                                'Site A', 'حاضر', '2025-01-01', 1,
                                '', 'بناء', 5, 'شهادة',
                                'يومي', 400.0, 60000.0, 20,
                                160.0, 4.0, 0.0, 0.0,
                                0.0, 0.0, 4.5, 100, 'مشروع الأفق'
                            )
                            """.trimIndent()
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        val rawDb = helper.writableDatabase
        BtpDatabase.MIGRATION_6_7.migrate(rawDb)

        val empCursor = rawDb.query("SELECT fullName, professionalCode, endDate, diplomaPhotoUrisCsv FROM employees")
        assertTrue(empCursor.moveToFirst())
        assertEquals("كريم بناء", empCursor.getString(0))
        assertTrue(empCursor.getString(1).startsWith("EMP-"))
        assertEquals("", empCursor.getString(2))
        assertEquals("", empCursor.getString(3))
        empCursor.close()

        val smCursor = rawDb.query("SELECT COUNT(*) FROM stock_movements")
        assertTrue(smCursor.moveToFirst())
        smCursor.close()

        val docCursor = rawDb.query("SELECT COUNT(*) FROM professional_document_requests")
        assertTrue(docCursor.moveToFirst())
        docCursor.close()

        rawDb.close()
        helper.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun `company registration isolates users passwords chat stock movements payroll guard and document requests`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, BtpDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = BtpRepository(db)
            repo.initializeOfflineData()
            val extRepo = ExtendedOperationsRepository(db, repo.activeCompanyId) { _, _, _, _ -> }

            // 1. Register an isolated company + admin user
            val regRes = repo.createCompanyWithAdmin(
                companyName = "شركة النور للنقل",
                sectorCode = "TRANSPORT",
                currencySymbol = "د.ج",
                adminFullName = "عمر المدير",
                adminPhone = "0661112233",
                adminPassword = "pass1234",
                recoveryHint = "nour2026"
            )
            assertTrue(regRes.isSuccess)
            val (ws, adminUser) = regRes.getOrThrow()
            repo.setActiveCompanyId(ws.id)

            // Verify user isolation across companies
            val activeUsers = repo.users.first()
            assertEquals(1, activeUsers.size)
            assertEquals(ws.id, activeUsers.first().companyId)

            // Password recovery works offline using hint/phone
            val recRes = repo.recoverPassword("0661112233", "nour2026", "newpass99")
            assertTrue(recRes.isSuccess)
            val authNew = repo.authenticate("0661112233", "newpass99")
            assertTrue(authNew is AuthResult.Success)

            // 2. Stock movement ledger decrements inventory and logs project expense
            val proj = repo.projects.first().first()
            val matId = db.materialDao().insert(
                MaterialEntity(
                    companyId = ws.id,
                    name = "إطارات شاحنة",
                    sku = "TIR-01",
                    unit = "قطعة",
                    quantityInStock = 50.0,
                    minThreshold = 10.0,
                    unitPrice = 20_000.0,
                    supplierName = "مؤسسة الأمل",
                    warehouseLocation = "مخزن الشاحنات"
                )
            )
            val mvRes = extRepo.recordStockMovement(
                materialId = matId,
                movementType = "PROJECT_ISSUE",
                quantity = 4.0,
                projectName = proj.name,
                recordedBy = adminUser.fullName
            )
            assertTrue(mvRes.isSuccess)
            val updatedMat = db.materialDao().getById(matId)!!
            assertEquals(46.0, updatedMat.quantityInStock, 0.01)

            // 3. Payroll duplicate-period guard avoids double-deducting worker advances
            val empId = db.employeeDao().insert(
                EmployeeEntity(
                    companyId = ws.id,
                    fullName = "يوسف السائق",
                    role = "سائق شاحنة",
                    phone = "0661998877",
                    nationalId = "9901",
                    dailyWage = 3500.0,
                    assignedSiteName = "المقر",
                    hireDate = "2026-01-01",
                    workedDays = 20,
                    advancesTotal = 5000.0
                )
            )
            val batch1 = extRepo.generatePayrollBatch(
                periodLabel = "2026-12",
                projectFilter = "",
                dueDate = "2026-12-31",
                approvedBy = adminUser.fullName,
                currency = "د.ج"
            )
            assertTrue(batch1.isSuccess)
            val savedBatch1 = batch1.getOrThrow()
            assertEquals(5000.0, savedBatch1.totalAdvancesDeducted, 0.01)

            val dupBatch = extRepo.generatePayrollBatch(
                periodLabel = "2026-12",
                projectFilter = "",
                dueDate = "2026-12-31",
                approvedBy = adminUser.fullName,
                currency = "د.ج"
            )
            assertTrue(dupBatch.isSuccess)
            assertEquals(0.0, dupBatch.getOrThrow().totalAdvancesDeducted, 0.01)

            val payRes = extRepo.recordPayrollPayment(
                batch = savedBatch1,
                amount = savedBatch1.netPayable,
                paymentMethod = "نقداً",
                referenceNumber = "PAY-TEST-01",
                paidBy = adminUser.fullName
            )
            assertTrue(payRes.isSuccess)
            val empAfterPayroll = db.employeeDao().getById(empId)!!
            assertEquals(0.0, empAfterPayroll.advancesTotal, 0.01)

            // 4. Worker document request -> Admin approval workflow
            val docReq = extRepo.submitDocumentRequest(
                employee = empAfterPayroll,
                documentType = "شهادة العمل",
                projectName = proj.name,
                requestedBy = empAfterPayroll.fullName,
                autoApprove = false
            )
            assertEquals("قيد المراجعة", docReq.status)
            extRepo.approveDocumentRequest(docReq, adminUser.fullName, "/tmp/cert.pdf")
            val allDocs = extRepo.documentRequests.first()
            assertEquals("مصادق عليه", allDocs.first { it.id == docReq.id }.status)
        } finally {
            db.close()
        }
    }
}

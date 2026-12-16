package com.example.data.local

import com.example.core.sector.IndustrySector
import com.example.core.security.SecurityUtils
import com.example.core.util.CurrencyAndWordsHelper
import com.example.data.local.entity.ChatChannelEntity
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.CompanyWorkspaceEntity
import com.example.data.local.entity.DEFAULT_COMPANY_ID
import com.example.data.local.entity.EmployeeEntity
import com.example.data.local.entity.EquipmentEntity
import com.example.data.local.entity.EquipmentMaintenanceLogEntity
import com.example.data.local.entity.ExpenseEntity
import com.example.data.local.entity.FinancialAuditLogEntity
import com.example.data.local.entity.FinancialLedgerEntity
import com.example.data.local.entity.InvoiceEntity
import com.example.data.local.entity.MaterialEntity
import com.example.data.local.entity.NotificationEntity
import com.example.data.local.entity.PayrollBatchEntity
import com.example.data.local.entity.PayrollWorkerItemEntity
import com.example.data.local.entity.ProjectEntity
import com.example.data.local.entity.ProjectTenderEntity
import com.example.data.local.entity.ScheduleTaskEntity
import com.example.data.local.entity.SiteDailyLogEntity
import com.example.data.local.entity.SiteEntity
import com.example.data.local.entity.SupplierEntity
import com.example.data.local.entity.UserAccountEntity
import com.example.data.local.entity.VehicleEntity
import com.example.data.local.entity.WarehouseEntity

object DatabaseSeeder {

    suspend fun ensureUsersSeeded(db: BtpDatabase) {
        if (db.userAccountDao().count() == 0) {
            val adminSalt = SecurityUtils.generateSalt()
            val adminHash = SecurityUtils.hashPassword("123456", adminSalt)
            db.userAccountDao().insert(
                UserAccountEntity(
                    fullName = "أحمد بن علي",
                    username = "admin",
                    phone = "0550000001",
                    role = "مدير عام",
                    passwordHash = adminHash,
                    salt = adminSalt,
                    isActive = true,
                    preferredLanguageCode = "ar",
                    branchName = "المقر الرئيسي - الجزائر",
                    rewardPoints = 240
                )
            )

            val engSalt = SecurityUtils.generateSalt()
            val engHash = SecurityUtils.hashPassword("123456", engSalt)
            db.userAccountDao().insert(
                UserAccountEntity(
                    fullName = "كريم منصوري",
                    username = "engineer",
                    phone = "0550000002",
                    role = "مهندس موقع",
                    passwordHash = engHash,
                    salt = engSalt,
                    isActive = true,
                    preferredLanguageCode = "ar",
                    branchName = "ورشة علي منجلي",
                    rewardPoints = 155
                )
            )

            val accSalt = SecurityUtils.generateSalt()
            val accHash = SecurityUtils.hashPassword("123456", accSalt)
            db.userAccountDao().insert(
                UserAccountEntity(
                    fullName = "سهام بوعلام",
                    username = "accountant",
                    phone = "0550000003",
                    role = "محاسب مالي",
                    passwordHash = accHash,
                    salt = accSalt,
                    isActive = true,
                    preferredLanguageCode = "fr",
                    branchName = "الإدارة المالية",
                    rewardPoints = 190
                )
            )
        }
    }

    suspend fun ensureInitialDataSeeded(db: BtpDatabase) {
        ensureUsersSeeded(db)
        if (db.companyWorkspaceDao().count() == 0) {
            db.companyWorkspaceDao().upsert(
                CompanyWorkspaceEntity(
                    id = DEFAULT_COMPANY_ID,
                    name = "شركة البنيان للأشغال العمومية",
                    sectorCode = IndustrySector.BTP.code,
                    currencySymbol = "د.ج",
                    inviteCode = "",
                    isCloudLinked = false
                )
            )
        }
        if (db.projectDao().countByCompany(DEFAULT_COMPANY_ID) == 0 && db.projectDao().count() == 0) {
            seedCompanySampleData(db)
        }
        ensureTopBarSeedData(db)
        ensureEnterpriseSeedData(db, DEFAULT_COMPANY_ID)
    }

    suspend fun resetAndSeedSampleData(db: BtpDatabase, companyId: String = DEFAULT_COMPANY_ID) {
        db.clientDao().deleteByCompany(companyId)
        db.supplierDao().deleteByCompany(companyId)
        db.projectDao().deleteByCompany(companyId)
        db.siteDao().deleteByCompany(companyId)
        db.employeeDao().deleteByCompany(companyId)
        db.equipmentDao().deleteByCompany(companyId)
        db.materialDao().deleteByCompany(companyId)
        db.expenseDao().deleteByCompany(companyId)
        db.invoiceDao().deleteByCompany(companyId)
        db.scheduleTaskDao().deleteByCompany(companyId)
        if (companyId == DEFAULT_COMPANY_ID) {
            seedCompanySampleData(db)
            ensureTopBarSeedData(db)
        } else {
            val ws = db.companyWorkspaceDao().getById(companyId)
            seedStarterDataForSectorCompany(
                db = db,
                companyId = companyId,
                sectorCode = ws?.sectorCode ?: IndustrySector.BTP.code,
                companyName = ws?.name ?: "BTP Company"
            )
        }
        ensureEnterpriseSeedData(db, companyId)
    }

    suspend fun seedStarterDataForSectorCompany(
        db: BtpDatabase,
        companyId: String,
        sectorCode: String,
        companyName: String
    ) {
        if (db.projectDao().countByCompany(companyId) > 0) return
        val sector = IndustrySector.fromCode(sectorCode) ?: IndustrySector.BTP
        val now = System.currentTimeMillis()

        when (sector) {
            IndustrySector.ELECTRICITY -> {
                val p1 = db.projectDao().insert(
                    ProjectEntity(
                        code = "ELC-2026-01",
                        name = "توسعة محطة التحويل 220/60 kV بجاية",
                        clientName = "الشركة الوطنية لتوزيع الكهرباء والغاز",
                        location = "المنطقة الصناعية بجاية",
                        budget = 45000000.0,
                        spentAmount = 22500000.0,
                        startDate = "2026-02-01",
                        endDate = "2026-12-30",
                        progressPercent = 75,
                        status = "قيد التنفيذ",
                        description = "تركيب محولات الضغط العالي وأبراج النقل MT/BT والإنارة العمومية.",
                        companyId = companyId
                    )
                )
                db.projectDao().insert(
                    ProjectEntity(
                        code = "ELC-2026-02",
                        name = "إنارة عمومية ذكية LED - الطريق السريع",
                        clientName = "مديرية التعمير والطاقات المتجددة",
                        location = "الجزائر العاصمة",
                        budget = 14000000.0,
                        spentAmount = 14000000.0,
                        startDate = "2025-11-10",
                        endDate = "2026-06-15",
                        progressPercent = 100,
                        status = "مكتمل",
                        description = "تركيب 420 عمود إنارة بالطاقة الهجينة.",
                        companyId = companyId
                    )
                )
                db.siteDao().insert(
                    SiteEntity(
                        projectId = p1,
                        projectName = "توسعة محطة التحويل 220/60 kV بجاية",
                        name = "محطة التحويل الرئيسية 220kV",
                        address = "بجاية - المخرج الشرقي",
                        supervisorName = "مهندس شبكات الطاقة",
                        workerCount = 24,
                        safetyStatus = "آمن",
                        status = "نشط",
                        dailyNote = "اكتمال توصيل الكابلات الأرضية للقاطع الرئيسي.",
                        companyId = companyId
                    )
                )
                db.equipmentDao().insert(
                    EquipmentEntity(
                        name = "محول ضغط عالي Siemens 60kV",
                        code = "EQ-ELC-01",
                        category = "محول كهربائي",
                        status = "في الخدمة",
                        assignedSiteName = "محطة التحويل الرئيسية 220kV",
                        nextMaintenanceDate = "2027-01-20",
                        hourlyCost = 5200.0,
                        companyId = companyId
                    )
                )
                db.equipmentDao().insert(
                    EquipmentEntity(
                        name = "شاحنة رافعة لأعمدة الكهرباء IVECO",
                        code = "EQ-TRK-11",
                        category = "شاحنة",
                        status = "متاح",
                        assignedSiteName = "المستودع الكهربائي",
                        nextMaintenanceDate = "2027-02-10",
                        hourlyCost = 3400.0,
                        companyId = companyId
                    )
                )
                db.materialDao().insert(
                    MaterialEntity(
                        name = "كابل نحاسي معزول 3x240mm",
                        sku = "MAT-CAB-240",
                        unit = "متر",
                        quantityInStock = 180.0,
                        minThreshold = 250.0,
                        unitPrice = 6800.0,
                        supplierName = "مجمع الكابلات الكهربائية",
                        warehouseLocation = "مخزن الكابلات 1",
                        companyId = companyId
                    )
                )
                db.employeeDao().insert(
                    EmployeeEntity(
                        fullName = "عبد النور قاسمي",
                        role = "كهربائي",
                        phone = "0554 10 22 33",
                        nationalId = "198804110022",
                        dailyWage = 5800.0,
                        assignedSiteName = "محطة التحويل الرئيسية 220kV",
                        attendanceStatus = "حاضر",
                        hireDate = "2024-03-01",
                        companyId = companyId
                    )
                )
                db.scheduleTaskDao().insert(
                    ScheduleTaskEntity(
                        title = "اجتماع ورشة محطة 220 kV وفحص العزل",
                        projectName = "توسعة محطة التحويل 220/60 kV بجاية",
                        siteName = "محطة التحويل الرئيسية 220kV",
                        assignedTeam = "فرقة الشبكات MT/BT",
                        startDate = "2026-11-22",
                        dueDate = "2026-11-29",
                        priority = "عالية",
                        isCompleted = false,
                        progress = 55,
                        companyId = companyId
                    )
                )
            }
            IndustrySector.WATER, IndustrySector.HYDRAULICS -> {
                val p1 = db.projectDao().insert(
                    ProjectEntity(
                        code = "WAT-2026-01",
                        name = "تجهيز محطة ضخ المياه الصالحة للشرب وخزان 5000 م³",
                        clientName = "الجزائرية للمياه",
                        location = "وهران - المحور الغربي",
                        budget = 34000000.0,
                        spentAmount = 16500000.0,
                        startDate = "2026-02-15",
                        endDate = "2026-11-30",
                        progressPercent = 65,
                        status = "قيد التنفيذ",
                        description = "ربط قنوات التوزيع الرئيسية وتركيب المضخات ذات الضغط العالي.",
                        companyId = companyId
                    )
                )
                db.siteDao().insert(
                    SiteEntity(
                        projectId = p1,
                        projectName = "تجهيز محطة ضخ المياه الصالحة للشرب وخزان 5000 م³",
                        name = "محطة الضخ رقم 3",
                        address = "وهران - السانيا",
                        supervisorName = "مهندس هيدروليك",
                        workerCount = 20,
                        safetyStatus = "آمن",
                        status = "نشط",
                        dailyNote = "اختبار ضغط الأنابيب الفولاذية بنجاح.",
                        companyId = companyId
                    )
                )
                db.equipmentDao().insert(
                    EquipmentEntity(
                        name = "مضخة مياه صناعية KSB 450m³/h",
                        code = "EQ-PMP-01",
                        category = "مضخة مياه",
                        status = "في الخدمة",
                        assignedSiteName = "محطة الضخ رقم 3",
                        nextMaintenanceDate = "2027-01-10",
                        hourlyCost = 3900.0,
                        companyId = companyId
                    )
                )
                db.scheduleTaskDao().insert(
                    ScheduleTaskEntity(
                        title = "معايرة صمامات الضغط واختبار التسربات",
                        projectName = "تجهيز محطة ضخ المياه الصالحة للشرب وخزان 5000 م³",
                        siteName = "محطة الضخ رقم 3",
                        assignedTeam = "فريق القنوات والضخ",
                        startDate = "2026-11-22",
                        dueDate = "2026-12-03",
                        priority = "عالية",
                        progress = 40,
                        companyId = companyId
                    )
                )
            }
            IndustrySector.TELECOM -> {
                val p1 = db.projectDao().insert(
                    ProjectEntity(
                        code = "TEL-2026-01",
                        name = "نشر شبكة الألياف البصرية FTTH وربط 12 برج 5G",
                        clientName = "اتصالات الجزائر",
                        location = "الجزائر - سطيف",
                        budget = 29000000.0,
                        spentAmount = 11000000.0,
                        startDate = "2026-04-01",
                        endDate = "2027-02-28",
                        progressPercent = 58,
                        status = "قيد التنفيذ",
                        description = "حفر الخنادق ومد الكوابل الضوئية وتنصيب الأبراج.",
                        companyId = companyId
                    )
                )
                db.siteDao().insert(
                    SiteEntity(
                        projectId = p1,
                        projectName = "نشر شبكة الألياف البصرية FTTH وربط 12 برج 5G",
                        name = "مركز توزيع الألياف OLT-02",
                        address = "سطيف وسط",
                        supervisorName = "مهندس اتصالات",
                        workerCount = 16,
                        safetyStatus = "آمن",
                        status = "نشط",
                        dailyNote = "اكتمال لحام 48 شريان ألياف بصرية.",
                        companyId = companyId
                    )
                )
                db.equipmentDao().insert(
                    EquipmentEntity(
                        name = "برج اتصالات متنقل 30م + جهاز لحام ألياف",
                        code = "EQ-TEL-01",
                        category = "برج اتصالات",
                        status = "في الخدمة",
                        assignedSiteName = "مركز توزيع الألياف OLT-02",
                        nextMaintenanceDate = "2027-01-25",
                        hourlyCost = 3600.0,
                        companyId = companyId
                    )
                )
                db.scheduleTaskDao().insert(
                    ScheduleTaskEntity(
                        title = "قياس فقدان الإشارة الضوئية OTDR للمقطع ب",
                        projectName = "نشر شبكة الألياف البصرية FTTH وربط 12 برج 5G",
                        siteName = "مركز توزيع الألياف OLT-02",
                        assignedTeam = "فريق الألياف الضوئية",
                        startDate = "2026-11-22",
                        dueDate = "2026-12-01",
                        priority = "عالية",
                        progress = 50,
                        companyId = companyId
                    )
                )
            }
            else -> {
                val p1 = db.projectDao().insert(
                    ProjectEntity(
                        code = "PRJ-${sector.code.take(3)}-01",
                        name = "المشروع الميداني الأول - $companyName",
                        clientName = "هيئة الأشغال والتجهيز",
                        location = "الجزائر",
                        budget = 25000000.0,
                        spentAmount = 9500000.0,
                        startDate = "2026-05-01",
                        endDate = "2027-03-30",
                        progressPercent = 52,
                        status = "قيد التنفيذ",
                        description = "تشغيل وإدارة العمليات الميدانية والعتاد المتخصص للقطاع.",
                        companyId = companyId
                    )
                )
                db.siteDao().insert(
                    SiteEntity(
                        projectId = p1,
                        projectName = "المشروع الميداني الأول - $companyName",
                        name = "الموقع الرئيسي للعمليات",
                        address = "المنطقة التقنية",
                        supervisorName = "رئيس الورشة",
                        workerCount = 18,
                        safetyStatus = "آمن",
                        status = "نشط",
                        dailyNote = "العمليات تسير وفق الخطة اليومية.",
                        companyId = companyId
                    )
                )
                db.equipmentDao().insert(
                    EquipmentEntity(
                        name = "شاحنة خدمة ثقيلة Actros 4x4",
                        code = "EQ-${sector.code.take(3)}-01",
                        category = "شاحنة",
                        status = "في الخدمة",
                        assignedSiteName = "الموقع الرئيسي للعمليات",
                        nextMaintenanceDate = "2027-01-18",
                        hourlyCost = 3100.0,
                        companyId = companyId
                    )
                )
                db.scheduleTaskDao().insert(
                    ScheduleTaskEntity(
                        title = "مراجعة وتحديث خطة العمل الأسبوعية",
                        projectName = "المشروع الميداني الأول - $companyName",
                        siteName = "الموقع الرئيسي للعمليات",
                        assignedTeam = "الفريق التقني",
                        startDate = "2026-11-22",
                        dueDate = "2026-12-02",
                        priority = "متوسطة",
                        progress = 35,
                        companyId = companyId
                    )
                )
            }
        }

        val chId = db.chatChannelDao().insert(
            ChatChannelEntity(
                name = "غرفة عمليات $companyName",
                channelType = "ANNOUNCEMENT",
                projectName = companyName,
                participantIdsCsv = "1",
                lastMessagePreview = "تم تفعيل مساحة العمل الخاصة بنشاط الشركة.",
                lastMessageAt = now,
                unreadCount = 1,
                companyId = companyId
            )
        )
        db.chatMessageDao().insert(
            ChatMessageEntity(
                channelId = chId,
                senderUserId = 1L,
                senderName = "الإدارة العامة",
                senderRole = "مدير عام",
                content = "مرحباً بكم في مساحة عمل $companyName.",
                timestamp = now,
                isRead = false,
                syncStatus = "SYNCED"
            )
        )
        db.notificationDao().insert(
            NotificationEntity(
                category = "PROJECTS",
                title = "تم تفعيل مساحة $companyName",
                message = "البيانات والمعدات مهيأة ومعزولة تماماً لهذه الشركة.",
                targetTab = "DASHBOARD",
                isRead = false,
                createdAt = now,
                audience = "ALL",
                companyId = companyId
            )
        )
    }

    suspend fun ensureTopBarSeedData(db: BtpDatabase) {
        val now = System.currentTimeMillis()
        if (db.chatChannelDao().count() == 0) {
            val chAnnouncements = db.chatChannelDao().insert(
                ChatChannelEntity(
                    name = "إعلانات وتعليمات الإدارة العليا",
                    channelType = "ANNOUNCEMENT",
                    projectName = "جميع الورشات",
                    participantIdsCsv = "1,2,3",
                    lastMessagePreview = "التزام ارتداء الخوذات والأحذية الواقية إلزامي في جميع المواقع.",
                    lastMessageAt = now - 1_800_000L,
                    unreadCount = 1
                )
            )
            db.chatMessageDao().insert(
                ChatMessageEntity(
                    channelId = chAnnouncements,
                    senderUserId = 1L,
                    senderName = "أحمد بن علي",
                    senderRole = "مدير عام",
                    content = "تذكير لجميع رؤساء الورشات بتحديث التقارير اليومية قبل الساعة 17:00.",
                    timestamp = now - 7_200_000L,
                    isRead = true,
                    syncStatus = "SYNCED"
                )
            )
            db.chatMessageDao().insert(
                ChatMessageEntity(
                    channelId = chAnnouncements,
                    senderUserId = 1L,
                    senderName = "أحمد بن علي",
                    senderRole = "مدير عام",
                    content = "التزام ارتداء الخوذات والأحذية الواقية إلزامي في جميع المواقع.",
                    timestamp = now - 1_800_000L,
                    isRead = false,
                    syncStatus = "SYNCED"
                )
            )

            val chProject1 = db.chatChannelDao().insert(
                ChatChannelEntity(
                    name = "مشروع إقامة الياسمين السكنية",
                    channelType = "PROJECT",
                    projectName = "إقامة الياسمين السكنية (120 وحدة)",
                    participantIdsCsv = "1,2",
                    lastMessagePreview = "تم إتمام تسليح أعمدة الطابق السادس وجاهز للصب.",
                    lastMessageAt = now - 3_600_000L,
                    unreadCount = 2
                )
            )
            db.chatMessageDao().insert(
                ChatMessageEntity(
                    channelId = chProject1,
                    senderUserId = 2L,
                    senderName = "كريم منصوري",
                    senderRole = "مهندس موقع",
                    content = "صباح الخير، فريق الخرسانة باشر فحص القوالب في العمارة B.",
                    timestamp = now - 5_400_000L,
                    isRead = false,
                    syncStatus = "SYNCED"
                )
            )
            db.chatMessageDao().insert(
                ChatMessageEntity(
                    channelId = chProject1,
                    senderUserId = 2L,
                    senderName = "كريم منصوري",
                    senderRole = "مهندس موقع",
                    content = "تم إتمام تسليح أعمدة الطابق السادس وجاهز للصب.",
                    attachmentType = "DOCUMENT",
                    attachmentName = "PV_Ferraillage_BlocB.pdf",
                    timestamp = now - 3_600_000L,
                    isRead = false,
                    syncStatus = "SYNCED"
                )
            )

            val chSiteRoad = db.chatChannelDao().insert(
                ChatChannelEntity(
                    name = "ورشة الطريق السريع كم 14",
                    channelType = "SITE",
                    projectName = "توسعة الطريق السريع المقطع الشرقي",
                    participantIdsCsv = "1,2",
                    lastMessagePreview = "الشاحنة القلابة EQ-TRK-04 تحتاج فحص مكابح.",
                    lastMessageAt = now - 9_000_000L,
                    unreadCount = 1
                )
            )
            db.chatMessageDao().insert(
                ChatMessageEntity(
                    channelId = chSiteRoad,
                    senderUserId = 2L,
                    senderName = "كريم منصوري",
                    senderRole = "مهندس موقع",
                    content = "الشاحنة القلابة EQ-TRK-04 تحتاج فحص مكابح.",
                    timestamp = now - 9_000_000L,
                    isRead = false,
                    syncStatus = "SYNCED"
                )
            )

            val chDirect = db.chatChannelDao().insert(
                ChatChannelEntity(
                    name = "كريم منصوري ↔ أحمد بن علي",
                    channelType = "DIRECT",
                    projectName = "تواصل مباشر",
                    participantIdsCsv = "1,2",
                    lastMessagePreview = "نحتاج تأكيد طلبية الإسمنت CPJ 42.5 لورشة علي منجلي.",
                    lastMessageAt = now - 12_000_000L,
                    unreadCount = 1
                )
            )
            db.chatMessageDao().insert(
                ChatMessageEntity(
                    channelId = chDirect,
                    senderUserId = 2L,
                    senderName = "كريم منصوري",
                    senderRole = "مهندس موقع",
                    content = "نحتاج تأكيد طلبية الإسمنت CPJ 42.5 لورشة علي منجلي.",
                    timestamp = now - 12_000_000L,
                    isRead = false,
                    syncStatus = "SYNCED"
                )
            )
        }

        if (db.notificationDao().count() == 0) {
            val seededNotifications = listOf(
                NotificationEntity(
                    category = "CHAT",
                    title = "رسالة جديدة في مشروع إقامة الياسمين",
                    message = "كريم منصوري أرفق محضر PV_Ferraillage_BlocB.pdf",
                    targetTab = "DASHBOARD",
                    isRead = false,
                    createdAt = now - 1_200_000L,
                    audience = "ALL"
                ),
                NotificationEntity(
                    category = "ATTENDANCE",
                    title = "تسجيل الحضور اليومي للورشات",
                    message = "4 عمال حاضرون و1 في إجازة (مصطفى لعروسي)",
                    targetTab = "RESOURCES",
                    targetSubTab = 0,
                    isRead = false,
                    createdAt = now - 2_400_000L,
                    audience = "ALL"
                ),
                NotificationEntity(
                    category = "LEAVE",
                    title = "إجازة مصادق عليها",
                    message = "مصطفى لعروسي (كهربائي) في إجازة سنوية حتى نهاية الأسبوع",
                    targetTab = "RESOURCES",
                    targetSubTab = 0,
                    isRead = true,
                    createdAt = now - 3_600_000L,
                    audience = "ALL"
                ),
                NotificationEntity(
                    category = "REWARDS",
                    title = "مكافأة أداء ميداني +25 نقطة",
                    message = "إنجاز صب بلاطة الطابق الخامس قبل الموعد بدون حوادث سلامة",
                    targetTab = "DASHBOARD",
                    isRead = false,
                    createdAt = now - 4_800_000L,
                    audience = "ALL"
                ),
                NotificationEntity(
                    category = "EQUIPMENT",
                    title = "تنبيه صيانة معدة",
                    message = "الشاحنة القلابة Mercedes Actros (EQ-TRK-04) في وضع الصيانة الدورية",
                    targetTab = "RESOURCES",
                    targetSubTab = 1,
                    isRead = false,
                    createdAt = now - 5_600_000L,
                    audience = "ALL"
                ),
                NotificationEntity(
                    category = "INVENTORY",
                    title = "انخفاض مخزون الإسمنت والطوب",
                    message = "إسمنت CPJ 42.5 (18 طن) والطوب الأحمر (2400) دون الحد الأدنى",
                    targetTab = "RESOURCES",
                    targetSubTab = 2,
                    isRead = false,
                    createdAt = now - 6_400_000L,
                    audience = "ALL"
                ),
                NotificationEntity(
                    category = "APPROVALS",
                    title = "بانتظار الاعتماد الإداري",
                    message = "طلب توريد 30 طن إسمنت لورشة العمارة A و B بانتظار التوقيع",
                    targetTab = "PROJECTS",
                    targetSubTab = 0,
                    isRead = false,
                    createdAt = now - 7_200_000L,
                    audience = "ALL"
                ),
                NotificationEntity(
                    category = "PROJECTS",
                    title = "تقدم مشروع المركز التجاري النخيل",
                    message = "بلغت نسبة الإنجاز 92% مع انطلاق اختبارات المصاعد والواجهات",
                    targetTab = "PROJECTS",
                    targetSubTab = 0,
                    isRead = true,
                    createdAt = now - 8_000_000L,
                    audience = "ALL"
                ),
                NotificationEntity(
                    category = "FINANCE",
                    title = "فاتورة عميل متأخرة السداد",
                    message = "الفاتورة INV-2026-112 بقيمة 3,100,000 د.ج مستحقة من شركة الأمل",
                    targetTab = "FINANCE",
                    targetSubTab = 1,
                    isRead = false,
                    createdAt = now - 9_000_000L,
                    audience = "FINANCE"
                ),
                NotificationEntity(
                    category = "TASKS",
                    title = "مهمة متأخرة تحتاج متابعة",
                    message = "مراجعة مخططات الأساسات والتصريف الصحي لمشروع الطريق السريع",
                    targetTab = "PROJECTS",
                    targetSubTab = 2,
                    isRead = false,
                    createdAt = now - 10_000_000L,
                    audience = "ALL"
                ),
                NotificationEntity(
                    category = "ADMIN_SECURITY",
                    title = "تحديث نظام الصلاحيات والمزامنة",
                    message = "تم تفعيل التحقق من الجلسات النشطة لكل مستخدم وعزل صلاحيات المالية",
                    targetTab = "REPORTS",
                    targetSubTab = 1,
                    isRead = false,
                    createdAt = now - 11_000_000L,
                    audience = "ADMIN"
                )
            )
            seededNotifications.forEach { db.notificationDao().insert(it) }
        }
    }

    private suspend fun seedCompanySampleData(db: BtpDatabase) {
        // Clients
        db.clientDao().insert(
            ClientEntity(
                name = "ديوان الترقية والتسيير العقاري",
                companyName = "OPGI - ولاية الوسط",
                phone = "0550 12 34 56",
                email = "contact@opgi-centre.dz",
                address = "شارع الاستقلال، الجزائر",
                taxId = "099816004512345",
                notes = "عميل حكومي - مشاريع سكنية"
            )
        )
        db.clientDao().insert(
            ClientEntity(
                name = "شركة الأمل للتطوير العقاري",
                companyName = "الأمل العقارية ش.ذ.م.م",
                phone = "0661 88 45 20",
                email = "info@alamal-immo.com",
                address = "حي العقيد لطفي، وهران",
                taxId = "001531008941203",
                notes = "مجمعات تجارية وسكنية"
            )
        )
        db.clientDao().insert(
            ClientEntity(
                name = "مديرية الأشغال العمومية",
                companyName = "DTP - القطاع الشرقي",
                phone = "0552 44 77 10",
                email = "marches@dtp-est.dz",
                address = "المنطقة الإدارية، قسنطينة",
                taxId = "099425003119800",
                notes = "طرق وجسور"
            )
        )

        // Suppliers
        db.supplierDao().insert(
            SupplierEntity(
                name = "مصنع إسمنت الشرق",
                category = "خرسانة وإسمنت",
                phone = "0770 33 21 90",
                email = "ventes@ciment-est.dz",
                address = "المنطقة الصناعية، سطيف",
                balanceOwed = 480000.0,
                notes = "توريد يومي للإسمنت المقاوم"
            )
        )
        db.supplierDao().insert(
            SupplierEntity(
                name = "مجمع الحديد المتحد",
                category = "حديد وصلب",
                phone = "0555 91 02 44",
                email = "orders@steel-united.com",
                address = "ميناء عنابة التجاري",
                balanceOwed = 820000.0,
                notes = "حديد تسليح عالي الصلابة"
            )
        )
        db.supplierDao().insert(
            SupplierEntity(
                name = "محاجر الأطلس للركام",
                category = "خرسانة وإسمنت",
                phone = "0662 19 80 33",
                email = "atlas.aggregates@mail.com",
                address = "الطريق الوطني رقم 5، البويرة",
                balanceOwed = 150000.0,
                notes = "حصى ورمل بناء مغسول"
            )
        )

        // Projects
        val p1 = db.projectDao().insert(
            ProjectEntity(
                code = "PRJ-2026-01",
                name = "إقامة الياسمين السكنية (120 وحدة)",
                clientName = "ديوان الترقية والتسيير العقاري",
                location = "المدينة الجديدة، علي منجلي",
                budget = 28500000.0,
                spentAmount = 19200000.0,
                startDate = "2026-01-15",
                endDate = "2027-04-30",
                progressPercent = 68,
                status = "قيد التنفيذ",
                description = "بناء 4 عمارات سكنية مع المرافق الخارجية وشبكات الصرف."
            )
        )
        val p2 = db.projectDao().insert(
            ProjectEntity(
                code = "PRJ-2026-02",
                name = "توسعة الطريق السريع المقطع الشرقي",
                clientName = "مديرية الأشغال العمومية",
                location = "محور قسنطينة - سطيف",
                budget = 42000000.0,
                spentAmount = 18500000.0,
                startDate = "2026-03-01",
                endDate = "2027-09-15",
                progressPercent = 44,
                status = "قيد التنفيذ",
                description = "أشغال التسطيح، وضع الأسفلت، وبناء منشآت تصريف المياه."
            )
        )
        val p3 = db.projectDao().insert(
            ProjectEntity(
                code = "PRJ-2026-03",
                name = "المركز التجاري النخيل",
                clientName = "شركة الأمل للتطوير العقاري",
                location = "حي العقيد لطفي، وهران",
                budget = 16000000.0,
                spentAmount = 14800000.0,
                startDate = "2025-07-10",
                endDate = "2026-12-20",
                progressPercent = 92,
                status = "قيد التنفيذ",
                description = "التشطيبات النهائية والواجهات الزجاجية والتكييف المركزي."
            )
        )
        db.projectDao().insert(
            ProjectEntity(
                code = "PRJ-2026-04",
                name = "بناء ثانوية المستقبل النموذجية",
                clientName = "ديوان الترقية والتسيير العقاري",
                location = "الجزائر الوسطى",
                budget = 12500000.0,
                spentAmount = 1200000.0,
                startDate = "2026-12-01",
                endDate = "2027-11-30",
                progressPercent = 10,
                status = "مخطط",
                description = "تهيئة الأرضية والحفر الأولي للأساسات."
            )
        )

        // Sites
        db.siteDao().insert(
            SiteEntity(
                projectId = p1,
                projectName = "إقامة الياسمين السكنية (120 وحدة)",
                name = "ورشة العمارة A و B",
                address = "القطاع 4 - علي منجلي",
                supervisorName = "كريم منصوري",
                workerCount = 34,
                safetyStatus = "آمن",
                status = "نشط",
                dailyNote = "تم صب بلاطة الطابق الخامس بنجاح."
            )
        )
        db.siteDao().insert(
            SiteEntity(
                projectId = p2,
                projectName = "توسعة الطريق السريع المقطع الشرقي",
                name = "ورشة المقطع الكيلومتري 14",
                address = "الطريق الوطني 5 - كم 14",
                supervisorName = "رشيد بلقاسم",
                workerCount = 26,
                safetyStatus = "تنبيه",
                status = "نشط",
                dailyNote = "تنبيه: الحاجة إلى إشارات مرور إضافية ليلاً."
            )
        )
        db.siteDao().insert(
            SiteEntity(
                projectId = p3,
                projectName = "المركز التجاري النخيل",
                name = "ورشة التشطيبات والواجهات",
                address = "حي العقيد لطفي - وهران",
                supervisorName = "سمير بوزيد",
                workerCount = 19,
                safetyStatus = "آمن",
                status = "نشط",
                dailyNote = "تركيب المصاعد الكهربائية جاري وفق الجدول."
            )
        )

        // Employees
        db.employeeDao().insert(
            EmployeeEntity(
                fullName = "كريم منصوري",
                role = "مهندس مدني",
                phone = "0551 22 44 88",
                nationalId = "198904120031",
                dailyWage = 6500.0,
                assignedSiteName = "ورشة العمارة A و B",
                attendanceStatus = "حاضر",
                hireDate = "2023-05-10"
            )
        )
        db.employeeDao().insert(
            EmployeeEntity(
                fullName = "رشيد بلقاسم",
                role = "مراقب ورشة",
                phone = "0663 11 78 90",
                nationalId = "198511030098",
                dailyWage = 4800.0,
                assignedSiteName = "ورشة المقطع الكيلومتري 14",
                attendanceStatus = "حاضر",
                hireDate = "2022-02-14"
            )
        )
        db.employeeDao().insert(
            EmployeeEntity(
                fullName = "يوسف زروقي",
                role = "سائق آليات",
                phone = "0771 54 32 10",
                nationalId = "199108210045",
                dailyWage = 4200.0,
                assignedSiteName = "ورشة المقطع الكيلومتري 14",
                attendanceStatus = "حاضر",
                hireDate = "2024-01-20"
            )
        )
        db.employeeDao().insert(
            EmployeeEntity(
                fullName = "عبد القادر حداد",
                role = "رئيس بناء",
                phone = "0558 90 12 34",
                nationalId = "198207150012",
                dailyWage = 4500.0,
                assignedSiteName = "ورشة العمارة A و B",
                attendanceStatus = "حاضر",
                hireDate = "2021-09-01"
            )
        )
        db.employeeDao().insert(
            EmployeeEntity(
                fullName = "مصطفى لعروسي",
                role = "كهربائي",
                phone = "0669 45 67 89",
                nationalId = "199403190077",
                dailyWage = 3800.0,
                assignedSiteName = "ورشة التشطيبات والواجهات",
                attendanceStatus = "إجازة",
                hireDate = "2024-06-11"
            )
        )

        // Equipment
        db.equipmentDao().insert(
            EquipmentEntity(
                name = "حفارة هيدروليكية CAT 320",
                code = "EQ-EXC-01",
                category = "حفارة",
                status = "في الخدمة",
                assignedSiteName = "ورشة المقطع الكيلومتري 14",
                nextMaintenanceDate = "2026-12-10",
                hourlyCost = 4500.0
            )
        )
        db.equipmentDao().insert(
            EquipmentEntity(
                name = "رافعة برجية Liebherr 150",
                code = "EQ-CRN-02",
                category = "رافعة",
                status = "في الخدمة",
                assignedSiteName = "ورشة العمارة A و B",
                nextMaintenanceDate = "2026-12-25",
                hourlyCost = 6200.0
            )
        )
        db.equipmentDao().insert(
            EquipmentEntity(
                name = "شاحنة قلابة Mercedes Actros",
                code = "EQ-TRK-04",
                category = "شاحنة",
                status = "صيانة",
                assignedSiteName = "ورشة المقطع الكيلومتري 14",
                nextMaintenanceDate = "2026-11-22",
                hourlyCost = 3200.0
            )
        )
        db.equipmentDao().insert(
            EquipmentEntity(
                name = "خلاطة خرسانة مركزية 500L",
                code = "EQ-MIX-03",
                category = "خلاطة",
                status = "متاح",
                assignedSiteName = "المستودع المركزي",
                nextMaintenanceDate = "2027-01-15",
                hourlyCost = 1800.0
            )
        )

        // Materials (2 low stock items for visible alerts)
        db.materialDao().insert(
            MaterialEntity(
                name = "إسمنت مقاوم CPJ 42.5",
                sku = "MAT-CEM-42",
                unit = "طن",
                quantityInStock = 18.0,
                minThreshold = 25.0,
                unitPrice = 14500.0,
                supplierName = "مصنع إسمنت الشرق",
                warehouseLocation = "مخزن أ - علي منجلي"
            )
        )
        db.materialDao().insert(
            MaterialEntity(
                name = "حديد تسليح 12 مم",
                sku = "MAT-STL-12",
                unit = "طن",
                quantityInStock = 42.0,
                minThreshold = 15.0,
                unitPrice = 112000.0,
                supplierName = "مجمع الحديد المتحد",
                warehouseLocation = "ساحة الحديد الرئيسية"
            )
        )
        db.materialDao().insert(
            MaterialEntity(
                name = "رمل بناء مغسول",
                sku = "MAT-SND-01",
                unit = "م³",
                quantityInStock = 85.0,
                minThreshold = 30.0,
                unitPrice = 2400.0,
                supplierName = "محاجر الأطلس للركام",
                warehouseLocation = "مخزن الركام 2"
            )
        )
        db.materialDao().insert(
            MaterialEntity(
                name = "طوب أحمر 12 ثقب",
                sku = "MAT-BRK-12",
                unit = "قطعة",
                quantityInStock = 2400.0,
                minThreshold = 3000.0,
                unitPrice = 42.0,
                supplierName = "مصنع إسمنت الشرق",
                warehouseLocation = "مخزن أ - علي منجلي"
            )
        )

        // Expenses
        db.expenseDao().insert(
            ExpenseEntity(
                title = "توريد 40 طن إسمنت للعمارة A",
                category = "مواد بناء",
                amount = 580000.0,
                date = "2026-11-16",
                projectName = "إقامة الياسمين السكنية (120 وحدة)",
                paymentMethod = "تحويل بنكي",
                notes = "الدفعة الخامسة للهيكل"
            )
        )
        db.expenseDao().insert(
            ExpenseEntity(
                title = "مستحقات أجور فرق البناء - النصف الأول",
                category = "أجور عمال",
                amount = 940000.0,
                date = "2026-11-15",
                projectName = "إقامة الياسمين السكنية (120 وحدة)",
                paymentMethod = "نقداً",
                notes = "أجور 34 عامل ومشرف"
            )
        )
        db.expenseDao().insert(
            ExpenseEntity(
                title = "وقود الديزل وصيانة الحفارة CAT 320",
                category = "وقود وصيانة",
                amount = 215000.0,
                date = "2026-11-14",
                projectName = "توسعة الطريق السريع المقطع الشرقي",
                paymentMethod = "نقداً",
                notes = "تغيير فلاتر وزيوت هيدروليك"
            )
        )
        db.expenseDao().insert(
            ExpenseEntity(
                title = "نقل معدات والواح سقالات لوهران",
                category = "نقل",
                amount = 135000.0,
                date = "2026-11-12",
                projectName = "المركز التجاري النخيل",
                paymentMethod = "شيك",
                notes = "شاحنتين نقل ثقيل"
            )
        )
        db.expenseDao().insert(
            ExpenseEntity(
                title = "رسوم دراسة هندسية وتأمين الورشات",
                category = "مصاريف إدارية",
                amount = 180000.0,
                date = "2026-11-10",
                projectName = "بناء ثانوية المستقبل النموذجية",
                paymentMethod = "تحويل بنكي",
                notes = "تأمين شامل للموقع"
            )
        )

        // Invoices
        db.invoiceDao().insert(
            InvoiceEntity(
                invoiceNumber = "INV-2026-101",
                type = "فاتورة عميل",
                partyName = "ديوان الترقية والتسيير العقاري",
                projectName = "إقامة الياسمين السكنية (120 وحدة)",
                totalAmount = 6500000.0,
                paidAmount = 6500000.0,
                issueDate = "2026-10-05",
                dueDate = "2026-11-05",
                status = "مدفوعة"
            )
        )
        db.invoiceDao().insert(
            InvoiceEntity(
                invoiceNumber = "INV-2026-108",
                type = "فاتورة عميل",
                partyName = "مديرية الأشغال العمومية",
                projectName = "توسعة الطريق السريع المقطع الشرقي",
                totalAmount = 4800000.0,
                paidAmount = 2400000.0,
                issueDate = "2026-11-01",
                dueDate = "2026-12-01",
                status = "مدفوعة جزئياً"
            )
        )
        db.invoiceDao().insert(
            InvoiceEntity(
                invoiceNumber = "INV-2026-112",
                type = "فاتورة عميل",
                partyName = "شركة الأمل للتطوير العقاري",
                projectName = "المركز التجاري النخيل",
                totalAmount = 3100000.0,
                paidAmount = 0.0,
                issueDate = "2026-10-12",
                dueDate = "2026-11-12",
                status = "متأخرة"
            )
        )
        db.invoiceDao().insert(
            InvoiceEntity(
                invoiceNumber = "SUP-2026-044",
                type = "فاتورة مورد",
                partyName = "مجمع الحديد المتحد",
                projectName = "إقامة الياسمين السكنية (120 وحدة)",
                totalAmount = 1420000.0,
                paidAmount = 600000.0,
                issueDate = "2026-11-08",
                dueDate = "2026-12-08",
                status = "مدفوعة جزئياً"
            )
        )

        // Schedule Tasks
        db.scheduleTaskDao().insert(
            ScheduleTaskEntity(
                title = "صب أعمدة الطابق السادس - العمارة B",
                projectName = "إقامة الياسمين السكنية (120 وحدة)",
                siteName = "ورشة العمارة A و B",
                assignedTeam = "فريق الخرسانة المسلحة",
                startDate = "2026-11-18",
                dueDate = "2026-12-05",
                priority = "عالية",
                isCompleted = false,
                progress = 45,
                assignedToUserId = 2L
            )
        )
        db.scheduleTaskDao().insert(
            ScheduleTaskEntity(
                title = "مراجعة مخططات الأساسات والتصريف الصحي",
                projectName = "توسعة الطريق السريع المقطع الشرقي",
                siteName = "ورشة المقطع الكيلومتري 14",
                assignedTeam = "المكتب الهندسي والرقابة",
                startDate = "2026-10-10",
                dueDate = "2026-10-28",
                priority = "عالية",
                isCompleted = false,
                progress = 35,
                assignedToUserId = 1L
            )
        )
        db.scheduleTaskDao().insert(
            ScheduleTaskEntity(
                title = "فرش طبقة الأساس الحصوية (كم 14 - 16)",
                projectName = "توسعة الطريق السريع المقطع الشرقي",
                siteName = "ورشة المقطع الكيلومتري 14",
                assignedTeam = "فرقة الآليات الثقيلة",
                startDate = "2026-11-01",
                dueDate = "2026-11-10",
                priority = "عالية",
                isCompleted = false,
                progress = 60,
                assignedToUserId = 2L
            )
        )
        db.scheduleTaskDao().insert(
            ScheduleTaskEntity(
                title = "اختبار التمديدات الكهربائية الرئيسية",
                projectName = "المركز التجاري النخيل",
                siteName = "ورشة التشطيبات والواجهات",
                assignedTeam = "فريق الكهرباء الصناعية",
                startDate = "2026-11-19",
                dueDate = "2026-12-12",
                priority = "متوسطة",
                isCompleted = false,
                progress = 20,
                assignedToUserId = 1L
            )
        )
        db.scheduleTaskDao().insert(
            ScheduleTaskEntity(
                title = "استلام شحنة الحديد وفحص الجودة",
                projectName = "إقامة الياسمين السكنية (120 وحدة)",
                siteName = "ورشة العمارة A و B",
                assignedTeam = "مراقبة الجودة والمخزن",
                startDate = "2026-11-10",
                dueDate = "2026-11-14",
                priority = "منخفضة",
                isCompleted = true,
                progress = 100,
                assignedToUserId = 2L
            )
        )
    }

    suspend fun ensureEnterpriseSeedData(db: BtpDatabase, companyId: String = DEFAULT_COMPANY_ID) {
        if (db.currencyRateDao().count() == 0) {
            db.currencyRateDao().upsertAll(CurrencyAndWordsHelper.defaultCurrencies)
        }
        if (db.warehouseDao().countByCompany(companyId) == 0) {
            db.warehouseDao().insert(
                WarehouseEntity(
                    name = "المخزن المركزي للعتاد وقطع الغيار",
                    type = "مخزن",
                    location = "المنطقة الصناعية وادي السمار - الجزائر",
                    managerName = "أمين المخزن",
                    capacityNote = "يتسع لـ 45 آلة ومعدات كهربائية وسباكة",
                    companyId = companyId
                )
            )
            db.warehouseDao().insert(
                WarehouseEntity(
                    name = "ورشة الصيانة والإصلاح المركزية",
                    type = "ورشة إصلاح",
                    location = "القاعدة اللوجستية الرئيسية",
                    managerName = "مسؤول الورشة الميكانيكية",
                    capacityNote = "صيانة ميكانيكية، تلحيم، كهرباء صناعية وتبريد",
                    companyId = companyId
                )
            )
        }
        if (db.vehicleDao().countByCompany(companyId) == 0) {
            db.vehicleDao().insert(
                VehicleEntity(
                    name = "شاحنة قلاب HOWO 6x4",
                    plateNumber = "01425-126-16",
                    vehicleType = "شاحنة نقل المواد",
                    brandModel = "Sinotruk HOWO 371",
                    driverName = "مصطفى بلقاسم",
                    assignedProjectName = "إقامة الياسمين السكنية (120 وحدة)",
                    status = "في الخدمة",
                    purchaseCost = 14500000.0,
                    insuranceCost = 185000.0,
                    insuranceExpiry = "2027-04-30",
                    fuelCostTotal = 142000.0,
                    maintenanceCostTotal = 65000.0,
                    odometerKm = 48200.0,
                    companyId = companyId
                )
            )
            db.vehicleDao().insert(
                VehicleEntity(
                    name = "حافلة نقل العمال Coaster",
                    plateNumber = "08911-125-16",
                    vehicleType = "مركبة نقل العمال",
                    brandModel = "Toyota Coaster 30P",
                    driverName = "كمال بن عمر",
                    assignedProjectName = "توسعة الطريق السريع المقطع الشرقي",
                    status = "في الخدمة",
                    purchaseCost = 9200000.0,
                    insuranceCost = 110000.0,
                    insuranceExpiry = "2027-03-15",
                    fuelCostTotal = 98000.0,
                    maintenanceCostTotal = 34000.0,
                    odometerKm = 61500.0,
                    companyId = companyId
                )
            )
            db.vehicleDao().insert(
                VehicleEntity(
                    name = "سيارة إدارية Hilux 4x4",
                    plateNumber = "04532-126-16",
                    vehicleType = "سيارة إدارية",
                    brandModel = "Toyota Hilux Double Cab",
                    driverName = "كريم منصوري",
                    assignedProjectName = "المركز التجاري النخيل",
                    status = "في الخدمة",
                    purchaseCost = 7800000.0,
                    insuranceCost = 95000.0,
                    insuranceExpiry = "2027-06-01",
                    fuelCostTotal = 54000.0,
                    odometerKm = 29400.0,
                    companyId = companyId
                )
            )
        }
        if (db.payrollBatchDao().countByCompany(companyId) == 0) {
            val emps = db.employeeDao().getAllByCompany(companyId)
            if (emps.isNotEmpty()) {
                val totalGross = emps.sumOf { it.estimatedMonthlyGross }
                val batchId = db.payrollBatchDao().insert(
                    PayrollBatchEntity(
                        operationNumber = "PAY-2026-0001",
                        periodLabel = "2026-12",
                        projectName = "كافة المشاريع",
                        workersCount = emps.size,
                        totalGrossWages = totalGross,
                        totalAdvancesDeducted = 0.0,
                        totalDeductions = 0.0,
                        totalBonuses = 0.0,
                        netPayable = totalGross,
                        paidAmount = 0.0,
                        currency = "د.ج",
                        dueDate = "2026-12-30",
                        approvedBy = "أحمد بن علي",
                        approvedAt = System.currentTimeMillis(),
                        status = "مستحق",
                        notes = "كشف أجور الشهر الحالي جاهز للدفع الجزئي أو الكلي",
                        companyId = companyId
                    )
                )
                db.payrollWorkerItemDao().insertAll(
                    emps.map { e ->
                        PayrollWorkerItemEntity(
                            batchId = batchId,
                            employeeId = e.id,
                            employeeName = e.fullName,
                            role = e.role,
                            wageType = e.wageType,
                            baseRate = e.dailyWage,
                            workedDays = e.workedDays,
                            workedHours = e.workedHours,
                            grossWage = e.estimatedMonthlyGross,
                            netDue = e.estimatedNetPayable,
                            status = "مستحق",
                            companyId = companyId
                        )
                    }
                )
            }
        }
        if (db.financialLedgerDao().countByCompany(companyId) == 0) {
            val lId = db.financialLedgerDao().insert(
                FinancialLedgerEntity(
                    operationNumber = "OP-2026-0001",
                    operationType = "INCOME",
                    category = "الإيرادات",
                    title = "دفعة أولى - إقامة الياسمين السكنية",
                    amount = 8500000.0,
                    currency = "د.ج",
                    exchangeRate = 1.0,
                    baseAmount = 8500000.0,
                    projectName = "إقامة الياسمين السكنية (120 وحدة)",
                    department = "المشاريع",
                    beneficiaryOrSupplier = "ديوان الترقية والتسيير العقاري",
                    recordedBy = "سهام بوعلام",
                    approvedBy = "أحمد بن علي",
                    date = "2026-11-15",
                    paymentMethod = "تحويل بنكي",
                    paymentStatus = "مدفوع",
                    documentRef = "INV-2026-101",
                    isApproved = true,
                    sourceKey = "SEED_INIT_1",
                    companyId = companyId
                )
            )
            db.financialAuditLogDao().insert(
                FinancialAuditLogEntity(
                    ledgerId = lId,
                    operationNumber = "OP-2026-0001",
                    actionType = "APPROVE",
                    modifiedBy = "أحمد بن علي",
                    reason = "رصيد افتتاحي معتمد ومؤمّن ضد الحذف",
                    newSummary = "8,500,000 د.ج",
                    companyId = companyId
                )
            )
        }
    }
}

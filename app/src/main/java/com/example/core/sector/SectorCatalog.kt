package com.example.core.sector

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.core.localization.AppLanguage

enum class IndustrySector(val code: String) {
    ELECTRICITY("ELECTRICITY"),
    WATER("WATER"),
    BTP("BTP"),
    TELECOM("TELECOM"),
    TRANSPORT("TRANSPORT"),
    MAINTENANCE("MAINTENANCE"),
    HYDRAULICS("HYDRAULICS"),
    URBAN("URBAN");

    companion object {
        fun fromCode(code: String?): IndustrySector? =
            entries.firstOrNull { it.code.equals(code?.trim(), ignoreCase = true) }
    }
}

data class SectorModuleLabel(
    val title: String,
    val subtitle: String
)

data class SectorProfile(
    val code: String,
    val isCustom: Boolean,
    val displayName: String,
    val shortBadge: String,
    val heroTagline: String,
    val sidebarSlogan: String,
    val projectsSectionTitle: String,
    val statsSectionTitle: String,
    val kpiProjectsTitle: String,
    val kpiWorkforceTitle: String,
    val kpiEquipmentTitle: String,
    val kpiBudgetTitle: String,
    @DrawableRes val heroBannerRes: Int,
    @DrawableRes val emblemRes: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val suggestedEquipmentCategories: List<String>,
    val moduleTitles: List<SectorModuleLabel>
)

data class CustomSectorSpec(
    val code: String,
    val displayName: String,
    val tagline: String,
    val baseTemplateCode: String = "BTP",
    val primaryColorHex: String = "#1D4ED8",
    val accentColorHex: String = "#F59E0B"
)

object SectorCatalog {

    val builtInSectors: List<IndustrySector> = IndustrySector.entries

    fun sectorName(sector: IndustrySector, language: AppLanguage): String = when (sector) {
        IndustrySector.ELECTRICITY -> when (language) {
            AppLanguage.AR -> "شركات الكهرباء والطاقة"
            AppLanguage.FR -> "Électricité & Énergie"
            AppLanguage.ES -> "Electricidad y Energía"
            AppLanguage.IT -> "Elettricità ed Energia"
            AppLanguage.DE -> "Strom & Energie"
            AppLanguage.PT -> "Eletricidade e Energia"
            AppLanguage.RU -> "Электричество и Энергетика"
            AppLanguage.TR -> "Elektrik ve Enerji"
            AppLanguage.ZH -> "电力与能源"
            AppLanguage.EN -> "Electricity & Energy"
        }
        IndustrySector.WATER -> when (language) {
            AppLanguage.AR -> "شركات المياه والتطهير"
            AppLanguage.FR -> "Eau & Assainissement"
            AppLanguage.ES -> "Agua y Saneamiento"
            AppLanguage.IT -> "Acqua e Depurazione"
            AppLanguage.DE -> "Wasser & Abwasser"
            AppLanguage.PT -> "Água e Saneamento"
            AppLanguage.RU -> "Водоснабжение и Очистка"
            AppLanguage.TR -> "Su ve Kanalizasyon"
            AppLanguage.ZH -> "水务与排水工程"
            AppLanguage.EN -> "Water & Sanitation"
        }
        IndustrySector.BTP -> when (language) {
            AppLanguage.AR -> "شركات البناء والأشغال العمومية"
            AppLanguage.FR -> "BTP & Travaux Publics"
            AppLanguage.ES -> "Construcción y Obras Públicas"
            AppLanguage.IT -> "Edilizia e Lavori Pubblici"
            AppLanguage.DE -> "Bauwesen & Tiefbau"
            AppLanguage.PT -> "Construção e Obras Públicas"
            AppLanguage.RU -> "Строительство и Общественные Работы"
            AppLanguage.TR -> "İnşaat ve Bayındırlık"
            AppLanguage.ZH -> "建筑与公共工程 BTP"
            AppLanguage.EN -> "Construction & Public Works"
        }
        IndustrySector.TELECOM -> when (language) {
            AppLanguage.AR -> "شركات الاتصالات والألياف"
            AppLanguage.FR -> "Télécoms & Fibre Optique"
            AppLanguage.ES -> "Telecomunicaciones y Fibra"
            AppLanguage.IT -> "Telecomunicazioni e Fibra"
            AppLanguage.DE -> "Telekommunikation & Glasfaser"
            AppLanguage.PT -> "Telecomunicações e Fibra"
            AppLanguage.RU -> "Телекоммуникации и Оптика"
            AppLanguage.TR -> "Telekomünikasyon ve Fiber"
            AppLanguage.ZH -> "通信与光纤网络"
            AppLanguage.EN -> "Telecoms & Fiber Networks"
        }
        IndustrySector.TRANSPORT -> when (language) {
            AppLanguage.AR -> "شركات النقل واللوجستيك"
            AppLanguage.FR -> "Transport & Logistique"
            AppLanguage.ES -> "Transporte y Logística"
            AppLanguage.IT -> "Trasporti e Logistica"
            AppLanguage.DE -> "Transport & Logistik"
            AppLanguage.PT -> "Transporte e Logística"
            AppLanguage.RU -> "Транспорт и Логистика"
            AppLanguage.TR -> "Taşımacılık ve Lojistik"
            AppLanguage.ZH -> "运输与物流"
            AppLanguage.EN -> "Transport & Logistics"
        }
        IndustrySector.MAINTENANCE -> when (language) {
            AppLanguage.AR -> "شركات الصيانة والخدمات التقنية"
            AppLanguage.FR -> "Maintenance & Services Techniques"
            AppLanguage.ES -> "Mantenimiento y Servicios Técnicos"
            AppLanguage.IT -> "Manutenzione e Servizi Tecnici"
            AppLanguage.DE -> "Wartung & Technische Dienste"
            AppLanguage.PT -> "Manutenção e Serviços Técnicos"
            AppLanguage.RU -> "Техобслуживание и Сервис"
            AppLanguage.TR -> "Bakım ve Teknik Hizmetler"
            AppLanguage.ZH -> "设备维护与技术服务"
            AppLanguage.EN -> "Maintenance & Technical Services"
        }
        IndustrySector.HYDRAULICS -> when (language) {
            AppLanguage.AR -> "شركات الري والمنشآت المائية"
            AppLanguage.FR -> "Hydraulique & Irrigation"
            AppLanguage.ES -> "Hidráulica e Irrigación"
            AppLanguage.IT -> "Idraulica e Irrigazione"
            AppLanguage.DE -> "Hydraulik & Bewässerung"
            AppLanguage.PT -> "Hidráulica e Irrigação"
            AppLanguage.RU -> "Гидравлика и Ирригация"
            AppLanguage.TR -> "Hidrolik ve Sulama Sistemleri"
            AppLanguage.ZH -> "水利与灌溉工程"
            AppLanguage.EN -> "Hydraulics & Irrigation"
        }
        IndustrySector.URBAN -> when (language) {
            AppLanguage.AR -> "شركات الأشغال والتهيئة الحضرية"
            AppLanguage.FR -> "Aménagement Urbain & VRD"
            AppLanguage.ES -> "Urbanismo y Obras Urbanas"
            AppLanguage.IT -> "Sviluppo Urbano e Opere Civili"
            AppLanguage.DE -> "Stadtentwicklung & Tiefbau"
            AppLanguage.PT -> "Urbanização e Infraestrutura"
            AppLanguage.RU -> "Городское Благоустройство"
            AppLanguage.TR -> "Kentsel Altyapı ve Düzenleme"
            AppLanguage.ZH -> "城市建设与市政工程"
            AppLanguage.EN -> "Urban Development & Civil Works"
        }
    }

    fun shortBadge(sector: IndustrySector, language: AppLanguage): String = when (sector) {
        IndustrySector.ELECTRICITY -> when (language) {
            AppLanguage.AR -> "الكهرباء"
            AppLanguage.FR -> "Électricité"
            AppLanguage.ES -> "Electricidad"
            AppLanguage.IT -> "Elettricità"
            AppLanguage.DE -> "Elektrik"
            AppLanguage.PT -> "Eletricidade"
            AppLanguage.RU -> "Электрика"
            AppLanguage.TR -> "Elektrik"
            AppLanguage.ZH -> "电力"
            AppLanguage.EN -> "Electricity"
        }
        IndustrySector.WATER -> when (language) {
            AppLanguage.AR -> "المياه"
            AppLanguage.FR -> "Eau"
            AppLanguage.ES -> "Agua"
            AppLanguage.IT -> "Acqua"
            AppLanguage.DE -> "Wasser"
            AppLanguage.PT -> "Água"
            AppLanguage.RU -> "Вода"
            AppLanguage.TR -> "Su"
            AppLanguage.ZH -> "水务"
            AppLanguage.EN -> "Water"
        }
        IndustrySector.BTP -> "BTP"
        IndustrySector.TELECOM -> when (language) {
            AppLanguage.AR -> "الاتصالات"
            AppLanguage.FR -> "Télécoms"
            AppLanguage.ES -> "Telecoms"
            AppLanguage.IT -> "Telecom"
            AppLanguage.DE -> "Telekom"
            AppLanguage.PT -> "Telecom"
            AppLanguage.RU -> "Телеком"
            AppLanguage.TR -> "Telekom"
            AppLanguage.ZH -> "通信"
            AppLanguage.EN -> "Telecoms"
        }
        IndustrySector.TRANSPORT -> when (language) {
            AppLanguage.AR -> "النقل"
            AppLanguage.FR -> "Transport"
            AppLanguage.ES -> "Transporte"
            AppLanguage.IT -> "Trasporti"
            AppLanguage.DE -> "Transport"
            AppLanguage.PT -> "Transporte"
            AppLanguage.RU -> "Транспорт"
            AppLanguage.TR -> "Taşıma"
            AppLanguage.ZH -> "物流"
            AppLanguage.EN -> "Transport"
        }
        IndustrySector.MAINTENANCE -> when (language) {
            AppLanguage.AR -> "الصيانة"
            AppLanguage.FR -> "Maintenance"
            AppLanguage.ES -> "Mantenim."
            AppLanguage.IT -> "Manutenz."
            AppLanguage.DE -> "Wartung"
            AppLanguage.PT -> "Manut."
            AppLanguage.RU -> "Сервис"
            AppLanguage.TR -> "Bakım"
            AppLanguage.ZH -> "维护"
            AppLanguage.EN -> "Maintenance"
        }
        IndustrySector.HYDRAULICS -> when (language) {
            AppLanguage.AR -> "الري"
            AppLanguage.FR -> "Hydraulique"
            AppLanguage.ES -> "Hidráulica"
            AppLanguage.IT -> "Idraulica"
            AppLanguage.DE -> "Hydraulik"
            AppLanguage.PT -> "Hidráulica"
            AppLanguage.RU -> "Гидравлика"
            AppLanguage.TR -> "Hidrolik"
            AppLanguage.ZH -> "水利"
            AppLanguage.EN -> "Hydraulics"
        }
        IndustrySector.URBAN -> when (language) {
            AppLanguage.AR -> "التهيئة"
            AppLanguage.FR -> "Urbain"
            AppLanguage.ES -> "Urbano"
            AppLanguage.IT -> "Urbano"
            AppLanguage.DE -> "Stadtbau"
            AppLanguage.PT -> "Urbano"
            AppLanguage.RU -> "Город"
            AppLanguage.TR -> "Şehir"
            AppLanguage.ZH -> "市政"
            AppLanguage.EN -> "Urban"
        }
    }

    fun resolve(
        sectorCode: String?,
        language: AppLanguage,
        customSector: CustomSectorSpec? = null
    ): SectorProfile {
        val customMatch = customSector?.takeIf {
            it.code.equals(sectorCode?.trim(), ignoreCase = true)
        }
        val baseSector = if (customMatch != null) {
            IndustrySector.fromCode(customMatch.baseTemplateCode) ?: IndustrySector.BTP
        } else {
            IndustrySector.fromCode(sectorCode) ?: IndustrySector.BTP
        }

        val bannerRes = when (baseSector) {
            IndustrySector.ELECTRICITY -> R.drawable.img_sector_electricity
            IndustrySector.WATER, IndustrySector.HYDRAULICS -> R.drawable.img_sector_water
            IndustrySector.TELECOM -> R.drawable.img_sector_telecom
            IndustrySector.TRANSPORT, IndustrySector.MAINTENANCE -> R.drawable.img_sector_logistics
            IndustrySector.BTP, IndustrySector.URBAN -> R.drawable.img_btp_site_hero
        }

        val emblemRes = when (baseSector) {
            IndustrySector.ELECTRICITY -> R.drawable.ic_sector_electricity
            IndustrySector.WATER -> R.drawable.ic_sector_water
            IndustrySector.BTP -> R.drawable.ic_sector_btp
            IndustrySector.TELECOM -> R.drawable.ic_sector_telecom
            IndustrySector.TRANSPORT -> R.drawable.ic_sector_transport
            IndustrySector.MAINTENANCE -> R.drawable.ic_sector_maintenance
            IndustrySector.HYDRAULICS -> R.drawable.ic_sector_hydraulics
            IndustrySector.URBAN -> R.drawable.ic_sector_urban
        }

        val (primary, secondary) = when (baseSector) {
            IndustrySector.ELECTRICITY -> Color(0xFF0E459C) to Color(0xFFF59E0B)
            IndustrySector.WATER -> Color(0xFF0369A1) to Color(0xFF0EA5E9)
            IndustrySector.BTP -> Color(0xFF0B2C5F) to Color(0xFFF59E0B)
            IndustrySector.TELECOM -> Color(0xFF312E81) to Color(0xFF6366F1)
            IndustrySector.TRANSPORT -> Color(0xFF1E293B) to Color(0xFFD97706)
            IndustrySector.MAINTENANCE -> Color(0xFF0F766E) to Color(0xFFF59E0B)
            IndustrySector.HYDRAULICS -> Color(0xFF075985) to Color(0xFF14B8A6)
            IndustrySector.URBAN -> Color(0xFF4C1D95) to Color(0xFFF59E0B)
        }

        val resolvedPrimary = customMatch?.primaryColorHex?.let(::parseColorOrNull) ?: primary
        val resolvedSecondary = customMatch?.accentColorHex?.let(::parseColorOrNull) ?: secondary

        val heroTag = customMatch?.tagline?.takeIf { it.isNotBlank() } ?: sectorHeroTagline(baseSector, language)
        val displayTitle = customMatch?.displayName?.takeIf { it.isNotBlank() } ?: sectorName(baseSector, language)
        val badge = customMatch?.displayName?.take(14)?.takeIf { it.isNotBlank() } ?: shortBadge(baseSector, language)

        return SectorProfile(
            code = customMatch?.code ?: baseSector.code,
            isCustom = customMatch != null,
            displayName = displayTitle,
            shortBadge = badge,
            heroTagline = heroTag,
            sidebarSlogan = sectorSidebarSlogan(baseSector, language),
            projectsSectionTitle = projectsSectionTitle(baseSector, badge, language),
            statsSectionTitle = statsSectionTitle(baseSector, badge, language),
            kpiProjectsTitle = kpiProjectsTitle(language),
            kpiWorkforceTitle = kpiWorkforceTitle(language),
            kpiEquipmentTitle = kpiEquipmentTitle(language),
            kpiBudgetTitle = kpiBudgetTitle(language),
            heroBannerRes = bannerRes,
            emblemRes = emblemRes,
            primaryColor = resolvedPrimary,
            secondaryColor = resolvedSecondary,
            suggestedEquipmentCategories = equipmentCategoriesForSector(baseSector),
            moduleTitles = buildSectorModuleLabels(baseSector, language)
        )
    }

    fun equipmentCategoriesForSector(sector: IndustrySector): List<String> = when (sector) {
        IndustrySector.ELECTRICITY -> listOf("محول كهربائي", "مولد كهربائي", "شاحنة", "رافعة", "حفارة")
        IndustrySector.WATER, IndustrySector.HYDRAULICS -> listOf("مضخة مياه", "حفارة", "شاحنة", "جرار", "ضاغط هوائي")
        IndustrySector.TELECOM -> listOf("برج اتصالات", "شاحنة", "رافعة", "مولد كهربائي", "حفارة")
        IndustrySector.TRANSPORT -> listOf("شاحنة", "جرار", "رافعة", "حفارة", "خلاطة")
        else -> listOf("حفارة", "شاحنة", "رافعة", "جرار", "خلاطة", "ضاغط هوائي")
    }

    @DrawableRes
    fun resolveEquipmentDrawableRes(category: String, name: String = ""): Int {
        val text = "${category.lowercase()} ${name.lowercase()}"
        return when {
            text.contains("حفار") || text.contains("excavator") || text.contains("pelle") || text.contains("cat 320") ->
                R.drawable.ic_eq_excavator
            text.contains("شاحن") || text.contains("truck") || text.contains("camion") || text.contains("actros") ->
                R.drawable.ic_eq_truck
            text.contains("رافع") || text.contains("crane") || text.contains("grue") || text.contains("liebherr") ->
                R.drawable.ic_eq_crane
            text.contains("جرار") || text.contains("tractor") || text.contains("tracteur") || text.contains("bulldozer") || text.contains("جراف") ->
                R.drawable.ic_eq_tractor
            text.contains("محول") || text.contains("مولد") || text.contains("كهرب") || text.contains("transform") || text.contains("generat") ->
                R.drawable.ic_eq_transformer
            text.contains("مضخ") || text.contains("pump") || text.contains("pompe") || text.contains("مياه") ->
                R.drawable.ic_eq_pump
            text.contains("اتصال") || text.contains("برج") || text.contains("telecom") || text.contains("ألياف") || text.contains("fibre") ->
                R.drawable.ic_eq_telecom_rig
            else -> R.drawable.ic_eq_mixer
        }
    }

    private fun sectorHeroTagline(sector: IndustrySector, language: AppLanguage): String = when (sector) {
        IndustrySector.ELECTRICITY -> when (language) {
            AppLanguage.AR -> "معاً لشبكات طاقة موثوقة وكهرباء عالية الجودة"
            AppLanguage.FR -> "Ensemble pour une électricité de qualité"
            AppLanguage.ES -> "Juntos por una red eléctrica de calidad"
            else -> "Powering reliable electrical grids together"
        }
        IndustrySector.WATER -> when (language) {
            AppLanguage.AR -> "تسيير ذكي لمحطات الضخ وشبكات المياه والتطهير"
            AppLanguage.FR -> "Gestion intelligente de l'eau et de l'assainissement"
            else -> "Smart water supply & sanitation management"
        }
        IndustrySector.TELECOM -> when (language) {
            AppLanguage.AR -> "توسيع شبكات الألياف البصرية وأبراج الاتصالات"
            AppLanguage.FR -> "Déploiement fiable des réseaux télécoms & fibre"
            else -> "Reliable telecom towers & fiber network rollout"
        }
        IndustrySector.TRANSPORT -> when (language) {
            AppLanguage.AR -> "تتبع الأسطول والنقل الثقيل والعمليات اللوجستية"
            AppLanguage.FR -> "Suivi performant de votre flotte et logistique"
            else -> "High-efficiency fleet & logistics operations"
        }
        IndustrySector.MAINTENANCE -> when (language) {
            AppLanguage.AR -> "صيانة وقائية وتدخلات ميدانية سريعة"
            AppLanguage.FR -> "Maintenance préventive et interventions rapides"
            else -> "Preventive maintenance & field service dispatch"
        }
        IndustrySector.HYDRAULICS -> when (language) {
            AppLanguage.AR -> "إدارة المنشآت المائية ومشاريع السقي الفلاحي"
            AppLanguage.FR -> "Pilotage des ouvrages hydrauliques et d'irrigation"
            else -> "Hydraulics infrastructure & irrigation systems"
        }
        IndustrySector.URBAN -> when (language) {
            AppLanguage.AR -> "تطوير البنية التحتية والتهيئة الحضرية الحديثة"
            AppLanguage.FR -> "Aménagement urbain et infrastructures durables"
            else -> "Modern urban infrastructure & civil engineering"
        }
        IndustrySector.BTP -> when (language) {
            AppLanguage.AR -> "معاً لبناء مشاريع أشغال عمومية بجودة عالية"
            AppLanguage.FR -> "Construisons aujourd'hui, bâtissons demain"
            else -> "Building public works & infrastructure together"
        }
    }

    private fun sectorSidebarSlogan(sector: IndustrySector, language: AppLanguage): String = when (sector) {
        IndustrySector.ELECTRICITY -> when (language) {
            AppLanguage.AR -> "طاقة موثوقة... مستقبل مستدام"
            AppLanguage.FR -> "Énergie fiable... Un avenir durable"
            else -> "Reliable energy... Sustainable future"
        }
        IndustrySector.WATER, IndustrySector.HYDRAULICS -> when (language) {
            AppLanguage.AR -> "ماء نقي... شبكات مستدامة"
            AppLanguage.FR -> "Eau durable... Réseaux maîtrisés"
            else -> "Clean water... Resilient networks"
        }
        IndustrySector.TELECOM -> when (language) {
            AppLanguage.AR -> "اتصال أسرع... شبكات آمنة"
            AppLanguage.FR -> "Fibre rapide... Réseaux connectés"
            else -> "Faster fiber... Connected teams"
        }
        else -> when (language) {
            AppLanguage.AR -> "تسيير متكامل... أداء احترافي"
            AppLanguage.FR -> "Gestion maîtrisée... Chantiers performants"
            else -> "Controlled sites... Peak delivery"
        }
    }

    private fun projectsSectionTitle(sector: IndustrySector, badge: String, language: AppLanguage): String = when (language) {
        AppLanguage.AR -> "مشاريع $badge الجارية"
        AppLanguage.FR -> "Mes Projets $badge"
        AppLanguage.ES -> "Proyectos de $badge"
        AppLanguage.DE -> "$badge-Projekte"
        AppLanguage.IT -> "Progetti $badge"
        AppLanguage.PT -> "Projetos de $badge"
        AppLanguage.TR -> "$badge Projeleri"
        AppLanguage.RU -> "Проекты: $badge"
        AppLanguage.ZH -> "${badge}在建项目"
        AppLanguage.EN -> "My $badge Projects"
    }

    private fun statsSectionTitle(sector: IndustrySector, badge: String, language: AppLanguage): String = when (language) {
        AppLanguage.AR -> "إحصائيات قطاع $badge"
        AppLanguage.FR -> "Statistiques du Secteur $badge"
        AppLanguage.ES -> "Estadísticas del Sector $badge"
        AppLanguage.DE -> "Branchenstatistik $badge"
        AppLanguage.IT -> "Statistiche Settore $badge"
        AppLanguage.PT -> "Estatísticas do Setor $badge"
        AppLanguage.TR -> "$badge Sektör İstatistikleri"
        AppLanguage.RU -> "Статистика сектора $badge"
        AppLanguage.ZH -> "${badge}行业统计"
        AppLanguage.EN -> "$badge Sector Statistics"
    }

    private fun kpiProjectsTitle(language: AppLanguage) = when (language) {
        AppLanguage.AR -> "المشاريع الجارية"
        AppLanguage.FR -> "Projets en cours"
        AppLanguage.ES -> "Proyectos activos"
        AppLanguage.DE -> "Laufende Projekte"
        AppLanguage.IT -> "Progetti attivi"
        AppLanguage.PT -> "Projetos em curso"
        AppLanguage.TR -> "Devam Eden Projeler"
        AppLanguage.RU -> "Активные проекты"
        AppLanguage.ZH -> "进行中项目"
        AppLanguage.EN -> "Ongoing Projects"
    }

    private fun kpiWorkforceTitle(language: AppLanguage) = when (language) {
        AppLanguage.AR -> "عدد العمال"
        AppLanguage.FR -> "Effectif total"
        AppLanguage.ES -> "Personal total"
        AppLanguage.DE -> "Gesamtbelegschaft"
        AppLanguage.IT -> "Personale totale"
        AppLanguage.PT -> "Efetivo total"
        AppLanguage.TR -> "Toplam Personel"
        AppLanguage.RU -> "Всего сотрудников"
        AppLanguage.ZH -> "员工总数"
        AppLanguage.EN -> "Total Workforce"
    }

    private fun kpiEquipmentTitle(language: AppLanguage) = when (language) {
        AppLanguage.AR -> "العتاد المتوفر"
        AppLanguage.FR -> "Matériel disponible"
        AppLanguage.ES -> "Equipos disponibles"
        AppLanguage.DE -> "Verfügbare Geräte"
        AppLanguage.IT -> "Attrezzature disponibili"
        AppLanguage.PT -> "Equipamentos"
        AppLanguage.TR -> "Mevcut Ekipman"
        AppLanguage.RU -> "Доступная техника"
        AppLanguage.ZH -> "可用设备"
        AppLanguage.EN -> "Available Equipment"
    }

    private fun kpiBudgetTitle(language: AppLanguage) = when (language) {
        AppLanguage.AR -> "الميزانية المتبقية"
        AppLanguage.FR -> "Budget restant"
        AppLanguage.ES -> "Presupuesto restante"
        AppLanguage.DE -> "Restbudget"
        AppLanguage.IT -> "Budget residuo"
        AppLanguage.PT -> "Orçamento restante"
        AppLanguage.TR -> "Kalan Bütçe"
        AppLanguage.RU -> "Остаток бюджета"
        AppLanguage.ZH -> "剩余预算"
        AppLanguage.EN -> "Remaining Budget"
    }

    /**
     * Produces 16 adapted module card labels mapped 1-to-1 to the 16 existing working modules:
     * 0: Projects, 1: Sites, 2: Schedule, 3: Tasks/Checklist, 4: Maintenance/Equipment,
     * 5: Safety/Control, 6: Invoices, 7: Reports/Performance, 8: Inventory/Stock,
     * 9: Clients & Suppliers, 10: Finance/Expenses, 11: HR/Employees,
     * 12: Documents/Attendance, 13: Security & RBAC, 14: Support/CompanySettings, 15: BTP Chat
     */
    private fun buildSectorModuleLabels(sector: IndustrySector, language: AppLanguage): List<SectorModuleLabel> {
        val isAr = language == AppLanguage.AR
        val isFr = language == AppLanguage.FR
        return when (sector) {
            IndustrySector.ELECTRICITY -> listOf(
                SectorModuleLabel(if (isAr) "الشبكات الكهربائية" else if (isFr) "Réseaux Électriques" else "Electrical Grids", if (isAr) "دراسات ومخططات" else "Plans & Studies"),
                SectorModuleLabel(if (isAr) "المحطات والمحولات" else if (isFr) "Postes & Transformateurs" else "Substations & Transformers", if (isAr) "متابعة المحطات" else "Manage & Track"),
                SectorModuleLabel(if (isAr) "التوزيع الكهربائي" else if (isFr) "Distribution Électrique" else "Power Distribution", "MT / BT"),
                SectorModuleLabel(if (isAr) "الإنارة العمومية" else if (isFr) "Éclairage Public" else "Public Lighting", if (isAr) "برمجة ومتابعة" else "Schedule & Track"),
                SectorModuleLabel(if (isAr) "صيانة الشبكات" else if (isFr) "Maintenance Réseaux" else "Grid Maintenance", if (isAr) "التدخلات والعتاد" else "Interventions"),
                SectorModuleLabel(if (isAr) "المراقبة والجودة" else if (isFr) "Contrôle & Qualité" else "Quality Control", if (isAr) "المعايير والتفتيش" else "Audits & Norms"),
                SectorModuleLabel(if (isAr) "العدادات والفوترة" else if (isFr) "Comptage & Facturation" else "Metering & Billing", if (isAr) "متابعة الفواتير" else "Invoices & Cash"),
                SectorModuleLabel(if (isAr) "التحليل والأداء" else if (isFr) "Analyse & Performance" else "Performance Analytics", if (isAr) "لوحات المؤشرات" else "KPI Charts"),
                SectorModuleLabel(if (isAr) "إدارة المخزون" else if (isFr) "Gestion des Stocks" else "Grid Inventory", if (isAr) "كابلات ومحولات" else "Cables & Gear"),
                SectorModuleLabel(if (isAr) "الشركاء والمقاولون" else if (isFr) "Partenaires & Sous-traitance" else "Partners & Contractors", if (isAr) "العملاء والموردون" else "Clients & Vendors"),
                SectorModuleLabel(if (isAr) "المالية والمحاسبة" else if (isFr) "Finance & Comptabilité" else "Finance & Accounting", if (isAr) "مصاريف المشاريع" else "Project Costs"),
                SectorModuleLabel(if (isAr) "الموارد البشرية" else if (isFr) "Ressources Humaines" else "Human Resources", if (isAr) "الفرق التقنية" else "Field Crews"),
                SectorModuleLabel(if (isAr) "سجل الحضور والورشات" else if (isFr) "Pointage & Équipes" else "Attendance & Crews", if (isAr) "الحضور اليومي" else "Daily Presence"),
                SectorModuleLabel(if (isAr) "الأمن والمطابقة" else if (isFr) "Sécurité & Conformité" else "Security & RBAC", if (isAr) "الصلاحيات والحسابات" else "Access Control"),
                SectorModuleLabel(if (isAr) "إعدادات الشركة" else if (isFr) "Paramètres Entreprise" else "Company Profile", if (isAr) "التخصص والعملة" else "Sector & Cloud"),
                SectorModuleLabel(if (isAr) "التواصل الداخلي" else if (isFr) "Communication" else "Team Chat", if (isAr) "الرسائل الفورية" else "BTP Chat")
            )
            IndustrySector.WATER, IndustrySector.HYDRAULICS -> listOf(
                SectorModuleLabel(if (isAr) "شبكات المياه والتطهير" else if (isFr) "Réseaux d'Eau & Assainiss." else "Water Pipelines", if (isAr) "المشاريع المائية" else "Pipeline Projects"),
                SectorModuleLabel(if (isAr) "محطات الضخ والخزانات" else if (isFr) "Stations de Pompage" else "Pumping & Reservoirs", if (isAr) "متابعة المحطات" else "Sites & Stations"),
                SectorModuleLabel(if (isAr) "صيانة القنوات" else if (isFr) "Entretien Conduites" else "Conduit Schedule", if (isAr) "الجدولة الدورية" else "Maintenance Plan"),
                SectorModuleLabel(if (isAr) "فحص التسربات والري" else if (isFr) "Contrôle Réseaux" else "Leak & Flow Checks", if (isAr) "المهام الميدانية" else "Field Tasks"),
                SectorModuleLabel(if (isAr) "عتاد الضخ والحفر" else if (isFr) "Matériel Hydraulique" else "Hydraulic Equipment", if (isAr) "مضخات وحفارات" else "Pumps & Fleet"),
                SectorModuleLabel(if (isAr) "مراقبة جودة المياه" else if (isFr) "Qualité & Normes" else "Water Quality", if (isAr) "سلامة المواقع" else "Site Safety"),
                SectorModuleLabel(if (isAr) "الفواتير والاشتراكات" else if (isFr) "Facturation Hydraulique" else "Water Billing", if (isAr) "التحصيل والمستحقات" else "Invoices"),
                SectorModuleLabel(if (isAr) "تقارير الضخ والأداء" else if (isFr) "Rapports & Rendement" else "Analytics & Reports", if (isAr) "مؤشرات الأداء" else "Sector Stats"),
                SectorModuleLabel(if (isAr) "مخزون الأنابيب والصمامات" else if (isFr) "Stock Conduites & Vannes" else "Pipes & Valves", if (isAr) "قطع الغيار" else "Spare Parts"),
                SectorModuleLabel(if (isAr) "الموردون والعملاء" else if (isFr) "Fournisseurs & Clients" else "Vendors & Clients", if (isAr) "شركاء القطاع" else "Partners"),
                SectorModuleLabel(if (isAr) "الميزانية والمصاريف" else if (isFr) "Finances & Dépenses" else "Finance & Costs", if (isAr) "تسيير التكاليف" else "Expenses"),
                SectorModuleLabel(if (isAr) "فرق المياه والميدان" else if (isFr) "Équipes Techniques" else "Field Workforce", if (isAr) "العمال والمهندسون" else "Staff Roster"),
                SectorModuleLabel(if (isAr) "الحضور والتدخلات" else if (isFr) "Présence & Astreintes" else "Shift Attendance", if (isAr) "متابعة الدوام" else "Presence"),
                SectorModuleLabel(if (isAr) "الأمن والصلاحيات" else if (isFr) "Sécurité & Accès" else "Security & Access", if (isAr) "حماية البيانات" else "RBAC"),
                SectorModuleLabel(if (isAr) "إعدادات المؤسسة" else if (isFr) "Paramètres Société" else "Company Settings", if (isAr) "سحابة الشركات" else "Workspace"),
                SectorModuleLabel(if (isAr) "مركز التواصل" else if (isFr) "Messagerie Équipe" else "BTP Chat", if (isAr) "غرف الورشات" else "Live Channels")
            )
            IndustrySector.TELECOM -> listOf(
                SectorModuleLabel(if (isAr) "مشاريع الألياف والأبراج" else if (isFr) "Projets Fibre & Pylônes" else "Fiber & Towers", if (isAr) "تخطيط الشبكات" else "Network Rollout"),
                SectorModuleLabel(if (isAr) "مراكز البث والمواقع" else if (isFr) "Stations & Nœuds Réseau" else "Network Nodes", if (isAr) "أبراج الاتصالات" else "Telecom Sites"),
                SectorModuleLabel(if (isAr) "جدولة التركيب واللحام" else if (isFr) "Planning Déploiement" else "Splicing Schedule", if (isAr) "مهام الربط" else "Tasks & Dates"),
                SectorModuleLabel(if (isAr) "اختبارات الإشارة" else if (isFr) "Tests & Recette Optique" else "Signal Audits", if (isAr) "فحص الجودة" else "QA Checks"),
                SectorModuleLabel(if (isAr) "عتاد الاتصالات والأبراج" else if (isFr) "Équipements Télécoms" else "Telecom Fleet", if (isAr) "رافعات وأجهزة" else "Rigs & Tools"),
                SectorModuleLabel(if (isAr) "صيانة الأعطال الفورية" else if (isFr) "Maintenance & Incidents" else "Fault Maintenance", if (isAr) "التبليغ السريع" else "Site Alerts"),
                SectorModuleLabel(if (isAr) "فواتير العقود والربط" else if (isFr) "Facturation Contrats" else "Contract Invoices", if (isAr) "التحصيل المالي" else "Billing"),
                SectorModuleLabel(if (isAr) "تقارير التغطية والأداء" else if (isFr) "Rapports & KPI Réseau" else "Network Reports", if (isAr) "إحصائيات الأداء" else "Charts"),
                SectorModuleLabel(if (isAr) "مخزون الألياف والكوابل" else if (isFr) "Stock Fibre & Câbles" else "Fiber Inventory", if (isAr) "بكرات وموصلات" else "Materials"),
                SectorModuleLabel(if (isAr) "المتعاملون والموردون" else if (isFr) "Opérateurs & Partenaires" else "Carriers & Partners", if (isAr) "شركاء الأعمال" else "Clients"),
                SectorModuleLabel(if (isAr) "الميزانية والمصاريف" else if (isFr) "Budget & Dépenses" else "Budget & Costs", if (isAr) "مصاريف النشر" else "Expenses"),
                SectorModuleLabel(if (isAr) "مهندسو الشبكات" else if (isFr) "Ingénieurs & Techniciens" else "Network Engineers", if (isAr) "فرق الميدان" else "Technicians"),
                SectorModuleLabel(if (isAr) "حضور الفرق التقنية" else if (isFr) "Pointage Équipes" else "Crew Attendance", if (isAr) "سجل اليومية" else "Daily Shifts"),
                SectorModuleLabel(if (isAr) "أمن الشبكة والصلاحيات" else if (isFr) "Sécurité & Contrôle" else "Security & RBAC", if (isAr) "إدارة الأدوار" else "Permissions"),
                SectorModuleLabel(if (isAr) "ملف الشركة السحابي" else if (isFr) "Profil Entreprise" else "Company Profile", if (isAr) "التبديل والربط" else "Multi-Company"),
                SectorModuleLabel(if (isAr) "غرف الدعم والاتصال" else if (isFr) "Communication Équipes" else "Team Chat", if (isAr) "مراسلة فورية" else "BTP Chat")
            )
            else -> listOf(
                SectorModuleLabel(if (isAr) "المشاريع والإنجاز" else if (isFr) "Projets & Réalisation" else "Projects & Delivery", if (isAr) "تتبع الأشغال" else "Progress"),
                SectorModuleLabel(if (isAr) "الورشات والمواقع" else if (isFr) "Chantiers & Sites" else "Sites & Yards", if (isAr) "متابعة الميدان" else "Active Sites"),
                SectorModuleLabel(if (isAr) "الجدول الزمني والمهام" else if (isFr) "Planning & Tâches" else "Schedule & Tasks", if (isAr) "الآجال والفرق" else "Timelines"),
                SectorModuleLabel(if (isAr) "المراقبة والتنفيذ" else if (isFr) "Suivi Opérationnel" else "Task Tracking", if (isAr) "مؤشرات الإنجاز" else "Checklists"),
                SectorModuleLabel(if (isAr) "إدارة العتاد والآليات" else if (isFr) "Gestion du Matériel" else "Equipment & Fleet", if (isAr) "الحظيرة والصيانة" else "Fleet Control"),
                SectorModuleLabel(if (isAr) "السلامة والجودة" else if (isFr) "Sécurité & Qualité" else "Safety & QA", if (isAr) "فحص الورشات" else "Inspections"),
                SectorModuleLabel(if (isAr) "الفواتير والمستخلصات" else if (isFr) "Factures & Décomptes" else "Invoices & Billing", if (isAr) "فواتير العملاء" else "Payments"),
                SectorModuleLabel(if (isAr) "التقارير والإحصائيات" else if (isFr) "Analyse & Rapports" else "Analytics & Reports", if (isAr) "الرسوم البيانية" else "KPI Dashboards"),
                SectorModuleLabel(if (isAr) "المخزون والمواد" else if (isFr) "Gestion des Stocks" else "Stock & Materials", if (isAr) "المستودعات" else "Warehouses"),
                SectorModuleLabel(if (isAr) "العملاء والموردون" else if (isFr) "Clients & Fournisseurs" else "Partners & Vendors", if (isAr) "العقود والتوريد" else "Contracts"),
                SectorModuleLabel(if (isAr) "المالية والمصاريف" else if (isFr) "Finance & Comptabilité" else "Finance & Expenses", if (isAr) "الخزينة والتكاليف" else "Cash & Costs"),
                SectorModuleLabel(if (isAr) "الموارد البشرية" else if (isFr) "Ressources Humaines" else "Workforce & HR", if (isAr) "العمال والأجور" else "Staff & Payroll"),
                SectorModuleLabel(if (isAr) "الحضور اليومي" else if (isFr) "Pointage Quotidien" else "Daily Attendance", if (isAr) "تتبع الحضور" else "Presence"),
                SectorModuleLabel(if (isAr) "الأمن والصلاحيات" else if (isFr) "Sécurité & Accès" else "Security & RBAC", if (isAr) "الحسابات السحابية" else "Access Control"),
                SectorModuleLabel(if (isAr) "الشركة والتخصص" else if (isFr) "Entreprise & Secteur" else "Company & Sector", if (isAr) "التبديل والإعدادات" else "Settings"),
                SectorModuleLabel(if (isAr) "التواصل والرسائل" else if (isFr) "Communication" else "Team Chat", if (isAr) "دردشة الورشات" else "BTP Chat")
            )
        }
    }

    private fun parseColorOrNull(hex: String): Color? {
        return try {
            val clean = hex.trim().removePrefix("#")
            val parsed = clean.toLong(16)
            when (clean.length) {
                6 -> Color((0xFF000000L or parsed).toInt())
                8 -> Color(parsed.toInt())
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }
}

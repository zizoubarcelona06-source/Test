package com.example.core.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.setValue
import com.example.core.localization.AppStrings
import com.example.core.localization.CloudStrings
import com.example.core.sector.SectorProfile
import com.example.core.security.RolePermissions
import com.example.ui.screens.dashboard.BtpDestinationTab

enum class DetailEntityType {
    PROJECT,
    SITE,
    TASK,
    EMPLOYEE,
    EQUIPMENT,
    MATERIAL,
    EXPENSE,
    INVOICE,
    CLIENT,
    SUPPLIER
}

data class NavRoute(
    val tab: BtpDestinationTab = BtpDestinationTab.DASHBOARD,
    val subTab: Int = 0,
    val partnerTypeTab: Int = 0,
    val detailType: DetailEntityType? = null,
    val detailId: Long? = null,
    val detailLabel: String = ""
) {
    val isRootHome: Boolean
        get() = tab == BtpDestinationTab.DASHBOARD && detailType == null

    val isDetail: Boolean
        get() = detailType != null && detailId != null
}

data class BreadcrumbSegment(
    val label: String,
    val targetRoute: NavRoute,
    val isCurrent: Boolean
)

sealed interface BtpNavOutcome {
    data object Navigated : BtpNavOutcome
    data object AlreadyCurrent : BtpNavOutcome
    data class AccessDenied(val blockedRoute: NavRoute) : BtpNavOutcome
}

sealed interface BtpBackOutcome {
    data class NavigatedBack(val destination: NavRoute) : BtpBackOutcome
    data object ConfirmAppExit : BtpBackOutcome
}

class BtpNavigationController(
    initialStack: List<NavRoute> = listOf(NavRoute())
) {
    private val _backStack = mutableStateOf(
        if (initialStack.isEmpty()) listOf(NavRoute()) else initialStack
    )

    val backStack: List<NavRoute>
        get() = _backStack.value

    val currentRoute: NavRoute
        get() = _backStack.value.lastOrNull() ?: NavRoute()

    val previousRoute: NavRoute?
        get() = _backStack.value.dropLast(1).lastOrNull()

    val canNavigateBack: Boolean
        get() = _backStack.value.size > 1 || !currentRoute.isRootHome

    fun canAccess(route: NavRoute, permissions: RolePermissions): Boolean {
        if (route.isRootHome) return true
        return when (route.tab) {
            BtpDestinationTab.DASHBOARD -> true
            BtpDestinationTab.FINANCE -> permissions.canViewFinance
            BtpDestinationTab.PROJECTS,
            BtpDestinationTab.RESOURCES,
            BtpDestinationTab.REPORTS -> when (route.detailType) {
                DetailEntityType.EXPENSE,
                DetailEntityType.INVOICE,
                DetailEntityType.CLIENT,
                DetailEntityType.SUPPLIER -> permissions.canViewFinance
                else -> true
            }
        }
    }

    fun navigateTo(target: NavRoute, permissions: RolePermissions): BtpNavOutcome {
        if (!canAccess(target, permissions)) {
            return BtpNavOutcome.AccessDenied(target)
        }
        val current = currentRoute
        if (current == target) {
            return BtpNavOutcome.AlreadyCurrent
        }
        if (target.isRootHome) {
            _backStack.value = listOf(NavRoute())
            return BtpNavOutcome.Navigated
        }
        val nextStack = (_backStack.value + target).let { stack ->
            if (stack.size > MAX_HISTORY_SIZE) {
                listOf(NavRoute()) + stack.takeLast(MAX_HISTORY_SIZE - 1)
            } else {
                stack
            }
        }
        _backStack.value = nextStack
        return BtpNavOutcome.Navigated
    }

    fun navigateToTab(tab: BtpDestinationTab, subTab: Int = 0, permissions: RolePermissions): BtpNavOutcome {
        return navigateTo(
            target = NavRoute(tab = tab, subTab = subTab),
            permissions = permissions
        )
    }

    fun openDetail(
        tab: BtpDestinationTab,
        subTab: Int,
        detailType: DetailEntityType,
        detailId: Long,
        detailLabel: String,
        permissions: RolePermissions,
        partnerTypeTab: Int = 0
    ): BtpNavOutcome {
        return navigateTo(
            target = NavRoute(
                tab = tab,
                subTab = subTab,
                partnerTypeTab = partnerTypeTab,
                detailType = detailType,
                detailId = detailId,
                detailLabel = detailLabel
            ),
            permissions = permissions
        )
    }

    fun navigateViaBreadcrumb(target: NavRoute, permissions: RolePermissions): BtpNavOutcome {
        if (!canAccess(target, permissions)) {
            return BtpNavOutcome.AccessDenied(target)
        }
        if (target == currentRoute) {
            return BtpNavOutcome.AlreadyCurrent
        }
        if (target.isRootHome) {
            _backStack.value = listOf(NavRoute())
            return BtpNavOutcome.Navigated
        }
        val existingIdx = _backStack.value.indexOfLast { it == target }
        _backStack.value = if (existingIdx >= 0) {
            _backStack.value.take(existingIdx + 1)
        } else {
            val baseStack = _backStack.value.takeWhile { !it.isDetail || it.tab != target.tab }
            if (baseStack.isEmpty()) listOf(NavRoute(), target) else baseStack + target
        }
        return BtpNavOutcome.Navigated
    }

    fun popBack(permissions: RolePermissions): BtpBackOutcome {
        val stack = _backStack.value
        if (stack.size <= 1) {
            if (!currentRoute.isRootHome) {
                val home = NavRoute()
                _backStack.value = listOf(home)
                return BtpBackOutcome.NavigatedBack(home)
            }
            return BtpBackOutcome.ConfirmAppExit
        }
        // Walk backwards skipping any routes the user no longer has permission to access
        val remaining = stack.dropLast(1).toMutableList()
        while (remaining.size > 1 && !canAccess(remaining.last(), permissions)) {
            remaining.removeAt(remaining.lastIndex)
        }
        if (remaining.isEmpty() || !canAccess(remaining.last(), permissions)) {
            val home = NavRoute()
            _backStack.value = listOf(home)
            return BtpBackOutcome.NavigatedBack(home)
        }
        _backStack.value = remaining
        return BtpBackOutcome.NavigatedBack(remaining.last())
    }

    fun previousAccessibleLabel(
        permissions: RolePermissions,
        strings: AppStrings,
        cs: CloudStrings,
        sectorProfile: SectorProfile
    ): String? {
        val candidates = _backStack.value.dropLast(1)
        val prev = candidates.lastOrNull { canAccess(it, permissions) } ?: return null
        return routeShortLabel(prev, strings, cs, sectorProfile)
    }

    fun sanitizeForPermissions(permissions: RolePermissions): Boolean {
        val filtered = _backStack.value.filterIndexed { index, route ->
            index == 0 || canAccess(route, permissions)
        }
        val sanitized = if (filtered.isEmpty()) listOf(NavRoute()) else filtered
        val changed = sanitized != _backStack.value
        if (changed) {
            _backStack.value = sanitized
        }
        return changed
    }

    fun resetToHome() {
        _backStack.value = listOf(NavRoute())
    }

    companion object {
        private const val MAX_HISTORY_SIZE = 48

        val Saver: Saver<BtpNavigationController, List<String>> = Saver(
            save = { controller ->
                controller.backStack.map { route ->
                    listOf(
                        route.tab.name,
                        route.subTab.toString(),
                        route.partnerTypeTab.toString(),
                        route.detailType?.name.orEmpty(),
                        route.detailId?.toString().orEmpty(),
                        route.detailLabel.replace("|", " ")
                    ).joinToString("|")
                }
            },
            restore = { saved ->
                val routes = saved.mapNotNull { encoded ->
                    val parts = encoded.split("|", limit = 6)
                    if (parts.size < 6) return@mapNotNull null
                    val tab = runCatching { BtpDestinationTab.valueOf(parts[0]) }.getOrNull()
                        ?: BtpDestinationTab.DASHBOARD
                    val subTab = parts[1].toIntOrNull() ?: 0
                    val partnerTab = parts[2].toIntOrNull() ?: 0
                    val detailType = parts[3].takeIf { it.isNotBlank() }?.let {
                        runCatching { DetailEntityType.valueOf(it) }.getOrNull()
                    }
                    val detailId = parts[4].toLongOrNull()
                    val detailLabel = parts[5]
                    NavRoute(
                        tab = tab,
                        subTab = subTab,
                        partnerTypeTab = partnerTab,
                        detailType = detailType,
                        detailId = detailId,
                        detailLabel = detailLabel
                    )
                }
                BtpNavigationController(if (routes.isEmpty()) listOf(NavRoute()) else routes)
            }
        )
    }
}

fun routeShortLabel(
    route: NavRoute,
    strings: AppStrings,
    cs: CloudStrings,
    sectorProfile: SectorProfile
): String {
    if (route.detailType != null && route.detailLabel.isNotBlank()) {
        return route.detailLabel
    }
    return when (route.tab) {
        BtpDestinationTab.DASHBOARD -> cs.homeNavLabel
        BtpDestinationTab.PROJECTS -> when (route.subTab) {
            1 -> sectorProfile.moduleTitles.getOrNull(1)?.title ?: strings.tabSites
            2 -> sectorProfile.moduleTitles.getOrNull(2)?.title ?: strings.tabSchedules
            3 -> "المتابعة اليومية"
            4 -> "الجدول Gantt"
            5 -> "الصفقات والعروض"
            else -> sectorProfile.moduleTitles.getOrNull(0)?.title ?: strings.tabProjects
        }
        BtpDestinationTab.RESOURCES -> when (route.subTab) {
            1 -> sectorProfile.moduleTitles.getOrNull(4)?.title ?: strings.tabEquipment
            2 -> sectorProfile.moduleTitles.getOrNull(8)?.title ?: strings.tabMaterials
            3 -> "الأجور والمستحقات"
            4 -> "الورشات والمخازن"
            5 -> "النقل والمركبات"
            else -> sectorProfile.moduleTitles.getOrNull(11)?.title ?: strings.tabEmployees
        }
        BtpDestinationTab.FINANCE -> when (route.subTab) {
            1 -> sectorProfile.moduleTitles.getOrNull(6)?.title ?: strings.tabInvoices
            2 -> if (route.partnerTypeTab == 0) strings.clientsLabel else strings.suppliersLabel
            3 -> "السجل المالي الذكي"
            4 -> "العملات والصرف"
            else -> sectorProfile.moduleTitles.getOrNull(10)?.title ?: strings.tabExpenses
        }
        BtpDestinationTab.REPORTS -> when (route.subTab) {
            1 -> sectorProfile.moduleTitles.getOrNull(13)?.title ?: strings.tabSecurity
            else -> sectorProfile.moduleTitles.getOrNull(7)?.title ?: strings.tabReports
        }
    }
}

fun buildBreadcrumbs(
    route: NavRoute,
    strings: AppStrings,
    cs: CloudStrings,
    sectorProfile: SectorProfile
): List<BreadcrumbSegment> {
    if (route.isRootHome) {
        return listOf(
            BreadcrumbSegment(
                label = cs.homeNavLabel,
                targetRoute = NavRoute(),
                isCurrent = true
            )
        )
    }

    val segments = mutableListOf(
        BreadcrumbSegment(
            label = cs.homeNavLabel,
            targetRoute = NavRoute(),
            isCurrent = false
        )
    )

    val moduleLabel = when (route.tab) {
        BtpDestinationTab.DASHBOARD -> cs.homeNavLabel
        BtpDestinationTab.PROJECTS -> strings.navProjects
        BtpDestinationTab.RESOURCES -> strings.navResources
        BtpDestinationTab.FINANCE -> strings.navFinance
        BtpDestinationTab.REPORTS -> strings.navReports
    }
    val subTabLabel = routeShortLabel(
        route = route.copy(detailType = null, detailId = null, detailLabel = ""),
        strings = strings,
        cs = cs,
        sectorProfile = sectorProfile
    )

    val hasDetail = route.isDetail && route.detailLabel.isNotBlank()
    segments += BreadcrumbSegment(
        label = moduleLabel,
        targetRoute = NavRoute(tab = route.tab, subTab = 0),
        isCurrent = false
    )
    segments += BreadcrumbSegment(
        label = subTabLabel,
        targetRoute = NavRoute(tab = route.tab, subTab = route.subTab, partnerTypeTab = route.partnerTypeTab),
        isCurrent = !hasDetail
    )

    if (hasDetail) {
        segments += BreadcrumbSegment(
            label = route.detailLabel,
            targetRoute = route,
            isCurrent = true
        )
    }
    return segments
}

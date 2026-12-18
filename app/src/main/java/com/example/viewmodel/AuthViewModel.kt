package com.example.viewmodel

import android.content.Context
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.localization.AppLanguage
import com.example.core.sector.IndustrySector
import com.example.core.security.AppPreferences
import com.example.core.security.GoogleAuthManager
import com.example.core.security.GoogleSignInOutcome
import com.example.core.security.SessionManager
import com.example.data.local.entity.CompanyWorkspaceEntity
import com.example.data.local.entity.CustomSectorEntity
import com.example.data.local.entity.DEFAULT_COMPANY_ID
import com.example.data.local.entity.UserAccountEntity
import com.example.data.remote.CloudSyncRepository
import com.example.data.remote.CloudWorkspaceState
import com.example.data.remote.FsCompanyMember
import com.example.data.repository.AuthResult
import com.example.data.repository.BtpRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isInitializing: Boolean = true,
    val currentUser: UserAccountEntity? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val statusMessage: String? = null
)

class AuthViewModel(
    private val repository: BtpRepository,
    private val sessionManager: SessionManager,
    private val googleAuthManager: GoogleAuthManager,
    private val cloudSyncRepository: CloudSyncRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val preferences: StateFlow<AppPreferences> = sessionManager.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferences())

    val allUsers: StateFlow<List<UserAccountEntity>> = repository.users
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workspaceState: StateFlow<CloudWorkspaceState> = cloudSyncRepository.workspaceState
    val companyMembers: StateFlow<List<FsCompanyMember>> = cloudSyncRepository.companyMembers

    val companyWorkspaces: StateFlow<List<CompanyWorkspaceEntity>> = repository.companyWorkspaces
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customSectors: StateFlow<List<CustomSectorEntity>> = repository.customSectors
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _workspaceBannerDismissed = MutableStateFlow(false)
    val workspaceBannerDismissed: StateFlow<Boolean> = _workspaceBannerDismissed.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                repository.initializeOfflineData()
                val prefs = sessionManager.preferencesFlow.first()
                if (prefs.activeCompanyId.isNotBlank()) {
                    repository.setActiveCompanyId(prefs.activeCompanyId)
                } else {
                    repository.setActiveCompanyId(DEFAULT_COMPANY_ID)
                }

                val firebaseUser = googleAuthManager.currentFirebaseUser
                if (firebaseUser != null) {
                    val synced = cloudSyncRepository.syncGoogleUserOnSignIn(firebaseUser)
                    val syncedUser = synced.getOrNull()
                    if (syncedUser != null) {
                        registerDevice(syncedUser.id)
                        _uiState.update {
                            it.copy(
                                isInitializing = false,
                                currentUser = syncedUser
                            )
                        }
                        return@launch
                    }
                }

                val restoredUser = prefs.loggedInUserId?.let { id ->
                    repository.getUserById(id)?.takeIf { it.isActive }
                }
                if (restoredUser != null) {
                    registerDevice(restoredUser.id)
                }
                _uiState.update {
                    it.copy(
                        isInitializing = false,
                        currentUser = restoredUser
                    )
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isInitializing = false) }
            }
        }
    }

    private suspend fun registerDevice(userId: Long) {
        val brand = (Build.MANUFACTURER ?: "Android").replaceFirstChar { it.uppercase() }
        val model = Build.MODEL ?: "Device"
        val deviceName = if (model.startsWith(brand, ignoreCase = true)) model else "$brand $model"
        val release = Build.VERSION.RELEASE ?: "14"
        repository.registerCurrentDeviceSession(
            userId = userId,
            deviceName = deviceName,
            deviceModel = "Android $release"
        )
    }

    fun attemptAutoSignIn(activityContext: Context) {
        if (googleAuthManager.currentFirebaseUser != null || _uiState.value.currentUser != null) return
        viewModelScope.launch {
            when (val outcome = googleAuthManager.attemptAutoSignIn(activityContext)) {
                is GoogleSignInOutcome.Success -> {
                    cloudSyncRepository.syncGoogleUserOnSignIn(outcome.user).onSuccess { localUser ->
                        registerDevice(localUser.id)
                        _workspaceBannerDismissed.value = false
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                currentUser = localUser,
                                errorMessage = null
                            )
                        }
                    }
                }
                else -> Unit
            }
        }
    }

    fun signInWithGoogle(activityContext: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, statusMessage = null) }
            when (val outcome = googleAuthManager.signInWithGoogle(activityContext)) {
                is GoogleSignInOutcome.Success -> {
                    val syncRes = cloudSyncRepository.syncGoogleUserOnSignIn(outcome.user)
                    syncRes.onSuccess { localUser ->
                        registerDevice(localUser.id)
                        _workspaceBannerDismissed.value = false
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                currentUser = localUser,
                                errorMessage = null,
                                statusMessage = null
                            )
                        }
                    }.onFailure { err ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = err.message ?: "ERR_GOOGLE_SIGN_IN"
                            )
                        }
                    }
                }
                GoogleSignInOutcome.Cancelled -> {
                    _uiState.update { it.copy(isLoading = false) }
                }
                GoogleSignInOutcome.NoSavedCredential,
                is GoogleSignInOutcome.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "ERR_GOOGLE_SIGN_IN"
                        )
                    }
                }
            }
        }
    }

    fun createCompanyWorkspace(
        companyName: String,
        currencySymbol: String,
        defaultInviteRole: String = "مهندس موقع",
        sectorCode: String = IndustrySector.BTP.code,
        customSectorTitle: String = "",
        customSectorTagline: String = ""
    ) {
        val current = _uiState.value.currentUser ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            var resolvedCode = sectorCode
            if (customSectorTitle.isNotBlank() && !sectorCode.startsWith("CUSTOM_")) {
                val created = repository.addCustomSector(
                    displayName = customSectorTitle,
                    tagline = customSectorTagline,
                    baseTemplateCode = sectorCode
                )
                resolvedCode = created.code
            }
            val result = cloudSyncRepository.createCompanyWorkspace(
                companyName = companyName,
                currencySymbol = currencySymbol,
                defaultInviteRole = defaultInviteRole,
                sectorCode = resolvedCode,
                customSectorTitle = customSectorTitle,
                customSectorTagline = customSectorTagline,
                sourceCompanyId = repository.activeCompanyId.value,
                currentUser = current
            )
            result.onSuccess {
                val refreshed = repository.getUserById(current.id) ?: current.copy(role = "مدير عام")
                _workspaceBannerDismissed.value = false
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        currentUser = refreshed,
                        statusMessage = "MSG_COMPANY_CREATED",
                        errorMessage = null
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "ERR_GENERIC_AUTH"
                    )
                }
            }
        }
    }

    fun registerLocalCompanyWithSector(
        companyName: String,
        sectorCode: String,
        currencySymbol: String,
        customSectorTitle: String = "",
        customSectorTagline: String = "",
        defaultInviteRole: String = "مهندس موقع",
        syncToCloudIfSignedIn: Boolean = true
    ) {
        viewModelScope.launch {
            if (syncToCloudIfSignedIn && googleAuthManager.currentFirebaseUser != null && _uiState.value.currentUser != null) {
                createCompanyWorkspace(
                    companyName = companyName,
                    currencySymbol = currencySymbol,
                    defaultInviteRole = defaultInviteRole,
                    sectorCode = sectorCode,
                    customSectorTitle = customSectorTitle,
                    customSectorTagline = customSectorTagline
                )
            } else {
                val ws = repository.createLocalCompanyWithSector(
                    name = companyName,
                    sectorCode = sectorCode,
                    currencySymbol = currencySymbol,
                    customSectorTitle = customSectorTitle,
                    customSectorTagline = customSectorTagline
                )
                sessionManager.setActiveCompanyAndSector(
                    companyId = ws.id,
                    companyName = ws.name,
                    currencySymbol = ws.currencySymbol,
                    sectorCode = ws.sectorCode,
                    inviteCode = ws.inviteCode
                )
                _uiState.update { it.copy(statusMessage = "MSG_COMPANY_SAVED", errorMessage = null) }
            }
        }
    }

    fun registerCompanyWithAdmin(
        companyName: String,
        sectorCode: String,
        currencySymbol: String,
        adminFullName: String,
        adminPhone: String,
        adminPassword: String,
        recoveryHint: String = "",
        customSectorTitle: String = "",
        customSectorTagline: String = "",
        rememberMe: Boolean = true
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, statusMessage = null) }
            val result = repository.createCompanyWithAdmin(
                companyName = companyName,
                sectorCode = sectorCode,
                currencySymbol = currencySymbol,
                adminFullName = adminFullName,
                adminPhone = adminPhone,
                adminPassword = adminPassword,
                recoveryHint = recoveryHint,
                customSectorTitle = customSectorTitle,
                customSectorTagline = customSectorTagline,
                seedSampleData = true
            )
            result.onSuccess { (ws, adminUser) ->
                sessionManager.setActiveCompanyAndSector(
                    companyId = ws.id,
                    companyName = ws.name,
                    currencySymbol = ws.currencySymbol,
                    sectorCode = ws.sectorCode,
                    inviteCode = ws.inviteCode
                )
                sessionManager.saveLoginSession(adminUser.id, rememberMe)
                registerDevice(adminUser.id)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        currentUser = adminUser,
                        errorMessage = null,
                        statusMessage = "MSG_COMPANY_CREATED"
                    )
                }
            }.onFailure { err ->
                val key = when (err.message) {
                    "ERR_USER_EXISTS" -> "ERR_USER_EXISTS"
                    "ERR_CREATE_USER_FIELDS" -> "ERR_CREATE_USER_FIELDS"
                    else -> "ERR_GENERIC_AUTH"
                }
                _uiState.update { it.copy(isLoading = false, errorMessage = key) }
            }
        }
    }

    fun updateWorkspaceEnabledModules(companyId: String, enabledModulesCsv: String) {
        viewModelScope.launch {
            repository.updateWorkspaceModules(companyId, enabledModulesCsv)
            _uiState.update { it.copy(statusMessage = "MSG_COMPANY_SAVED") }
        }
    }

    fun switchActiveCompany(workspace: CompanyWorkspaceEntity) {
        viewModelScope.launch {
            repository.setActiveCompanyId(workspace.id)
            sessionManager.setActiveCompanyAndSector(
                companyId = workspace.id,
                companyName = workspace.name,
                currencySymbol = workspace.currencySymbol,
                sectorCode = workspace.sectorCode,
                inviteCode = workspace.inviteCode
            )
            val fbUser = googleAuthManager.currentFirebaseUser
            if (workspace.isCloudLinked && fbUser != null) {
                val role = _uiState.value.currentUser?.role ?: "مهندس موقع"
                cloudSyncRepository.startCompanyListeners(workspace.id, role, fbUser.uid)
            }
            _uiState.update { it.copy(statusMessage = "MSG_COMPANY_SAVED", errorMessage = null) }
        }
    }

    fun createCustomSector(displayName: String, tagline: String, baseTemplateCode: String = "BTP") {
        viewModelScope.launch {
            val sector = repository.addCustomSector(displayName, tagline, baseTemplateCode)
            sessionManager.setActiveSector(sector.code)
        }
    }

    fun joinCompanyByInviteCode(inviteCode: String) {
        val current = _uiState.value.currentUser ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = cloudSyncRepository.joinCompanyByInviteCode(inviteCode, current)
            result.onSuccess {
                val refreshed = repository.getUserById(current.id) ?: current
                _workspaceBannerDismissed.value = false
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        currentUser = refreshed,
                        statusMessage = "MSG_COMPANY_JOINED",
                        errorMessage = null
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "ERR_INVALID_INVITE_CODE"
                    )
                }
            }
        }
    }

    fun dismissWorkspaceSetupForNow() {
        _workspaceBannerDismissed.value = true
    }

    fun reopenWorkspaceSetup() {
        _workspaceBannerDismissed.value = false
    }

    fun updateCloudMemberRole(memberUid: String, newRole: String) {
        viewModelScope.launch {
            cloudSyncRepository.updateMemberRole(memberUid, newRole).onSuccess {
                _uiState.update { it.copy(statusMessage = "MSG_USER_STATUS_UPDATED") }
            }
        }
    }

    fun updateInviteDefaultRole(newRole: String) {
        viewModelScope.launch {
            cloudSyncRepository.updateInviteDefaultRole(newRole)
        }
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

    fun login(phoneOrUsername: String, password: String, rememberMe: Boolean) {
        val cleanedId = normalizeDigits(phoneOrUsername).trim().replace(" ", "").replace("-", "")
        val normalizedPass = normalizeDigits(password)
        if (cleanedId.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "ERR_EMPTY_PHONE") }
            return
        }
        val isUsernameOrNameFallback = cleanedId.equals("admin", ignoreCase = true) ||
            cleanedId.equals("engineer", ignoreCase = true) ||
            cleanedId.any { it.isLetter() }
        if (!isUsernameOrNameFallback) {
            val digitsOnly = cleanedId.removePrefix("+")
            if (digitsOnly.length < 8 || !digitsOnly.all { it.isDigit() }) {
                _uiState.update { it.copy(errorMessage = "ERR_INVALID_PHONE") }
                return
            }
        }
        if (normalizedPass.isBlank()) {
            _uiState.update { it.copy(errorMessage = "ERR_EMPTY_PASSWORD") }
            return
        }
        if (normalizedPass.length < 4) {
            _uiState.update { it.copy(errorMessage = "ERR_SHORT_PASSWORD") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                when (val result = repository.authenticate(phoneOrUsername, normalizedPass)) {
                    is AuthResult.Success -> {
                        val user = result.user
                        val ws = repository.getCompanyWorkspace(user.companyId)
                        if (ws != null) {
                            sessionManager.setActiveCompanyAndSector(
                                companyId = ws.id,
                                companyName = ws.name,
                                currencySymbol = ws.currencySymbol,
                                sectorCode = ws.sectorCode,
                                inviteCode = ws.inviteCode
                            )
                        }
                        sessionManager.saveLoginSession(user.id, rememberMe)
                        registerDevice(user.id)
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                currentUser = user,
                                errorMessage = null,
                                statusMessage = null
                            )
                        }
                    }
                    is AuthResult.Error -> {
                        val key = if (result.message.contains("معطل")) "ERR_ACCOUNT_DISABLED" else "ERR_INVALID_CREDENTIALS"
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = key
                            )
                        }
                    }
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "ERR_GENERIC_AUTH"
                    )
                }
            }
        }
    }

    fun recoverPassword(
        phoneOrUsername: String,
        verificationKey: String,
        newPassword: String,
        onComplete: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.recoverPassword(phoneOrUsername, verificationKey, newPassword)
            res.onSuccess {
                _uiState.update { it.copy(statusMessage = "MSG_PASSWORD_UPDATED", errorMessage = null) }
                onComplete(true, "تم تحديث كلمة المرور بنجاح، يمكنك الدخول الآن")
            }.onFailure { err ->
                val msg = when (err.message) {
                    "ERR_RECOVERY_NOT_FOUND" -> "لم يتم العثور على حساب بهذا الرقم أو اسم المستخدم"
                    "ERR_RECOVERY_MISMATCH" -> "بيانات التحقق (الاسم الكامل أو تلميح الاسترجاع) غير مطابقة"
                    else -> "تأكد من إدخال جميع الحقول وكلمة مرور من 4 أحرف على الأقل"
                }
                onComplete(false, msg)
            }
        }
    }

    fun registerAccount(
        fullName: String,
        phone: String,
        role: String,
        password: String,
        rememberMe: Boolean = true
    ) {
        val cleanName = fullName.trim()
        val cleanPhone = normalizeDigits(phone).trim().replace(" ", "").replace("-", "")
        val digitsOnly = cleanPhone.removePrefix("+")
        val cleanPass = normalizeDigits(password)

        if (cleanName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "يرجى إدخال الاسم الكامل") }
            return
        }
        if (digitsOnly.length < 8 || !digitsOnly.all { it.isDigit() }) {
            _uiState.update { it.copy(errorMessage = "ERR_INVALID_PHONE") }
            return
        }
        if (cleanPass.length < 4) {
            _uiState.update { it.copy(errorMessage = "ERR_SHORT_PASSWORD") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val baseUsername = "u_${digitsOnly.takeLast(8)}"
                var result = repository.createUser(cleanName, baseUsername, cleanPhone, role, cleanPass)
                if (result.isFailure && result.exceptionOrNull()?.message?.contains("مسجل") == false) {
                    result = repository.createUser(
                        cleanName,
                        "${baseUsername}_${System.currentTimeMillis() % 1000}",
                        cleanPhone,
                        role,
                        cleanPass
                    )
                }
                result.onSuccess { userId ->
                    val createdUser = repository.getUserById(userId)
                    if (createdUser != null) {
                        sessionManager.saveLoginSession(createdUser.id, rememberMe)
                        registerDevice(createdUser.id)
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                currentUser = createdUser,
                                errorMessage = null,
                                statusMessage = "MSG_USER_CREATED"
                            )
                        }
                    } else {
                        _uiState.update { it.copy(isLoading = false, errorMessage = "ERR_GENERIC_AUTH") }
                    }
                }.onFailure { err ->
                    val key = if (err.message?.contains("مسجل") == true) "ERR_USER_EXISTS" else "ERR_GENERIC_AUTH"
                    _uiState.update { it.copy(isLoading = false, errorMessage = key) }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "ERR_GENERIC_AUTH") }
            }
        }
    }

    fun loginDemo(phone: String = "0550000001", password: String = "123456", rememberMe: Boolean = true) {
        login(phone, password, rememberMe)
    }

    fun logout() {
        viewModelScope.launch {
            googleAuthManager.signOut {
                cloudSyncRepository.stopCloudSync()
            }
            sessionManager.clearSession()
            _workspaceBannerDismissed.value = false
            _uiState.update { it.copy(currentUser = null, errorMessage = null, statusMessage = null) }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, statusMessage = null) }
    }

    fun setLanguage(language: AppLanguage) {
        val current = _uiState.value.currentUser
        viewModelScope.launch {
            if (current != null) {
                val updated = repository.updateUserLanguage(current.id, language.code)
                    ?: current.copy(preferredLanguageCode = language.code)
                _uiState.update { it.copy(currentUser = updated) }
                cloudSyncRepository.syncUserPreferencesToCloud(updated)
            } else {
                sessionManager.setLanguageCode(language.code)
            }
        }
    }

    fun updateCurrentUserProfile(fullName: String, branchName: String, avatarUri: String) {
        val current = _uiState.value.currentUser ?: return
        if (fullName.isBlank()) return
        viewModelScope.launch {
            val updated = repository.updateUserProfile(current.id, fullName, branchName, avatarUri)
                ?: current.copy(
                    fullName = fullName.trim(),
                    branchName = branchName.trim(),
                    avatarUri = avatarUri
                )
            _uiState.update { it.copy(currentUser = updated, statusMessage = "MSG_PROFILE_UPDATED") }
            cloudSyncRepository.syncUserPreferencesToCloud(updated)
        }
    }

    fun verifyAndChangePassword(
        currentPassword: String,
        newPassword: String,
        onComplete: (Boolean, String?) -> Unit
    ) {
        val current = _uiState.value.currentUser ?: return
        viewModelScope.launch {
            val result = repository.verifyAndChangePassword(current.id, currentPassword, newPassword)
            result.onSuccess {
                val refreshed = repository.getUserById(current.id) ?: current
                _uiState.update { it.copy(currentUser = refreshed, statusMessage = "MSG_PASSWORD_UPDATED", errorMessage = null) }
                onComplete(true, null)
            }.onFailure { err ->
                onComplete(false, err.message)
            }
        }
    }

    fun createUser(
        fullName: String,
        username: String,
        phone: String,
        role: String,
        password: String,
        assignedProjectName: String = ""
    ) {
        val cleanPhone = phone.trim().replace(" ", "").replace("-", "")
        if (fullName.isBlank() || username.isBlank() || cleanPhone.length < 8 || password.length < 4) {
            _uiState.update { it.copy(errorMessage = "ERR_CREATE_USER_FIELDS") }
            return
        }
        viewModelScope.launch {
            val result = repository.createUser(
                fullName = fullName,
                username = username,
                phone = cleanPhone,
                role = role,
                password = password,
                companyId = repository.activeCompanyId.value,
                assignedProjectName = assignedProjectName
            )
            result.onSuccess {
                _uiState.update { it.copy(statusMessage = "MSG_USER_CREATED", errorMessage = null) }
            }.onFailure {
                _uiState.update { it.copy(errorMessage = "ERR_USER_EXISTS") }
            }
        }
    }

    fun changeCurrentPassword(newPassword: String) {
        val current = _uiState.value.currentUser ?: return
        if (newPassword.length < 4) {
            _uiState.update { it.copy(errorMessage = "ERR_SHORT_PASSWORD") }
            return
        }
        viewModelScope.launch {
            repository.changePassword(current.id, newPassword)
            _uiState.update { it.copy(statusMessage = "MSG_PASSWORD_UPDATED", errorMessage = null) }
        }
    }

    fun toggleUserActive(user: UserAccountEntity) {
        if (user.id == _uiState.value.currentUser?.id) {
            _uiState.update { it.copy(errorMessage = "ERR_DISABLE_ACTIVE_USER") }
            return
        }
        viewModelScope.launch {
            repository.toggleUserActive(user)
            _uiState.update { it.copy(statusMessage = "MSG_USER_STATUS_UPDATED") }
        }
    }

    fun setDarkThemeMode(darkOverride: Boolean?) {
        viewModelScope.launch {
            sessionManager.setThemeMode(darkOverride)
        }
    }

    fun updateCompanySettings(companyName: String, currency: String) {
        viewModelScope.launch {
            sessionManager.updateCompanySettings(companyName, currency)
            _uiState.update { it.copy(statusMessage = "MSG_COMPANY_SAVED") }
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repository.resetSampleData()
            _uiState.update { it.copy(statusMessage = "MSG_DEMO_RESTORED") }
        }
    }

    fun setAutoCheckUpdates(enabled: Boolean) {
        viewModelScope.launch {
            sessionManager.setAutoCheckUpdates(enabled)
        }
    }

    fun setUpdateFeedUrl(rawUrl: String) {
        viewModelScope.launch {
            sessionManager.setUpdateFeedUrl(rawUrl)
            _uiState.update { it.copy(statusMessage = "MSG_COMPANY_SAVED") }
        }
    }

    fun dismissUpdateVersion(versionName: String) {
        viewModelScope.launch {
            sessionManager.dismissUpdateVersion(versionName)
        }
    }
}

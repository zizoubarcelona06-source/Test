package com.example.core.security

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.btpDataStore by preferencesDataStore(name = "btp_manager_prefs")

data class AppPreferences(
    val loggedInUserId: Long? = null,
    val rememberSession: Boolean = true,
    val darkThemeOverride: Boolean? = null,
    val companyName: String = "شركة البنيان للأشغال العمومية",
    val currencySymbol: String = "د.ج",
    val languageCode: String = "ar",
    val firebaseUid: String = "",
    val activeCompanyId: String = "",
    val activeCompanyInviteCode: String = "",
    val activeSectorCode: String = "BTP",
    val autoCheckUpdates: Boolean = true,
    val updateFeedUrl: String = "",
    val dismissedUpdateVersion: String = ""
)

class SessionManager(private val context: Context) {

    private object Keys {
        val LOGGED_IN_USER_ID = longPreferencesKey("logged_in_user_id")
        val REMEMBER_SESSION = booleanPreferencesKey("remember_session")
        val DARK_THEME_MODE = stringPreferencesKey("dark_theme_mode") // "system", "light", "dark"
        val COMPANY_NAME = stringPreferencesKey("company_name")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val LANGUAGE_CODE = stringPreferencesKey("app_language_code")
        val FIREBASE_UID = stringPreferencesKey("firebase_uid")
        val ACTIVE_COMPANY_ID = stringPreferencesKey("active_company_id")
        val ACTIVE_COMPANY_INVITE_CODE = stringPreferencesKey("active_company_invite_code")
        val ACTIVE_SECTOR_CODE = stringPreferencesKey("active_sector_code")
        val AUTO_CHECK_UPDATES = booleanPreferencesKey("auto_check_updates")
        val UPDATE_FEED_URL = stringPreferencesKey("update_feed_url")
        val DISMISSED_UPDATE_VERSION = stringPreferencesKey("dismissed_update_version")
    }

    val preferencesFlow: Flow<AppPreferences> = context.btpDataStore.data.map { prefs ->
        val darkMode = when (prefs[Keys.DARK_THEME_MODE]) {
            "light" -> false
            "dark" -> true
            else -> null
        }
        AppPreferences(
            loggedInUserId = prefs[Keys.LOGGED_IN_USER_ID],
            rememberSession = prefs[Keys.REMEMBER_SESSION] ?: true,
            darkThemeOverride = darkMode,
            companyName = prefs[Keys.COMPANY_NAME] ?: "شركة البنيان للأشغال العمومية",
            currencySymbol = prefs[Keys.CURRENCY_SYMBOL] ?: "د.ج",
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "ar",
            firebaseUid = prefs[Keys.FIREBASE_UID] ?: "",
            activeCompanyId = prefs[Keys.ACTIVE_COMPANY_ID] ?: "",
            activeCompanyInviteCode = prefs[Keys.ACTIVE_COMPANY_INVITE_CODE] ?: "",
            activeSectorCode = prefs[Keys.ACTIVE_SECTOR_CODE] ?: "BTP",
            autoCheckUpdates = prefs[Keys.AUTO_CHECK_UPDATES] ?: true,
            updateFeedUrl = prefs[Keys.UPDATE_FEED_URL] ?: "",
            dismissedUpdateVersion = prefs[Keys.DISMISSED_UPDATE_VERSION] ?: ""
        )
    }

    suspend fun saveLoginSession(userId: Long, remember: Boolean) {
        context.btpDataStore.edit { prefs ->
            prefs[Keys.REMEMBER_SESSION] = remember
            if (remember) {
                prefs[Keys.LOGGED_IN_USER_ID] = userId
            } else {
                prefs.remove(Keys.LOGGED_IN_USER_ID)
            }
        }
    }

    suspend fun setCloudSession(
        firebaseUid: String,
        companyId: String,
        inviteCode: String,
        companyName: String? = null,
        currencySymbol: String? = null,
        sectorCode: String? = null
    ) {
        context.btpDataStore.edit { prefs ->
            prefs[Keys.FIREBASE_UID] = firebaseUid
            prefs[Keys.ACTIVE_COMPANY_ID] = companyId
            prefs[Keys.ACTIVE_COMPANY_INVITE_CODE] = inviteCode
            if (!companyName.isNullOrBlank()) {
                prefs[Keys.COMPANY_NAME] = companyName.trim()
            }
            if (!currencySymbol.isNullOrBlank()) {
                prefs[Keys.CURRENCY_SYMBOL] = currencySymbol.trim()
            }
            if (!sectorCode.isNullOrBlank()) {
                prefs[Keys.ACTIVE_SECTOR_CODE] = sectorCode.trim().uppercase()
            }
        }
    }

    suspend fun setActiveCompanyAndSector(
        companyId: String,
        companyName: String,
        currencySymbol: String,
        sectorCode: String,
        inviteCode: String? = null
    ) {
        context.btpDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_COMPANY_ID] = companyId
            if (companyName.isNotBlank()) prefs[Keys.COMPANY_NAME] = companyName.trim()
            if (currencySymbol.isNotBlank()) prefs[Keys.CURRENCY_SYMBOL] = currencySymbol.trim()
            if (sectorCode.isNotBlank()) prefs[Keys.ACTIVE_SECTOR_CODE] = sectorCode.trim().uppercase()
            if (inviteCode != null) prefs[Keys.ACTIVE_COMPANY_INVITE_CODE] = inviteCode
        }
    }

    suspend fun setActiveSector(sectorCode: String) {
        context.btpDataStore.edit { prefs ->
            if (sectorCode.isNotBlank()) {
                prefs[Keys.ACTIVE_SECTOR_CODE] = sectorCode.trim().uppercase()
            }
        }
    }

    suspend fun clearSession() {
        context.btpDataStore.edit { prefs ->
            prefs.remove(Keys.LOGGED_IN_USER_ID)
            prefs.remove(Keys.FIREBASE_UID)
        }
    }

    suspend fun setThemeMode(darkOverride: Boolean?) {
        context.btpDataStore.edit { prefs ->
            prefs[Keys.DARK_THEME_MODE] = when (darkOverride) {
                true -> "dark"
                false -> "light"
                null -> "system"
            }
        }
    }

    suspend fun setLanguageCode(code: String) {
        context.btpDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_CODE] = code
        }
    }

    suspend fun updateCompanySettings(companyName: String, currencySymbol: String) {
        context.btpDataStore.edit { prefs ->
            if (companyName.isNotBlank()) {
                prefs[Keys.COMPANY_NAME] = companyName.trim()
            }
            if (currencySymbol.isNotBlank()) {
                prefs[Keys.CURRENCY_SYMBOL] = currencySymbol.trim()
            }
        }
    }

    suspend fun setAutoCheckUpdates(enabled: Boolean) {
        context.btpDataStore.edit { prefs ->
            prefs[Keys.AUTO_CHECK_UPDATES] = enabled
        }
    }

    suspend fun setUpdateFeedUrl(url: String) {
        context.btpDataStore.edit { prefs ->
            prefs[Keys.UPDATE_FEED_URL] = url.trim()
        }
    }

    suspend fun dismissUpdateVersion(versionName: String) {
        context.btpDataStore.edit { prefs ->
            prefs[Keys.DISMISSED_UPDATE_VERSION] = versionName.trim()
        }
    }
}

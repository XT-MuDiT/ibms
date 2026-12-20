package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "ibms_prefs")

class UserPreferences(private val context: Context) {
    private val languageKey = stringPreferencesKey("app_language")
    private val languageSetupDoneKey = booleanPreferencesKey("language_setup_done")
    private val activeStaffIdKey = stringPreferencesKey("active_staff_id")
    private val workspaceOwnerUidKey = stringPreferencesKey("workspace_owner_uid")
    private val trainingModeKey = booleanPreferencesKey("training_mode_enabled")
    private val darkModeKey = booleanPreferencesKey("dark_mode_enabled")
    private val improvizedStockApprovedKey = booleanPreferencesKey("improvized_stock_approved")
    private val salesDraftsJsonKey = stringPreferencesKey("sales_bill_drafts_json")
    private val purchaseDraftsJsonKey = stringPreferencesKey("purchase_bill_drafts_json")
    private val bottomNavSlotsKey = stringPreferencesKey("bottom_nav_slots")
    private val homeShortcutsKey = stringPreferencesKey("home_shortcuts")
    private val partyTagsKey = stringPreferencesKey("party_tags_json")
    private val partyCategoriesKey = stringPreferencesKey("party_categories")
    private val printerAddressKey = stringPreferencesKey("net_printer_address")
    private val printerPaperKey = stringPreferencesKey("net_printer_paper_mm")

    val languageFlow: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[languageKey])
    }

    val hasCompletedLanguageSetupFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[languageSetupDoneKey] ?: false
    }

    // Empty string by default so 3rd-person / cold sign-ins never skip straight into Boss access!
    val activeStaffIdFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[activeStaffIdKey] ?: ""
    }

    val workspaceOwnerUidFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[workspaceOwnerUidKey] ?: ""
    }

    val trainingModeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[trainingModeKey] ?: false
    }

    val darkModeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[darkModeKey] ?: false
    }

    val improvizedStockApprovedFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[improvizedStockApprovedKey] ?: false
    }

    val salesDraftsJsonFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[salesDraftsJsonKey] ?: "[]"
    }

    val purchaseDraftsJsonFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[purchaseDraftsJsonKey] ?: "[]"
    }

    val bottomNavSlotsFlow: Flow<List<String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[bottomNavSlotsKey].orEmpty()
        val parsed = raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(3)
        if (parsed.size == 3) parsed else listOf("INSIGHTS", "STAFF", "SETTINGS")
    }

    /** Keys of the tiles pinned to "Aapke shortcuts" on the home screen. */
    val homeShortcutsFlow: Flow<List<String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[homeShortcutsKey]
        if (raw == null) DEFAULT_HOME_SHORTCUTS
        else raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(8)
    }

    suspend fun setHomeShortcuts(keys: List<String>) {
        val clean = keys.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(8)
        context.dataStore.edit { prefs -> prefs[homeShortcutsKey] = clean.joinToString(",") }
    }

    /** Party id -> categories the user gave that customer/supplier, kept on this phone (JSON object). */
    val partyTagsJsonFlow: Flow<String> = context.dataStore.data.map { prefs -> prefs[partyTagsKey] ?: "{}" }

    /** Wi-Fi / LAN receipt printer, e.g. "192.168.1.50:9100". Blank = use the phone's print screen. */
    val printerAddressFlow: Flow<String> = context.dataStore.data.map { prefs -> prefs[printerAddressKey].orEmpty() }
    val printerPaperFlow: Flow<Int> = context.dataStore.data.map { prefs -> prefs[printerPaperKey]?.toIntOrNull() ?: 80 }

    suspend fun setPrinter(address: String, paperMm: Int) {
        context.dataStore.edit { prefs ->
            prefs[printerAddressKey] = address.trim()
            prefs[printerPaperKey] = paperMm.toString()
        }
    }

    suspend fun setPartyTagsJson(json: String) {
        context.dataStore.edit { prefs -> prefs[partyTagsKey] = json }
    }

    /** The user's own category names (besides the built-in Favourite). */
    val partyCategoriesFlow: Flow<List<String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[partyCategoriesKey]
        if (raw == null) DEFAULT_PARTY_CATEGORIES
        else raw.split("|").map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(20)
    }

    suspend fun setPartyCategories(names: List<String>) {
        val clean = names.map { it.trim().replace("|", " ") }.filter { it.isNotEmpty() }.distinct().take(20)
        context.dataStore.edit { prefs -> prefs[partyCategoriesKey] = clean.joinToString("|") }
    }

    suspend fun setLanguage(language: AppLanguage, markSetupComplete: Boolean = true) {
        context.dataStore.edit { prefs ->
            prefs[languageKey] = language.code
            if (markSetupComplete) {
                prefs[languageSetupDoneKey] = true
            }
        }
    }

    suspend fun setActiveStaffId(staffId: String) {
        context.dataStore.edit { prefs ->
            prefs[activeStaffIdKey] = staffId
        }
    }

    suspend fun setWorkspaceOwnerUid(ownerUid: String) {
        context.dataStore.edit { prefs ->
            prefs[workspaceOwnerUidKey] = ownerUid
        }
    }

    suspend fun setTrainingMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[trainingModeKey] = enabled
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[darkModeKey] = enabled
        }
    }

    suspend fun setImprovizedStockApproved(approved: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[improvizedStockApprovedKey] = approved
        }
    }

    suspend fun setDraftsJson(isSale: Boolean, json: String) {
        val key = if (isSale) salesDraftsJsonKey else purchaseDraftsJsonKey
        context.dataStore.edit { prefs ->
            prefs[key] = json
        }
    }

    suspend fun setBottomNavSlots(slots: List<String>) {
        val clean = slots.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(3)
        context.dataStore.edit { prefs ->
            prefs[bottomNavSlotsKey] = clean.joinToString(",")
        }
    }

    companion object {
        val DEFAULT_HOME_SHORTCUTS = listOf("SALE", "PURCHASE", "CUSTOMERS", "STOCK", "CASHBOOK", "BILLS", "INSIGHTS", "ADD_PRODUCT")
        val DEFAULT_PARTY_CATEGORIES = listOf("Hamesha udhar", "Regular", "Wholesale", "Hotel / Dhaba")
    }
}

package com.paisatrack.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.paisatrack.app.domain.model.AppThemeMode
import com.paisatrack.app.domain.model.CycleFrequency
import com.paisatrack.app.domain.model.UserPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "paisatrack_prefs")

@Singleton
class UserPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val CYCLE_START_DAY = intPreferencesKey("cycle_start_day")
        val CYCLE_FREQUENCY = stringPreferencesKey("cycle_frequency")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val BIOMETRIC_LOCK = booleanPreferencesKey("biometric_lock")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val DAILY_REMINDER = booleanPreferencesKey("daily_reminder")
        val PAY_YOURSELF_FIRST_ENABLED = booleanPreferencesKey("pay_yourself_first_enabled")
        val PAY_YOURSELF_FIRST_PERCENT = intPreferencesKey("pay_yourself_first_percent")
        val COMMITTEE_ENABLED = booleanPreferencesKey("committee_enabled")
        val ROMAN_URDU_ENABLED = booleanPreferencesKey("roman_urdu_enabled")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            currencyCode = prefs[Keys.CURRENCY_CODE] ?: "PKR",
            cycleStartDay = (prefs[Keys.CYCLE_START_DAY] ?: 1).coerceIn(1, 28),
            cycleFrequency = prefs[Keys.CYCLE_FREQUENCY]?.let {
                runCatching { CycleFrequency.valueOf(it) }.getOrNull()
            } ?: CycleFrequency.MONTHLY,
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { AppThemeMode.valueOf(it) }.getOrNull() }
                ?: AppThemeMode.LIGHT,
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
            biometricLockEnabled = prefs[Keys.BIOMETRIC_LOCK] ?: false,
            pinHash = prefs[Keys.PIN_HASH],
            dailyReminderEnabled = prefs[Keys.DAILY_REMINDER] ?: true,
            payYourselfFirstEnabled = prefs[Keys.PAY_YOURSELF_FIRST_ENABLED] ?: false,
            payYourselfFirstPercent = (prefs[Keys.PAY_YOURSELF_FIRST_PERCENT] ?: 10).coerceIn(1, 50),
            committeeEnabled = prefs[Keys.COMMITTEE_ENABLED] ?: false,
            romanUrduEnabled = prefs[Keys.ROMAN_URDU_ENABLED] ?: false
        )
    }

    suspend fun completeOnboarding(
        currencyCode: String,
        cycleStartDay: Int,
        cycleFrequency: CycleFrequency,
        payYourselfFirstEnabled: Boolean,
        payYourselfFirstPercent: Int,
        committeeEnabled: Boolean,
        romanUrduEnabled: Boolean
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = true
            prefs[Keys.CURRENCY_CODE] = currencyCode
            prefs[Keys.CYCLE_START_DAY] = cycleStartDay.coerceIn(1, 28)
            prefs[Keys.CYCLE_FREQUENCY] = cycleFrequency.name
            prefs[Keys.PAY_YOURSELF_FIRST_ENABLED] = payYourselfFirstEnabled
            prefs[Keys.PAY_YOURSELF_FIRST_PERCENT] = payYourselfFirstPercent.coerceIn(1, 50)
            prefs[Keys.COMMITTEE_ENABLED] = committeeEnabled
            prefs[Keys.ROMAN_URDU_ENABLED] = romanUrduEnabled
        }
    }

    suspend fun updateCurrency(currencyCode: String) {
        context.dataStore.edit { it[Keys.CURRENCY_CODE] = currencyCode }
    }

    suspend fun updateCycleStartDay(day: Int) {
        context.dataStore.edit { it[Keys.CYCLE_START_DAY] = day.coerceIn(1, 28) }
    }

    suspend fun updateCycleFrequency(frequency: CycleFrequency) {
        context.dataStore.edit { it[Keys.CYCLE_FREQUENCY] = frequency.name }
    }

    suspend fun updateThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun updateDynamicColor(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun updateBiometricLock(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BIOMETRIC_LOCK] = enabled }
    }

    suspend fun updatePinHash(pinHash: String?) {
        context.dataStore.edit { prefs ->
            if (pinHash.isNullOrBlank()) prefs.remove(Keys.PIN_HASH)
            else prefs[Keys.PIN_HASH] = pinHash
        }
    }

    suspend fun updateDailyReminder(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DAILY_REMINDER] = enabled }
    }

    suspend fun updatePayYourselfFirst(enabled: Boolean, percent: Int) {
        context.dataStore.edit {
            it[Keys.PAY_YOURSELF_FIRST_ENABLED] = enabled
            it[Keys.PAY_YOURSELF_FIRST_PERCENT] = percent.coerceIn(1, 50)
        }
    }

    suspend fun updateCommitteeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.COMMITTEE_ENABLED] = enabled }
    }

    suspend fun updateRomanUrduEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ROMAN_URDU_ENABLED] = enabled }
    }
}

package com.paisatrack.app.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import com.paisatrack.app.core.currency.CurrencyFormatter
import com.paisatrack.app.domain.model.DashboardSummary
import com.paisatrack.app.domain.repository.BudgetRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first

object WidgetStateUpdater {
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface WidgetEntryPoint {
        fun repository(): BudgetRepository
    }

    data class Snapshot(
        val currencyCode: String,
        val summary: DashboardSummary
    )

    suspend fun loadSnapshot(context: Context): Snapshot {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java
        )
        val repo = entryPoint.repository()
        val prefs = repo.userPreferences.first()
        val summary = repo.computeWidgetSnapshot()
        return Snapshot(prefs.currencyCode, summary)
    }

    suspend fun refreshAll(context: Context) {
        val snapshot = loadSnapshot(context)
        val manager = GlanceAppWidgetManager(context)
        val remainingText = CurrencyFormatter.format(snapshot.summary.remainingBalanceMinor, snapshot.currencyCode)
        val incomeText = CurrencyFormatter.format(snapshot.summary.totalIncomeMinor, snapshot.currencyCode, showDecimalsIfNonZero = false, compact = true)
        val fixedText = CurrencyFormatter.format(snapshot.summary.fixedExpensesMinor, snapshot.currencyCode, showDecimalsIfNonZero = false, compact = true)
        val dailyText = CurrencyFormatter.format(snapshot.summary.dailyExpensesMinor, snapshot.currencyCode, showDecimalsIfNonZero = false, compact = true)
        val safeText = CurrencyFormatter.format(snapshot.summary.safeToSpendTodayMinor, snapshot.currencyCode, showDecimalsIfNonZero = false)
        val todayText = CurrencyFormatter.format(snapshot.summary.spentTodayMinor, snapshot.currencyCode, showDecimalsIfNonZero = false)

        val overviewIds = manager.getGlanceIds(BudgetOverviewWidget::class.java)
        overviewIds.forEach { id ->
            updateAppWidgetState(context, id) { prefs ->
                prefs[WidgetKeys.CYCLE_LABEL] = snapshot.summary.cycleLabel
                prefs[WidgetKeys.REMAINING] = remainingText
                prefs[WidgetKeys.INCOME] = incomeText
                prefs[WidgetKeys.FIXED] = fixedText
                prefs[WidgetKeys.DAILY] = dailyText
                prefs[WidgetKeys.SPENT_PERCENT] = (snapshot.summary.spentRatio * 100).toInt().coerceIn(0, 100)
            }
        }
        BudgetOverviewWidget().updateAll(context)

        val allowanceIds = manager.getGlanceIds(DailyAllowanceWidget::class.java)
        allowanceIds.forEach { id ->
            updateAppWidgetState(context, id) { prefs ->
                prefs[WidgetKeys.SAFE_TODAY] = safeText
                prefs[WidgetKeys.SPENT_TODAY] = todayText
                prefs[WidgetKeys.REMAINING_DAYS] = snapshot.summary.remainingDays
            }
        }
        DailyAllowanceWidget().updateAll(context)

        QuickAddWidget().updateAll(context)
    }
}

object WidgetKeys {
    val CYCLE_LABEL = androidx.datastore.preferences.core.stringPreferencesKey("cycle_label")
    val REMAINING = androidx.datastore.preferences.core.stringPreferencesKey("remaining")
    val INCOME = androidx.datastore.preferences.core.stringPreferencesKey("income")
    val FIXED = androidx.datastore.preferences.core.stringPreferencesKey("fixed")
    val DAILY = androidx.datastore.preferences.core.stringPreferencesKey("daily")
    val SPENT_PERCENT = androidx.datastore.preferences.core.intPreferencesKey("spent_percent")
    val SAFE_TODAY = androidx.datastore.preferences.core.stringPreferencesKey("safe_today")
    val SPENT_TODAY = androidx.datastore.preferences.core.stringPreferencesKey("spent_today")
    val REMAINING_DAYS = androidx.datastore.preferences.core.intPreferencesKey("remaining_days")
}

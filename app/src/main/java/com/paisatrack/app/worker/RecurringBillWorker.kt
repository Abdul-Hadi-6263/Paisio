package com.paisatrack.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.paisatrack.app.core.currency.CurrencyFormatter
import com.paisatrack.app.core.date.CycleCalculator
import com.paisatrack.app.data.local.PaisaTrackDatabase
import com.paisatrack.app.data.preferences.UserPreferencesDataStore
import com.paisatrack.app.domain.repository.BudgetRepository
import com.paisatrack.app.widget.WidgetStateUpdater
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.util.concurrent.TimeUnit

@HiltWorker
class RecurringBillWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val db: PaisaTrackDatabase,
    private val repository: BudgetRepository,
    private val prefs: UserPreferencesDataStore
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val userPrefs = prefs.preferencesFlow.first()
        val today = LocalDate.now()
        val cycle = CycleCalculator.getCycle(today, userPrefs.cycleStartDay, userPrefs.cycleFrequency)
        val cycleKey = java.time.YearMonth.from(cycle.endDate).toString()

        val activeBills = db.recurringBillDao().getActive()
        for (bill in activeBills) {
            if (bill.lastPaidCycleKey == cycleKey) continue

            val diff = bill.dueDay - today.dayOfMonth
            if (bill.autoLog && diff <= 0) {
                repository.markBillPaid(bill.id, cycleKey)
                if (bill.reminderEnabled) {
                    val amountText = CurrencyFormatter.format(bill.amountMinor, userPrefs.currencyCode)
                    NotificationHelper.showBillReminder(
                        appContext,
                        bill.id.toInt(),
                        "Auto-logged: ${bill.name}",
                        "$amountText was recorded automatically as a fixed expense."
                    )
                }
            } else if (bill.reminderEnabled && diff in -1..2) {
                val amountText = CurrencyFormatter.format(bill.amountMinor, userPrefs.currencyCode)
                val statusText = when {
                    diff < 0 -> "Overdue! Tap to mark as paid."
                    diff == 0 -> "Due today ($amountText)."
                    else -> "Due in $diff day(s) ($amountText)."
                }
                NotificationHelper.showBillReminder(
                    appContext,
                    bill.id.toInt(),
                    "Bill Reminder: ${bill.name}",
                    statusText
                )
            }
        }

        runCatching { WidgetStateUpdater.refreshAll(appContext) }
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "recurring_bill_daily_check"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<RecurringBillWorker>(12, TimeUnit.HOURS)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}

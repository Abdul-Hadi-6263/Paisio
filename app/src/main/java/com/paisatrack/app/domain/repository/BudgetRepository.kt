package com.paisatrack.app.domain.repository

import com.paisatrack.app.domain.model.*
import kotlinx.coroutines.flow.Flow

/**
 * Abstracted repository boundary so local Room storage can seamlessly gain
 * optional cloud sync later without touching ViewModels or UI.
 */
interface BudgetRepository {
    val userPreferences: Flow<UserPreferences>

    suspend fun completeOnboarding(
        currencyCode: String,
        cycleStartDay: Int,
        cycleFrequency: CycleFrequency = CycleFrequency.MONTHLY,
        payYourselfFirstEnabled: Boolean = false,
        payYourselfFirstPercent: Int = 10,
        committeeEnabled: Boolean = false,
        romanUrduEnabled: Boolean = false
    )
    suspend fun updateCurrency(currencyCode: String)
    suspend fun updateCycleStartDay(day: Int)
    suspend fun updateCycleFrequency(frequency: CycleFrequency)
    suspend fun updateThemeMode(mode: AppThemeMode)
    suspend fun updateDynamicColor(enabled: Boolean)
    suspend fun updateBiometricLock(enabled: Boolean)
    suspend fun updatePinHash(pinHash: String?)
    suspend fun updateDailyReminder(enabled: Boolean)
    suspend fun updatePayYourselfFirst(enabled: Boolean, percent: Int)
    suspend fun updateCommitteeEnabled(enabled: Boolean)
    suspend fun updateRomanUrduEnabled(enabled: Boolean)

    fun observeWallets(): Flow<List<Wallet>>
    suspend fun saveWallet(wallet: Wallet): Long
    suspend fun deleteWallet(id: Long)

    fun observeCategories(type: TransactionType? = null): Flow<List<Category>>
    suspend fun saveCategory(category: Category): Long
    suspend fun deleteCategory(id: Long)

    fun observeTransactions(startMillis: Long, endMillis: Long): Flow<List<TransactionItem>>
    fun observeAllTransactions(): Flow<List<TransactionItem>>
    suspend fun addTransaction(item: TransactionItem): Long
    suspend fun updateTransaction(item: TransactionItem)
    suspend fun deleteTransaction(id: Long)
    suspend fun getTransactionById(id: Long): TransactionItem?

    fun observeRecurringBills(cycleKey: String): Flow<List<RecurringBill>>
    suspend fun saveRecurringBill(bill: RecurringBill): Long
    suspend fun deleteRecurringBill(id: Long)
    suspend fun markBillPaid(billId: Long, cycleKey: String)
    suspend fun unmarkBillPaid(billId: Long, startMillis: Long, endMillis: Long)

    fun observeSavingsGoals(): Flow<List<SavingsGoal>>
    suspend fun saveSavingsGoal(goal: SavingsGoal): Long
    suspend fun addContributionToGoal(goalId: Long, amountMinor: Long, walletId: Long)
    suspend fun deleteSavingsGoal(id: Long)

    fun observeCommittees(): Flow<List<CommitteeItem>>
    suspend fun saveCommittee(item: CommitteeItem): Long
    suspend fun incrementCommitteePayment(id: Long)
    suspend fun toggleCommitteePayoutReceived(id: Long)
    suspend fun deleteCommittee(id: Long)

    fun observeDebts(): Flow<List<DebtItem>>
    suspend fun saveDebt(debt: DebtItem): Long
    suspend fun recordDebtRepayment(debtId: Long, amountMinor: Long)
    suspend fun deleteDebt(id: Long)

    fun observeQuickTemplates(): Flow<List<QuickTemplate>>
    suspend fun saveQuickTemplate(template: QuickTemplate): Long
    suspend fun deleteQuickTemplate(id: Long)

    suspend fun computeWidgetSnapshot(): DashboardSummary
}

package com.paisatrack.app.ui

import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.paisatrack.app.core.date.BudgetCycle
import com.paisatrack.app.core.date.CycleCalculator
import com.paisatrack.app.data.backup.BackupManager
import com.paisatrack.app.domain.model.*
import com.paisatrack.app.domain.repository.BudgetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class PendingIncomeSplit(
    val suggestedAmountMinor: Long,
    val walletId: Long,
    val percent: Int
)

data class MainUiState(
    val isReady: Boolean = false,
    val preferences: UserPreferences = UserPreferences(),
    val cycle: BudgetCycle = CycleCalculator.getCycle(),
    val monthOffset: Int = 0,
    val summary: DashboardSummary = DashboardSummary(
        cycleLabel = "",
        totalIncomeMinor = 0,
        fixedExpensesMinor = 0,
        dailyExpensesMinor = 0,
        savingsMinor = 0,
        remainingBalanceMinor = 0,
        safeToSpendTodayMinor = 0,
        spentTodayMinor = 0,
        remainingDays = 0,
        totalDays = 30,
        spentRatio = 0f,
        pendingFixedBillsCount = 0,
        pendingFixedBillsTotalMinor = 0
    ),
    val wallets: List<Wallet> = emptyList(),
    val categories: List<Category> = emptyList(),
    val cycleTransactions: List<TransactionItem> = emptyList(),
    val allTransactions: List<TransactionItem> = emptyList(),
    val recurringBills: List<RecurringBill> = emptyList(),
    val savingsGoals: List<SavingsGoal> = emptyList(),
    val committees: List<CommitteeItem> = emptyList(),
    val debts: List<DebtItem> = emptyList(),
    val quickTemplates: List<QuickTemplate> = emptyList(),
    val categoryBreakdown: List<CategoryBreakdown> = emptyList(),
    val monthlyComparisons: List<MonthlyComparison> = emptyList(),
    val dailySpending: List<DailySpending> = emptyList(),
    val pendingSplit: PendingIncomeSplit? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val repository: BudgetRepository,
    private val backupManager: BackupManager
) : ViewModel() {

    private val _monthOffset = MutableStateFlow(0)
    private val _pendingSplit = MutableStateFlow<PendingIncomeSplit?>(null)
    private var lastDeletedTx: TransactionItem? = null

    private val _message = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _message.asSharedFlow()

    val uiState: StateFlow<MainUiState> = combine(
        repository.userPreferences,
        _monthOffset,
        _pendingSplit
    ) { prefs, offset, split -> Triple(prefs, offset, split) }
        .flatMapLatest { (prefs, offset, split) ->
            val refDate = when (prefs.cycleFrequency) {
                CycleFrequency.WEEKLY -> LocalDate.now().plusWeeks(offset.toLong())
                CycleFrequency.BIWEEKLY -> LocalDate.now().plusDays(offset.toLong() * 15L)
                CycleFrequency.MONTHLY -> LocalDate.now().plusMonths(offset.toLong())
            }
            val cycle = CycleCalculator.getCycle(refDate, prefs.cycleStartDay, prefs.cycleFrequency)
            val cycleKey = java.time.YearMonth.from(cycle.endDate).toString()

            combine(
                repository.observeWallets(),
                repository.observeCategories(),
                repository.observeAllTransactions(),
                repository.observeRecurringBills(cycleKey),
                combine(
                    repository.observeSavingsGoals(),
                    repository.observeCommittees(),
                    repository.observeDebts(),
                    repository.observeQuickTemplates()
                ) { g, c, d, t -> ExtrasBundle(g, c, d, t) }
            ) { wallets, categories, allTxs, bills, extras ->
                val cycleTxs = allTxs.filter {
                    it.timestampMillis in cycle.startEpochMillis..cycle.endEpochMillis
                }
                val summary = computeSummary(cycle, cycleTxs, bills)
                val breakdown = computeBreakdown(cycleTxs, categories)
                val comparisons = computeMonthlyComparisons(allTxs, prefs.cycleStartDay)
                val daily = computeDailySpending(cycle, cycleTxs)

                MainUiState(
                    isReady = true,
                    preferences = prefs,
                    cycle = cycle,
                    monthOffset = offset,
                    summary = summary,
                    wallets = wallets,
                    categories = categories,
                    cycleTransactions = cycleTxs,
                    allTransactions = allTxs,
                    recurringBills = bills,
                    savingsGoals = extras.goals,
                    committees = extras.committees,
                    debts = extras.debts,
                    quickTemplates = extras.templates,
                    categoryBreakdown = breakdown,
                    monthlyComparisons = comparisons,
                    dailySpending = daily,
                    pendingSplit = split
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MainUiState()
        )

    private data class ExtrasBundle(
        val goals: List<SavingsGoal>,
        val committees: List<CommitteeItem>,
        val debts: List<DebtItem>,
        val templates: List<QuickTemplate>
    )

    fun shiftMonth(delta: Int) {
        _monthOffset.update { it + delta }
    }

    fun completeOnboarding(
        currencyCode: String,
        cycleStartDay: Int,
        cycleFrequency: CycleFrequency,
        payYourselfFirstEnabled: Boolean,
        payYourselfFirstPercent: Int,
        committeeEnabled: Boolean,
        romanUrduEnabled: Boolean
    ) {
        viewModelScope.launch {
            repository.completeOnboarding(
                currencyCode = currencyCode,
                cycleStartDay = cycleStartDay,
                cycleFrequency = cycleFrequency,
                payYourselfFirstEnabled = payYourselfFirstEnabled,
                payYourselfFirstPercent = payYourselfFirstPercent,
                committeeEnabled = committeeEnabled,
                romanUrduEnabled = romanUrduEnabled
            )
        }
    }

    fun updateCurrency(currencyCode: String) {
        viewModelScope.launch { repository.updateCurrency(currencyCode) }
    }

    fun updateCycleStartDay(day: Int) {
        viewModelScope.launch { repository.updateCycleStartDay(day) }
    }

    fun updateCycleFrequency(frequency: CycleFrequency) {
        _monthOffset.value = 0
        viewModelScope.launch { repository.updateCycleFrequency(frequency) }
    }

    fun updateThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { repository.updateThemeMode(mode) }
    }

    fun updateDynamicColor(enabled: Boolean) {
        viewModelScope.launch { repository.updateDynamicColor(enabled) }
    }

    fun updateBiometricLock(enabled: Boolean) {
        viewModelScope.launch { repository.updateBiometricLock(enabled) }
    }

    fun updateDailyReminder(enabled: Boolean) {
        viewModelScope.launch { repository.updateDailyReminder(enabled) }
    }

    fun updatePayYourselfFirst(enabled: Boolean, percent: Int) {
        viewModelScope.launch { repository.updatePayYourselfFirst(enabled, percent) }
    }

    fun updateCommitteeEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateCommitteeEnabled(enabled) }
    }

    fun updateRomanUrduEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateRomanUrduEnabled(enabled) }
    }

    fun saveTransaction(item: TransactionItem) {
        viewModelScope.launch {
            if (item.id == 0L) {
                repository.addTransaction(item)
                val prefs = uiState.value.preferences
                if (item.type == TransactionType.INCOME && prefs.payYourselfFirstEnabled) {
                    val suggested = (item.amountMinor * prefs.payYourselfFirstPercent) / 100L
                    if (suggested > 0L) {
                        _pendingSplit.value = PendingIncomeSplit(
                            suggestedAmountMinor = suggested,
                            walletId = item.walletId,
                            percent = prefs.payYourselfFirstPercent
                        )
                    }
                }
                _message.emit("Saved")
            } else {
                repository.updateTransaction(item)
                _message.emit("Updated")
            }
        }
    }

    fun confirmIncomeSplit() {
        val split = _pendingSplit.value ?: return
        _pendingSplit.value = null
        viewModelScope.launch {
            val existing = uiState.value.savingsGoals.firstOrNull {
                it.name.contains("Emergency", ignoreCase = true)
            } ?: uiState.value.savingsGoals.firstOrNull()

            val goalId = existing?.id ?: repository.saveSavingsGoal(
                SavingsGoal(name = "Emergency Fund", targetAmountMinor = split.suggestedAmountMinor * 10L)
            )
            repository.addContributionToGoal(goalId, split.suggestedAmountMinor, split.walletId)
            _message.emit("Moved to Emergency Fund")
        }
    }

    fun dismissIncomeSplit() {
        _pendingSplit.value = null
    }

    fun deleteTransaction(item: TransactionItem) {
        viewModelScope.launch {
            lastDeletedTx = item
            repository.deleteTransaction(item.id)
        }
    }

    fun undoLastDelete() {
        val tx = lastDeletedTx ?: return
        lastDeletedTx = null
        viewModelScope.launch {
            repository.addTransaction(tx.copy(id = 0L))
        }
    }

    fun saveWallet(wallet: Wallet) {
        viewModelScope.launch {
            repository.saveWallet(wallet)
            _message.emit("Wallet saved")
        }
    }

    fun saveCategory(category: Category) {
        viewModelScope.launch {
            repository.saveCategory(category)
            _message.emit("Category saved")
        }
    }

    fun saveRecurringBill(bill: RecurringBill) {
        viewModelScope.launch {
            repository.saveRecurringBill(bill)
            _message.emit("Bill saved")
        }
    }

    fun deleteRecurringBill(id: Long) {
        viewModelScope.launch { repository.deleteRecurringBill(id) }
    }

    fun toggleBillPaid(bill: RecurringBill) {
        val cycle = uiState.value.cycle
        val cycleKey = java.time.YearMonth.from(cycle.endDate).toString()
        val billYm = java.time.YearMonth.from(cycle.endDate)
        val zone = java.time.ZoneId.systemDefault()
        val billMonthStart = billYm.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val billMonthEnd = billYm.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1L
        viewModelScope.launch {
            if (bill.isPaidThisCycle) {
                repository.unmarkBillPaid(bill.id, billMonthStart, billMonthEnd)
            } else {
                repository.markBillPaid(bill.id, cycleKey)
                _message.emit("${bill.name} marked paid")
            }
        }
    }

    fun saveSavingsGoal(goal: SavingsGoal) {
        viewModelScope.launch {
            repository.saveSavingsGoal(goal)
            _message.emit("Goal saved")
        }
    }

    fun contributeToGoal(goalId: Long, amountMinor: Long, walletId: Long) {
        viewModelScope.launch {
            repository.addContributionToGoal(goalId, amountMinor, walletId)
            _message.emit("Contribution added")
        }
    }

    fun deleteSavingsGoal(id: Long) {
        viewModelScope.launch { repository.deleteSavingsGoal(id) }
    }

    fun saveCommittee(item: CommitteeItem) {
        viewModelScope.launch {
            repository.saveCommittee(item)
            _message.emit("Committee saved")
        }
    }

    fun payCommitteeMonth(id: Long) {
        viewModelScope.launch {
            repository.incrementCommitteePayment(id)
            _message.emit("Committee installment logged")
        }
    }

    fun toggleCommitteePayout(id: Long) {
        viewModelScope.launch { repository.toggleCommitteePayoutReceived(id) }
    }

    fun deleteCommittee(id: Long) {
        viewModelScope.launch { repository.deleteCommittee(id) }
    }

    fun saveDebt(debt: DebtItem) {
        viewModelScope.launch {
            repository.saveDebt(debt)
            _message.emit("Debt saved")
        }
    }

    fun recordDebtRepayment(debtId: Long, amountMinor: Long) {
        viewModelScope.launch {
            repository.recordDebtRepayment(debtId, amountMinor)
            _message.emit("Repayment recorded")
        }
    }

    fun deleteDebt(id: Long) {
        viewModelScope.launch { repository.deleteDebt(id) }
    }

    suspend fun createJsonBackupIntent(): Intent {
        val file = backupManager.exportJsonFile()
        return backupManager.shareFileIntent(file, "application/json", "PaisaTrack Backup")
    }

    suspend fun createCsvExportIntent(): Intent {
        val file = backupManager.exportCsvFile(uiState.value.preferences.currencyCode)
        return backupManager.shareFileIntent(file, "text/csv", "PaisaTrack Transactions CSV")
    }

    fun restoreFromUri(uri: Uri) {
        viewModelScope.launch {
            backupManager.restoreFromUri(uri)
                .onSuccess { count -> _message.emit("Restored $count transactions") }
                .onFailure { _message.emit("Restore failed: ${it.message}") }
        }
    }

    private fun computeSummary(
        cycle: BudgetCycle,
        txs: List<TransactionItem>,
        bills: List<RecurringBill>
    ): DashboardSummary {
        val (todayStart, todayEnd) = CycleCalculator.getTodayRangeMillis()
        var income = 0L
        var fixed = 0L
        var daily = 0L
        var savings = 0L
        var spentToday = 0L

        for (tx in txs) {
            when (tx.type) {
                TransactionType.INCOME -> income += tx.amountMinor
                TransactionType.FIXED_EXPENSE -> {
                    fixed += tx.amountMinor
                    if (tx.timestampMillis in todayStart..todayEnd) spentToday += tx.amountMinor
                }
                TransactionType.DAILY_EXPENSE -> {
                    daily += tx.amountMinor
                    if (tx.timestampMillis in todayStart..todayEnd) spentToday += tx.amountMinor
                }
                TransactionType.SAVINGS -> savings += tx.amountMinor
                else -> Unit
            }
        }

        val pending = bills.filter { !it.isPaidThisCycle }
        val pendingTotal = pending.sumOf { it.amountMinor }

        val remaining = income - (fixed + daily + savings)
        val afterPending = remaining - pendingTotal
        val safeToday = if (cycle.remainingDays > 0 && afterPending > 0) afterPending / cycle.remainingDays else 0L
        val ratio = if (income > 0) (fixed + daily + savings).toFloat() / income.toFloat() else 0f

        return DashboardSummary(
            cycleLabel = cycle.label,
            totalIncomeMinor = income,
            fixedExpensesMinor = fixed,
            dailyExpensesMinor = daily,
            savingsMinor = savings,
            remainingBalanceMinor = remaining,
            safeToSpendTodayMinor = safeToday,
            spentTodayMinor = spentToday,
            remainingDays = cycle.remainingDays,
            totalDays = cycle.totalDays,
            spentRatio = ratio,
            pendingFixedBillsCount = pending.size,
            pendingFixedBillsTotalMinor = pendingTotal
        )
    }

    private fun computeBreakdown(
        txs: List<TransactionItem>,
        categories: List<Category>
    ): List<CategoryBreakdown> {
        val expenses = txs.filter { it.type == TransactionType.DAILY_EXPENSE || it.type == TransactionType.FIXED_EXPENSE }
        val total = expenses.sumOf { it.amountMinor }.coerceAtLeast(1L).toFloat()
        val catMap = categories.associateBy { it.id }

        return expenses
            .groupBy { it.categoryId ?: -1L }
            .mapNotNull { (catId, list) ->
                val cat = catMap[catId] ?: return@mapNotNull null
                val amt = list.sumOf { it.amountMinor }
                CategoryBreakdown(
                    categoryId = catId,
                    name = cat.name,
                    colorHex = cat.colorHex,
                    iconKey = cat.iconKey,
                    amountMinor = amt,
                    monthlyLimitMinor = cat.monthlyLimitMinor,
                    share = amt.toFloat() / total
                )
            }
            .sortedByDescending { it.amountMinor }
    }

    private fun computeMonthlyComparisons(
        allTxs: List<TransactionItem>,
        cycleStartDay: Int
    ): List<MonthlyComparison> {
        val shortMonth = DateTimeFormatter.ofPattern("MMM")
        val today = LocalDate.now()
        return (5 downTo 0).map { back ->
            val cycle = CycleCalculator.getCycle(today.minusMonths(back.toLong()), cycleStartDay, CycleFrequency.MONTHLY)
            val slice = allTxs.filter { it.timestampMillis in cycle.startEpochMillis..cycle.endEpochMillis }
            val inc = slice.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMinor }
            val exp = slice.filter {
                it.type == TransactionType.FIXED_EXPENSE || it.type == TransactionType.DAILY_EXPENSE
            }.sumOf { it.amountMinor }
            MonthlyComparison(
                label = cycle.startDate.format(shortMonth),
                incomeMinor = inc,
                expenseMinor = exp
            )
        }
    }

    private fun computeDailySpending(
        cycle: BudgetCycle,
        txs: List<TransactionItem>
    ): List<DailySpending> {
        val expensesByDay = txs
            .filter { it.type == TransactionType.DAILY_EXPENSE || it.type == TransactionType.FIXED_EXPENSE }
            .groupBy { CycleCalculator.epochMillisToLocalDate(it.timestampMillis) }
            .mapValues { (_, list) -> list.sumOf { it.amountMinor } }

        val days = mutableListOf<DailySpending>()
        var cursor = cycle.startDate
        while (!cursor.isAfter(cycle.endDate)) {
            days.add(
                DailySpending(
                    dayOfMonth = cursor.dayOfMonth,
                    label = cursor.dayOfMonth.toString(),
                    amountMinor = expensesByDay[cursor] ?: 0L
                )
            )
            cursor = cursor.plusDays(1)
        }
        return days
    }
}

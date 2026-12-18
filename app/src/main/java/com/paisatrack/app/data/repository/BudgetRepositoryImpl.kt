package com.paisatrack.app.data.repository

import android.content.Context
import com.paisatrack.app.core.date.CycleCalculator
import com.paisatrack.app.data.local.PaisaTrackDatabase
import com.paisatrack.app.data.local.entity.*
import com.paisatrack.app.data.preferences.UserPreferencesDataStore
import com.paisatrack.app.domain.model.*
import com.paisatrack.app.domain.repository.BudgetRepository
import com.paisatrack.app.widget.WidgetStateUpdater
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: PaisaTrackDatabase,
    private val prefs: UserPreferencesDataStore
) : BudgetRepository {

    override val userPreferences: Flow<UserPreferences> = prefs.preferencesFlow

    private suspend fun refreshWidgets() {
        runCatching { WidgetStateUpdater.refreshAll(context) }
    }

    override suspend fun completeOnboarding(
        currencyCode: String,
        cycleStartDay: Int,
        cycleFrequency: CycleFrequency,
        payYourselfFirstEnabled: Boolean,
        payYourselfFirstPercent: Int,
        committeeEnabled: Boolean,
        romanUrduEnabled: Boolean
    ) {
        prefs.completeOnboarding(
            currencyCode,
            cycleStartDay,
            cycleFrequency,
            payYourselfFirstEnabled,
            payYourselfFirstPercent,
            committeeEnabled,
            romanUrduEnabled
        )
        refreshWidgets()
    }

    override suspend fun updateCurrency(currencyCode: String) {
        prefs.updateCurrency(currencyCode)
        refreshWidgets()
    }

    override suspend fun updateCycleStartDay(day: Int) {
        prefs.updateCycleStartDay(day)
        refreshWidgets()
    }

    override suspend fun updateCycleFrequency(frequency: CycleFrequency) {
        prefs.updateCycleFrequency(frequency)
        refreshWidgets()
    }

    override suspend fun updateThemeMode(mode: AppThemeMode) {
        prefs.updateThemeMode(mode)
    }

    override suspend fun updateDynamicColor(enabled: Boolean) {
        prefs.updateDynamicColor(enabled)
    }

    override suspend fun updateBiometricLock(enabled: Boolean) {
        prefs.updateBiometricLock(enabled)
    }

    override suspend fun updatePinHash(pinHash: String?) {
        prefs.updatePinHash(pinHash)
    }

    override suspend fun updateDailyReminder(enabled: Boolean) {
        prefs.updateDailyReminder(enabled)
    }

    override suspend fun updatePayYourselfFirst(enabled: Boolean, percent: Int) {
        prefs.updatePayYourselfFirst(enabled, percent)
    }

    override suspend fun updateCommitteeEnabled(enabled: Boolean) {
        prefs.updateCommitteeEnabled(enabled)
    }

    override suspend fun updateRomanUrduEnabled(enabled: Boolean) {
        prefs.updateRomanUrduEnabled(enabled)
    }

    override fun observeWallets(): Flow<List<Wallet>> =
        combine(db.walletDao().observeActive(), db.transactionDao().observeAll()) { wallets, txs ->
            wallets.map { w ->
                var balance = w.initialBalanceMinor
                for (tx in txs) {
                    val type = runCatching { TransactionType.valueOf(tx.type) }.getOrNull() ?: continue
                    if (tx.walletId == w.id) {
                        balance += when (type) {
                            TransactionType.INCOME,
                            TransactionType.DEBT_COLLECTED_IN -> tx.amountMinor
                            TransactionType.FIXED_EXPENSE,
                            TransactionType.DAILY_EXPENSE,
                            TransactionType.SAVINGS,
                            TransactionType.TRANSFER,
                            TransactionType.DEBT_PAYMENT,
                            TransactionType.DEBT_REPAID_OUT -> -tx.amountMinor
                        }
                    }
                    if (tx.toWalletId == w.id && type == TransactionType.TRANSFER) {
                        balance += tx.amountMinor
                    }
                }
                Wallet(
                    id = w.id,
                    name = w.name,
                    type = runCatching { WalletType.valueOf(w.type) }.getOrDefault(WalletType.CASH),
                    initialBalanceMinor = w.initialBalanceMinor,
                    currentBalanceMinor = balance,
                    colorHex = w.colorHex,
                    iconKey = w.iconKey,
                    isArchived = w.isArchived
                )
            }
        }

    override suspend fun saveWallet(wallet: Wallet): Long {
        val id = db.walletDao().upsert(
            WalletEntity(
                id = wallet.id,
                name = wallet.name.trim(),
                type = wallet.type.name,
                initialBalanceMinor = wallet.initialBalanceMinor,
                colorHex = wallet.colorHex,
                iconKey = wallet.iconKey,
                isArchived = wallet.isArchived
            )
        )
        refreshWidgets()
        return id
    }

    override suspend fun deleteWallet(id: Long) {
        db.walletDao().archive(id)
        refreshWidgets()
    }

    override fun observeCategories(type: TransactionType?): Flow<List<Category>> {
        val source = if (type == null) db.categoryDao().observeAll()
        else db.categoryDao().observeByType(type.name)
        return source.map { list -> list.map { it.toDomain() } }
    }

    override suspend fun saveCategory(category: Category): Long =
        db.categoryDao().upsert(
            CategoryEntity(
                id = category.id,
                name = category.name.trim(),
                type = category.type.name,
                iconKey = category.iconKey,
                colorHex = category.colorHex,
                monthlyLimitMinor = category.monthlyLimitMinor,
                isDefault = category.isDefault,
                isFavorite = category.isFavorite
            )
        )

    override suspend fun deleteCategory(id: Long) {
        db.categoryDao().deleteById(id)
    }

    override fun observeTransactions(startMillis: Long, endMillis: Long): Flow<List<TransactionItem>> =
        combine(
            db.transactionDao().observeInRange(startMillis, endMillis),
            db.categoryDao().observeAll(),
            db.walletDao().observeAll()
        ) { txs, cats, wallets ->
            val catMap = cats.associateBy { it.id }
            val walletMap = wallets.associateBy { it.id }
            txs.map { it.toDomain(catMap, walletMap) }
        }

    override fun observeAllTransactions(): Flow<List<TransactionItem>> =
        combine(
            db.transactionDao().observeAll(),
            db.categoryDao().observeAll(),
            db.walletDao().observeAll()
        ) { txs, cats, wallets ->
            val catMap = cats.associateBy { it.id }
            val walletMap = wallets.associateBy { it.id }
            txs.map { it.toDomain(catMap, walletMap) }
        }

    override suspend fun addTransaction(item: TransactionItem): Long {
        val id = db.transactionDao().insert(item.toEntity())
        refreshWidgets()
        return id
    }

    override suspend fun updateTransaction(item: TransactionItem) {
        db.transactionDao().update(item.toEntity())
        refreshWidgets()
    }

    override suspend fun deleteTransaction(id: Long) {
        db.transactionDao().deleteById(id)
        refreshWidgets()
    }

    override suspend fun getTransactionById(id: Long): TransactionItem? {
        val tx = db.transactionDao().getById(id) ?: return null
        val catMap = db.categoryDao().getAll().associateBy { it.id }
        val walletMap = db.walletDao().getAll().associateBy { it.id }
        return tx.toDomain(catMap, walletMap)
    }

    override fun observeRecurringBills(cycleKey: String): Flow<List<RecurringBill>> =
        combine(
            db.recurringBillDao().observeActive(),
            db.categoryDao().observeAll(),
            db.walletDao().observeAll()
        ) { bills, cats, wallets ->
            val catMap = cats.associateBy { it.id }
            val walletMap = wallets.associateBy { it.id }
            val today = LocalDate.now()
            val ym = runCatching { java.time.YearMonth.parse(cycleKey.take(7)) }
                .getOrElse { java.time.YearMonth.from(today) }
            bills.map { bill ->
                val isPaid = bill.lastPaidCycleKey == cycleKey
                val resolvedDueDate = ym.atDay(bill.dueDay.coerceIn(1, ym.lengthOfMonth()))
                val daysUntilDue = java.time.temporal.ChronoUnit.DAYS.between(today, resolvedDueDate)
                val status = when {
                    isPaid -> BillStatus.PAID
                    daysUntilDue < 0 -> BillStatus.OVERDUE
                    daysUntilDue <= 3 -> BillStatus.DUE_SOON
                    else -> BillStatus.UPCOMING
                }
                val cat = catMap[bill.categoryId]
                val wallet = walletMap[bill.walletId]
                RecurringBill(
                    id = bill.id,
                    name = bill.name,
                    amountMinor = bill.amountMinor,
                    categoryId = bill.categoryId,
                    categoryName = cat?.name ?: "Fixed Bill",
                    categoryColorHex = cat?.colorHex ?: 0xFFE11D48L,
                    walletId = bill.walletId,
                    walletName = wallet?.name ?: "Wallet",
                    dueDay = bill.dueDay,
                    frequency = runCatching { RepeatFrequency.valueOf(bill.frequency) }.getOrDefault(RepeatFrequency.MONTHLY),
                    autoLog = bill.autoLog,
                    reminderEnabled = bill.reminderEnabled,
                    lastPaidCycleKey = bill.lastPaidCycleKey,
                    isPaidThisCycle = isPaid,
                    status = status,
                    isActive = bill.isActive
                )
            }
        }

    override suspend fun saveRecurringBill(bill: RecurringBill): Long {
        val id = db.recurringBillDao().upsert(
            RecurringBillEntity(
                id = bill.id,
                name = bill.name.trim(),
                amountMinor = bill.amountMinor,
                categoryId = bill.categoryId,
                walletId = bill.walletId,
                dueDay = bill.dueDay.coerceIn(1, 28),
                frequency = bill.frequency.name,
                autoLog = bill.autoLog,
                reminderEnabled = bill.reminderEnabled,
                lastPaidCycleKey = bill.lastPaidCycleKey,
                isActive = bill.isActive
            )
        )
        refreshWidgets()
        return id
    }

    override suspend fun deleteRecurringBill(id: Long) {
        db.recurringBillDao().deleteById(id)
        refreshWidgets()
    }

    override suspend fun markBillPaid(billId: Long, cycleKey: String) {
        val bill = db.recurringBillDao().getById(billId) ?: return
        if (bill.lastPaidCycleKey == cycleKey) return
        db.recurringBillDao().updateLastPaid(billId, cycleKey)
        db.transactionDao().insert(
            TransactionEntity(
                type = TransactionType.FIXED_EXPENSE.name,
                amountMinor = bill.amountMinor,
                categoryId = bill.categoryId,
                walletId = bill.walletId,
                recurringBillId = bill.id,
                note = "Bill paid: ${bill.name}",
                timestampMillis = System.currentTimeMillis()
            )
        )
        refreshWidgets()
    }

    override suspend fun unmarkBillPaid(billId: Long, startMillis: Long, endMillis: Long) {
        db.transactionDao().deleteByRecurringBillInRange(billId, startMillis, endMillis)
        db.recurringBillDao().updateLastPaid(billId, null)
        refreshWidgets()
    }

    override fun observeSavingsGoals(): Flow<List<SavingsGoal>> =
        db.savingsGoalDao().observeAll().map { list ->
            list.map {
                SavingsGoal(
                    id = it.id,
                    name = it.name,
                    targetAmountMinor = it.targetAmountMinor,
                    savedAmountMinor = it.savedAmountMinor,
                    colorHex = it.colorHex,
                    targetDateMillis = it.targetDateMillis
                )
            }
        }

    override suspend fun saveSavingsGoal(goal: SavingsGoal): Long =
        db.savingsGoalDao().upsert(
            SavingsGoalEntity(
                id = goal.id,
                name = goal.name.trim(),
                targetAmountMinor = goal.targetAmountMinor,
                savedAmountMinor = goal.savedAmountMinor,
                colorHex = goal.colorHex,
                targetDateMillis = goal.targetDateMillis
            )
        )

    override suspend fun addContributionToGoal(goalId: Long, amountMinor: Long, walletId: Long) {
        val goal = db.savingsGoalDao().getById(goalId) ?: return
        db.savingsGoalDao().addSavings(goalId, amountMinor)
        val savingsCatId = db.categoryDao().getAll()
            .firstOrNull { it.type == TransactionType.SAVINGS.name }?.id
        db.transactionDao().insert(
            TransactionEntity(
                type = TransactionType.SAVINGS.name,
                amountMinor = amountMinor,
                categoryId = savingsCatId,
                walletId = walletId,
                note = "Saved to: ${goal.name}",
                timestampMillis = System.currentTimeMillis()
            )
        )
        refreshWidgets()
    }

    override suspend fun deleteSavingsGoal(id: Long) {
        db.savingsGoalDao().deleteById(id)
    }

    override fun observeCommittees(): Flow<List<CommitteeItem>> =
        db.committeeDao().observeAll().map { list ->
            list.map {
                CommitteeItem(
                    id = it.id,
                    name = it.name,
                    monthlyAmountMinor = it.monthlyAmountMinor,
                    totalMembers = it.totalMembers,
                    paidMonths = it.paidMonths,
                    payoutMonth = it.payoutMonth,
                    payoutReceived = it.payoutReceived,
                    note = it.note
                )
            }
        }

    override suspend fun saveCommittee(item: CommitteeItem): Long =
        db.committeeDao().upsert(
            CommitteeEntity(
                id = item.id,
                name = item.name.trim(),
                monthlyAmountMinor = item.monthlyAmountMinor,
                totalMembers = item.totalMembers.coerceAtLeast(2),
                paidMonths = item.paidMonths.coerceIn(0, item.totalMembers.coerceAtLeast(2)),
                payoutMonth = item.payoutMonth.coerceIn(1, item.totalMembers.coerceAtLeast(2)),
                payoutReceived = item.payoutReceived,
                note = item.note.trim()
            )
        )

    override suspend fun incrementCommitteePayment(id: Long) {
        val current = db.committeeDao().getById(id) ?: return
        if (current.paidMonths >= current.totalMembers) return
        db.committeeDao().upsert(current.copy(paidMonths = current.paidMonths + 1))
        val firstWallet = db.walletDao().getAll().firstOrNull()?.id ?: return
        val catId = db.categoryDao().getAll().firstOrNull { it.type == TransactionType.SAVINGS.name }?.id
        db.transactionDao().insert(
            TransactionEntity(
                type = TransactionType.SAVINGS.name,
                amountMinor = current.monthlyAmountMinor,
                categoryId = catId,
                walletId = firstWallet,
                note = "Committee (BC): ${current.name}",
                timestampMillis = System.currentTimeMillis()
            )
        )
        refreshWidgets()
    }

    override suspend fun toggleCommitteePayoutReceived(id: Long) {
        val current = db.committeeDao().getById(id) ?: return
        val newState = !current.payoutReceived
        db.committeeDao().upsert(current.copy(payoutReceived = newState))
        if (newState) {
            val firstWallet = db.walletDao().getAll().firstOrNull()?.id ?: return
            val poolAmount = current.monthlyAmountMinor * current.totalMembers.coerceAtLeast(1)
            db.transactionDao().insert(
                TransactionEntity(
                    type = TransactionType.DEBT_COLLECTED_IN.name,
                    amountMinor = poolAmount,
                    categoryId = null,
                    walletId = firstWallet,
                    note = "Committee payout received: ${current.name}",
                    timestampMillis = System.currentTimeMillis()
                )
            )
        }
        refreshWidgets()
    }

    override suspend fun deleteCommittee(id: Long) {
        db.committeeDao().deleteById(id)
    }

    override fun observeDebts(): Flow<List<DebtItem>> =
        db.debtDao().observeAll().map { list ->
            list.map {
                DebtItem(
                    id = it.id,
                    personName = it.personName,
                    type = runCatching { DebtType.valueOf(it.type) }.getOrDefault(DebtType.BORROWED),
                    totalAmountMinor = it.totalAmountMinor,
                    paidAmountMinor = it.paidAmountMinor,
                    note = it.note,
                    dueDateMillis = it.dueDateMillis,
                    createdAtMillis = it.createdAtMillis
                )
            }
        }

    override suspend fun saveDebt(debt: DebtItem): Long =
        db.debtDao().upsert(
            DebtEntity(
                id = debt.id,
                personName = debt.personName.trim(),
                type = debt.type.name,
                totalAmountMinor = debt.totalAmountMinor,
                paidAmountMinor = debt.paidAmountMinor,
                note = debt.note.trim(),
                dueDateMillis = debt.dueDateMillis,
                createdAtMillis = debt.createdAtMillis
            )
        )

    override suspend fun recordDebtRepayment(debtId: Long, amountMinor: Long) {
        val debt = db.debtDao().getById(debtId) ?: return
        val effective = amountMinor.coerceAtMost((debt.totalAmountMinor - debt.paidAmountMinor).coerceAtLeast(0L))
        if (effective <= 0L) return
        val newPaid = debt.paidAmountMinor + effective
        db.debtDao().upsert(debt.copy(paidAmountMinor = newPaid))
        val firstWallet = db.walletDao().getAll().firstOrNull()?.id
        if (firstWallet != null) {
            val isLent = debt.type == DebtType.LENT.name
            val txType = if (isLent) TransactionType.DEBT_COLLECTED_IN else TransactionType.DEBT_REPAID_OUT
            db.transactionDao().insert(
                TransactionEntity(
                    type = txType.name,
                    amountMinor = effective,
                    categoryId = null,
                    walletId = firstWallet,
                    note = if (isLent) "Received from ${debt.personName}" else "Repaid to ${debt.personName}",
                    timestampMillis = System.currentTimeMillis()
                )
            )
        }
        refreshWidgets()
    }

    override suspend fun deleteDebt(id: Long) {
        db.debtDao().deleteById(id)
    }

    override fun observeQuickTemplates(): Flow<List<QuickTemplate>> =
        db.quickTemplateDao().observeAll().map { list ->
            list.map {
                QuickTemplate(
                    id = it.id,
                    title = it.title,
                    type = runCatching { TransactionType.valueOf(it.type) }.getOrDefault(TransactionType.DAILY_EXPENSE),
                    amountMinor = it.amountMinor,
                    categoryId = it.categoryId,
                    walletId = it.walletId,
                    iconKey = it.iconKey
                )
            }
        }

    override suspend fun saveQuickTemplate(template: QuickTemplate): Long =
        db.quickTemplateDao().upsert(
            QuickTemplateEntity(
                id = template.id,
                title = template.title.trim(),
                type = template.type.name,
                amountMinor = template.amountMinor,
                categoryId = template.categoryId,
                walletId = template.walletId,
                iconKey = template.iconKey
            )
        )

    override suspend fun deleteQuickTemplate(id: Long) {
        db.quickTemplateDao().deleteById(id)
    }

    override suspend fun computeWidgetSnapshot(): DashboardSummary {
        val userPrefs = prefs.preferencesFlow.first()
        val cycle = CycleCalculator.getCycle(LocalDate.now(), userPrefs.cycleStartDay, userPrefs.cycleFrequency)
        val txs = db.transactionDao().getInRange(cycle.startEpochMillis, cycle.endEpochMillis)
        val (todayStart, todayEnd) = CycleCalculator.getTodayRangeMillis()

        var income = 0L
        var fixed = 0L
        var daily = 0L
        var savings = 0L
        var spentToday = 0L

        for (tx in txs) {
            when (runCatching { TransactionType.valueOf(tx.type) }.getOrNull()) {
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

        val billCycleKey = java.time.YearMonth.from(cycle.endDate).toString()
        val bills = db.recurringBillDao().getActive()
        val pending = bills.filter { it.lastPaidCycleKey != billCycleKey }
        val pendingTotal = pending.sumOf { it.amountMinor }

        val remaining = income - (fixed + daily + savings)
        val afterPending = remaining - pendingTotal
        val safePerDay = if (cycle.remainingDays > 0 && afterPending > 0) afterPending / cycle.remainingDays else 0L
        val ratio = if (income > 0) ((fixed + daily + savings).toFloat() / income.toFloat()).coerceIn(0f, 1.5f) else 0f

        return DashboardSummary(
            cycleLabel = cycle.label,
            totalIncomeMinor = income,
            fixedExpensesMinor = fixed,
            dailyExpensesMinor = daily,
            savingsMinor = savings,
            remainingBalanceMinor = remaining,
            safeToSpendTodayMinor = safePerDay,
            spentTodayMinor = spentToday,
            remainingDays = cycle.remainingDays,
            totalDays = cycle.totalDays,
            spentRatio = ratio,
            pendingFixedBillsCount = pending.size,
            pendingFixedBillsTotalMinor = pendingTotal
        )
    }

    private fun CategoryEntity.toDomain() = Category(
        id = id,
        name = name,
        type = runCatching { TransactionType.valueOf(type) }.getOrDefault(TransactionType.DAILY_EXPENSE),
        iconKey = iconKey,
        colorHex = colorHex,
        monthlyLimitMinor = monthlyLimitMinor,
        isDefault = isDefault,
        isFavorite = isFavorite
    )

    private fun TransactionEntity.toDomain(
        catMap: Map<Long, CategoryEntity>,
        walletMap: Map<Long, WalletEntity>
    ): TransactionItem {
        val cat = categoryId?.let { catMap[it] }
        return TransactionItem(
            id = id,
            type = runCatching { TransactionType.valueOf(type) }.getOrDefault(TransactionType.DAILY_EXPENSE),
            amountMinor = amountMinor,
            categoryId = categoryId,
            categoryName = cat?.name ?: when (type) {
                TransactionType.TRANSFER.name -> "Transfer"
                TransactionType.SAVINGS.name -> "Savings"
                else -> "Uncategorized"
            },
            categoryIcon = cat?.iconKey ?: "category",
            categoryColorHex = cat?.colorHex ?: 0xFF64748BL,
            walletId = walletId,
            walletName = walletMap[walletId]?.name ?: "Wallet",
            toWalletId = toWalletId,
            toWalletName = toWalletId?.let { walletMap[it]?.name },
            recurringBillId = recurringBillId,
            note = note,
            timestampMillis = timestampMillis
        )
    }

    private fun TransactionItem.toEntity() = TransactionEntity(
        id = id,
        type = type.name,
        amountMinor = amountMinor,
        categoryId = categoryId,
        walletId = walletId,
        toWalletId = toWalletId,
        recurringBillId = recurringBillId,
        note = note.trim(),
        timestampMillis = timestampMillis
    )
}

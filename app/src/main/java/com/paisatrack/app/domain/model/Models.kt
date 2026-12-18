package com.paisatrack.app.domain.model

enum class TransactionType(val label: String) {
    INCOME("Income"),
    FIXED_EXPENSE("Fixed"),
    DAILY_EXPENSE("Daily"),
    SAVINGS("Savings"),
    TRANSFER("Transfer"),
    DEBT_PAYMENT("Debt"),
    DEBT_REPAID_OUT("Debt Paid"),
    DEBT_COLLECTED_IN("Debt Received")
}

enum class WalletType(val label: String) {
    CASH("Cash"),
    BANK("Bank"),
    MOBILE_WALLET("Mobile Wallet"),
    CARD("Card")
}

enum class RepeatFrequency(val label: String) {
    MONTHLY("Monthly"),
    WEEKLY("Weekly"),
    YEARLY("Yearly")
}

enum class DebtType(val label: String) {
    BORROWED("I Borrowed"),
    LENT("I Lent")
}

enum class CycleFrequency(val label: String) {
    MONTHLY("Monthly"),
    BIWEEKLY("Bi-weekly"),
    WEEKLY("Weekly")
}

enum class AppThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class BillStatus {
    PAID,
    DUE_SOON,
    OVERDUE,
    UPCOMING
}

data class Wallet(
    val id: Long = 0,
    val name: String,
    val type: WalletType,
    val initialBalanceMinor: Long = 0,
    val currentBalanceMinor: Long = 0,
    val colorHex: Long = 0xFF0284C7L,
    val iconKey: String = "wallet",
    val isArchived: Boolean = false
)

data class Category(
    val id: Long = 0,
    val name: String,
    val type: TransactionType,
    val iconKey: String,
    val colorHex: Long,
    val monthlyLimitMinor: Long? = null,
    val isDefault: Boolean = false,
    val isFavorite: Boolean = false
)

data class TransactionItem(
    val id: Long = 0,
    val type: TransactionType,
    val amountMinor: Long,
    val categoryId: Long?,
    val categoryName: String = "",
    val categoryIcon: String = "category",
    val categoryColorHex: Long = 0xFF64748BL,
    val walletId: Long,
    val walletName: String = "",
    val toWalletId: Long? = null,
    val toWalletName: String? = null,
    val recurringBillId: Long? = null,
    val note: String = "",
    val timestampMillis: Long = System.currentTimeMillis()
)

data class RecurringBill(
    val id: Long = 0,
    val name: String,
    val amountMinor: Long,
    val categoryId: Long,
    val categoryName: String = "",
    val categoryColorHex: Long = 0xFFE11D48L,
    val walletId: Long,
    val walletName: String = "",
    val dueDay: Int,
    val frequency: RepeatFrequency = RepeatFrequency.MONTHLY,
    val autoLog: Boolean = false,
    val reminderEnabled: Boolean = true,
    val lastPaidCycleKey: String? = null,
    val isPaidThisCycle: Boolean = false,
    val status: BillStatus = BillStatus.UPCOMING,
    val isActive: Boolean = true
)

data class SavingsGoal(
    val id: Long = 0,
    val name: String,
    val targetAmountMinor: Long,
    val savedAmountMinor: Long = 0,
    val colorHex: Long = 0xFF0284C7L,
    val targetDateMillis: Long? = null
) {
    val progress: Float
        get() = if (targetAmountMinor <= 0) 0f
        else (savedAmountMinor.toFloat() / targetAmountMinor.toFloat()).coerceIn(0f, 1f)
}

data class CommitteeItem(
    val id: Long = 0,
    val name: String,
    val monthlyAmountMinor: Long,
    val totalMembers: Int,
    val paidMonths: Int = 0,
    val payoutMonth: Int = 1,
    val payoutReceived: Boolean = false,
    val note: String = ""
) {
    val totalPoolMinor: Long get() = monthlyAmountMinor * totalMembers.coerceAtLeast(1)
    val totalPaidMinor: Long get() = monthlyAmountMinor * paidMonths.coerceAtLeast(0)
    val progress: Float
        get() = if (totalMembers <= 0) 0f
        else (paidMonths.toFloat() / totalMembers.toFloat()).coerceIn(0f, 1f)
}

data class DebtItem(
    val id: Long = 0,
    val personName: String,
    val type: DebtType,
    val totalAmountMinor: Long,
    val paidAmountMinor: Long = 0,
    val note: String = "",
    val dueDateMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val remainingMinor: Long get() = (totalAmountMinor - paidAmountMinor).coerceAtLeast(0)
    val isSettled: Boolean get() = remainingMinor == 0L
}

data class QuickTemplate(
    val id: Long = 0,
    val title: String,
    val type: TransactionType,
    val amountMinor: Long,
    val categoryId: Long,
    val walletId: Long,
    val iconKey: String = "flash"
)

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val currencyCode: String = "PKR",
    val cycleStartDay: Int = 1,
    val cycleFrequency: CycleFrequency = CycleFrequency.MONTHLY,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val dynamicColor: Boolean = false,
    val biometricLockEnabled: Boolean = false,
    val pinHash: String? = null,
    val dailyReminderEnabled: Boolean = true,
    val payYourselfFirstEnabled: Boolean = false,
    val payYourselfFirstPercent: Int = 10,
    val committeeEnabled: Boolean = false,
    val romanUrduEnabled: Boolean = false
)

data class DashboardSummary(
    val cycleLabel: String,
    val totalIncomeMinor: Long,
    val fixedExpensesMinor: Long,
    val dailyExpensesMinor: Long,
    val savingsMinor: Long,
    val remainingBalanceMinor: Long,
    val safeToSpendTodayMinor: Long,
    val spentTodayMinor: Long,
    val remainingDays: Int,
    val totalDays: Int,
    val spentRatio: Float,
    val pendingFixedBillsCount: Int,
    val pendingFixedBillsTotalMinor: Long
)

data class CategoryBreakdown(
    val categoryId: Long,
    val name: String,
    val colorHex: Long,
    val iconKey: String,
    val amountMinor: Long,
    val monthlyLimitMinor: Long?,
    val share: Float
)

data class MonthlyComparison(
    val label: String,
    val incomeMinor: Long,
    val expenseMinor: Long
)

data class DailySpending(
    val dayOfMonth: Int,
    val label: String,
    val amountMinor: Long
)

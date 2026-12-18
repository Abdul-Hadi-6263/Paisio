package com.paisatrack.app.data.local

import com.paisatrack.app.data.local.entity.CategoryEntity
import com.paisatrack.app.data.local.entity.QuickTemplateEntity
import com.paisatrack.app.data.local.entity.WalletEntity
import com.paisatrack.app.domain.model.TransactionType
import com.paisatrack.app.domain.model.WalletType

object SeedData {
    val defaultWallets = listOf(
        WalletEntity(id = 1, name = "Cash", type = WalletType.CASH.name, colorHex = 0xFF0F766EL, iconKey = "cash"),
        WalletEntity(id = 2, name = "Bank Account", type = WalletType.BANK.name, colorHex = 0xFF1D4ED8L, iconKey = "bank"),
        WalletEntity(id = 3, name = "JazzCash", type = WalletType.MOBILE_WALLET.name, colorHex = 0xFFDC2626L, iconKey = "phone"),
        WalletEntity(id = 4, name = "Easypaisa", type = WalletType.MOBILE_WALLET.name, colorHex = 0xFF16A34AL, iconKey = "phone")
    )

    val defaultCategories = listOf(
        // Income
        CategoryEntity(id = 1, name = "Salary", type = TransactionType.INCOME.name, iconKey = "work", colorHex = 0xFF059669L, isDefault = true, isFavorite = true),
        CategoryEntity(id = 2, name = "Business", type = TransactionType.INCOME.name, iconKey = "store", colorHex = 0xFF0D9488L, isDefault = true),
        CategoryEntity(id = 3, name = "Freelance", type = TransactionType.INCOME.name, iconKey = "laptop", colorHex = 0xFF2563EBL, isDefault = true),
        CategoryEntity(id = 4, name = "Bonus", type = TransactionType.INCOME.name, iconKey = "star", colorHex = 0xFFCA8A04L, isDefault = true),
        CategoryEntity(id = 5, name = "Side Income", type = TransactionType.INCOME.name, iconKey = "trending", colorHex = 0xFF7C3AEDL, isDefault = true),
        CategoryEntity(id = 6, name = "Gift", type = TransactionType.INCOME.name, iconKey = "gift", colorHex = 0xFFDB2777L, isDefault = true),
        CategoryEntity(id = 7, name = "Other Income", type = TransactionType.INCOME.name, iconKey = "wallet", colorHex = 0xFF64748BL, isDefault = true),

        // Fixed Expenses
        CategoryEntity(id = 10, name = "Rent", type = TransactionType.FIXED_EXPENSE.name, iconKey = "home", colorHex = 0xFFDC2626L, isDefault = true, isFavorite = true),
        CategoryEntity(id = 11, name = "Electricity & Gas", type = TransactionType.FIXED_EXPENSE.name, iconKey = "bolt", colorHex = 0xFFEA580CL, isDefault = true),
        CategoryEntity(id = 12, name = "Internet & Mobile", type = TransactionType.FIXED_EXPENSE.name, iconKey = "wifi", colorHex = 0xFF0284C7L, isDefault = true),
        CategoryEntity(id = 13, name = "Subscriptions", type = TransactionType.FIXED_EXPENSE.name, iconKey = "repeat", colorHex = 0xFF7C3AEDL, isDefault = true),
        CategoryEntity(id = 14, name = "Loan / EMI", type = TransactionType.FIXED_EXPENSE.name, iconKey = "bank", colorHex = 0xFF991B1BL, isDefault = true),
        CategoryEntity(id = 15, name = "School / Tuition", type = TransactionType.FIXED_EXPENSE.name, iconKey = "school", colorHex = 0xFF4F46E5L, isDefault = true),

        // Daily / Variable Expenses
        CategoryEntity(id = 20, name = "Food", type = TransactionType.DAILY_EXPENSE.name, iconKey = "restaurant", colorHex = 0xFFEF4444L, isDefault = true, isFavorite = true),
        CategoryEntity(id = 21, name = "Groceries", type = TransactionType.DAILY_EXPENSE.name, iconKey = "cart", colorHex = 0xFF16A34AL, isDefault = true, isFavorite = true),
        CategoryEntity(id = 22, name = "Fuel / Transport", type = TransactionType.DAILY_EXPENSE.name, iconKey = "fuel", colorHex = 0xFFF59E0BL, isDefault = true, isFavorite = true),
        CategoryEntity(id = 23, name = "Dining Out", type = TransactionType.DAILY_EXPENSE.name, iconKey = "coffee", colorHex = 0xFFD97706L, isDefault = true),
        CategoryEntity(id = 24, name = "Health", type = TransactionType.DAILY_EXPENSE.name, iconKey = "health", colorHex = 0xFFEC4899L, isDefault = true),
        CategoryEntity(id = 25, name = "Shopping", type = TransactionType.DAILY_EXPENSE.name, iconKey = "bag", colorHex = 0xFF8B5CF6L, isDefault = true),
        CategoryEntity(id = 26, name = "Entertainment", type = TransactionType.DAILY_EXPENSE.name, iconKey = "movie", colorHex = 0xFF06B6D4L, isDefault = true),
        CategoryEntity(id = 27, name = "Utilities", type = TransactionType.DAILY_EXPENSE.name, iconKey = "water", colorHex = 0xFF0EA5E9L, isDefault = true),
        CategoryEntity(id = 28, name = "Education", type = TransactionType.DAILY_EXPENSE.name, iconKey = "school", colorHex = 0xFF6366F1L, isDefault = true),
        CategoryEntity(id = 29, name = "Family", type = TransactionType.DAILY_EXPENSE.name, iconKey = "family", colorHex = 0xFFF43F5EL, isDefault = true),
        CategoryEntity(id = 30, name = "Misc", type = TransactionType.DAILY_EXPENSE.name, iconKey = "category", colorHex = 0xFF64748BL, isDefault = true),

        // Savings
        CategoryEntity(id = 40, name = "Savings Goal", type = TransactionType.SAVINGS.name, iconKey = "savings", colorHex = 0xFF10B981L, isDefault = true)
    )

    val defaultTemplates = listOf(
        QuickTemplateEntity(id = 1, title = "Chai", type = TransactionType.DAILY_EXPENSE.name, amountMinor = 250_00L, categoryId = 23, walletId = 1, iconKey = "coffee"),
        QuickTemplateEntity(id = 2, title = "Rickshaw / Bykea", type = TransactionType.DAILY_EXPENSE.name, amountMinor = 350_00L, categoryId = 22, walletId = 1, iconKey = "fuel"),
        QuickTemplateEntity(id = 3, title = "Lunch", type = TransactionType.DAILY_EXPENSE.name, amountMinor = 600_00L, categoryId = 20, walletId = 1, iconKey = "restaurant"),
        QuickTemplateEntity(id = 4, title = "Fuel", type = TransactionType.DAILY_EXPENSE.name, amountMinor = 2000_00L, categoryId = 22, walletId = 1, iconKey = "fuel"),
        QuickTemplateEntity(id = 5, title = "Groceries", type = TransactionType.DAILY_EXPENSE.name, amountMinor = 1500_00L, categoryId = 21, walletId = 1, iconKey = "cart")
    )
}

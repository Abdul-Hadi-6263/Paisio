package com.paisatrack.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "wallets")
data class WalletEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String,
    val initialBalanceMinor: Long = 0,
    val colorHex: Long = 0xFF0F766EL,
    val iconKey: String = "wallet",
    val isArchived: Boolean = false
)

@Entity(
    tableName = "categories",
    indices = [Index(value = ["type"])]
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String,
    val iconKey: String,
    val colorHex: Long,
    val monthlyLimitMinor: Long? = null,
    val isDefault: Boolean = false,
    val isFavorite: Boolean = false
)

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["walletId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["timestampMillis"]),
        Index(value = ["type"]),
        Index(value = ["walletId"]),
        Index(value = ["toWalletId"]),
        Index(value = ["categoryId"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val amountMinor: Long,
    val categoryId: Long?,
    val walletId: Long,
    val toWalletId: Long? = null,
    val recurringBillId: Long? = null,
    val note: String = "",
    val timestampMillis: Long
)

@Entity(
    tableName = "recurring_bills",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["walletId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["categoryId"]), Index(value = ["walletId"])]
)
data class RecurringBillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val amountMinor: Long,
    val categoryId: Long,
    val walletId: Long,
    val dueDay: Int,
    val frequency: String = "MONTHLY",
    val autoLog: Boolean = false,
    val reminderEnabled: Boolean = true,
    val lastPaidCycleKey: String? = null,
    val isActive: Boolean = true
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetAmountMinor: Long,
    val savedAmountMinor: Long = 0,
    val colorHex: Long = 0xFF10B981L,
    val targetDateMillis: Long? = null
)

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personName: String,
    val type: String,
    val totalAmountMinor: Long,
    val paidAmountMinor: Long = 0,
    val note: String = "",
    val dueDateMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "quick_templates")
data class QuickTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: String,
    val amountMinor: Long,
    val categoryId: Long,
    val walletId: Long,
    val iconKey: String = "flash"
)

@Entity(tableName = "committees")
data class CommitteeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val monthlyAmountMinor: Long,
    val totalMembers: Int,
    val paidMonths: Int = 0,
    val payoutMonth: Int = 1,
    val payoutReceived: Boolean = false,
    val note: String = ""
)

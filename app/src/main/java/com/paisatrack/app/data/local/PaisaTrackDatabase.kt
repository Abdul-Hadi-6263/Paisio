package com.paisatrack.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.paisatrack.app.data.local.dao.*
import com.paisatrack.app.data.local.entity.*

@Database(
    entities = [
        WalletEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        RecurringBillEntity::class,
        SavingsGoalEntity::class,
        DebtEntity::class,
        QuickTemplateEntity::class,
        CommitteeEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class PaisaTrackDatabase : RoomDatabase() {
    abstract fun walletDao(): WalletDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun recurringBillDao(): RecurringBillDao
    abstract fun savingsGoalDao(): SavingsGoalDao
    abstract fun debtDao(): DebtDao
    abstract fun quickTemplateDao(): QuickTemplateDao
    abstract fun committeeDao(): CommitteeDao

    companion object {
        const val DATABASE_NAME = "paisatrack.db"
    }
}

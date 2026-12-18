package com.paisatrack.app.data.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.paisatrack.app.core.currency.CurrencyFormatter
import com.paisatrack.app.data.local.PaisaTrackDatabase
import com.paisatrack.app.data.local.entity.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class BackupPayload(
    val version: Int = 1,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val wallets: List<WalletDto>,
    val categories: List<CategoryDto>,
    val transactions: List<TransactionDto>,
    val recurringBills: List<RecurringBillDto>,
    val savingsGoals: List<SavingsGoalDto>,
    val debts: List<DebtDto>,
    val quickTemplates: List<QuickTemplateDto>,
    val committees: List<CommitteeDto> = emptyList()
)

@Serializable
data class WalletDto(
    val id: Long, val name: String, val type: String,
    val initialBalanceMinor: Long, val colorHex: Long,
    val iconKey: String, val isArchived: Boolean
)

@Serializable
data class CategoryDto(
    val id: Long, val name: String, val type: String,
    val iconKey: String, val colorHex: Long,
    val monthlyLimitMinor: Long?, val isDefault: Boolean, val isFavorite: Boolean
)

@Serializable
data class TransactionDto(
    val id: Long, val type: String, val amountMinor: Long,
    val categoryId: Long?, val walletId: Long, val toWalletId: Long?,
    val recurringBillId: Long?, val note: String, val timestampMillis: Long
)

@Serializable
data class RecurringBillDto(
    val id: Long, val name: String, val amountMinor: Long,
    val categoryId: Long, val walletId: Long, val dueDay: Int,
    val frequency: String, val autoLog: Boolean, val reminderEnabled: Boolean,
    val lastPaidCycleKey: String?, val isActive: Boolean
)

@Serializable
data class SavingsGoalDto(
    val id: Long, val name: String, val targetAmountMinor: Long,
    val savedAmountMinor: Long, val colorHex: Long, val targetDateMillis: Long?
)

@Serializable
data class DebtDto(
    val id: Long, val personName: String, val type: String,
    val totalAmountMinor: Long, val paidAmountMinor: Long,
    val note: String, val dueDateMillis: Long?, val createdAtMillis: Long
)

@Serializable
data class QuickTemplateDto(
    val id: Long, val title: String, val type: String,
    val amountMinor: Long, val categoryId: Long, val walletId: Long, val iconKey: String
)

@Serializable
data class CommitteeDto(
    val id: Long, val name: String, val monthlyAmountMinor: Long,
    val totalMembers: Int, val paidMonths: Int, val payoutMonth: Int,
    val payoutReceived: Boolean, val note: String
)

@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: PaisaTrackDatabase
) {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    private fun exportsDir(): File = File(context.cacheDir, "exports").apply { mkdirs() }

    suspend fun exportJsonFile(): File = withContext(Dispatchers.IO) {
        val payload = BackupPayload(
            wallets = db.walletDao().getAll().map {
                WalletDto(it.id, it.name, it.type, it.initialBalanceMinor, it.colorHex, it.iconKey, it.isArchived)
            },
            categories = db.categoryDao().getAll().map {
                CategoryDto(it.id, it.name, it.type, it.iconKey, it.colorHex, it.monthlyLimitMinor, it.isDefault, it.isFavorite)
            },
            transactions = db.transactionDao().getAll().map {
                TransactionDto(it.id, it.type, it.amountMinor, it.categoryId, it.walletId, it.toWalletId, it.recurringBillId, it.note, it.timestampMillis)
            },
            recurringBills = db.recurringBillDao().getAll().map {
                RecurringBillDto(it.id, it.name, it.amountMinor, it.categoryId, it.walletId, it.dueDay, it.frequency, it.autoLog, it.reminderEnabled, it.lastPaidCycleKey, it.isActive)
            },
            savingsGoals = db.savingsGoalDao().getAll().map {
                SavingsGoalDto(it.id, it.name, it.targetAmountMinor, it.savedAmountMinor, it.colorHex, it.targetDateMillis)
            },
            debts = db.debtDao().getAll().map {
                DebtDto(it.id, it.personName, it.type, it.totalAmountMinor, it.paidAmountMinor, it.note, it.dueDateMillis, it.createdAtMillis)
            },
            quickTemplates = db.quickTemplateDao().getAll().map {
                QuickTemplateDto(it.id, it.title, it.type, it.amountMinor, it.categoryId, it.walletId, it.iconKey)
            },
            committees = db.committeeDao().getAll().map {
                CommitteeDto(it.id, it.name, it.monthlyAmountMinor, it.totalMembers, it.paidMonths, it.payoutMonth, it.payoutReceived, it.note)
            }
        )
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        val file = File(exportsDir(), "paisio_backup_$stamp.json")
        file.writeText(json.encodeToString(payload))
        file
    }

    suspend fun exportCsvFile(currencyCode: String): File = withContext(Dispatchers.IO) {
        val wallets = db.walletDao().getAll().associateBy { it.id }
        val categories = db.categoryDao().getAll().associateBy { it.id }
        val txs = db.transactionDao().getAll()
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

        val sb = StringBuilder()
        sb.appendLine("Date,Type,Amount,Currency,Category,Wallet,ToWallet,Note")
        txs.forEach { tx ->
            val date = sdf.format(Date(tx.timestampMillis))
            val amount = String.format(Locale.US, "%.2f", tx.amountMinor / 100.0)
            val cat = categories[tx.categoryId]?.name.orEmpty().replace(",", " ")
            val wallet = wallets[tx.walletId]?.name.orEmpty().replace(",", " ")
            val toWallet = tx.toWalletId?.let { wallets[it]?.name }.orEmpty().replace(",", " ")
            val note = tx.note.replace(",", " ").replace("\n", " ")
            sb.appendLine("$date,${tx.type},$amount,$currencyCode,$cat,$wallet,$toWallet,\"$note\"")
        }

        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        val file = File(exportsDir(), "paisio_transactions_$stamp.csv")
        file.writeText(sb.toString())
        file
    }

    suspend fun restoreFromUri(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: error("Could not read selected file")
            val payload = json.decodeFromString<BackupPayload>(raw)

            db.committeeDao().clearAll()
            db.quickTemplateDao().clearAll()
            db.recurringBillDao().clearAll()
            db.transactionDao().clearAll()
            db.debtDao().clearAll()
            db.savingsGoalDao().clearAll()
            db.categoryDao().clearAll()
            db.walletDao().clearAll()

            db.walletDao().insertAll(payload.wallets.map {
                WalletEntity(it.id, it.name, it.type, it.initialBalanceMinor, it.colorHex, it.iconKey, it.isArchived)
            })
            db.categoryDao().insertAll(payload.categories.map {
                CategoryEntity(it.id, it.name, it.type, it.iconKey, it.colorHex, it.monthlyLimitMinor, it.isDefault, it.isFavorite)
            })
            db.transactionDao().insertAll(payload.transactions.map {
                TransactionEntity(it.id, it.type, it.amountMinor, it.categoryId, it.walletId, it.toWalletId, it.recurringBillId, it.note, it.timestampMillis)
            })
            db.recurringBillDao().insertAll(payload.recurringBills.map {
                RecurringBillEntity(it.id, it.name, it.amountMinor, it.categoryId, it.walletId, it.dueDay, it.frequency, it.autoLog, it.reminderEnabled, it.lastPaidCycleKey, it.isActive)
            })
            db.savingsGoalDao().insertAll(payload.savingsGoals.map {
                SavingsGoalEntity(it.id, it.name, it.targetAmountMinor, it.savedAmountMinor, it.colorHex, it.targetDateMillis)
            })
            db.debtDao().insertAll(payload.debts.map {
                DebtEntity(it.id, it.personName, it.type, it.totalAmountMinor, it.paidAmountMinor, it.note, it.dueDateMillis, it.createdAtMillis)
            })
            db.quickTemplateDao().insertAll(payload.quickTemplates.map {
                QuickTemplateEntity(it.id, it.title, it.type, it.amountMinor, it.categoryId, it.walletId, it.iconKey)
            })
            db.committeeDao().insertAll(payload.committees.map {
                CommitteeEntity(it.id, it.name, it.monthlyAmountMinor, it.totalMembers, it.paidMonths, it.payoutMonth, it.payoutReceived, it.note)
            })
            payload.transactions.size
        }
    }

    fun shareFileIntent(file: File, mimeType: String, title: String): Intent {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}

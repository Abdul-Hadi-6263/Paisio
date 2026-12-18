package com.paisatrack.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.paisatrack.app.core.currency.CurrencyFormatter
import com.paisatrack.app.core.currency.SupportedCurrencies
import com.paisatrack.app.domain.model.Category
import com.paisatrack.app.domain.model.QuickTemplate
import com.paisatrack.app.domain.model.TransactionItem
import com.paisatrack.app.domain.model.TransactionType
import com.paisatrack.app.domain.model.Wallet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionBottomSheet(
    currencyCode: String,
    wallets: List<Wallet>,
    categories: List<Category>,
    templates: List<QuickTemplate>,
    initialType: TransactionType = TransactionType.DAILY_EXPENSE,
    editingItem: TransactionItem? = null,
    onDismiss: () -> Unit,
    onSave: (TransactionItem) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val currency = remember(currencyCode) { SupportedCurrencies.findByCode(currencyCode) }

    var selectedType by remember(editingItem, initialType) {
        mutableStateOf(editingItem?.type ?: initialType)
    }
    var amountInput by remember(editingItem) {
        mutableStateOf(
            editingItem?.let {
                val major = it.amountMinor / 100L
                val minor = it.amountMinor % 100L
                if (minor == 0L) major.toString() else "$major.${minor.toString().padStart(2, '0')}"
            } ?: ""
        )
    }
    val filteredCategories = remember(categories, selectedType) {
        when (selectedType) {
            TransactionType.TRANSFER -> emptyList()
            else -> categories.filter { it.type == selectedType }
        }
    }
    var selectedCategoryId by remember(editingItem, filteredCategories) {
        mutableStateOf(editingItem?.categoryId ?: filteredCategories.firstOrNull()?.id)
    }
    var selectedWalletId by remember(editingItem, wallets) {
        mutableStateOf(editingItem?.walletId ?: wallets.firstOrNull()?.id ?: 0L)
    }
    var toWalletId by remember(editingItem, wallets) {
        mutableStateOf(editingItem?.toWalletId ?: wallets.getOrNull(1)?.id ?: wallets.firstOrNull()?.id)
    }
    var note by remember(editingItem) { mutableStateOf(editingItem?.note.orEmpty()) }

    LaunchedEffect(selectedType, filteredCategories) {
        if (filteredCategories.none { it.id == selectedCategoryId }) {
            selectedCategoryId = filteredCategories.firstOrNull()?.id
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (editingItem == null) "Quick Add" else "Edit Transaction",
                style = MaterialTheme.typography.titleLarge
            )

            // Type selector tabs
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val types = listOf(
                    TransactionType.DAILY_EXPENSE,
                    TransactionType.FIXED_EXPENSE,
                    TransactionType.INCOME,
                    TransactionType.SAVINGS,
                    TransactionType.TRANSFER
                )
                items(types) { t ->
                    FilterChip(
                        selected = selectedType == t,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedType = t
                        },
                        label = { Text(t.label) }
                    )
                }
            }

            // Quick templates (only when creating a new entry)
            if (editingItem == null && templates.isNotEmpty() && selectedType == TransactionType.DAILY_EXPENSE) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(templates) { tpl ->
                        AssistChip(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                selectedType = tpl.type
                                selectedCategoryId = tpl.categoryId
                                selectedWalletId = tpl.walletId
                                amountInput = (tpl.amountMinor / 100L).toString()
                                note = tpl.title
                            },
                            label = { Text("${tpl.title} · ${CurrencyFormatter.format(tpl.amountMinor, currencyCode, false)}") }
                        )
                    }
                }
            }

            // Amount display
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = currency.symbol,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = amountInput.ifEmpty { "0" },
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Categories
            if (selectedType != TransactionType.TRANSFER && filteredCategories.isNotEmpty()) {
                Text("Category", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredCategories, key = { it.id }) { cat ->
                        val isSelected = selectedCategoryId == cat.id
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategoryId = cat.id },
                            label = { Text(cat.name) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(Color(cat.colorHex).copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = IconMapper.get(cat.iconKey),
                                        contentDescription = null,
                                        tint = Color(cat.colorHex),
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        )
                    }
                }
            }

            // Wallets
            Text(
                text = if (selectedType == TransactionType.TRANSFER) "From Wallet" else "Wallet / Account",
                style = MaterialTheme.typography.labelLarge
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(wallets, key = { it.id }) { wallet ->
                    FilterChip(
                        selected = selectedWalletId == wallet.id,
                        onClick = { selectedWalletId = wallet.id },
                        label = { Text(wallet.name) }
                    )
                }
            }

            if (selectedType == TransactionType.TRANSFER) {
                Text("To Wallet", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(wallets.filter { it.id != selectedWalletId }, key = { it.id }) { wallet ->
                        FilterChip(
                            selected = toWalletId == wallet.id,
                            onClick = { toWalletId = wallet.id },
                            label = { Text(wallet.name) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Fast numeric keypad
            CompactMoneyKeypad(
                onKey = { key ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    when (key) {
                        "DEL" -> if (amountInput.isNotEmpty()) amountInput = amountInput.dropLast(1)
                        "." -> if (!amountInput.contains(".")) amountInput = if (amountInput.isEmpty()) "0." else "$amountInput."
                        else -> {
                            val parts = amountInput.split(".")
                            if (parts.size == 2 && parts[1].length >= 2) return@CompactMoneyKeypad
                            if (amountInput.length < 11) {
                                amountInput = if (amountInput == "0") key else amountInput + key
                            }
                        }
                    }
                }
            )

            val parsedAmount = CurrencyFormatter.parseToMinorUnits(amountInput)
            val canSave = (parsedAmount != null && parsedAmount > 0L && selectedWalletId != 0L &&
                (selectedType != TransactionType.TRANSFER || (toWalletId != null && toWalletId != selectedWalletId)))

            Button(
                onClick = {
                    val amount = parsedAmount ?: return@Button
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSave(
                        TransactionItem(
                            id = editingItem?.id ?: 0L,
                            type = selectedType,
                            amountMinor = amount,
                            categoryId = if (selectedType == TransactionType.TRANSFER) null else selectedCategoryId,
                            walletId = selectedWalletId,
                            toWalletId = if (selectedType == TransactionType.TRANSFER) toWalletId else null,
                            recurringBillId = editingItem?.recurringBillId,
                            note = note,
                            timestampMillis = editingItem?.timestampMillis ?: System.currentTimeMillis()
                        )
                    )
                },
                enabled = canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (editingItem == null) "Save Transaction" else "Update Transaction")
            }
        }
    }
}

@Composable
private fun CompactMoneyKeypad(onKey: (String) -> Unit) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(".", "0", "DEL")
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { key ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onKey(key) },
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (key == "DEL") {
                                Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Backspace", modifier = Modifier.size(20.dp))
                            } else {
                                Text(key, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

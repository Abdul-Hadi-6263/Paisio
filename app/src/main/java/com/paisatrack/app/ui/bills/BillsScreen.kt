package com.paisatrack.app.ui.bills

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.paisatrack.app.core.currency.CurrencyFormatter
import com.paisatrack.app.domain.model.BillStatus
import com.paisatrack.app.domain.model.RecurringBill
import com.paisatrack.app.domain.model.TransactionType
import com.paisatrack.app.ui.MainUiState
import com.paisatrack.app.ui.theme.BrandAmber
import com.paisatrack.app.ui.theme.BrandGreen
import com.paisatrack.app.ui.theme.BrandRed

@Composable
fun BillsScreen(
    state: MainUiState,
    onTogglePaid: (RecurringBill) -> Unit,
    onSaveBill: (RecurringBill) -> Unit,
    onDeleteBill: (Long) -> Unit
) {
    val currency = state.preferences.currencyCode
    var showAddDialog by remember { mutableStateOf(false) }

    val totalFixed = state.recurringBills.sumOf { it.amountMinor }
    val paidFixed = state.recurringBills.filter { it.isPaidThisCycle }.sumOf { it.amountMinor }
    val remainingFixed = (totalFixed - paidFixed).coerceAtLeast(0L)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Fixed Bills", style = MaterialTheme.typography.headlineMedium)
            FilledTonalButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add Bill")
            }
        }

        // Summary strip
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BillSummaryCard("Total", CurrencyFormatter.format(totalFixed, currency, false), MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
            BillSummaryCard("Paid", CurrencyFormatter.format(paidFixed, currency, false), BrandGreen, Modifier.weight(1f))
            BillSummaryCard("Due", CurrencyFormatter.format(remainingFixed, currency, false), BrandRed, Modifier.weight(1f))
        }

        if (state.recurringBills.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.EventRepeat, contentDescription = null, modifier = Modifier.size(36.dp))
                    Text("No fixed bills added", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Add rent, electricity, internet, or subscriptions to track due dates.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 84.dp)
            ) {
                items(state.recurringBills, key = { it.id }) { bill ->
                    val (badgeText, badgeColor) = when (bill.status) {
                        BillStatus.PAID -> "Paid" to BrandGreen
                        BillStatus.OVERDUE -> "Overdue" to BrandRed
                        BillStatus.DUE_SOON -> "Due Soon" to BrandAmber
                        BillStatus.UPCOMING -> "Day ${bill.dueDay}" to MaterialTheme.colorScheme.primary
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(bill.name, style = MaterialTheme.typography.titleMedium)
                                    Box(
                                        modifier = Modifier
                                            .background(badgeColor.copy(alpha = 0.16f), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(badgeText, style = MaterialTheme.typography.labelMedium, color = badgeColor, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text(
                                    "${bill.categoryName} · ${bill.walletName} · Due day ${bill.dueDay}${if (bill.autoLog) " · Auto-log" else ""}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    CurrencyFormatter.format(bill.amountMinor, currency),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                if (bill.isPaidThisCycle) {
                                    OutlinedButton(onClick = { onTogglePaid(bill) }) {
                                        Text("Undo")
                                    }
                                } else {
                                    Button(onClick = { onTogglePaid(bill) }) {
                                        Text("Mark Paid")
                                    }
                                }
                                IconButton(onClick = { onDeleteBill(bill.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete bill", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddBillDialog(
            state = state,
            onDismiss = { showAddDialog = false },
            onSave = {
                onSaveBill(it)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun BillSummaryCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
private fun AddBillDialog(
    state: MainUiState,
    onDismiss: () -> Unit,
    onSave: (RecurringBill) -> Unit
) {
    val fixedCategories = remember(state.categories) {
        state.categories.filter { it.type == TransactionType.FIXED_EXPENSE }.ifEmpty { state.categories }
    }
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var dueDay by remember { mutableStateOf("5") }
    var autoLog by remember { mutableStateOf(false) }
    var reminder by remember { mutableStateOf(true) }
    var selectedCatId by remember { mutableStateOf(fixedCategories.firstOrNull()?.id ?: 0L) }
    var selectedWalletId by remember { mutableStateOf(state.wallets.firstOrNull()?.id ?: 0L) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Fixed Bill") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Bill Name (e.g., Rent)") }, singleLine = true)
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (${state.preferences.currencyCode})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = dueDay,
                    onValueChange = { dueDay = it.filter(Char::isDigit).take(2) },
                    label = { Text("Due Day of Month (1–28)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Auto-log on due date")
                    Switch(checked = autoLog, onCheckedChange = { autoLog = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Due date reminder")
                    Switch(checked = reminder, onCheckedChange = { reminder = it })
                }
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank() && (CurrencyFormatter.parseToMinorUnits(amount) ?: 0L) > 0L && selectedWalletId != 0L && selectedCatId != 0L,
                onClick = {
                    val minor = CurrencyFormatter.parseToMinorUnits(amount) ?: return@Button
                    val day = (dueDay.toIntOrNull() ?: 1).coerceIn(1, 28)
                    onSave(
                        RecurringBill(
                            name = name,
                            amountMinor = minor,
                            categoryId = selectedCatId,
                            walletId = selectedWalletId,
                            dueDay = day,
                            autoLog = autoLog,
                            reminderEnabled = reminder
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

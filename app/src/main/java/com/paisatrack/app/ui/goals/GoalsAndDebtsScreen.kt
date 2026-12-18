package com.paisatrack.app.ui.goals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.paisatrack.app.core.currency.CurrencyFormatter
import com.paisatrack.app.domain.model.CommitteeItem
import com.paisatrack.app.domain.model.DebtItem
import com.paisatrack.app.domain.model.DebtType
import com.paisatrack.app.domain.model.SavingsGoal
import com.paisatrack.app.ui.MainUiState
import com.paisatrack.app.ui.theme.BrandGreen
import com.paisatrack.app.ui.theme.BrandRed

@Composable
fun GoalsAndDebtsScreen(
    state: MainUiState,
    onBack: () -> Unit,
    onSaveGoal: (SavingsGoal) -> Unit,
    onContributeGoal: (Long, Long, Long) -> Unit,
    onDeleteGoal: (Long) -> Unit,
    onSaveCommittee: (CommitteeItem) -> Unit,
    onPayCommitteeMonth: (Long) -> Unit,
    onToggleCommitteePayout: (Long) -> Unit,
    onDeleteCommittee: (Long) -> Unit,
    onSaveDebt: (DebtItem) -> Unit,
    onRecordRepayment: (Long, Long) -> Unit,
    onDeleteDebt: (Long) -> Unit
) {
    val currency = state.preferences.currencyCode
    val showCommittees = state.preferences.committeeEnabled
    var tab by remember { mutableIntStateOf(0) }
    var showAddGoal by remember { mutableStateOf(false) }
    var showAddCommittee by remember { mutableStateOf(false) }
    var showAddDebt by remember { mutableStateOf(false) }
    var contributingGoal by remember { mutableStateOf<SavingsGoal?>(null) }
    var repayingDebt by remember { mutableStateOf<DebtItem?>(null) }

    val committeeTabIndex = if (showCommittees) 2 else -1

    LaunchedEffect(showCommittees) {
        if (!showCommittees && tab > 1) tab = 0
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
            Text("Savings & Debts", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            FilledTonalButton(
                onClick = {
                    when (tab) {
                        0 -> showAddGoal = true
                        1 -> showAddDebt = true
                        else -> showAddCommittee = true
                    }
                },
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(when (tab) { 0 -> "Goal"; 1 -> "Debt"; else -> "BC" })
            }
        }

        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Goals (${state.savingsGoals.size})") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Debts (${state.debts.size})") })
            if (showCommittees) {
                Tab(selected = tab == committeeTabIndex, onClick = { tab = committeeTabIndex }, text = { Text("BC (${state.committees.size})") })
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            when (tab) {
                0 -> {
                    if (state.savingsGoals.isEmpty()) {
                        item {
                            Text(
                                "Create a savings goal (Emergency Fund, Bike, Laptop) to track progress without counting it as spending.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(state.savingsGoals, key = { it.id }) { goal ->
                            val isDone = goal.progress >= 1f
                            val barColor = if (isDone) com.paisatrack.app.ui.theme.PakistanGreen else com.paisatrack.app.ui.theme.PrimaryBlue
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(goal.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                        if (isDone) {
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = com.paisatrack.app.ui.theme.PakistanGreen
                                            ) {
                                                Text(
                                                    "Completed",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                                )
                                            }
                                        } else {
                                            Text("${(goal.progress * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = com.paisatrack.app.ui.theme.PrimaryBlue)
                                        }
                                        IconButton(onClick = { onDeleteGoal(goal.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete goal")
                                        }
                                    }
                                    LinearProgressIndicator(
                                        progress = { goal.progress },
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                        color = barColor,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            "${CurrencyFormatter.format(goal.savedAmountMinor, currency, false)} / ${CurrencyFormatter.format(goal.targetAmountMinor, currency, false)}",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        FilledTonalButton(onClick = { contributingGoal = goal }) {
                                            Text("Add Money")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (state.debts.isEmpty()) {
                        item {
                            Text(
                                "Track money you borrowed or lent with partial repayment support.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(state.debts, key = { it.id }) { debt ->
                            val accent = if (debt.type == DebtType.LENT) BrandGreen else BrandRed
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(debt.personName, style = MaterialTheme.typography.titleMedium)
                                            Text(debt.type.label, style = MaterialTheme.typography.labelMedium, color = accent)
                                        }
                                        Text(
                                            if (debt.isSettled) "Settled" else CurrencyFormatter.format(debt.remainingMinor, currency, false),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (debt.isSettled) BrandGreen else accent
                                        )
                                    }
                                    if (debt.note.isNotBlank()) {
                                        Text(debt.note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                        if (!debt.isSettled) {
                                            TextButton(onClick = { repayingDebt = debt }) { Text("Record Payment") }
                                        }
                                        IconButton(onClick = { onDeleteDebt(debt.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete debt")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    if (state.committees.isEmpty()) {
                        item {
                            Text(
                                "Add a committee (BC) to track monthly installments, total pool, payout month, and whether you received it.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(state.committees, key = { it.id }) { bc ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(bc.name, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                "Pool: ${CurrencyFormatter.format(bc.totalPoolMinor, currency, false)} · Payout month ${bc.payoutMonth}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { onDeleteCommittee(bc.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete committee")
                                        }
                                    }
                                    LinearProgressIndicator(
                                        progress = { bc.progress },
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                                    )
                                    Text(
                                        "${bc.paidMonths} / ${bc.totalMembers} months paid (${CurrencyFormatter.format(bc.totalPaidMinor, currency, false)})",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (bc.paidMonths < bc.totalMembers) {
                                            FilledTonalButton(onClick = { onPayCommitteeMonth(bc.id) }) {
                                                Text("Log Month")
                                            }
                                        }
                                        FilterChip(
                                            selected = bc.payoutReceived,
                                            onClick = { onToggleCommitteePayout(bc.id) },
                                            label = { Text(if (bc.payoutReceived) "Payout Received" else "Mark Received") }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddGoal) {
        SimpleAmountDialog(
            title = "New Savings Goal",
            nameLabel = "Goal Name",
            amountLabel = "Target Amount ($currency)",
            onDismiss = { showAddGoal = false },
            onSave = { name, minor ->
                onSaveGoal(SavingsGoal(name = name, targetAmountMinor = minor))
                showAddGoal = false
            }
        )
    }

    if (showAddCommittee) {
        var name by remember { mutableStateOf("") }
        var monthly by remember { mutableStateOf("") }
        var members by remember { mutableStateOf("10") }
        var payoutMonth by remember { mutableStateOf("5") }
        AlertDialog(
            onDismissRequest = { showAddCommittee = false },
            title = { Text("New Committee (BC)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name (e.g., Office BC)") }, singleLine = true)
                    OutlinedTextField(
                        value = monthly,
                        onValueChange = { monthly = it },
                        label = { Text("Monthly Contribution ($currency)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = members,
                        onValueChange = { members = it.filter(Char::isDigit).take(2) },
                        label = { Text("Total Months / Members") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = payoutMonth,
                        onValueChange = { payoutMonth = it.filter(Char::isDigit).take(2) },
                        label = { Text("Your Payout Month") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = name.isNotBlank() && (CurrencyFormatter.parseToMinorUnits(monthly) ?: 0L) > 0L,
                    onClick = {
                        val minor = CurrencyFormatter.parseToMinorUnits(monthly) ?: return@Button
                        val total = (members.toIntOrNull() ?: 10).coerceAtLeast(2)
                        val payout = (payoutMonth.toIntOrNull() ?: 1).coerceIn(1, total)
                        onSaveCommittee(CommitteeItem(name = name, monthlyAmountMinor = minor, totalMembers = total, payoutMonth = payout))
                        showAddCommittee = false
                    }
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddCommittee = false }) { Text("Cancel") } }
        )
    }

    contributingGoal?.let { goal ->
        var amount by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { contributingGoal = null },
            title = { Text("Add to ${goal.name}") },
            text = {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    enabled = (CurrencyFormatter.parseToMinorUnits(amount) ?: 0L) > 0L && state.wallets.isNotEmpty(),
                    onClick = {
                        val minor = CurrencyFormatter.parseToMinorUnits(amount) ?: return@Button
                        onContributeGoal(goal.id, minor, state.wallets.first().id)
                        contributingGoal = null
                    }
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { contributingGoal = null }) { Text("Cancel") } }
        )
    }

    if (showAddDebt) {
        var person by remember { mutableStateOf("") }
        var amount by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        var type by remember { mutableStateOf(DebtType.BORROWED) }
        AlertDialog(
            onDismissRequest = { showAddDebt = false },
            title = { Text("New Debt / Loan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DebtType.entries.forEach { dt ->
                            FilterChip(selected = type == dt, onClick = { type = dt }, label = { Text(dt.label) })
                        }
                    }
                    OutlinedTextField(value = person, onValueChange = { person = it }, label = { Text("Person Name") }, singleLine = true)
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Amount ($currency)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note (optional)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    enabled = person.isNotBlank() && (CurrencyFormatter.parseToMinorUnits(amount) ?: 0L) > 0L,
                    onClick = {
                        val minor = CurrencyFormatter.parseToMinorUnits(amount) ?: return@Button
                        onSaveDebt(DebtItem(personName = person, type = type, totalAmountMinor = minor, note = note))
                        showAddDebt = false
                    }
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddDebt = false }) { Text("Cancel") } }
        )
    }

    repayingDebt?.let { debt ->
        var amount by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { repayingDebt = null },
            title = { Text("Repayment: ${debt.personName}") },
            text = {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    enabled = (CurrencyFormatter.parseToMinorUnits(amount) ?: 0L) > 0L,
                    onClick = {
                        val minor = CurrencyFormatter.parseToMinorUnits(amount) ?: return@Button
                        onRecordRepayment(debt.id, minor)
                        repayingDebt = null
                    }
                ) { Text("Record") }
            },
            dismissButton = { TextButton(onClick = { repayingDebt = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SimpleAmountDialog(
    title: String,
    nameLabel: String,
    amountLabel: String,
    onDismiss: () -> Unit,
    onSave: (String, Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(nameLabel) }, singleLine = true)
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text(amountLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank() && (CurrencyFormatter.parseToMinorUnits(amount) ?: 0L) > 0L,
                onClick = {
                    val minor = CurrencyFormatter.parseToMinorUnits(amount) ?: return@Button
                    onSave(name, minor)
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

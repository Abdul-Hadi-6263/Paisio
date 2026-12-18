package com.paisatrack.app.ui.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.paisatrack.app.core.currency.SupportedCurrencies
import com.paisatrack.app.domain.model.AppThemeMode
import com.paisatrack.app.domain.model.Category
import com.paisatrack.app.domain.model.CycleFrequency
import com.paisatrack.app.domain.model.TransactionType
import com.paisatrack.app.domain.model.Wallet
import com.paisatrack.app.domain.model.WalletType
import com.paisatrack.app.ui.MainUiState

@Composable
fun SettingsScreen(
    state: MainUiState,
    onBack: () -> Unit,
    onUpdateCurrency: (String) -> Unit,
    onUpdateCycleDay: (Int) -> Unit,
    onUpdateCycleFrequency: (CycleFrequency) -> Unit,
    onUpdateTheme: (AppThemeMode) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onToggleDailyReminder: (Boolean) -> Unit,
    onUpdatePayYourselfFirst: (Boolean, Int) -> Unit,
    onToggleCommittee: (Boolean) -> Unit,
    onToggleRomanUrdu: (Boolean) -> Unit,
    onSaveWallet: (Wallet) -> Unit,
    onSaveCategory: (Category) -> Unit,
    onExportJson: () -> Unit,
    onExportCsv: () -> Unit,
    onRestoreJson: (Uri) -> Unit
) {
    val prefs = state.preferences
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showAddWallet by remember { mutableStateOf(false) }
    var showAddCategory by remember { mutableStateOf(false) }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onRestoreJson(uri)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
            Text("Settings", style = MaterialTheme.typography.titleLarge)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("Preferences", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) }

            item {
                SettingsRow(
                    icon = Icons.Rounded.CurrencyExchange,
                    title = "Currency",
                    subtitle = SupportedCurrencies.findByCode(prefs.currencyCode).let { "${it.code} (${it.symbol}) · ${it.name}" },
                    onClick = { showCurrencyDialog = true }
                )
            }

            item {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Budget Cycle Mode", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CycleFrequency.entries.forEach { freq ->
                                FilterChip(
                                    selected = prefs.cycleFrequency == freq,
                                    onClick = { onUpdateCycleFrequency(freq) },
                                    label = { Text(freq.label) }
                                )
                            }
                        }
                        if (prefs.cycleFrequency == CycleFrequency.MONTHLY) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Payday Start", style = MaterialTheme.typography.bodyMedium)
                                Text("Day ${prefs.cycleStartDay}", color = MaterialTheme.colorScheme.primary)
                            }
                            Slider(
                                value = prefs.cycleStartDay.toFloat(),
                                onValueChange = { onUpdateCycleDay(it.toInt().coerceIn(1, 28)) },
                                valueRange = 1f..28f,
                                steps = 26
                            )
                        }
                    }
                }
            }

            item { Text("Smart Features", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) }

            item {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Pay Yourself First", style = MaterialTheme.typography.titleMedium)
                                Text("Prompt to save ${prefs.payYourselfFirstPercent}% on income", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = prefs.payYourselfFirstEnabled,
                                onCheckedChange = { onUpdatePayYourselfFirst(it, prefs.payYourselfFirstPercent) }
                            )
                        }
                        if (prefs.payYourselfFirstEnabled) {
                            Slider(
                                value = prefs.payYourselfFirstPercent.toFloat(),
                                onValueChange = { onUpdatePayYourselfFirst(true, it.toInt().coerceIn(5, 40)) },
                                valueRange = 5f..40f,
                                steps = 6
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Committee / BC Tracker", style = MaterialTheme.typography.titleMedium)
                                Text("Show BC tab inside Savings & Debts", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = prefs.committeeEnabled, onCheckedChange = onToggleCommittee)
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("9 PM Cash Check Reminder", style = MaterialTheme.typography.titleMedium)
                                Text("Daily nudge to log cash expenses", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = prefs.dailyReminderEnabled, onCheckedChange = onToggleDailyReminder)
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Roman Urdu Category Labels", style = MaterialTheme.typography.titleMedium)
                                Text("Kiraya, Bijli, Ration, Tankhwah", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = prefs.romanUrduEnabled, onCheckedChange = onToggleRomanUrdu)
                        }
                    }
                }
            }

            item { Text("Appearance & Security", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) }

            item {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Theme", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = prefs.themeMode == mode,
                                    onClick = { onUpdateTheme(mode) },
                                    label = { Text(mode.label) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Material You dynamic colors")
                            Switch(checked = prefs.dynamicColor, onCheckedChange = onToggleDynamicColor)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Biometric App Lock")
                            Switch(checked = prefs.biometricLockEnabled, onCheckedChange = onToggleBiometric)
                        }
                    }
                }
            }

            item { Text("Customize", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) }
            item { SettingsRow(Icons.Rounded.AccountBalanceWallet, "Add Wallet / Account", "${state.wallets.size} active", { showAddWallet = true }) }
            item { SettingsRow(Icons.Rounded.Category, "Add Custom Category", "${state.categories.size} total", { showAddCategory = true }) }

            item { Text("Offline Backup & Export", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) }
            item { SettingsRow(Icons.Rounded.FileDownload, "Export CSV (Excel)", "Share all transactions as CSV", onExportCsv) }
            item { SettingsRow(Icons.Rounded.Backup, "Backup Data (JSON)", "Create local backup file", onExportJson) }
            item {
                SettingsRow(
                    Icons.Rounded.Restore,
                    "Restore from JSON Backup",
                    "Replace local data from backup",
                    { restoreLauncher.launch(arrayOf("application/json", "*/*")) }
                )
            }
        }
    }

    if (showCurrencyDialog) {
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            title = { Text("Select Currency") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(SupportedCurrencies.all) { c ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onUpdateCurrency(c.code)
                                    showCurrencyDialog = false
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${c.symbol}  ", style = MaterialTheme.typography.titleMedium)
                            Text("${c.code} · ${c.name}", modifier = Modifier.weight(1f))
                            if (c.code == prefs.currencyCode) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCurrencyDialog = false }) { Text("Close") } }
        )
    }

    if (showAddWallet) {
        var name by remember { mutableStateOf("") }
        var walletType by remember { mutableStateOf(WalletType.BANK) }
        AlertDialog(
            onDismissRequest = { showAddWallet = false },
            title = { Text("Add Wallet") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Wallet Name (e.g., SadaPay)") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(WalletType.CASH, WalletType.BANK, WalletType.MOBILE_WALLET).forEach { t ->
                            FilterChip(selected = walletType == t, onClick = { walletType = t }, label = { Text(t.label) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = name.isNotBlank(),
                    onClick = {
                        onSaveWallet(
                            Wallet(
                                name = name,
                                type = walletType,
                                iconKey = when (walletType) {
                                    WalletType.CASH -> "cash"
                                    WalletType.BANK -> "bank"
                                    WalletType.MOBILE_WALLET -> "phone"
                                    WalletType.CARD -> "card"
                                }
                            )
                        )
                        showAddWallet = false
                    }
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddWallet = false }) { Text("Cancel") } }
        )
    }

    if (showAddCategory) {
        var name by remember { mutableStateOf("") }
        var type by remember { mutableStateOf(TransactionType.DAILY_EXPENSE) }
        AlertDialog(
            onDismissRequest = { showAddCategory = false },
            title = { Text("Add Custom Category") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Category Name") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(TransactionType.DAILY_EXPENSE, TransactionType.FIXED_EXPENSE, TransactionType.INCOME).forEach { t ->
                            FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t.label) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = name.isNotBlank(),
                    onClick = {
                        onSaveCategory(
                            Category(
                                name = name,
                                type = type,
                                iconKey = "category",
                                colorHex = 0xFF0284C7L
                            )
                        )
                        showAddCategory = false
                    }
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddCategory = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SettingsRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

package com.paisatrack.app.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.paisatrack.app.core.currency.SupportedCurrencies
import com.paisatrack.app.domain.model.CycleFrequency

@Composable
fun OnboardingScreen(
    onComplete: (
        currencyCode: String,
        cycleStartDay: Int,
        cycleFrequency: CycleFrequency,
        payYourselfFirstEnabled: Boolean,
        payYourselfFirstPercent: Int,
        committeeEnabled: Boolean,
        romanUrduEnabled: Boolean
    ) -> Unit
) {
    var selectedCurrency by remember { mutableStateOf("PKR") }
    var searchQuery by remember { mutableStateOf("") }
    var cycleFrequency by remember { mutableStateOf(CycleFrequency.MONTHLY) }
    var cycleStartDay by remember { mutableIntStateOf(1) }
    var payYourselfFirstEnabled by remember { mutableStateOf(false) }
    var payYourselfFirstPercent by remember { mutableIntStateOf(10) }
    var committeeEnabled by remember { mutableStateOf(false) }
    var romanUrduEnabled by remember { mutableStateOf(false) }

    val filteredCurrencies = remember(searchQuery) {
        if (searchQuery.isBlank()) SupportedCurrencies.all
        else SupportedCurrencies.all.filter {
            it.code.contains(searchQuery, ignoreCase = true) ||
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.country.contains(searchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { onComplete("PKR", 1, CycleFrequency.MONTHLY, false, 10, false, false) },
                        modifier = Modifier.weight(0.38f).height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Skip")
                    }
                    Button(
                        onClick = {
                            onComplete(
                                selectedCurrency,
                                cycleStartDay,
                                cycleFrequency,
                                payYourselfFirstEnabled,
                                payYourselfFirstPercent,
                                committeeEnabled,
                                romanUrduEnabled
                            )
                        },
                        modifier = Modifier.weight(0.62f).height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Get Started")
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    com.paisatrack.app.ui.components.PaisioWalletMark(
                        modifier = Modifier.width(42.dp).height(46.dp)
                    )
                    Column {
                        Text("Welcome to Paisio", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "Fast, private and 100% offline budgeting",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Cycle frequency and payday selector
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Budget cycle", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CycleFrequency.entries.forEach { freq ->
                                FilterChip(
                                    selected = cycleFrequency == freq,
                                    onClick = { cycleFrequency = freq },
                                    label = { Text(freq.label) }
                                )
                            }
                        }
                        if (cycleFrequency == CycleFrequency.MONTHLY) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Payday start", style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = if (cycleStartDay == 1) "1st of month" else "Day $cycleStartDay",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Slider(
                                value = cycleStartDay.toFloat(),
                                onValueChange = { cycleStartDay = it.toInt().coerceIn(1, 28) },
                                valueRange = 1f..28f,
                                steps = 26
                            )
                        } else {
                            Text(
                                "Great for students managing weekly or bi-weekly pocket money.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Optional features asked at setup
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Optional features", style = MaterialTheme.typography.titleMedium)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Pay Yourself First", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    "Prompt to save a % whenever income is logged",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = payYourselfFirstEnabled, onCheckedChange = { payYourselfFirstEnabled = it })
                        }

                        if (payYourselfFirstEnabled) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Auto-split suggestion", style = MaterialTheme.typography.bodyMedium)
                                Text("$payYourselfFirstPercent%", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = payYourselfFirstPercent.toFloat(),
                                onValueChange = { payYourselfFirstPercent = it.toInt().coerceIn(5, 40) },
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
                                Text("Committee / BC Tracker", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    "Track monthly committee contributions and payout month",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = committeeEnabled, onCheckedChange = { committeeEnabled = it })
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Roman Urdu Labels", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    "Show labels like Kiraya, Bijli, Ration, Tankhwah",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = romanUrduEnabled, onCheckedChange = { romanUrduEnabled = it })
                        }
                    }
                }
            }

            item {
                Text("Select your currency", style = MaterialTheme.typography.titleMedium)
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search PKR, USD, EUR, AED, SAR...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            items(filteredCurrencies, key = { it.code }) { currency ->
                val isSelected = currency.code == selectedCurrency
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { selectedCurrency = currency.code },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface,
                    tonalElevation = if (isSelected) 0.dp else 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currency.symbol,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${currency.code} · ${currency.name}", style = MaterialTheme.typography.titleMedium)
                            Text(
                                currency.country,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSelected) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

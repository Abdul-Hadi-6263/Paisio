package com.paisatrack.app.ui.analytics

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.paisatrack.app.core.currency.CurrencyFormatter
import com.paisatrack.app.ui.MainUiState
import com.paisatrack.app.ui.components.CategoryDonutChart
import com.paisatrack.app.ui.components.DailySpendingBarChart
import com.paisatrack.app.ui.components.MonthlyComparisonBarChart
import com.paisatrack.app.ui.theme.BrandGreen
import com.paisatrack.app.ui.theme.BrandRed

@Composable
fun AnalyticsScreen(state: MainUiState) {
    val currency = state.preferences.currencyCode

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Analytics & Insights", style = MaterialTheme.typography.headlineMedium)
            Text(
                state.cycle.label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Donut breakdown card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Spending by Category",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(Modifier.height(14.dp))
                    CategoryDonutChart(
                        items = state.categoryBreakdown,
                        modifier = Modifier.size(180.dp)
                    )
                }
            }
        }

        // 6-month Income vs Expense card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Last 6 Months", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            LegendDot("Income", BrandGreen)
                            LegendDot("Expense", BrandRed)
                        }
                    }
                    MonthlyComparisonBarChart(data = state.monthlyComparisons, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        // Daily spending bar chart
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Daily Spending Trend", style = MaterialTheme.typography.titleMedium)
                    DailySpendingBarChart(data = state.dailySpending, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        // Top categories list
        item {
            Text("Top Categories", style = MaterialTheme.typography.titleMedium)
        }

        if (state.categoryBreakdown.isEmpty()) {
            item {
                Text(
                    "Log expenses to see category breakdowns and spending insights.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(state.categoryBreakdown, key = { it.categoryId }) { item ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(item.colorHex)))
                            Spacer(Modifier.width(10.dp))
                            Text(item.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Text(
                                CurrencyFormatter.format(item.amountMinor, currency, false),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { item.share.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                            color = Color(item.colorHex),
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        val pct = (item.share * 100).toInt()
                        val overLimit = item.monthlyLimitMinor != null && item.amountMinor > item.monthlyLimitMinor
                        Text(
                            text = if (overLimit) "$pct% of spending · Over budget limit!" else "$pct% of total spending",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (overLimit) BrandRed else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(76.dp)) }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

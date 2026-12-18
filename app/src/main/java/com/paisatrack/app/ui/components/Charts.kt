package com.paisatrack.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.paisatrack.app.domain.model.CategoryBreakdown
import com.paisatrack.app.domain.model.DailySpending
import com.paisatrack.app.domain.model.MonthlyComparison
import com.paisatrack.app.ui.theme.BrandAmber
import com.paisatrack.app.ui.theme.BrandGreen
import com.paisatrack.app.ui.theme.BrandRed

@Composable
fun budgetHealthColor(spentRatio: Float): Color = when {
    spentRatio >= 0.90f -> BrandRed
    spentRatio >= 0.70f -> BrandAmber
    else -> MaterialTheme.colorScheme.primary
}

@Composable
fun BudgetProgressRing(
    spentRatio: Float,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 10.dp,
    centerLabel: String = "${(spentRatio * 100).toInt().coerceIn(0, 999)}%"
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val activeColor = budgetHealthColor(spentRatio)
    val animatedRatio by animateFloatAsState(
        targetValue = spentRatio.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "ring_sweep"
    )
    val sweep = animatedRatio * 360f

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (sweep > 0f) {
                drawArc(
                    color = activeColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = activeColor
            )
            Text(
                text = "budget used",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun CategoryDonutChart(
    items: List<CategoryBreakdown>,
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val total = items.sumOf { it.amountMinor }.coerceAtLeast(1L).toFloat()

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 28.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            val topLeft = Offset(inset, inset)

            if (items.isEmpty()) {
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx)
                )
                return@Canvas
            }

            var startAngle = -90f
            items.forEach { item ->
                val sweep = (item.amountMinor.toFloat() / total) * 360f
                if (sweep > 0.5f) {
                    drawArc(
                        color = Color(item.colorHex),
                        startAngle = startAngle,
                        sweepAngle = (sweep - 2f).coerceAtLeast(0.5f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                    )
                }
                startAngle += sweep
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${items.size}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "categories",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MonthlyComparisonBarChart(
    data: List<MonthlyComparison>,
    modifier: Modifier = Modifier
) {
    val maxVal = data.maxOfOrNull { maxOf(it.incomeMinor, it.expenseMinor) }?.coerceAtLeast(1L)?.toFloat() ?: 1f
    val incomeColor = BrandGreen
    val expenseColor = BrandRed
    val baselineColor = MaterialTheme.colorScheme.outline

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        ) {
            if (data.isEmpty()) return@Canvas
            val groupWidth = size.width / data.size
            val barWidth = (groupWidth * 0.28f).coerceAtMost(28f)
            val gap = 6f
            val chartHeight = size.height - 8f

            drawLine(
                color = baselineColor,
                start = Offset(0f, chartHeight),
                end = Offset(size.width, chartHeight),
                strokeWidth = 2f
            )

            data.forEachIndexed { idx, item ->
                val centerX = groupWidth * idx + groupWidth / 2f
                val incH = (item.incomeMinor.toFloat() / maxVal) * (chartHeight - 12f)
                val expH = (item.expenseMinor.toFloat() / maxVal) * (chartHeight - 12f)

                drawRoundRect(
                    color = incomeColor,
                    topLeft = Offset(centerX - barWidth - gap / 2f, chartHeight - incH),
                    size = Size(barWidth, incH.coerceAtLeast(3f)),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = expenseColor,
                    topLeft = Offset(centerX + gap / 2f, chartHeight - expH),
                    size = Size(barWidth, expH.coerceAtLeast(3f)),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            data.forEach {
                Text(
                    text = it.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun DailySpendingBarChart(
    data: List<DailySpending>,
    modifier: Modifier = Modifier
) {
    val maxVal = data.maxOfOrNull { it.amountMinor }?.coerceAtLeast(1L)?.toFloat() ?: 1f
    val barColor = MaterialTheme.colorScheme.primary
    val baselineColor = MaterialTheme.colorScheme.outline

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(120.dp)
    ) {
        if (data.isEmpty()) return@Canvas
        val slotW = size.width / data.size
        val barW = (slotW * 0.65f).coerceAtLeast(4f)
        val chartH = size.height - 6f

        drawLine(
            color = baselineColor,
            start = Offset(0f, chartH),
            end = Offset(size.width, chartH),
            strokeWidth = 2f
        )

        data.forEachIndexed { i, day ->
            val h = if (day.amountMinor > 0) (day.amountMinor.toFloat() / maxVal) * (chartH - 10f) else 0f
            if (h > 0f) {
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(i * slotW + (slotW - barW) / 2f, chartH - h),
                    size = Size(barW, h.coerceAtLeast(4f)),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }
    }
}

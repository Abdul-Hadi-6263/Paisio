package com.paisatrack.app.core.date

import com.paisatrack.app.domain.model.CycleFrequency
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

data class BudgetCycle(
    val startDate: LocalDate,
    val endDate: LocalDate,
    val startEpochMillis: Long,
    val endEpochMillis: Long,
    val label: String,
    val remainingDays: Int,
    val totalDays: Int
)

object CycleCalculator {
    private val monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy")
    private val shortRangeFormatter = DateTimeFormatter.ofPattern("d MMM")

    /**
     * Computes the active budget cycle for Monthly, Bi-weekly, or Weekly allowance mode.
     */
    fun getCycle(
        referenceDate: LocalDate = LocalDate.now(),
        cycleStartDay: Int = 1,
        frequency: CycleFrequency = CycleFrequency.MONTHLY,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): BudgetCycle {
        val (startDate, endDate, label) = when (frequency) {
            CycleFrequency.WEEKLY -> {
                val start = referenceDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val end = start.plusDays(6)
                Triple(start, end, "Week: ${start.format(shortRangeFormatter)} to ${end.format(shortRangeFormatter)}")
            }
            CycleFrequency.BIWEEKLY -> {
                val start = if (referenceDate.dayOfMonth <= 15) {
                    referenceDate.withDayOfMonth(1)
                } else {
                    referenceDate.withDayOfMonth(16)
                }
                val end = if (start.dayOfMonth == 1) start.withDayOfMonth(15)
                else start.withDayOfMonth(start.lengthOfMonth())
                Triple(start, end, "${start.format(shortRangeFormatter)} to ${end.format(shortRangeFormatter)}")
            }
            CycleFrequency.MONTHLY -> {
                val safeDay = cycleStartDay.coerceIn(1, 28)
                val start = if (referenceDate.dayOfMonth >= safeDay) {
                    referenceDate.withDayOfMonth(safeDay)
                } else {
                    val prevMonth = referenceDate.minusMonths(1)
                    prevMonth.withDayOfMonth(safeDay.coerceAtMost(prevMonth.lengthOfMonth()))
                }
                val end = start.plusMonths(1).minusDays(1)
                val text = if (safeDay == 1) {
                    YearMonth.from(start).format(monthYearFormatter)
                } else {
                    "${start.format(shortRangeFormatter)} to ${end.format(shortRangeFormatter)}"
                }
                Triple(start, end, text)
            }
        }

        val nextStart = endDate.plusDays(1)
        val startMillis = startDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val endMillis = nextStart.atStartOfDay(zoneId).toInstant().toEpochMilli() - 1L

        val today = LocalDate.now(zoneId)
        val totalDays = ChronoUnit.DAYS.between(startDate, endDate).toInt() + 1
        val remainingDays = when {
            today.isBefore(startDate) -> totalDays
            today.isAfter(endDate) -> 0
            else -> ChronoUnit.DAYS.between(today, endDate).toInt() + 1
        }

        return BudgetCycle(
            startDate = startDate,
            endDate = endDate,
            startEpochMillis = startMillis,
            endEpochMillis = endMillis,
            label = label,
            remainingDays = remainingDays,
            totalDays = totalDays
        )
    }

    fun getTodayRangeMillis(zoneId: ZoneId = ZoneId.systemDefault()): Pair<Long, Long> {
        val today = LocalDate.now(zoneId)
        val start = today.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val end = today.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1L
        return start to end
    }

    fun epochMillisToLocalDate(millis: Long, zoneId: ZoneId = ZoneId.systemDefault()): LocalDate =
        Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()
}

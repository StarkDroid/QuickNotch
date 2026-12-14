package com.starkdroid.quicknotch.calendar

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.todayIn
import kotlinx.datetime.toLocalDateTime


const val TICKER_LEAD_MS = 2 * 60 * 1000L

data class CalendarEvent(
    val id: String,
    val summary: String,
    val startMillis: Long,
    val endMillis: Long,
    val allDay: Boolean
) {
    fun isTickerLiveAt(nowMillis: Long): Boolean =
        !allDay &&
            startMillis - TICKER_LEAD_MS <= nowMillis &&
            endMillis > nowMillis
}

fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()

fun todayDate(
    timeZone: TimeZone = TimeZone.currentSystemDefault()
): LocalDate = Clock.System.todayIn(timeZone)

fun fetchFromMillis(
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
    today: LocalDate = Clock.System.todayIn(timeZone)
): Long = today.atStartOfDayIn(timeZone).toEpochMilliseconds()

data class CalendarDateGroup(
    val date: LocalDate,
    val count: Int,
    val isToday: Boolean
)

fun List<CalendarEvent>.todayUpcomingCount(
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
    today: LocalDate = Clock.System.todayIn(timeZone),
    nowMillis: Long = Clock.System.now().toEpochMilliseconds()
): Int = count { event ->
    Instant.fromEpochMilliseconds(event.startMillis)
        .toLocalDateTime(timeZone).date == today && event.endMillis >= nowMillis
}

fun List<CalendarEvent>.upcomingDateGroups(
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
    today: LocalDate = Clock.System.todayIn(timeZone),
    nowMillis: Long = Clock.System.now().toEpochMilliseconds(),
    maxDates: Int = 4
): List<CalendarDateGroup> {
    val upcoming = filter { it.endMillis >= nowMillis }
    return upcoming
        .groupBy { Instant.fromEpochMilliseconds(it.startMillis).toLocalDateTime(timeZone).date }
        .toList()
        .sortedBy { (date, _) -> date }
        .take(maxDates)
        .map { (date, events) -> CalendarDateGroup(date, events.size, date == today) }
}

fun parseEventMillis(value: String, allDay: Boolean): Long? = runCatching {
    if (allDay) {
        // An all-day start is a bare date; it means midnight local time.
        LocalDate.parse(value).atStartOfDayIn(TimeZone.currentSystemDefault()).toEpochMilliseconds()
    } else {
        // Google always includes seconds, but a value like `10:00+05:30` (no
        // seconds) is valid ISO-8601 that this parser rejects -- normalise
        // rather than silently dropping the event.
        val normalised = if (value.length >= 19 || !Regex("""T\d{2}:\d{2}[+-Z]""").containsMatchIn(value)) {
            value
        } else {
            value.replaceFirst(Regex("""(T\d{2}:\d{2})([+-Z])"""), "$1:00$2")
        }
        Instant.parse(normalised).toEpochMilliseconds()
    }
}.getOrNull()

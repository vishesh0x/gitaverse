package `in`.visheshraghuvanshi.gitaverse.domain.usecase

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime

/**
 * Today's date (as an epoch day), and again at each local midnight: screens that show "today" (the verse of the day,
 * today's count, the streak) move on by themselves when an open app passes midnight. It checks again at least every
 * 15 minutes, so a changed clock or time zone is noticed soon too.
 */
fun dayTicks(now: () -> ZonedDateTime = ZonedDateTime::now): Flow<Long> = flow {
    while (true) {
        val time = now()
        emit(time.toLocalDate().toEpochDay())
        val untilMidnight = Duration.between(time, time.toLocalDate().plusDays(1).atStartOfDay(time.zone)).toMillis()
        delay(untilMidnight.coerceIn(1_000, 15 * 60_000L) + 500)
    }
}.distinctUntilChanged()

/** [dayTicks] as dates. */
fun dateTicks(): Flow<LocalDate> = flow { dayTicks().collect { emit(LocalDate.ofEpochDay(it)) } }

package com.etologic.pointscorer.ui.common

import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
fun formatDateTime(epochMillis: Long, timeZone: TimeZone = TimeZone.currentSystemDefault()): String {
    val date = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(timeZone)
    fun Int.pad() = toString().padStart(2, '0')
    return "${date.day.pad()}/${date.month.number.pad()}/${date.year} ${date.hour.pad()}:${date.minute.pad()}"
}

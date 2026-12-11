package dev.ayahwaqfa

import java.time.Clock
import java.time.LocalDate
import kotlin.random.Random

internal data class Ayah(val id: String, val surah: String, val text: String, val reflection: String)
internal data class RepeatRequest(val id: String, val date: LocalDate)
internal data class Selection(val ayah: Ayah, val consumesRepeat: Boolean = false)

internal class ReminderPolicy(private val verses: List<Ayah>, private val random: Random = Random.Default) {
    fun tomorrow(id: String, clock: Clock) = RepeatRequest(id, LocalDate.now(clock).plusDays(1))

    fun select(clock: Clock, automatic: Boolean, request: RepeatRequest?, recent: List<String>): Selection {
        if (automatic && request != null && request.date <= LocalDate.now(clock)) {
            verses.firstOrNull { it.id == request.id }?.let { return Selection(it, true) }
        }
        val pool = verses.filterNot { it.id in recent || it.id == request?.id }
            .ifEmpty { verses.filterNot { it.id == request?.id } }
            .ifEmpty { verses }
        return Selection(pool.random(random), automatic && request != null &&
            request.date <= LocalDate.now(clock))
    }

    fun record(recent: List<String>, id: String) = (recent.filterNot { it == id } + id).takeLast(10)
}

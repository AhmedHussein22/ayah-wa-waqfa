package dev.ayahwaqfa

import org.junit.Assert.*
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class ReminderPolicyTest {
    private val ayah = Ayah("94:6", "الشرح", "نص", "وقفة")
    private val other = Ayah("2:45", "البقرة", "نص", "وقفة")
    private val policy = ReminderPolicy(listOf(ayah, other))
    private val beforeMidnight = clock("2026-12-11T21:59:00Z")
    private val afterMidnight = clock("2026-12-11T22:00:00Z")
    private fun clock(instant: String) = Clock.fixed(Instant.parse(instant), ZoneId.of("Africa/Cairo"))

    @Test fun schedulesByLocalCalendarAndSkipsSameDay() {
        val request = policy.tomorrow(ayah.id, beforeMidnight)
        assertEquals(LocalDate.parse("2026-12-12"), request.date)
        assertEquals(Selection(other), policy.select(beforeMidnight, true, request, emptyList()))
    }

    @Test fun returnsSameAyahAndReflectionWhenDueEvenIfRecentlySeen() {
        val request = policy.tomorrow(ayah.id, beforeMidnight)
        assertEquals(Selection(ayah, true), policy.select(afterMidnight, true, request, listOf(ayah.id)))
    }

    @Test fun catchesUpAfterReopeningAndManualPreviewDoesNotConsume() {
        val request = policy.tomorrow(ayah.id, beforeMidnight)
        val reopened = clock("2026-12-14T08:00:00Z")
        assertEquals(Selection(other), policy.select(reopened, false, request, emptyList()))
        assertEquals(Selection(ayah, true), policy.select(reopened, true, request, emptyList()))
    }

    @Test fun avoidsRecentVersesAndBoundsHistory() {
        assertEquals(Selection(other), policy.select(afterMidnight, true, null, listOf(ayah.id)))
        val recent = (1..10).map { it.toString() }
        assertEquals((2..10).map { it.toString() } + ayah.id, policy.record(recent, ayah.id))
    }

    @Test fun discardsUnavailableDueVerseAndShowsFallback() {
        val request = policy.tomorrow("1:2", beforeMidnight)
        val selection = policy.select(afterMidnight, true, request, listOf(other.id))
        assertEquals(Selection(ayah, true), selection)
    }

    @Test fun packagedCatalogHasTwoHundredUniqueCompleteEntries() {
        val rows = checkNotNull(javaClass.getResourceAsStream("/ayahs.tsv"))
            .bufferedReader().useLines { lines ->
                lines.filter { it.isNotBlank() && !it.startsWith("#") }.map { it.split('\t') }.toList()
            }
        assertEquals(200, rows.size)
        assertEquals(200, rows.map { it.first() }.toSet().size)
        assertTrue(rows.all { it.size == 4 && it.none(String::isBlank) })
    }
}

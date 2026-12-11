package dev.ayahwaqfa

import com.intellij.util.xmlb.XmlSerializer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ReminderStoreTest {
    @Test
    fun settingsAndRequestRoundTripThroughIdeXmlSerializer() {
        val store = ReminderStore()
        val request = RepeatRequest("94:6", LocalDate.parse("2026-12-11"))
        val modificationCount = store.stateModificationCount
        store.setInterval(60)
        store.schedule(request)
        assertTrue(store.stateModificationCount > modificationCount)

        val xml = XmlSerializer.serialize(store.state)
        val reopened = ReminderStore()
        reopened.loadState(XmlSerializer.deserialize(xml, ReminderStore.Data::class.java))
        assertEquals(60, reopened.state.interval)
        assertEquals(request, reopened.state.pending())

        val ayah = Ayah("94:6", "الشرح", "نص", "وقفة")
        reopened.shown(ReminderPolicy(listOf(ayah)), Selection(ayah, consumesRepeat = true))
        val afterDisplay = XmlSerializer.deserialize(
            XmlSerializer.serialize(reopened.state), ReminderStore.Data::class.java
        )
        assertNull(afterDisplay.pending())
        assertEquals(listOf(ayah.id), afterDisplay.recent)
    }
}

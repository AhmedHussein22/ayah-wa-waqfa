package dev.ayahwaqfa

import com.intellij.openapi.components.RoamingType
import com.intellij.openapi.components.SerializablePersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import java.time.LocalDate

@Service(Service.Level.APP)
@State(name = "AyahWaWaqfaState", storages = [Storage("ayah-wa-waqfa.xml", roamingType = RoamingType.DISABLED)])
internal class ReminderStore : SerializablePersistentStateComponent<ReminderStore.Data>(Data()) {
    data class Data(
        val interval: Int = 30,
        val repeatId: String? = null,
        val repeatDate: String? = null,
        val recent: List<String> = emptyList()
    ) {
        fun pending(): RepeatRequest? {
            val id = repeatId ?: return null
            val date = repeatDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: return null
            return RepeatRequest(id, date)
        }
    }

    fun setInterval(minutes: Int) = updateState { it.copy(interval = minutes) }
    fun schedule(request: RepeatRequest) =
        updateState { it.copy(repeatId = request.id, repeatDate = request.date.toString()) }

    fun shown(policy: ReminderPolicy, selection: Selection) = updateState {
        val recent = policy.record(it.recent, selection.ayah.id)
        if (selection.consumesRepeat) it.copy(recent = recent, repeatId = null, repeatDate = null)
        else it.copy(recent = recent)
    }
}

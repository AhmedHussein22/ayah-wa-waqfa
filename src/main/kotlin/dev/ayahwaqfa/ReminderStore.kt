package dev.ayahwaqfa

import com.intellij.openapi.components.BaseState
import com.intellij.openapi.components.RoamingType
import com.intellij.openapi.components.SimplePersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import java.time.LocalDate

@Service(Service.Level.APP)
@State(name = "AyahWaWaqfaState", storages = [Storage("ayah-wa-waqfa.xml", roamingType = RoamingType.DISABLED)])
internal class ReminderStore : SimplePersistentStateComponent<ReminderStore.Data>(Data()) {
    class Data : BaseState() {
        var interval by property(30)
        var repeatId by string()
        var repeatDate by string()
        var recent by list<String>()

        fun pending(): RepeatRequest? {
            val id = repeatId ?: return null
            val date = repeatDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: return null
            return RepeatRequest(id, date)
        }
    }

    fun setInterval(minutes: Int) {
        state.interval = minutes
    }

    fun schedule(request: RepeatRequest) {
        state.repeatId = request.id
        state.repeatDate = request.date.toString()
    }

    fun shown(policy: ReminderPolicy, selection: Selection) {
        state.recent = policy.record(state.recent, selection.ayah.id).toMutableList()
        if (selection.consumesRepeat) {
            state.repeatId = null
            state.repeatDate = null
        }
    }
}

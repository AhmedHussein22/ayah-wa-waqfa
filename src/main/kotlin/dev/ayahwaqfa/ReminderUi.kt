package dev.ayahwaqfa

import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.components.service
import com.intellij.openapi.options.Configurable
import com.intellij.openapi.project.DumbAwareAction
import java.awt.ComponentOrientation
import javax.swing.JComboBox
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.JPanel

internal class ShowNow : DumbAwareAction() {
    override fun actionPerformed(event: AnActionEvent) {
        event.project?.let { service<ReminderService>().show(it) }
    }
}

internal class ReminderSettings : Configurable {
    private val options = listOf(30, 60, 0)
    private var picker: JComboBox<String>? = null
    private val store get() = service<ReminderStore>()

    override fun getDisplayName() = "آية ووقفة"

    override fun createComponent(): JComponent {
        val combo = JComboBox(arrayOf("كل ٣٠ دقيقة", "كل ٦٠ دقيقة", "إيقاف التذكير"))
        picker = combo
        reset()
        return JPanel().apply {
            add(JLabel("التذكير التلقائي"))
            add(combo)
            applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT)
        }
    }

    override fun isModified() = picker?.let { options[it.selectedIndex] != store.state.interval } ?: false

    override fun apply() {
        val combo = picker ?: return
        store.setInterval(options[combo.selectedIndex])
        service<ReminderService>().refreshTimer()
    }

    override fun reset() {
        picker?.selectedIndex = options.indexOf(store.state.interval).coerceAtLeast(0)
    }

    override fun disposeUIResources() { picker = null }
}

package dev.ayahwaqfa

import com.intellij.notification.Notification
import com.intellij.notification.NotificationAction
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.notification.impl.NotificationFullContent
import com.intellij.openapi.Disposable
import com.intellij.openapi.application.EDT
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.startup.ProjectActivity
import com.intellij.openapi.wm.WindowManager
import com.intellij.openapi.util.text.StringUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Clock

@Service(Service.Level.APP)
internal class ReminderService(private val scope: CoroutineScope) : Disposable {
    private val store get() = service<ReminderStore>()
    private val policy = lazy {
        val verses = checkNotNull(javaClass.getResourceAsStream("/ayahs.tsv"))
            .bufferedReader(Charsets.UTF_8).useLines { lines ->
                lines.filter { it.isNotBlank() && !it.startsWith("#") }.map { line ->
                    val (id, surah, text, reflection) = line.split('\t', limit = 4)
                    Ayah(id, surah, text, reflection)
                }.toList()
            }
        ReminderPolicy(verses)
    }
    private var timer: Job? = null
    private var started = false

    fun start() {
        if (started) return
        started = true
        refreshTimer()
    }

    fun refreshTimer() {
        timer?.cancel()
        val interval = store.state.interval
        if (interval <= 0) return
        timer = scope.launch(Dispatchers.EDT) {
            while (isActive) {
                delay(interval * 60_000L)
                val projects = ProjectManager.getInstance().openProjects.filterNot { it.isDisposed }
                val windows = WindowManager.getInstance()
                val project = projects.firstOrNull { windows.getFrame(it)?.isActive == true }
                    ?: projects.firstOrNull()
                if (project != null) show(project, automatic = true)
            }
        }
    }

    fun show(project: Project, automatic: Boolean = false) {
        if (project.isDisposed) return
        val state = store.state
        val rules = policy.value
        val selection = rules.select(Clock.systemDefaultZone(), automatic, state.pending(), state.recent)
        val ayah = selection.ayah
        val text = StringUtil.escapeXmlEntities(ayah.text)
        val surah = StringUtil.escapeXmlEntities(ayah.surah)
        val reflection = StringUtil.escapeXmlEntities(ayah.reflection)
        val number = ayah.id.substringAfter(':').map { ('٠'.code + it.digitToInt()).toChar() }.joinToString("")
        val content = "<div dir='rtl' align='right'>﴿$text﴾<br>$surah · $number<br><b>وقفة مع الآية</b><br>$reflection</div>"
        val group = NotificationGroupManager.getInstance().getNotificationGroup("آية ووقفة")
        AyahNotification(content)
            .addAction(NotificationAction.createSimpleExpiring("رجّعلي الآية دي بكرة") {
                store.schedule(rules.tomorrow(ayah.id, Clock.systemDefaultZone()))
                group.createNotification(
                    "اتحفظت لبكرة", "هتشوف نفس الآية مع أول تذكير مستحق.", NotificationType.INFORMATION
                ).notify(project.takeUnless { it.isDisposed })
            }).notify(project)
        store.shown(rules, selection)
    }

    override fun dispose() { timer?.cancel() }
}

private class AyahNotification(content: String) :
    Notification("آية ووقفة", "آية ووقفة", content, NotificationType.INFORMATION), NotificationFullContent

internal class StartOnProjectOpen : ProjectActivity {
    override suspend fun execute(project: Project) {
        withContext(Dispatchers.EDT) { service<ReminderService>().start() }
    }
}

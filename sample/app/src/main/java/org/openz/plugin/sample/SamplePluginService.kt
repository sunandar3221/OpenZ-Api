package org.openz.plugin.sample

import android.os.SystemClock
import org.openz.plugin.IPlugin
import org.openz.plugin.IPluginHost
import java.io.File

/**
 * Minimal OpenZ plugin: two commands, one host callback each.
 *
 * Copy this file as a starting point. Keep [onCommand] fast; start a worker thread for
 * anything that takes more than a few milliseconds.
 */
class SamplePluginService : IPlugin.Stub() {

    private var host: IPluginHost? = null

    override fun apiVersion(): Int = 1

    override fun pluginName(): String = "Sample Plugin"

    override fun pluginDescription(): String = "Counts entries under a path and opens the first file"

    override fun commands(): Array<String> = arrayOf(
        "count\tCount entries",
        "open-first\tOpen first file"
    )

    override fun onLoad(host: IPluginHost?) {
        this.host = host
        host?.toast("Sample plugin loaded")
    }

    override fun onCommand(commandId: String?, path: String?) {
        val target = File(path ?: return)
        when (commandId) {
            "count" -> host?.toast(countReport(target))
            "open-first" -> openFirst(target)
            else -> host?.toast("Unknown command: $commandId")
        }
    }

    override fun destroy() {
        host = null
    }

    private fun countReport(target: File): String {
        val started = SystemClock.elapsedRealtime()
        val total = count(target)
        val elapsed = SystemClock.elapsedRealtime() - started
        return "${target.name}: $total entries (${elapsed}ms)"
    }

    private fun openFirst(target: File) {
        val first = if (target.isDirectory) target.listFiles()?.firstOrNull() else target
        if (first == null) {
            host?.toast("Nothing to open in ${target.name}")
            return
        }
        host?.openPath(first.absolutePath)
    }

    private fun count(file: File): Int {
        if (!file.isDirectory) return 1
        val children = file.listFiles() ?: return 0
        return children.sumOf { count(it) }
    }
}

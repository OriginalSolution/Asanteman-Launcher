package gh.asanteman.launcher

import android.app.Application
import android.content.Context
import java.io.File

/**
 * Writes the last uncaught exception where Settings can show it on the next launch.
 * The previous handler still runs, so Android can show its own crash dialog too.
 */
object CrashLog {
    private const val FILE = "last-crash.txt"
    private const val PENDING = "last-crash.pending"
    private const val MAX_CHARS = 12_000

    /** This handler never calls Process.killProcess or System.exit. */
    const val EXITS_PROCESS = false

    fun shouldShowOnLaunch(hasPendingCrash: Boolean, continued: Boolean): Boolean =
        hasPendingCrash && !continued

    fun install(app: Application) {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            write(app, format(thread.name, error))
            previous?.uncaughtException(thread, error)
        }
    }

    fun format(threadName: String, error: Throwable): String = buildString {
        append("thread=")
        append(threadName)
        append('\n')
        append(error.stackTraceToString())
    }.take(MAX_CHARS)

    fun write(context: Context, text: String) {
        try {
            context.openFileOutput(FILE, Context.MODE_PRIVATE).use { output ->
                output.write(text.take(MAX_CHARS).toByteArray())
            }
            context.openFileOutput(PENDING, Context.MODE_PRIVATE).use { it.write(byteArrayOf(1)) }
        } catch (_: Exception) {
        }
    }

    fun read(context: Context): String? = try {
        val file = File(context.filesDir, FILE)
        if (!file.exists()) null else file.readText().take(MAX_CHARS).takeIf { it.isNotBlank() }
    } catch (_: Exception) {
        null
    }

    fun readPending(context: Context): String? {
        val pending = File(context.filesDir, PENDING)
        if (!pending.exists()) return null
        return read(context)
    }

    fun acknowledge(context: Context) {
        File(context.filesDir, PENDING).delete()
    }
}

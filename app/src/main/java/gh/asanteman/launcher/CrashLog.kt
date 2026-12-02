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
    private const val MAX_CHARS = 12_000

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
        } catch (_: Exception) {
        }
    }

    fun read(context: Context): String? = try {
        val file = File(context.filesDir, FILE)
        if (!file.exists()) null else file.readText().take(MAX_CHARS).takeIf { it.isNotBlank() }
    } catch (_: Exception) {
        null
    }
}

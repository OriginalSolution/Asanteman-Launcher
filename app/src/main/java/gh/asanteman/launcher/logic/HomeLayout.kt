package gh.asanteman.launcher.logic

/**
 * Ordered home icons plus five dock slots. Encoded as lines so the format can
 * be unit-tested without an Android JSON library.
 *
 * H <package> <class>
 * D0 <package> <class>
 */
object HomeLayout {
    fun move(home: List<AppKey>, from: Int, to: Int): List<AppKey> {
        if (from !in home.indices) return home
        val items = home.toMutableList()
        val item = items.removeAt(from)
        val dest = to.coerceIn(0, items.size)
        items.add(dest, item)
        return items
    }

    fun add(home: List<AppKey>, key: AppKey): List<AppKey> =
        if (key in home) home else home + key

    fun remove(home: List<AppKey>, key: AppKey): List<AppKey> =
        home.filterNot { it == key }

    fun pin(dock: List<AppKey?>, slot: Int, key: AppKey): List<AppKey?> {
        val slots = normalize(dock).toMutableList()
        if (slot !in slots.indices) return slots
        val existing = slots.indexOf(key)
        if (existing == slot) return slots
        if (existing >= 0) {
            val displaced = slots[slot]
            slots[slot] = key
            slots[existing] = displaced
            return slots
        }
        slots[slot] = key
        return slots
    }

    fun swapDock(dock: List<AppKey?>, from: Int, to: Int): List<AppKey?> {
        val slots = normalize(dock).toMutableList()
        if (from !in slots.indices || to !in slots.indices || from == to) return slots
        val tmp = slots[from]
        slots[from] = slots[to]
        slots[to] = tmp
        return slots
    }

    fun clearSlot(dock: List<AppKey?>, slot: Int): List<AppKey?> {
        val slots = normalize(dock).toMutableList()
        if (slot in slots.indices) slots[slot] = null
        return slots
    }

    fun clearMissing(
        home: List<AppKey>,
        dock: List<AppKey?>,
        installed: Set<AppKey>,
    ): Pair<List<AppKey>, List<AppKey?>> {
        return home.filter { it in installed } to normalize(dock).map { key ->
            if (key != null && key in installed) key else null
        }
    }

    fun seedDock(apps: List<AppKey>): List<AppKey?> {
        val used = LinkedHashSet<AppKey>()
        fun pick(predicate: (AppKey) -> Boolean): AppKey? =
            apps.firstOrNull { it !in used && predicate(it) }?.also { used += it }

        val slots = MutableList<AppKey?>(DOCK_SLOTS) { null }
        slots[0] = pick { key ->
            val name = key.packageName
            "dialer" in name || name.endsWith(".phone") || name.endsWith(".contacts")
        }
        slots[1] = pick { key ->
            val name = key.packageName
            "messaging" in name || "mms" in name || name.endsWith(".sms")
        }
        slots[2] = pick { "camera" in it.packageName }
        slots[3] = pick { key ->
            val name = key.packageName
            "chrome" in name || "browser" in name || "firefox" in name
        }
        slots[4] = pick { it.packageName == "com.android.settings" }
        for (index in slots.indices) {
            if (slots[index] == null) {
                val next = apps.firstOrNull { it !in used } ?: break
                used += next
                slots[index] = next
            }
        }
        return slots
    }

    fun encode(home: List<AppKey>, dock: List<AppKey?>): String = buildString {
        home.forEach { key ->
            append('H')
            append('\t')
            append(key.packageName)
            append('\t')
            append(key.className)
            append('\t')
            append(key.userSerial)
            append('\n')
        }
        normalize(dock).forEachIndexed { index, key ->
            if (key != null) {
                append('D')
                append(index)
                append('\t')
                append(key.packageName)
                append('\t')
                append(key.className)
                append('\t')
                append(key.userSerial)
                append('\n')
            }
        }
    }

    fun decode(raw: String?): Pair<List<AppKey>, List<AppKey?>> {
        if (raw.isNullOrBlank()) return emptyList<AppKey>() to List(DOCK_SLOTS) { null }
        val home = mutableListOf<AppKey>()
        val dock = MutableList<AppKey?>(DOCK_SLOTS) { null }
        raw.lineSequence().forEach { line ->
            if (line.isBlank()) return@forEach
            val parts = line.split('\t')
            if (parts.size < 3) return@forEach
            val serial = parts.getOrNull(3)?.toLongOrNull() ?: 0L
            val key = AppKey.parse(parts[1], parts[2], serial) ?: return@forEach
            when {
                parts[0] == "H" -> home += key
                parts[0].length == 2 && parts[0][0] == 'D' -> {
                    val slot = parts[0][1].digitToIntOrNull() ?: return@forEach
                    if (slot in 0 until DOCK_SLOTS) dock[slot] = key
                }
            }
        }
        return home to dock
    }

    fun normalize(dock: List<AppKey?>): List<AppKey?> {
        val slots = dock.take(DOCK_SLOTS).toMutableList()
        while (slots.size < DOCK_SLOTS) slots += null
        return slots
    }

    const val DOCK_SLOTS = 5
}

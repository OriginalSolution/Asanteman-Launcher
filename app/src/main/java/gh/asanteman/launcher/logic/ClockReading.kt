package gh.asanteman.launcher.logic

data class ClockReading(
    val digits: String,
    val suffix: String,
) {
    init {
        require(digits.length == 4 && digits.all { it.isDigit() })
    }
}

fun clockReading(hour24: Int, minute: Int, is24Hour: Boolean): ClockReading {
    val hour = hour24.mod(24)
    val min = minute.mod(60)
    val shown = if (is24Hour) {
        hour
    } else {
        val twelve = hour % 12
        if (twelve == 0) 12 else twelve
    }
    val digits = shown.toString().padStart(2, '0') + min.toString().padStart(2, '0')
    val suffix = when {
        is24Hour -> ""
        hour < 12 -> "AM"
        else -> "PM"
    }
    return ClockReading(digits, suffix)
}

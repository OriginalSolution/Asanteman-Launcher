package gh.asanteman.launcher.badge

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class BadgeStore {
    private val countsState = MutableStateFlow<Map<String, Int>>(emptyMap())
    val counts: StateFlow<Map<String, Int>> = countsState.asStateFlow()

    fun set(counts: Map<String, Int>) {
        if (countsState.value == counts) return
        countsState.value = counts
    }
}

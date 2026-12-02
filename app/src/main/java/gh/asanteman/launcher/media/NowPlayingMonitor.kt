package gh.asanteman.launcher.media

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import gh.asanteman.launcher.badge.AsantemanNotificationListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NowPlaying(
    val title: String,
    val artist: String,
    val playing: Boolean,
)

/**
 * Reads the active media session. Android only allows this for an enabled
 * notification listener, so a missing permission leaves the flow empty and the
 * card stays a placeholder. Album artwork is ignored on purpose.
 */
class NowPlayingMonitor(context: Context) {
    private val appContext = context.applicationContext
    private val component = ComponentName(appContext, AsantemanNotificationListener::class.java)
    private val state = MutableStateFlow<NowPlaying?>(null)
    val nowPlaying: StateFlow<NowPlaying?> = state.asStateFlow()

    private var listening = false
    private var controllers: List<MediaController> = emptyList()
    private var active: MediaController? = null

    private val sessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { list ->
        bind(list.orEmpty())
    }

    private val callback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(playbackState: PlaybackState?) = publish()

        override fun onMetadataChanged(metadata: MediaMetadata?) = publish()

        override fun onSessionDestroyed() {
            refresh()
        }
    }

    fun refresh() {
        val manager = appContext.getSystemService(MediaSessionManager::class.java) ?: return
        try {
            if (!listening) {
                manager.addOnActiveSessionsChangedListener(sessionsListener, component)
                listening = true
            }
            bind(manager.getActiveSessions(component))
        } catch (_: SecurityException) {
            state.value = null
            active = null
        }
    }

    fun toggle() {
        val controller = active ?: return
        val playing = controller.playbackState?.state == PlaybackState.STATE_PLAYING
        if (playing) controller.transportControls.pause() else controller.transportControls.play()
    }

    fun skip(next: Boolean) {
        val controls = active?.transportControls ?: return
        if (next) controls.skipToNext() else controls.skipToPrevious()
    }

    private fun bind(list: List<MediaController>) {
        if (list != controllers) {
            controllers.forEach { it.unregisterCallback(callback) }
            controllers = list
            controllers.forEach { it.registerCallback(callback) }
        }
        publish()
    }

    private fun publish() {
        val playing = controllers.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING }
        val controller = playing ?: controllers.firstOrNull()
        active = controller
        if (controller == null) {
            if (state.value != null) state.value = null
            return
        }
        val metadata = controller.metadata
        val next = NowPlaying(
            title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty(),
            artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST).orEmpty(),
            playing = controller.playbackState?.state == PlaybackState.STATE_PLAYING,
        )
        if (state.value != next) state.value = next
    }
}

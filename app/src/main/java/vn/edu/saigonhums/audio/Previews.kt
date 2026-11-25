package vn.edu.saigonhums.audio

import android.content.Context
import android.media.MediaPlayer
import vn.edu.saigonhums.R
import vn.edu.saigonhums.data.Sound

val previewResources = mapOf(
    Sound.BICYCLE_BELL to R.raw.bicycle_bell,
    Sound.RAIN_ON_TIN to R.raw.rain_on_tin,
)

class PreviewPlayer(private val context: Context, private val onChange: () -> Unit) {
    var playing: Sound? = null
        private set
    var failed: Sound? = null
        private set
    private var player: MediaPlayer? = null

    fun toggle(sound: Sound) {
        val wasPlaying = playing == sound
        stop()
        if (wasPlaying) return
        val resource = previewResources[sound] ?: return
        try {
            val next = MediaPlayer.create(context, resource)
            if (next == null) {
                fail(sound)
                return
            }
            player = next
            next.setOnCompletionListener { if (it === player) stop() }
            next.setOnErrorListener { source, _, _ ->
                if (source === player) fail(sound)
                true
            }
            next.start()
            playing = sound
            onChange()
        } catch (_: IllegalStateException) {
            fail(sound)
        }
    }

    fun stop() {
        val previous = player
        player = null
        previous?.release()
        playing = null
        failed = null
        onChange()
    }

    private fun fail(sound: Sound) {
        stop()
        failed = sound
        onChange()
    }
}

package vn.edu.saigonhums.audio

import android.content.Context
import android.media.MediaPlayer
import vn.edu.saigonhums.R
import vn.edu.saigonhums.data.Sound

val previewResources = mapOf(
    Sound.BICYCLE_BELL to R.raw.bicycle_bell,
    Sound.COFFEE_DRIPS to R.raw.coffee_drips,
    Sound.NOON_FAN to R.raw.noon_fan,
    Sound.RAIN_ON_TIN to R.raw.rain_on_tin,
    Sound.RIVER_WATER to R.raw.river_water,
    Sound.NIGHT_CRICKETS to R.raw.night_crickets,
)

class PreviewPlayer(
    private val context: Context,
    private val onChange: () -> Unit,
    private val createPlayer: (Context, Int) -> MediaPlayer? = MediaPlayer::create,
) {
    var playing: Sound? = null
        private set
    var failed: Sound? = null
        private set
    private var player: MediaPlayer? = null
    val positionMs get() = player?.currentPosition ?: 0

    fun seekTo(positionMs: Int) {
        player?.let { it.seekTo(positionMs.coerceIn(0, it.duration)) }
    }

    fun toggle(sound: Sound) {
        val wasPlaying = playing == sound
        stop()
        if (wasPlaying) return
        val resource = previewResources[sound] ?: return
        try {
            val next = createPlayer(context, resource)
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

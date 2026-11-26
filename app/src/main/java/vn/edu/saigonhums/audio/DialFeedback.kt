package vn.edu.saigonhums.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.provider.Settings
import vn.edu.saigonhums.R

/** One quiet detent for the two map controls. Exhibition recordings use a separate player. */
internal class DialFeedback(private val context: Context) {
    private val audio = context.getSystemService(AudioManager::class.java)
    private val pool = SoundPool.Builder().setMaxStreams(1).setAudioAttributes(
        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
    ).build()
    private var ready = false
    private val sample: Int

    init {
        pool.setOnLoadCompleteListener { _, _, status -> ready = status == 0 }
        sample = pool.load(context, R.raw.dial_click, 1)
    }

    fun click() {
        if (ready && audio.ringerMode == AudioManager.RINGER_MODE_NORMAL &&
            Settings.System.getInt(context.contentResolver, Settings.System.SOUND_EFFECTS_ENABLED, 0) != 0) {
            pool.play(sample, 0.35f, 0.35f, 0, 0, 1f)
        }
    }

    fun release() {
        ready = false
        pool.release()
    }
}

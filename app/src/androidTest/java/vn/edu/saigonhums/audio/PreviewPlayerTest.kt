package vn.edu.saigonhums.audio

import android.media.MediaPlayer
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import vn.edu.saigonhums.data.Sound

class PreviewPlayerTest {
    @Test fun allSixSoundscapesMatchTheirClocksAndCompleteAfterSeeking() {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val finished = java.util.concurrent.CountDownLatch(1)
        var waiting = false
        lateinit var player: PreviewPlayer
        instrument.runOnMainSync {
            player = PreviewPlayer(instrument.targetContext, {
                if (waiting && player.playing == null) finished.countDown()
            }) { context, resource ->
                val media = MediaPlayer.create(context, resource)
                val sound = previewResources.entries.single { it.value == resource }.key
                assertEquals(sound.seconds * 1000, media.duration)
                media
            }
            for (sound in Sound.entries) {
                player.toggle(sound)
                assertEquals(sound, player.playing)
            }
            waiting = true
            player.seekTo(Sound.NIGHT_CRICKETS.seconds * 1000 - 650)
        }
        try {
            assertTrue(finished.await(6, java.util.concurrent.TimeUnit.SECONDS))
            instrument.runOnMainSync { assertNull(player.failed) }
        } finally {
            instrument.runOnMainSync { player.stop() }
        }
    }

    @Test fun creationFailureAllowsRetryWithTheSameSound() {
        val instrument = InstrumentationRegistry.getInstrumentation()
        instrument.runOnMainSync {
            var attempts = 0
            val player = PreviewPlayer(instrument.targetContext, {}) { context, resource ->
                if (++attempts == 1) null else MediaPlayer.create(context, resource)
            }
            try {
                player.toggle(Sound.COFFEE_DRIPS)
                assertNull(player.playing)
                assertEquals(Sound.COFFEE_DRIPS, player.failed)
                player.toggle(Sound.COFFEE_DRIPS)
                assertNull(player.failed)
                assertEquals(Sound.COFFEE_DRIPS, player.playing)
            } finally {
                player.stop()
            }
        }
    }
}

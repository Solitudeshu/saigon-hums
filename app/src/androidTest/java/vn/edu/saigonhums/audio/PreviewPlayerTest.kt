package vn.edu.saigonhums.audio

import android.media.MediaPlayer
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import vn.edu.saigonhums.data.Sound

class PreviewPlayerTest {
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

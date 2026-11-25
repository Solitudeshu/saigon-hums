package vn.edu.saigonhums

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import vn.edu.saigonhums.audio.PreviewPlayer
import vn.edu.saigonhums.audio.previewResources
import vn.edu.saigonhums.data.Exhibition
import vn.edu.saigonhums.data.Sound

class MainActivity : Activity() {
    private val player = PreviewPlayer(this, ::updateButtons)
    private val buttons = mutableMapOf<Sound, Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        findViewById<View>(R.id.page).setOnApplyWindowInsetsListener { view, insets ->
            @Suppress("DEPRECATION")
            view.setPadding(insets.systemWindowInsetLeft, insets.systemWindowInsetTop,
                insets.systemWindowInsetRight, insets.systemWindowInsetBottom)
            insets
        }
        val container = findViewById<LinearLayout>(R.id.previews)
        for (zone in Exhibition.zones) {
            for (point in zone.exhibits) {
                val sound = point.sound ?: continue
                if (sound !in previewResources) continue
                val card = layoutInflater.inflate(R.layout.preview_card, container, false)
                card.findViewById<TextView>(R.id.location).text = getString(R.string.location, point.id, zone.name)
                card.findViewById<TextView>(R.id.station_name).text = point.name
                card.findViewById<TextView>(R.id.description).text = point.description
                val button = card.findViewById<Button>(R.id.listen)
                button.setOnClickListener { player.toggle(sound) }
                buttons[sound] = button
                container.addView(card)
            }
        }
        updateButtons()
    }

    private fun updateButtons() {
        for ((sound, button) in buttons) {
            button.setText(when (sound) {
                player.playing -> R.string.stop
                player.failed -> R.string.retry
                else -> R.string.listen
            })
            button.contentDescription = getString(R.string.audio_action, button.text, sound.stationName)
        }
    }

    override fun onPause() {
        player.stop()
        super.onPause()
    }
}

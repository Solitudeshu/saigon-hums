package vn.edu.saigonhums

import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.view.View
import android.widget.Button
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.ViewModelProvider
import vn.edu.saigonhums.audio.PreviewPlayer
import vn.edu.saigonhums.audio.previewResources
import vn.edu.saigonhums.data.Access
import vn.edu.saigonhums.data.Exhibit
import vn.edu.saigonhums.data.Exhibition
import vn.edu.saigonhums.map.MapCanvasView
import vn.edu.saigonhums.state.MapSelection
import vn.edu.saigonhums.state.MapViewModel

class MainActivity : ComponentActivity() {
    private val points = Exhibition.exhibits.associateBy { it.id }
    private val player = PreviewPlayer(this, ::updateAudio)
    private var focused: Exhibit? = null
    private lateinit var map: MapCanvasView
    private lateinit var listen: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val display = ExhibitionType.title(this)
        val label = ExhibitionType.label(this)
        val body = ExhibitionType.body(this)
        listOf(R.id.masthead, R.id.station_name).forEach { findViewById<TextView>(it).typeface = display }
        listOf(R.id.exhibition_name, R.id.map_caption, R.id.summary, R.id.legend_toggle, R.id.reset_view, R.id.listen)
            .forEach { findViewById<TextView>(it).typeface = label }
        listOf(R.id.legend_copy, R.id.description).forEach { findViewById<TextView>(it).typeface = body }
        findViewById<View>(R.id.page).setOnApplyWindowInsetsListener { view, insets ->
            @Suppress("DEPRECATION")
            view.setPadding(insets.systemWindowInsetLeft, insets.systemWindowInsetTop,
                insets.systemWindowInsetRight, insets.systemWindowInsetBottom)
            insets
        }
        map = findViewById(R.id.map_canvas)
        listen = findViewById(R.id.listen)
        listen.setOnClickListener { focused?.sound?.let(player::toggle) }
        val model = ViewModelProvider(this)[MapViewModel::class.java]
        map.onPointTap = model::tap
        model.state.observe(this, ::render)
        findViewById<Button>(R.id.reset_view).setOnClickListener { map.resetView() }
        val legend = findViewById<View>(R.id.legend)
        val toggle = findViewById<Button>(R.id.legend_toggle)
        toggle.setOnClickListener {
            val opening = legend.visibility != View.VISIBLE
            legend.visibility = if (opening) View.VISIBLE else View.GONE
            toggle.setText(if (opening) R.string.legend_close else R.string.legend_open)
        }
    }

    private fun render(state: MapSelection) {
        val point = points[state.focusId]
        if (focused?.id != point?.id) {
            player.stop()
            findViewById<ScrollView>(R.id.details_scroll).scrollTo(0, 0)
        }
        focused = point
        map.show(state)
        val summary = findViewById<TextView>(R.id.summary)
        val title = findViewById<TextView>(R.id.station_name)
        val description = findViewById<TextView>(R.id.description)
        if (point == null) {
            summary.setText(R.string.empty_summary)
            title.setText(R.string.tap_hint)
            description.setText(R.string.gesture_hint)
        } else {
            val closed = point.access as? Access.Closed
            val status = when {
                closed != null -> R.string.closed_state
                point.id in state.itinerary -> R.string.chosen_state
                else -> R.string.open_state
            }
            summary.text = getString(R.string.point_summary, state.itinerary.size, getString(status))
            title.text = SpannableString(getString(R.string.point_title, point.id, point.name)).apply {
                setSpan(RelativeSizeSpan(0.62f), 0, point.id.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                setSpan(ForegroundColorSpan(getColor(R.color.muted)), 0, point.id.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            description.text = if (closed == null) point.description
                else getString(R.string.closed_detail, closed.reason, point.description)
        }
        updateAudio()
    }

    private fun updateAudio() {
        val sound = focused?.sound
        listen.visibility = if (sound in previewResources) View.VISIBLE else View.GONE
        if (sound == null || sound !in previewResources) return
        listen.setText(when (sound) {
            player.playing -> R.string.stop
            player.failed -> R.string.retry
            else -> R.string.listen
        })
        listen.contentDescription = getString(R.string.audio_action, listen.text, sound.stationName)
    }

    override fun onPause() {
        player.stop()
        super.onPause()
    }
}

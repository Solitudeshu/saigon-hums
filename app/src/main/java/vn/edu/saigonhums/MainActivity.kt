package vn.edu.saigonhums

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ListView
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.ViewModelProvider
import vn.edu.saigonhums.audio.DialFeedback
import vn.edu.saigonhums.audio.PreviewPlayer
import vn.edu.saigonhums.audio.previewResources
import vn.edu.saigonhums.data.Access
import vn.edu.saigonhums.data.Exhibit
import vn.edu.saigonhums.data.Exhibition
import vn.edu.saigonhums.map.MapCanvasView
import vn.edu.saigonhums.map.MapFilterControls
import vn.edu.saigonhums.sheet.SessionTickets
import vn.edu.saigonhums.sheet.ItineraryAdapter
import vn.edu.saigonhums.sheet.ItinerarySheet
import vn.edu.saigonhums.state.MapSelection
import vn.edu.saigonhums.state.MapViewModel

class MainActivity : ComponentActivity() {
    private val points = Exhibition.exhibits.associateBy { it.id }
    private val zoneNames = Exhibition.zones.associate { it.id to it.name }
    private val player = PreviewPlayer(this, ::updateAudio)
    private lateinit var dial: DialFeedback
    private var focused: Exhibit? = null
    private lateinit var map: MapCanvasView
    private lateinit var listen: Button
    private lateinit var clock: TextView
    private lateinit var playhead: SeekBar
    private var draggingPlayhead = false
    private val tick = Runnable { updatePlayhead() }
    private var legendOpen = false
    private lateinit var filters: MapFilterControls
    private lateinit var tickets: SessionTickets

    private lateinit var sheet: ItinerarySheet
    private lateinit var list: ListView
    private lateinit var rows: ItineraryAdapter
    private lateinit var details: View
    private var lastState: MapSelection? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        dial = DialFeedback(this)
        val caption = ExhibitionType.caption(this)
        val display = ExhibitionType.title(this)
        val station = ExhibitionType.station(this)
        sheet = findViewById(R.id.itinerary_sheet)
        list = findViewById(R.id.itinerary_list)
        details = layoutInflater.inflate(R.layout.point_details, list, false)
        list.addHeaderView(details, null, false)
        findViewById<TextView>(R.id.masthead).typeface = display
        details.findViewById<TextView>(R.id.station_name).typeface = station
        details.findViewById<TextView>(R.id.point_meta).typeface = caption
        details.findViewById<TextView>(R.id.empty_itinerary).typeface = caption
        listOf(R.id.exhibition_name, R.id.summary, R.id.legend_copy)
            .forEach { findViewById<TextView>(it).typeface = caption }
        details.findViewById<TextView>(R.id.listen).typeface = caption
        details.findViewById<TextView>(R.id.description).typeface = ExhibitionType.description(this)
        findViewById<View>(R.id.page).setOnApplyWindowInsetsListener { view, insets ->
            @Suppress("DEPRECATION")
            view.setPadding(insets.systemWindowInsetLeft, insets.systemWindowInsetTop,
                insets.systemWindowInsetRight, insets.systemWindowInsetBottom)
            insets
        }
        map = findViewById(R.id.map_canvas)
        listen = details.findViewById(R.id.listen)
        clock = details.findViewById(R.id.clock)
        clock.typeface = caption
        playhead = details.findViewById(R.id.playhead)
        playhead.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onStartTrackingTouch(bar: SeekBar) { draggingPlayhead = true }
            override fun onProgressChanged(bar: SeekBar, value: Int, fromUser: Boolean) {
                if (fromUser) {
                    showTime(value)
                    if (!draggingPlayhead) player.seekTo(value * 1000)
                }
            }
            override fun onStopTrackingTouch(bar: SeekBar) {
                draggingPlayhead = false
                player.seekTo(bar.progress * 1000)
            }
        })
        legendOpen = savedInstanceState?.getBoolean("legendOpen") ?: false
        listen.isSoundEffectsEnabled = false
        listen.setOnClickListener { focused?.sound?.let(player::toggle) }
        val model = ViewModelProvider(this)[MapViewModel::class.java]
        filters = MapFilterControls(this, model::setFilter)
        tickets = SessionTickets(details.findViewById(R.id.sessions), model::book)
        rows = ItineraryAdapter(this, points, locate = { id ->
            val point = points.getValue(id)
            fun locate(clear: Boolean) {
                if (model.locate(point, clear)) {
                    map.locate(point)
                    list.setSelectionFromTop(0, 0)
                }
            }
            if (model.state.value!!.filter.matches(point)) {
                locate(false)
            } else {
                AlertDialog.Builder(this).setTitle(R.string.outside_title)
                    .setMessage(getString(R.string.outside_message, id, point.name))
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.clear_locate) { _, _ -> locate(true) }.showExhibitionDialog()
            }
        }, remove = model::remove)
        list.adapter = rows
        sheet.onExpansionRequest = { expanded ->
            if (legendOpen) showLegend(false) else model.setExpanded(expanded)
        }
        map.onPointTap = { point ->
            if (legendOpen) showLegend(false)
            model.tap(point)
            list.setSelectionFromTop(0, 0)
        }
        model.state.observe(this, ::render)
        val reset = findViewById<Button>(R.id.reset_view)
        reset.isSoundEffectsEnabled = false
        reset.setOnClickListener {
            if (player.playing == null) dial.click()
            map.resetView()
        }
        val toggle = findViewById<Button>(R.id.legend_toggle)
        toggle.isSoundEffectsEnabled = false
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            reset.tooltipText = reset.contentDescription
            toggle.tooltipText = toggle.contentDescription
        }
        toggle.setOnClickListener {
            if (player.playing == null) dial.click()
            showLegend(!legendOpen)
        }
    }

    private fun showLegend(open: Boolean) {
        legendOpen = open
        lastState?.let(::renderSheet)
    }

    private fun renderSheet(state: MapSelection) {
        sheet.show(legendOpen || state.expanded)
        findViewById<View>(R.id.legend).visibility = if (legendOpen) View.VISIBLE else View.GONE
        list.visibility = if (legendOpen) View.GONE else View.VISIBLE
        findViewById<TextView>(R.id.summary).text = if (legendOpen) getString(R.string.legend_return)
            else getString(R.string.itinerary_count, state.itinerary.size)
        if (legendOpen) findViewById<View>(R.id.sheet_handle).contentDescription = getString(R.string.legend_close)
        val toggle = findViewById<Button>(R.id.legend_toggle)
        toggle.contentDescription = getString(if (legendOpen) R.string.legend_close else R.string.legend_open)
        if (android.os.Build.VERSION.SDK_INT >= 26) toggle.tooltipText = toggle.contentDescription
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("legendOpen", legendOpen)
    }

    private fun render(state: MapSelection) {
        val point = points[state.focusId]
        if (focused?.id != point?.id) {
            player.stop()
        }
        focused = point
        val previous = lastState
        if (previous?.expanded != state.expanded || previous.itinerary.size != state.itinerary.size) renderSheet(state)
        rows.submit(if (state.expanded) state.itinerary else emptyList(), state.filter)
        if (previous?.filter != state.filter) filters.show(state.filter)
        if (previous?.focusId != state.focusId || previous?.itinerary != state.itinerary ||
            previous.filter != state.filter) map.show(state)
        if (previous == null || previous.focusId != state.focusId || previous.bookings != state.bookings) {
            tickets.show(point, state)
        }
        lastState = state
        val title = details.findViewById<TextView>(R.id.station_name)
        val meta = details.findViewById<TextView>(R.id.point_meta)
        meta.visibility = if (point == null) View.GONE else View.VISIBLE
        details.findViewById<View>(R.id.empty_itinerary).visibility =
            if (state.expanded && state.itinerary.isEmpty()) View.VISIBLE else View.GONE
        val description = details.findViewById<TextView>(R.id.description)
        if (point == null) {
            title.setText(R.string.tap_hint)
            description.setText(R.string.gesture_hint)
        } else {
            val closed = point.access as? Access.Closed
            val status = when {
                closed != null -> R.string.closed_state
                point.id in state.itinerary -> R.string.chosen_state
                else -> R.string.open_state
            }
            meta.text = getString(R.string.point_meta, point.id, zoneNames.getValue(point.zoneId), getString(status))
            title.text = point.name
            description.text = if (closed == null) point.description
                else getString(R.string.closed_detail, closed.reason, point.description)
        }
        updateAudio()
        if (previous?.expanded != state.expanded) list.setSelectionFromTop(0, 0)
    }

    private fun updateAudio() {
        val sound = focused?.sound
        clock.removeCallbacks(tick)
        details.findViewById<View>(R.id.transport).visibility = if (sound in previewResources) View.VISIBLE else View.GONE
        playhead.visibility = if (sound != null && sound == player.playing) View.VISIBLE else View.GONE
        if (sound == null || sound !in previewResources) return
        listen.setText(when (sound) {
            player.playing -> R.string.stop
            player.failed -> R.string.retry
            else -> R.string.listen
        })
        listen.setCompoundDrawablesRelativeWithIntrinsicBounds(
            if (sound == player.playing) R.drawable.dial_stop else R.drawable.dial_play, 0, 0, 0)
        listen.contentDescription = getString(R.string.audio_action, listen.text, sound.stationName)
        playhead.max = sound.seconds
        updatePlayhead()
    }

    private fun showTime(elapsed: Int) {
        val total = focused?.sound?.seconds ?: return
        fun stamp(s: Int) = "%d:%02d".format(java.util.Locale.ROOT, s / 60, s % 60)
        clock.text = getString(R.string.audio_times, stamp(elapsed), stamp(total))
    }

    private fun updatePlayhead() {
        if (!draggingPlayhead) {
            playhead.progress = player.positionMs / 1000
            showTime(playhead.progress)
        }
        if (player.playing != null) clock.postDelayed(tick, 500)
    }

    override fun onDestroy() {
        dial.release()
        super.onDestroy()
    }

    override fun onPause() {
        player.stop()
        super.onPause()
    }
}

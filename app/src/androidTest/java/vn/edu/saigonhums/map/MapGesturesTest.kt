package vn.edu.saigonhums.map

import android.graphics.PointF
import android.graphics.Rect
import android.animation.ValueAnimator
import android.os.Build
import android.os.SystemClock
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.InputDevice
import android.view.FrameMetrics
import android.view.Window
import android.view.MotionEvent
import android.view.ViewTreeObserver
import android.view.View
import android.widget.ListView
import android.widget.Button
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import vn.edu.saigonhums.data.PointType
import vn.edu.saigonhums.state.MapFilter
import vn.edu.saigonhums.state.MapViewModel
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlin.math.roundToInt
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import vn.edu.saigonhums.MainActivity
import vn.edu.saigonhums.R

@RunWith(AndroidJUnit4::class)
class MapGesturesTest {
    private val instrument = InstrumentationRegistry.getInstrumentation()
    private val screen = Rect()
    private val camera = MapCamera(516f, 676f)
    private lateinit var map: MapCanvasView

    @Test fun keyUsesSheetSpaceAndRestoresItsPriorExpansion() {
        withMap { activity ->
            for (expanded in listOf(false, true)) {
                activity.onActivity {
                    if (expanded) it.findViewById<View>(R.id.sheet_handle).performClick()
                    it.findViewById<View>(R.id.legend_toggle).performClick()
                }
                SystemClock.sleep(350)
                activity.recreate()
                activity.onActivity {
                    val canvas = Rect()
                    val key = Rect()
                    assertTrue(it.findViewById<View>(R.id.map_canvas).getGlobalVisibleRect(canvas))
                    assertTrue(it.findViewById<View>(R.id.legend).getGlobalVisibleRect(key))
                    assertFalse(Rect.intersects(canvas, key))
                    it.findViewById<View>(R.id.sheet_handle).performClick()
                    assertTrue(it.findViewById<View>(R.id.itinerary_list).isShown)
                    assertEquals(it.getString(if (expanded) R.string.collapse_itinerary else R.string.expand_itinerary),
                        it.findViewById<View>(R.id.sheet_handle).contentDescription)
                }
            }
        }
    }

    private fun withMap(expanded: Boolean = false, test: (ActivityScenario<MainActivity>) -> Unit) {
        ActivityScenario.launch(MainActivity::class.java).use { activity ->
            instrument.waitForIdleSync()
            if (expanded) {
                activity.onActivity { it.findViewById<View>(R.id.sheet_handle).performClick() }
                SystemClock.sleep(350)
                activity.onActivity { it.findViewById<Button>(R.id.reset_view).performClick() }
                SystemClock.sleep(400)
                instrument.waitForIdleSync()
            }
            activity.onActivity {
                val view = it.findViewById<MapCanvasView>(R.id.map_canvas)
                map = view
                val origin = IntArray(2)
                view.getLocationOnScreen(origin)
                screen.set(origin[0], origin[1], origin[0] + view.width, origin[1] + view.height)
                camera.resize(view.width, view.height)
            }
            test(activity)
        }
    }

    private fun marker(x: Float, y: Float) =
        PointF(screen.left + camera.pose.screenX(x), screen.top + camera.pose.screenY(y))

    private fun send(action: Int, pts: List<PointF>, down: Long) {
        val props = Array(pts.size) { i -> MotionEvent.PointerProperties().apply {
            id = i
            toolType = MotionEvent.TOOL_TYPE_FINGER
        } }
        val coords = Array(pts.size) { i -> MotionEvent.PointerCoords().apply {
            x = pts[i].x
            y = pts[i].y
            pressure = 1f
            size = 1f
        } }
        val event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, pts.size, props, coords,
            0, 0, 1f, 1f, 0, 0, InputDevice.SOURCE_TOUCHSCREEN, 0)
        try {
            assertTrue(instrument.uiAutomation.injectInputEvent(event, true))
        } finally {
            event.recycle()
        }
    }

    private fun stroke(fingers: Int, steps: Int, frame: (Float) -> List<PointF>) {
        val down = SystemClock.uptimeMillis()
        val start = frame(0f)
        send(MotionEvent.ACTION_DOWN, start.take(1), down)
        val second = 1 shl MotionEvent.ACTION_POINTER_INDEX_SHIFT
        if (fingers == 2) send(MotionEvent.ACTION_POINTER_DOWN or second, start, down)
        for (i in 1..steps) {
            SystemClock.sleep(12)
            send(MotionEvent.ACTION_MOVE, frame(i.toFloat() / steps), down)
        }
        val end = frame(1f)
        if (fingers == 2) send(MotionEvent.ACTION_POINTER_UP or second, end, down)
        send(MotionEvent.ACTION_UP, end.take(1), down)
    }

    private fun center() = PointF(screen.exactCenterX(), screen.exactCenterY())

    private fun pinch(factor: Float, from: PointF = center(), dx: Float = 0f, dy: Float = 0f) {
        val radius = screen.width() * 0.065f
        stroke(2, 12) { t ->
            val half = radius * (1 + (factor - 1) * t)
            listOf(PointF(from.x + dx*t - half, from.y + dy*t), PointF(from.x + dx*t + half, from.y + dy*t))
        }
        camera.pinch(from.x-screen.left, from.y-screen.top, from.x+dx-screen.left, from.y+dy-screen.top, factor)
    }

    private fun pan(from: PointF, dx: Float, dy: Float) {
        stroke(1, 8) { t -> listOf(PointF(from.x + dx*t, from.y + dy*t)) }
        camera.pan(dx, dy)
    }

    private fun tap(x: Float, y: Float) {
        val position = marker(x, y)
        assertTrue(screen.contains(position.x.toInt(), position.y.toInt()))
        val pts = listOf(position)
        val down = SystemClock.uptimeMillis()
        send(MotionEvent.ACTION_DOWN, pts, down)
        send(MotionEvent.ACTION_UP, pts, down)
        Log.i("MapGestureTest", "tap world=($x,$y) screen=$position pose=${camera.pose}")
    }

    /** Measure an ordinary station's solid central dot, separately from the surrounding ring. */
    private fun measuredDot(position: PointF): PointF? {
        val bitmap = instrument.uiAutomation.takeScreenshot()
        val radius = (camera.pose.scale * 4.5f).roundToInt()
        var count = 0
        var sumX = 0.0
        var sumY = 0.0
        val openMarkerColor = map.context.getColor(R.color.open)
        try {
            for (y in position.y.roundToInt()-radius..position.y.roundToInt()+radius) {
                for (x in position.x.roundToInt()-radius..position.x.roundToInt()+radius) {
                    if (bitmap.getPixel(x, y) == openMarkerColor) {
                        sumX += x + 0.5
                        sumY += y + 0.5
                        count++
                    }
                }
            }
        } finally {
            bitmap.recycle()
        }
        return if (count == 0) null else PointF((sumX / count).toFloat(), (sumY / count).toFloat())
    }

    private fun assertDot(position: PointF) {
        // Input injection completes before the compositor necessarily presents the final MOVE.
        instrument.waitForIdleSync()
        val deadline = SystemClock.uptimeMillis() + 2000
        var measured: PointF?
        do {
            measured = measuredDot(position)
            if (measured != null && kotlin.math.abs(measured.x - position.x) <= 2f &&
                kotlin.math.abs(measured.y - position.y) <= 2f) {
                Log.i("MapGestureTest", "dot expected=$position measured=$measured")
                return
            }
            SystemClock.sleep(32)
        } while (SystemClock.uptimeMillis() < deadline)
        fail("Expected a station dot within 2 px of $position, measured $measured")
    }

    private fun detail(activity: ActivityScenario<MainActivity>, id: String, count: Int) {
        activity.onActivity {
            val meta = it.findViewById<TextView>(R.id.point_meta)
            val name = if (meta.visibility == View.VISIBLE) meta.text.toString()
                else it.findViewById<TextView>(R.id.station_name).text.toString()
            val summary = it.findViewById<TextView>(R.id.summary).text.toString()
            assertTrue(name, name.startsWith(id))
            assertTrue(summary, summary.contains("· $count điểm"))
        }
    }

    @Test fun movingPinchEdgeTapsAndAnimatedReset() = withMap { activity ->
        pinch(2f)
        val anchor = marker(184f, 313f)
        assertDot(anchor)
        pinch(1.3f, anchor, 32f, 20f)
        assertDot(PointF(anchor.x + 32f, anchor.y + 20f))
        pan(marker(184f, 313f), 48f, -44f)
        detail(activity, "Chạm", 0)
        assertDot(marker(184f, 313f))
        tap(184f, 313f)
        detail(activity, "K03-T11", 1)
        tap(192f, 313f)
        detail(activity, "K03-T11", 0)
        tap(194f, 313f)
        detail(activity, "K03-T11", 0)
        tap(202f, 313f)
        detail(activity, "K03-T11", 0)
        tap(184f, 313f)
        tap(220f, 313f)
        detail(activity, "K03-T12", 2)
        tap(258f, 313f)
        detail(activity, "K03-T12", 2)
        tap(284f, 409f)
        detail(activity, "K04-G01", 3)
        tap(282f, 409f)
        detail(activity, "K04-G01", 3)
        tap(284f, 409f)
        detail(activity, "K04-G01", 2)
        pan(center(), 0f, screen.height() * 0.4f)
        tap(220f, 149f)
        detail(activity, "K01-T24", 2)
        activity.onActivity {
            assertTrue(it.findViewById<TextView>(R.id.description).text.contains("thay tai nghe"))
        }
        var frames = 0
        val counter = ViewTreeObserver.OnDrawListener { frames++ }
        activity.onActivity {
            it.findViewById<MapCanvasView>(R.id.map_canvas).viewTreeObserver.addOnDrawListener(counter)
            it.findViewById<Button>(R.id.reset_view).performClick()
        }
        SystemClock.sleep(650)
        activity.onActivity {
            it.findViewById<MapCanvasView>(R.id.map_canvas).viewTreeObserver.removeOnDrawListener(counter)
        }
        Log.i("MapGestureTest", "Reset drew $frames frames")
        if (Build.VERSION.SDK_INT >= 26 && ValueAnimator.areAnimatorsEnabled()) assertTrue(frames > 1)
        camera.towardFit(camera.pose, 1f)
        assertDot(marker(76f, 62f))
        detail(activity, "K01-T24", 2)
    }

    @Test fun resetAfterPinchPreservesBookingFiltersAndRoute() = withMap(expanded = true) { activity ->
        tap(296f, 284f) // Rain
        tap(449f, 631f) // Night hall
        activity.onActivity {
            it.findViewById<Button>(R.id.book).performClick()
            val model = ViewModelProvider(it)[MapViewModel::class.java]
            model.setFilter(MapFilter("K06", PointType.HALL))
        }
        pinch(2f)
        pan(center(), 42f, -45f)
        activity.onActivity { it.findViewById<Button>(R.id.reset_view).performClick() }
        SystemClock.sleep(450)
        camera.towardFit(camera.pose, 1f)
        detail(activity, "K06-H01", 2)
        activity.onActivity {
            val state = ViewModelProvider(it)[MapViewModel::class.java].state.value!!
            assertEquals(listOf("K04-T01", "K06-H01"), state.itinerary)
            assertEquals(setOf("HALL-02"), state.bookings)
            assertEquals("K06", state.filter.zoneId)
            assertEquals("Hội trường", it.findViewById<Button>(R.id.type_filter).text.toString())
            assertEquals("Còn 0 chỗ", it.findViewById<TextView>(R.id.seats).text.toString())
        }
        tap(296f, 284f)
        detail(activity, "K06-H01", 2)
        tap(449f, 631f)
        detail(activity, "K06-H01", 1)
    }

    @Test fun resetWhileSheetOpensFitsTheFinalViewport() = withMap { activity ->
        pinch(2.4f)
        activity.onActivity {
            it.findViewById<View>(R.id.sheet_handle).performClick()
            it.findViewById<Button>(R.id.reset_view).performClick()
        }
        SystemClock.sleep(650)
        activity.onActivity {
            val origin = IntArray(2)
            map.getLocationOnScreen(origin)
            screen.set(origin[0], origin[1], origin[0] + map.width, origin[1] + map.height)
            camera.resize(map.width, map.height)
        }
        assertDot(marker(76f, 62f))
        tap(76f, 62f)
        detail(activity, "K01-T02", 1)
    }

    @Test fun limitedPanAndZoomDoNotChangeSelection() = withMap { activity ->
        tap(112f, 62f)
        pinch(2f)
        val dx = screen.width() * 0.38f
        val dy = screen.height() * 0.38f
        fun toEdge(direction: Float) {
            val start = PointF(center().x - direction*dx/2, center().y - direction*dy/2)
            repeat(5) { pan(start, direction*dx, direction*dy) }
        }
        toEdge(1f)
        assertDot(marker(76f, 62f))
        toEdge(-1f)
        assertDot(marker(476f, 593f))
        // Shrink past fit, then grow past maximum twice. Read pixels at both limits.
        repeat(3) { pinch(0.45f) }
        assertDot(marker(76f, 62f))
        repeat(3) { pinch(2.2f) }
        assertDot(marker(220f, 342f))
        detail(activity, "K01-T03", 1)
    }

    @Test fun mapTapRevealsDetailsAfterScrollingTheItinerary() = withMap(expanded = true) { activity ->
        repeat(16) { i -> tap(40f + i % 6 * 36f, 62f + i / 6 * 29f) }
        activity.onActivity {
            val list = it.findViewById<ListView>(R.id.itinerary_list)
            assertEquals(17, list.count) // header plus sixteen rows
            list.setSelection(list.count - 1)
        }
        instrument.waitForIdleSync()
        activity.onActivity { assertTrue(it.findViewById<ListView>(R.id.itinerary_list).firstVisiblePosition > 0) }
        tap(40f, 62f)
        instrument.waitForIdleSync()
        detail(activity, "K01-T01", 15)
        activity.onActivity {
            val list = it.findViewById<ListView>(R.id.itinerary_list)
            assertEquals(0, list.firstVisiblePosition)
            assertEquals(list.paddingTop, list.getChildAt(0).top)
        }
    }

    @Test fun renderDuringGesturesAndAtRest() = measureGestures(expanded = true, filtered = false)

    @Test fun renderOverviewDuringGestures() = measureGestures(expanded = false, filtered = false)

    @Test fun renderFilteredItineraryDuringGestures() = measureGestures(expanded = true, filtered = true)

    private fun measureGestures(expanded: Boolean, filtered: Boolean) = withMap(expanded) { activity ->
        tap(112f, 62f)
        tap(184f, 313f)
        pinch(2f)
        activity.onActivity {
            assertEquals(if (expanded) 3 else 1, it.findViewById<ListView>(R.id.itinerary_list).count)
            if (filtered) {
                ViewModelProvider(it)[MapViewModel::class.java].setFilter(MapFilter("K03", PointType.STATION))
            }
        }
        val frameMs = mutableListOf<Double>()
        var draws = 0
        val counter = ViewTreeObserver.OnDrawListener { draws++ }
        val metrics = Window.OnFrameMetricsAvailableListener { _, frame, _ ->
            frameMs.add(frame.getMetric(FrameMetrics.TOTAL_DURATION) / 1_000_000.0)
        }
        activity.onActivity {
            it.window.addOnFrameMetricsAvailableListener(metrics, Handler(Looper.getMainLooper()))
            it.findViewById<MapCanvasView>(R.id.map_canvas).viewTreeObserver.addOnDrawListener(counter)
        }
        val start = SystemClock.elapsedRealtime()
        var cycles = 0
        while (SystemClock.elapsedRealtime() - start < 20_000L) {
            pan(center(), 64f, 38f)
            pinch(1.15f)
            pinch(1 / 1.15f)
            pan(center(), -64f, -38f)
            cycles++
        }
        val elapsed = SystemClock.elapsedRealtime() - start
        instrument.waitForIdleSync()
        SystemClock.sleep(300)
        var before = 0
        activity.onActivity { before = draws }
        SystemClock.sleep(1200)
        activity.onActivity {
            it.window.removeOnFrameMetricsAvailableListener(metrics)
            it.findViewById<MapCanvasView>(R.id.map_canvas).viewTreeObserver.removeOnDrawListener(counter)
            val times = frameMs.sorted()
            assertTrue(times.isNotEmpty())
            Log.i("MapGestureTest", "expanded=$expanded filtered=$filtered render ${elapsed}ms cycles=$cycles frames=${times.size} " +
                "p50=${times[times.size/2]}ms p95=${times[(times.size-1)*95/100]}ms " +
                "max=${times.last()}ms idleDraws=${draws-before}/1200ms")
            assertEquals(before, draws)
        }
        detail(activity, "K03-T11", 2)
    }
}

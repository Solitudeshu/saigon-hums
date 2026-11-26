package vn.edu.saigonhums.map

import android.animation.ValueAnimator
import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.animation.DecelerateInterpolator
import android.graphics.Canvas
import kotlin.math.hypot
import vn.edu.saigonhums.data.Exhibit
import vn.edu.saigonhums.data.Exhibition
import android.content.res.Configuration
import vn.edu.saigonhums.state.MapFilter
import vn.edu.saigonhums.state.MapSelection

class MapCanvasView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    private val zones = if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE)
        Exhibition.landscapeZones else Exhibition.zones
    private val points = zones.flatMap { it.exhibits }
    private val drawing = ExhibitionDrawing(context, zones, points)
    private val camera = MapCamera(drawing.width, drawing.height)
    private val slop = ViewConfiguration.get(context).scaledTouchSlop
    private var startX = 0f
    private var startY = 0f
    private var lastX = 0f
    private var lastY = 0f
    private var lastSpan = 0f
    private var dragged = false
    private var multiTouch = false
    private var reset: ValueAnimator? = null
    var onPointTap: ((Exhibit) -> Unit)? = null

    private var filter = MapFilter()
    private var hitTargets = points

    fun show(state: MapSelection) {
        if (filter != state.filter) {
            filter = state.filter
            hitTargets = points.filter(filter::matches)
        }
        drawing.select(state)
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        val sheetResized = oldw == w && oldh > 0
        // While the sheet moves, Reset keeps interpolating toward the latest fit.
        if (!sheetResized) reset?.cancel()
        camera.resize(w, h, preserveView = sheetResized && camera.pose != camera.fit)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val pose = camera.pose
        canvas.save()
        canvas.translate(pose.x, pose.y)
        canvas.scale(pose.scale, pose.scale)
        drawing.draw(canvas, pose.scale, pose.scale >= camera.fit.scale * 1.6f)
        canvas.restore()
    }

    fun locate(point: Exhibit) {
        reset?.cancel()
        camera.locate(drawing.footprint(point.id))
        invalidate()
    }

    fun resetView() {
        reset?.cancel()
        val start = camera.pose
        if (start == camera.fit) return
        reset = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 300
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                camera.towardFit(start, it.animatedFraction)
                invalidate()
            }
            start()
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                reset?.cancel()
                parent.requestDisallowInterceptTouchEvent(true)
                startX = event.x
                startY = event.y
                lastX = startX
                lastY = startY
                dragged = false
                multiTouch = false
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                multiTouch = true
                trackPair(event, 0, 1, move = false)
            }
            MotionEvent.ACTION_MOVE -> {
                val before = camera.pose
                if (event.pointerCount >= 2) {
                    trackPair(event, 0, 1, move = true)
                } else {
                    if (!dragged && hypot(event.x - startX, event.y - startY) > slop) dragged = true
                    if (dragged || multiTouch) {
                        camera.pan(event.x - lastX, event.y - lastY)
                        lastX = event.x
                        lastY = event.y
                    }
                }
                if (before != camera.pose) invalidate()
            }
            MotionEvent.ACTION_POINTER_UP -> {
                // Android may batch MOVE events. Consume the last two contact positions before rebasing.
                val before = camera.pose
                trackPair(event, 0, 1, move = true)
                if (camera.pose != before) invalidate()
                val lifted = event.actionIndex
                val first = if (lifted == 0) 1 else 0
                if (event.pointerCount > 2) {
                    val second = if (lifted <= 1) 2 else 1
                    trackPair(event, first, second, move = false)
                } else {
                    lastX = event.getX(first)
                    lastY = event.getY(first)
                }
            }
            MotionEvent.ACTION_UP -> {
                parent.requestDisallowInterceptTouchEvent(false)
                if (!multiTouch && !dragged && hypot(event.x - startX, event.y - startY) <= slop) {
                    performClick()
                    hitTest(hitTargets, camera.pose, event.x, event.y)?.let { onPointTap?.invoke(it) }
                } else if (lastX != event.x || lastY != event.y) {
                    val before = camera.pose
                    camera.pan(event.x - lastX, event.y - lastY)
                    if (before != camera.pose) invalidate()
                }
            }
            MotionEvent.ACTION_CANCEL -> parent.requestDisallowInterceptTouchEvent(false)
        }
        return true
    }

    private fun trackPair(event: MotionEvent, first: Int, second: Int, move: Boolean) {
        val dx = event.getX(second) - event.getX(first)
        val dy = event.getY(second) - event.getY(first)
        val x = event.getX(first) + dx / 2
        val y = event.getY(first) + dy / 2
        val span = hypot(dx, dy)
        if (move && lastSpan > 0f && span > 0f) camera.pinch(lastX, lastY, x, y, span / lastSpan)
        lastX = x
        lastY = y
        lastSpan = span
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onDetachedFromWindow() {
        reset?.cancel()
        super.onDetachedFromWindow()
    }
}

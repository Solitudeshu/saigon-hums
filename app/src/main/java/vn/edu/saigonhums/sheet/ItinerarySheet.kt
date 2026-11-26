package vn.edu.saigonhums.sheet

import android.animation.ValueAnimator
import android.content.Context
import android.content.res.Configuration
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.animation.DecelerateInterpolator
import android.widget.LinearLayout
import vn.edu.saigonhums.R
import kotlin.math.abs
import kotlin.math.roundToInt

/** The map occupies the space above the ticket, or the column beside it in landscape. */
class ItinerarySheet(context: Context, attrs: AttributeSet) : LinearLayout(context, attrs) {
    var onExpansionRequest: (Boolean) -> Unit = {}
    private var expanded = false
    private var fraction = 0f
    private var travel = 1
    private var settle: ValueAnimator? = null
    private val slop = ViewConfiguration.get(context).scaledTouchSlop
    private lateinit var handle: View

    override fun onFinishInflate() {
        super.onFinishInflate()
        handle = findViewById(R.id.sheet_handle)
        handle.setOnClickListener { onExpansionRequest(!expanded) }
        var downY = 0f
        var start = 0f
        var dragging = false
        handle.setOnTouchListener { view, event ->
            val dy = downY - event.rawY
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    settle?.cancel()
                    downY = event.rawY
                    start = fraction
                    dragging = false
                    view.isPressed = true
                }
                MotionEvent.ACTION_MOVE -> {
                    if (abs(dy) > slop) dragging = true
                    if (dragging) {
                        view.isPressed = false
                        moveTo(start + dy / travel)
                    }
                }
                MotionEvent.ACTION_UP -> {
                    view.isPressed = false
                    if (!dragging) {
                        view.performClick()
                    } else {
                        val target = if (abs(dy) > slop * 2) dy > 0f else fraction >= 0.5f
                        if (target == expanded) show(expanded) else onExpansionRequest(target)
                    }
                }
                MotionEvent.ACTION_CANCEL -> {
                    view.isPressed = false
                    show(expanded)
                }
            }
            true
        }
    }

    fun show(open: Boolean) {
        expanded = open
        handle.contentDescription = context.getString(if (open) R.string.collapse_itinerary else R.string.expand_itinerary)
        val end = if (open) 1f else 0f
        settle?.cancel()
        if (!isLaidOut || fraction == end) {
            moveTo(end)
            return
        }
        settle = ValueAnimator.ofFloat(fraction, end).apply {
            duration = 220
            interpolator = DecelerateInterpolator()
            addUpdateListener { moveTo(it.animatedValue as Float) }
            start()
        }
    }

    private fun moveTo(value: Float) {
        val next = value.coerceIn(0f, 1f)
        if (fraction == next) return
        fraction = next
        requestLayout()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val available = MeasureSpec.getSize(heightMeasureSpec)
        val landscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val peek = (available * if (landscape) 0.80f else 0.24f).roundToInt()
        val full = if (landscape) available else (available * 0.56f).roundToInt()
        travel = (full - peek).coerceAtLeast(1)
        val height = (peek + (full - peek) * fraction).roundToInt()
        super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY))
    }

    override fun onDetachedFromWindow() {
        settle?.cancel()
        super.onDetachedFromWindow()
    }
}

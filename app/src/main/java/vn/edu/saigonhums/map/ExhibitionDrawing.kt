package vn.edu.saigonhums.map

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import vn.edu.saigonhums.R
import vn.edu.saigonhums.ExhibitionType
import kotlin.math.ceil
import kotlin.math.floor
import vn.edu.saigonhums.data.Access
import vn.edu.saigonhums.data.Exhibit
import vn.edu.saigonhums.data.Zone
import vn.edu.saigonhums.data.Footprint
import vn.edu.saigonhums.data.PointType
import vn.edu.saigonhums.state.MapSelection

/** All dimensions in this drawing, including the tap footprints, are floor-plan units. */
internal class ExhibitionDrawing(context: Context, private val zones: List<Zone>, exhibits: List<Exhibit>) {
    private val density = context.resources.displayMetrics.density
    private val points = exhibits.toTypedArray()
    private val byId = points.associateBy { it.id }
    fun footprint(id: String) = byId.getValue(id).footprint
    val width = zones.maxOf { it.bounds.x + it.bounds.width / 2 } + 16f
    val height = zones.maxOf { it.bounds.y + it.bounds.height / 2 } + 16f
    private val labels = Array(points.size) { points[it].id.substringAfter('-') }
    private val visible = Rect()
    private val drawBounds = Array(points.size) { i ->
        val shape = points[i].footprint
        val halfWidth = if (shape is Footprint.Box) shape.width / 2 else (shape as Footprint.Circle).radius
        val halfHeight = if (shape is Footprint.Box) shape.height / 2 else (shape as Footprint.Circle).radius
        // Include the focus outline and the label below the marker.
        Rect(floor(shape.x - halfWidth - 4).toInt(), floor(shape.y - halfHeight - 4).toInt(),
            ceil(shape.x + halfWidth + 4).toInt(), ceil(shape.y + halfHeight + 10).toInt())
    }

    private val ink = context.getColor(R.color.ink)
    private val open = context.getColor(R.color.open)
    private val selected = context.getColor(R.color.wine)
    private val closed = context.getColor(R.color.closed)
    private val rust = context.getColor(R.color.route)
    private val floor = context.getColor(R.color.surface)
    private val walls = context.getColor(R.color.rule)
    private val aisle = context.getColor(R.color.aisle)
    private val zoneInks = intArrayOf(0xFF935044.toInt(), 0xFF575981.toInt(), 0xFF9A593C.toInt(),
        0xFF456B82.toInt(), 0xFF86576E.toInt(), 0xFF455474.toInt())
    private val emblems = intArrayOf(R.drawable.zone_market, R.drawable.zone_coffee, R.drawable.zone_sun,
        R.drawable.zone_rain, R.drawable.zone_lamp, R.drawable.zone_moon).mapIndexed { i, res ->
        requireNotNull(context.getDrawable(res)).mutate().apply {
            setBounds(0, 0, 22, 22)
            setTint(zoneInks[i])
        }
    }

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val title = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ink
        typeface = ExhibitionType.title(context)
        textSize = 17f
    }
    private val code = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = ExhibitionType.caption(context)
        textSize = 11f
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
    }
    private val route = Path()
    private val speaker = Path().apply {
        moveTo(-6f, -2.5f); lineTo(-3f, -2.5f); lineTo(1f, -6f); lineTo(1f, 6f)
        lineTo(-3f, 2.5f); lineTo(-6f, 2.5f); close()
    }
    private val chosen = BooleanArray(points.size)
    private val matches = BooleanArray(points.size) { true }
    private val faded = android.graphics.PorterDuffColorFilter(
        (floor and 0x00ffffff) or (180 shl 24), android.graphics.PorterDuff.Mode.SRC_ATOP)
    private var focusId: String? = null

    // Ordinary stations share a ring and centre dot. Keep their world coordinates together
    // so a camera move only submits three point draws per radius and filter group.
    private class StationDots(val radius: Float, val indices: List<Int>) {
        val visible = FloatArray(indices.size * 2)
        val muted = FloatArray(indices.size * 2)
        var visibleSize = 0
        var mutedSize = 0
    }
    private val dots = points.indices.filter { i ->
        val point = points[i]
        point.type == PointType.STATION && point.access == Access.Open &&
            point.sound == null && point.footprint is Footprint.Circle
    }.groupBy { (points[it].footprint as Footprint.Circle).radius }
        .map { (radius, indices) -> StationDots(radius, indices) }
    private val batched = BooleanArray(points.size)
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }

    init { updateDots() }

    private fun updateDots() {
        for (group in dots) {
            group.visibleSize = 0
            group.mutedSize = 0
            for (i in group.indices) {
                batched[i] = !chosen[i] && points[i].id != focusId
                if (!batched[i]) continue
                val shape = points[i].footprint
                if (matches[i]) {
                    group.visible[group.visibleSize++] = shape.x
                    group.visible[group.visibleSize++] = shape.y
                } else {
                    group.muted[group.mutedSize++] = shape.x
                    group.muted[group.mutedSize++] = shape.y
                }
            }
        }
    }

    private fun drawDots(canvas: Canvas, coords: FloatArray, size: Int, radius: Float, muted: Boolean) {
        if (size == 0) return
        dotPaint.colorFilter = if (muted) faded else null
        dotPaint.color = open
        dotPaint.strokeWidth = radius * 2 + 1.5f
        canvas.drawPoints(coords, 0, size, dotPaint)
        dotPaint.color = floor
        dotPaint.strokeWidth = radius * 2 - 1.5f
        canvas.drawPoints(coords, 0, size, dotPaint)
        dotPaint.color = open
        dotPaint.strokeWidth = 5f
        canvas.drawPoints(coords, 0, size, dotPaint)
    }

    fun select(state: MapSelection) {
        focusId = state.focusId
        val ids = state.itinerary.toSet()
        for (i in points.indices) {
            chosen[i] = points[i].id in ids
            matches[i] = state.filter.matches(points[i])
        }
        updateDots()
        route.rewind()
        state.itinerary.forEachIndexed { index, id ->
            val shape = byId.getValue(id).footprint
            if (index == 0) route.moveTo(shape.x, shape.y) else route.lineTo(shape.x, shape.y)
        }
    }

    fun draw(canvas: Canvas, scale: Float, detailed: Boolean) {
        // The exposed strips between the six room outlines form the connecting aisles.
        fill.color = aisle
        canvas.drawRect(0f, 0f, width, height, fill)
        title.textSize = (13f * density / scale).coerceIn(17f, 20f)
        code.textSize = (9f * density / scale).coerceIn(10f, 13f)
        for (i in zones.indices) {
            val zone = zones[i]
            val box = zone.bounds
            val left = box.x - box.width / 2
            val top = box.y - box.height / 2
            val right = left + box.width
            val bottom = top + box.height
            fill.color = floor
            canvas.drawRoundRect(left, top, right, bottom, 5f, 5f, fill)
            stroke(walls, 1f)
            canvas.drawRoundRect(left, top, right, bottom, 5f, 5f, line)
            canvas.drawLine(left + 10, top + 33, right - 10, top + 33, line)
            canvas.save()
            canvas.translate(left + 9, top + 5)
            emblems[i].draw(canvas)
            canvas.restore()
            code.color = zoneInks[i]
            canvas.drawText(zone.name, left + 39, top + 23, title)
            canvas.drawText(zone.id, right - 22, top + 22, code)
        }
        stroke(rust, 2f)
        canvas.drawPath(route, line)
        code.textSize = 7f
        code.color = ink
        for (group in dots) {
            drawDots(canvas, group.visible, group.visibleSize, group.radius, false)
            drawDots(canvas, group.muted, group.mutedSize, group.radius, true)
        }
        canvas.getClipBounds(visible)
        for (i in points.indices) {
            if (!Rect.intersects(visible, drawBounds[i])) continue
            val tint = if (matches[i]) null else faded
            if (batched[i]) {
                if (detailed) {
                    val circle = points[i].footprint as Footprint.Circle
                    code.colorFilter = tint
                    canvas.drawText(labels[i], circle.x, circle.y + circle.radius + 7.5f, code)
                }
                continue
            }
            fill.colorFilter = tint
            line.colorFilter = tint
            code.colorFilter = tint
            drawPoint(canvas, points[i], chosen[i], labels[i], detailed)
        }
        fill.colorFilter = null
        line.colorFilter = null
        code.colorFilter = null
    }

    private fun drawPoint(canvas: Canvas, point: Exhibit, inRoute: Boolean, label: String, detailed: Boolean) {
        val shape = point.footprint
        val shut = point.access is Access.Closed
        val color = when {
            shut -> closed
            inRoute -> selected
            else -> open
        }
        canvas.save()
        canvas.translate(shape.x, shape.y)
        fill.color = if (shut || inRoute) color else floor
        stroke(color, 1.5f)
        when (shape) {
            is Footprint.Circle -> {
                canvas.drawCircle(0f, 0f, shape.radius, fill)
                canvas.drawCircle(0f, 0f, shape.radius, line)
            }
            is Footprint.Box -> {
                val w = shape.width / 2
                val h = shape.height / 2
                canvas.drawRect(-w, -h, w, h, fill)
                canvas.drawRect(-w, -h, w, h, line)
            }
        }
        if (point.id == focusId) {
            stroke(rust, 2f)
            when (shape) {
                is Footprint.Circle -> canvas.drawCircle(0f, 0f, shape.radius + 3, line)
                is Footprint.Box -> canvas.drawRect(-shape.width / 2 - 3, -shape.height / 2 - 3,
                    shape.width / 2 + 3, shape.height / 2 + 3, line)
            }
        }
        val glyph = if (shut || inRoute) Color.WHITE else color
        stroke(glyph, 1.8f)
        fill.color = glyph
        when {
            shut -> {
                canvas.drawArc(-3f, -5f, 3f, 2f, 180f, 180f, false, line)
                canvas.drawRoundRect(-4.5f, -1f, 4.5f, 5f, 1f, 1f, fill)
            }
            inRoute -> {
                canvas.drawLine(-5f, 0f, -1.5f, 4f, line)
                canvas.drawLine(-1.5f, 4f, 5f, -4f, line)
            }
            point.sound != null -> {
                canvas.drawPath(speaker, fill)
                canvas.drawArc(-1f, -4.5f, 5.5f, 4.5f, -60f, 120f, false, line)
            }
            point.type == PointType.STATION -> canvas.drawCircle(0f, 0f, 2.5f, fill)
            point.type == PointType.BOOTH -> {
                canvas.drawRect(-8f, -5f, 8f, -2f, fill)
                canvas.drawRect(-6f, -2f, 6f, 5f, line)
            }
            point.type == PointType.WORKSHOP -> {
                canvas.drawLine(-6f, 0f, 6f, 0f, line)
                canvas.drawLine(0f, -6f, 0f, 6f, line)
            }
            else -> {
                for (column in -1..1) canvas.drawRect(column * 5f - 1.5f, -5f, column * 5f + 1.5f, 5f, fill)
            }
        }
        if (detailed) {
            val baseline = if (shape is Footprint.Circle) shape.radius + 7.5f else (shape as Footprint.Box).height / 2 + 8
            canvas.drawText(label, 0f, baseline, code)
        }
        canvas.restore()
    }

    private fun stroke(color: Int, width: Float) {
        line.color = color
        line.strokeWidth = width
    }
}

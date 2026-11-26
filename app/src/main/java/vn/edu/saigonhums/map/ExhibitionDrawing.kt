package vn.edu.saigonhums.map

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.Typeface
import kotlin.math.ceil
import kotlin.math.floor
import vn.edu.saigonhums.data.Access
import vn.edu.saigonhums.data.Exhibit
import vn.edu.saigonhums.data.Exhibition
import vn.edu.saigonhums.data.Footprint
import vn.edu.saigonhums.data.PointType
import vn.edu.saigonhums.state.MapSelection

/** All dimensions in this drawing, including the tap footprints, are floor-plan units. */
internal class ExhibitionDrawing(private val density: Float) {
    private val zones = Exhibition.zones.toTypedArray()
    private val points = Exhibition.exhibits.toTypedArray()
    private val byId = points.associateBy { it.id }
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

    private val ink = Color.rgb(39, 51, 44)
    private val open = Color.rgb(45, 93, 82)
    private val selected = Color.rgb(12, 91, 62)
    private val closed = Color.rgb(85, 83, 83)
    private val rust = Color.rgb(150, 62, 25)
    private val floor = Color.rgb(252, 249, 240)
    private val walls = Color.rgb(162, 150, 126)
    private val roomColors = intArrayOf(0xFFFFEDD6.toInt(), 0xFFE7EFDE.toInt(), 0xFFF6EDCC.toInt(),
        0xFFE1EEEF.toInt(), 0xFFF5E3DA.toInt(), 0xFFEAE6F1.toInt())

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val title = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ink
        typeface = Typeface.create("serif", Typeface.BOLD)
        textSize = 17f
    }
    private val code = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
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
    private var focusId: String? = null

    fun select(state: MapSelection) {
        focusId = state.focusId
        val ids = state.itinerary.toSet()
        for (i in points.indices) chosen[i] = points[i].id in ids
        route.rewind()
        state.itinerary.forEachIndexed { index, id ->
            val shape = byId.getValue(id).footprint
            if (index == 0) route.moveTo(shape.x, shape.y) else route.lineTo(shape.x, shape.y)
        }
    }

    fun draw(canvas: Canvas, scale: Float, detailed: Boolean) {
        // The exposed strips between the six room outlines form the connecting aisles.
        fill.color = 0xFFE9DFC9.toInt()
        canvas.drawRect(0f, 0f, width, height, fill)
        title.textSize = (12f * density / scale).coerceIn(17f, 22f)
        code.textSize = (9f * density / scale).coerceIn(11f, 14f)
        code.color = Color.WHITE
        for (i in zones.indices) {
            val zone = zones[i]
            val box = zone.bounds
            val left = box.x - box.width / 2
            val top = box.y - box.height / 2
            val right = left + box.width
            val bottom = top + box.height
            fill.color = floor
            canvas.drawRect(left, top, right, bottom, fill)
            fill.color = roomColors[i]
            canvas.drawRect(left, top, right, top + 30, fill)
            stroke(walls, 1f)
            canvas.drawRect(left, top, right, bottom, line)
            fill.color = ink
            canvas.drawRoundRect(left + 7, top + 5, left + 40, top + 25, 3f, 3f, fill)
            canvas.drawText(zone.id, left + 23.5f, top + 19f, code)
            canvas.drawText(zone.name, left + 48, top + 21, title)
        }
        stroke(rust, 2f)
        canvas.drawPath(route, line)
        code.textSize = 7f
        code.color = ink
        canvas.getClipBounds(visible)
        for (i in points.indices) {
            if (Rect.intersects(visible, drawBounds[i])) drawPoint(canvas, points[i], chosen[i], labels[i], detailed)
        }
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

package vn.edu.saigonhums.map

import kotlin.math.abs
import kotlin.math.min
import vn.edu.saigonhums.data.Exhibit
import vn.edu.saigonhums.data.Footprint

data class CameraPose(val scale: Float, val x: Float, val y: Float) {
    fun screenX(world: Float) = world * scale + x
    fun screenY(world: Float) = world * scale + y
    fun worldX(screen: Float) = (screen - x) / scale
    fun worldY(screen: Float) = (screen - y) / scale
}

class MapCamera(private val worldWidth: Float, private val worldHeight: Float) {
    private var width = 0f
    private var height = 0f
    var fit = CameraPose(1f, 0f, 0f)
        private set
    var pose = fit
        private set

    fun resize(width: Int, height: Int, preserveView: Boolean = false) {
        if (width <= 0 || height <= 0) return
        this.width = width.toFloat()
        this.height = height.toFloat()
        val scale = min(this.width / worldWidth, this.height / worldHeight)
        fit = CameraPose(scale, (this.width - worldWidth * scale) / 2, (this.height - worldHeight * scale) / 2)
        if (preserveView) {
            // The sheet moves over the lower edge. Keep the map at the same scale and origin
            // as long as the newly visible viewport can still satisfy its pan/zoom limits.
            val retained = pose.scale.coerceIn(fit.scale, fit.scale * 4)
            place(retained, -pose.worldX(0f) * retained, -pose.worldY(0f) * retained)
        } else {
            pose = fit
        }
    }

    fun locate(shape: Footprint) = centerOn(shape.x, shape.y, maxOf(2f, pose.scale / fit.scale))

    private fun centerOn(worldX: Float, worldY: Float, zoom: Float) {
        val scale = fit.scale * zoom.coerceIn(1f, 4f)
        place(scale, width / 2 - worldX * scale, height / 2 - worldY * scale)
    }

    fun pan(dx: Float, dy: Float) = place(pose.scale, pose.x + dx, pose.y + dy)

    fun pinch(oldX: Float, oldY: Float, newX: Float, newY: Float, factor: Float) {
        if (!factor.isFinite() || factor <= 0f) return
        val scale = (pose.scale * factor).coerceIn(fit.scale, fit.scale * 4)
        place(scale, newX - pose.worldX(oldX) * scale, newY - pose.worldY(oldY) * scale)
    }

    fun towardFit(start: CameraPose, progress: Float) {
        if (progress >= 1f) {
            pose = fit
            return
        }
        place(start.scale + (fit.scale - start.scale) * progress,
            start.x + (fit.x - start.x) * progress, start.y + (fit.y - start.y) * progress)
    }

    private fun place(scale: Float, x: Float, y: Float) {
        pose = CameraPose(scale, bounded(x, width - worldWidth * scale), bounded(y, height - worldHeight * scale))
    }

    private fun bounded(offset: Float, free: Float) =
        if (free >= 0f) free / 2 else offset.coerceIn(free, 0f)
}

fun hitTest(points: List<Exhibit>, pose: CameraPose, screenX: Float, screenY: Float): Exhibit? {
    val x = pose.worldX(screenX)
    val y = pose.worldY(screenY)
    return points.firstOrNull { point ->
        val shape = point.footprint
        val dx = x - shape.x
        val dy = y - shape.y
        when (shape) {
            is Footprint.Circle -> dx * dx + dy * dy <= shape.radius * shape.radius
            is Footprint.Box -> abs(dx) <= shape.width / 2 && abs(dy) <= shape.height / 2
        }
    }
}

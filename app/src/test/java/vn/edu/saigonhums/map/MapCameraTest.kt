package vn.edu.saigonhums.map

import org.junit.Assert.*
import org.junit.Test
import vn.edu.saigonhums.data.Exhibition
import vn.edu.saigonhums.state.MapSelection

class MapCameraTest {
    private val camera = MapCamera(516f, 676f)
    private val points = Exhibition.exhibits
    private fun near(expected: Float, actual: Float) = assertEquals(expected, actual, 0.001f)

    @Test fun screenAndWorldRoundTrip() {
        val example = CameraPose(2f, 15f, -20f)
        near(215f, example.screenX(100f))
        near(100f, example.screenY(60f))
        for (pose in listOf(example, CameraPose(0.27f, -154.8f, 61.3f), CameraPose(7.3f, -832f, -20f))) {
            for (world in listOf(0f, 12.75f, 515f, 676f)) {
                near(world, pose.worldX(pose.screenX(world)))
                near(world, pose.worldY(pose.screenY(world)))
            }
        }
    }

    @Test fun movingPinchMidpointKeepsWorldAnchor() {
        camera.resize(516, 676)
        camera.pinch(170f, 210f, 215f, 275f, 2.5f)
        near(2.5f, camera.pose.scale)
        near(170f, camera.pose.worldX(215f))
        near(210f, camera.pose.worldY(275f))
        camera.pinch(215f, 275f, 196f, 280f, 1f)
        near(170f, camera.pose.worldX(196f))
        near(210f, camera.pose.worldY(280f))
    }

    @Test fun clampsScaleAndAllFourEdges() {
        camera.resize(516, 676)
        camera.pinch(300f, 200f, 300f, 200f, 40f)
        near(4f, camera.pose.scale)
        camera.pan(10_000f, 10_000f)
        near(0f, camera.pose.x)
        near(0f, camera.pose.y)
        camera.pan(-10_000f, -10_000f)
        near(-1548f, camera.pose.x)
        near(-2028f, camera.pose.y)
        camera.pinch(170f, 210f, 250f, 290f, 0.001f)
        assertEquals(camera.fit, camera.pose)
    }

    @Test fun undersizedAxisIsCenteredAndResetEndsAtFit() {
        camera.resize(1032, 676)
        camera.pan(2000f, -2000f)
        near(258f, camera.pose.x)
        camera.pinch(460f, 230f, 510f, 240f, 1.5f)
        near(129f, camera.pose.x)
        val start = camera.pose
        camera.towardFit(start, 0.5f)
        near(1.25f, camera.pose.scale)
        camera.towardFit(start, 1f)
        assertEquals(camera.fit, camera.pose)
        camera.resize(516, 1352)
        camera.pan(-400f, 700f)
        near(338f, camera.pose.y)
    }

    @Test fun locateCentersTheStopWithinBoundsAndRetainsZoomOnSheetResize() {
        camera.resize(516, 676)
        val target = points.first { it.id == "K04-T01" }.footprint
        camera.locate(target)
        near(258f, camera.pose.screenX(target.x))
        near(338f, camera.pose.screenY(target.y))
        camera.resize(516, 520, preserveView = true)
        near(258f, camera.pose.screenX(target.x))
        near(338f, camera.pose.screenY(target.y))
        near(2f, camera.pose.scale)
        camera.locate(target)
        near(260f, camera.pose.screenY(target.y))
        camera.locate(points.first().footprint)
        near(0f, camera.pose.y)
    }

    @Test fun transformedHitsUseCirclesBoxesAndAisles() {
        camera.resize(516, 676)
        camera.pinch(90f, 110f, 90f, 110f, 2f)
        camera.pan(-13f, -17f)
        for (pose in listOf(camera.fit, camera.pose)) {
            fun id(x: Float, y: Float) = hitTest(points, pose, pose.screenX(x), pose.screenY(y))?.id
            assertEquals("K01-T01", id(40f, 62f))
            assertEquals("K01-T01", id(48.9f, 62f))
            assertNull(id(49.1f, 62f))
            assertNull(id(48f, 70f))
            assertEquals("K01-T02", id(76f, 62f))
            assertEquals("K01-G01", id(74.9f, 199.9f))
            assertNull(id(75.1f, 200.1f))
            assertNull(id(256f, 187f))
            assertNull(id(120f, 226f))
        }
    }

    @Test fun togglesOnlyOpenIdAndKeepsIndependentFocus() {
        val byId = points.associateBy { it.id }
        fun MapSelection.tapId(id: String) = tap(byId.getValue(id))
        val selected = MapSelection().tapId("K01-T01").tapId("K01-T02").tapId("K04-T01")
        val removed = selected.tapId("K01-T02")
        assertEquals(listOf("K01-T01", "K04-T01"), removed.itinerary)
        assertEquals("K01-T02", removed.focusId)
        val closed = removed.tapId("K01-T24")
        assertEquals(removed.itinerary, closed.itinerary)
        assertEquals("K01-T24", closed.focusId)
    }
}

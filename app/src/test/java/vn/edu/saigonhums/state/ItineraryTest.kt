package vn.edu.saigonhums.state

import org.junit.Assert.assertEquals
import org.junit.Test
import vn.edu.saigonhums.data.Exhibition

class ItineraryTest {
    private val stops = Exhibition.exhibits.associateBy { it.id }
    private val a = "K01-T01"
    private val b = "K02-T01"
    private val c = "K04-T01"
    private fun MapSelection.tap(id: String) = tap(stops.getValue(id))
    private val three = MapSelection().tap(a).tap(b).tap(c).copy(expanded = true)

    @Test fun removingTheMiddleStopPreservesEitherFocus() {
        for (focus in listOf(c, b)) {
            val before = three.locate(focus)
            assertEquals(listOf(a, b, c), before.itinerary)
            val after = before.remove(b)
            assertEquals(MapSelection(focus, listOf(a, c), expanded = true), after)
            assertEquals(after, after.remove(b))
            assertEquals(after, after.locate(b))
        }
    }

    @Test fun togglingAndReaddingAppendsOnlyOnce() {
        val readded = three.tap(b).tap(b)
        assertEquals(listOf(a, c, b), readded.itinerary)
        assertEquals(readded, readded.locate(b).locate(b))
        assertEquals(readded.itinerary, readded.tap("K01-T24").itinerary)
        val empty = readded.remove(a).remove(c).remove(b).remove(b)
        assertEquals(MapSelection(b, emptyList(), expanded = true), empty)
    }
}

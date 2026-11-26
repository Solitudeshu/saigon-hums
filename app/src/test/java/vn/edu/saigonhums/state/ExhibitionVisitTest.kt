package vn.edu.saigonhums.state

import org.junit.Assert.*
import org.junit.Test
import vn.edu.saigonhums.data.Access
import vn.edu.saigonhums.data.Exhibition
import vn.edu.saigonhums.data.PointType

class ExhibitionVisitTest {
    private val points = Exhibition.exhibits.associateBy { it.id }

    @Test fun filtersIntersectAndRejectOutsideTapsWithoutChangingItinerary() {
        val hall = points.getValue("K06-H01")
        val rain = points.getValue("K04-T01")
        val state = MapSelection().tap(rain).tap(hall).copy(filter = MapFilter("K01", PointType.HALL))
        assertFalse(points.values.any(state.filter::matches))
        assertEquals(state, state.tap(rain))
        val one = state.copy(filter = state.filter.copy(zoneId = "K06"))
        assertEquals(listOf(hall), points.values.filter(one.filter::matches))
        assertEquals(listOf(rain.id, hall.id), one.itinerary)
        assertEquals(listOf(rain.id), one.tap(hall).itinerary)
    }

    @Test fun bookingBelongsToTheSessionAndSurvivesRemovingTheVenue() {
        val hall = points.getValue("K06-H01")
        val workshop = points.getValue("K02-P01")
        val session = hall.sessions.single()
        val state = MapSelection().tap(hall).book(hall, session).book(hall, session).remove(hall.id)
        assertEquals(setOf("HALL-02"), state.bookings)
        assertEquals(0, state.available(session))
        assertTrue(state.itinerary.isEmpty())
        val second = state.book(workshop, workshop.sessions.single())
        assertEquals(setOf("HALL-02", "WS-01"), second.bookings)
        assertEquals(8, second.available(workshop.sessions.single()))
    }

    @Test fun fullClosedAndForeignSessionsCannotBeBooked() {
        val full = points.getValue("K03-H01")
        val closed = points.getValue("K02-P01").copy(access = Access.Closed("Bảo trì"))
        val state = MapSelection()
        assertEquals(state, state.book(full, full.sessions.single()))
        assertEquals(state, state.book(closed, closed.sessions.single()))
        assertEquals(state, state.book(full, closed.sessions.single()))
    }
}

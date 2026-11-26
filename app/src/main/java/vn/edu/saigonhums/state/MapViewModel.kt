package vn.edu.saigonhums.state

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import vn.edu.saigonhums.data.Access
import vn.edu.saigonhums.data.Exhibit
import vn.edu.saigonhums.data.PointType
import vn.edu.saigonhums.data.Session

data class MapFilter(val zoneId: String? = null, val type: PointType? = null) {
    fun matches(point: Exhibit) =
        (zoneId == null || point.zoneId == zoneId) && (type == null || point.type == type)
}

data class MapSelection(
    val focusId: String? = null,
    val itinerary: List<String> = emptyList(),
    val expanded: Boolean = false,
    val filter: MapFilter = MapFilter(),
    val bookings: Set<String> = emptySet(),
) {
    fun available(session: Session) = session.initiallyAvailable - if (session.id in bookings) 1 else 0

    fun book(point: Exhibit, session: Session): MapSelection {
        if (point.access is Access.Closed || session !in point.sessions ||
            session.id in bookings || available(session) <= 0) return this
        return copy(bookings = bookings + session.id)
    }

    fun tap(point: Exhibit): MapSelection {
        if (!filter.matches(point)) return this
        val next = when {
            point.access is Access.Closed -> itinerary
            point.id in itinerary -> itinerary - point.id
            else -> itinerary + point.id
        }
        return copy(focusId = point.id, itinerary = next)
    }

    fun locate(id: String) = if (id in itinerary) copy(focusId = id) else this

    fun remove(id: String) = if (id in itinerary) copy(itinerary = itinerary - id) else this
}

class MapViewModel : ViewModel() {
    private val selection = MutableLiveData(MapSelection())
    val state: LiveData<MapSelection> = selection

    private fun update(next: MapSelection) {
        if (next != selection.value) selection.value = next
    }

    fun tap(point: Exhibit) = update(selection.value!!.tap(point))

    fun setFilter(filter: MapFilter) = update(selection.value!!.copy(filter = filter))

    fun book(point: Exhibit, session: Session) = update(selection.value!!.book(point, session))

    fun locate(point: Exhibit, clearFilter: Boolean): Boolean {
        val id = point.id
        val current = selection.value!!
        if (id !in current.itinerary) return false
        if (!current.filter.matches(point) && !clearFilter) return false
        val filter = if (clearFilter) MapFilter() else current.filter
        update(current.locate(id).copy(filter = filter))
        return true
    }

    fun remove(id: String) = update(selection.value!!.remove(id))

    fun setExpanded(expanded: Boolean) = update(selection.value!!.copy(expanded = expanded))
}

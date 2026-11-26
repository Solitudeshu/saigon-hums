package vn.edu.saigonhums.state

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import vn.edu.saigonhums.data.Access
import vn.edu.saigonhums.data.Exhibit

data class MapSelection(
    val focusId: String? = null,
    val itinerary: List<String> = emptyList(),
    val expanded: Boolean = false,
) {
    fun tap(point: Exhibit): MapSelection {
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

    fun locate(id: String): Boolean {
        val current = selection.value!!
        if (id !in current.itinerary) return false
        update(current.locate(id))
        return true
    }

    fun remove(id: String) = update(selection.value!!.remove(id))

    fun setExpanded(expanded: Boolean) = update(selection.value!!.copy(expanded = expanded))
}

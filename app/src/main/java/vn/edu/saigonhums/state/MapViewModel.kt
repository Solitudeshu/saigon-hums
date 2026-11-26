package vn.edu.saigonhums.state

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import vn.edu.saigonhums.data.Access
import vn.edu.saigonhums.data.Exhibit

data class MapSelection(val focusId: String? = null, val itinerary: List<String> = emptyList()) {
    fun tap(point: Exhibit): MapSelection {
        val next = when {
            point.access is Access.Closed -> itinerary
            point.id in itinerary -> itinerary - point.id
            else -> itinerary + point.id
        }
        return MapSelection(point.id, next)
    }
}

class MapViewModel : ViewModel() {
    private val selection = MutableLiveData(MapSelection())
    val state: LiveData<MapSelection> = selection

    fun tap(point: Exhibit) {
        selection.value = selection.value!!.tap(point)
    }
}

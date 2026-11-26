package vn.edu.saigonhums.map

import android.app.Activity
import android.app.AlertDialog
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.TextView
import vn.edu.saigonhums.ExhibitionType
import vn.edu.saigonhums.R
import vn.edu.saigonhums.data.Exhibition
import vn.edu.saigonhums.data.PointType
import vn.edu.saigonhums.state.MapFilter
import vn.edu.saigonhums.showExhibitionDialog

internal class MapFilterControls(private val activity: Activity, change: (MapFilter) -> Unit) {
    private val zone = activity.findViewById<Button>(R.id.zone_filter)
    private val type = activity.findViewById<Button>(R.id.type_filter)
    private val clear = activity.findViewById<Button>(R.id.clear_filter)
    private val empty = activity.findViewById<TextView>(R.id.no_matches)
    private val zoneIds = listOf(null) + Exhibition.zones.map { it.id }
    private val zoneNames = listOf(activity.getString(R.string.all_zones)) +
        Exhibition.zones.map { activity.getString(R.string.zone_label, it.id, it.name) }
    private val typeLabels = mapOf(null to R.string.all_types, PointType.STATION to R.string.type_station,
        PointType.BOOTH to R.string.type_booth, PointType.WORKSHOP to R.string.type_workshop,
        PointType.HALL to R.string.type_hall)
    private val types = typeLabels.keys.toList()
    private val typeNames = typeLabels.values.map(activity::getString)
    private var current = MapFilter()

    init {
        listOf(zone, type, clear, empty).forEach { it.typeface = ExhibitionType.caption(activity) }
        zone.setOnClickListener {
            choose(R.string.choose_zone, zoneNames, zoneIds.indexOf(current.zoneId)) {
                change(current.copy(zoneId = zoneIds[it]))
            }
        }
        type.setOnClickListener {
            choose(R.string.choose_type, typeNames, types.indexOf(current.type)) {
                change(current.copy(type = types[it]))
            }
        }
        clear.setOnClickListener { change(MapFilter()) }
    }

    private fun choose(title: Int, labels: List<String>, selected: Int, select: (Int) -> Unit) {
        val face = ExhibitionType.caption(activity)
        val choices = object : ArrayAdapter<String>(activity, android.R.layout.simple_list_item_single_choice, labels) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View =
                (super.getView(position, convertView, parent) as TextView).apply { typeface = face }
        }
        AlertDialog.Builder(activity).setTitle(title)
            .setSingleChoiceItems(choices, selected) { dialog, index ->
                dialog.dismiss()
                select(index)
            }.setNegativeButton(R.string.cancel, null).showExhibitionDialog()
    }

    fun show(filter: MapFilter) {
        current = filter
        zone.text = if (filter.zoneId == null) activity.getString(R.string.zone_filter_label)
            else zoneNames[zoneIds.indexOf(filter.zoneId)]
        type.text = if (filter.type == null) activity.getString(R.string.type_filter_label)
            else typeNames[types.indexOf(filter.type)]
        clear.visibility = if (filter == MapFilter()) View.GONE else View.VISIBLE
        empty.visibility = if (Exhibition.exhibits.none(filter::matches)) View.VISIBLE else View.GONE
    }
}

package vn.edu.saigonhums.sheet

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.TextView
import vn.edu.saigonhums.ExhibitionType
import vn.edu.saigonhums.R
import vn.edu.saigonhums.data.Exhibit
import vn.edu.saigonhums.state.MapFilter

internal class ItineraryAdapter(
    context: Context,
    private val points: Map<String, Exhibit>,
    private val locate: (String) -> Unit,
    private val remove: (String) -> Unit,
) : BaseAdapter() {
    private var ids: List<String> = emptyList()
    private val caption = ExhibitionType.caption(context)
    private val station = ExhibitionType.station(context)
    private val inflater = LayoutInflater.from(context)

    private var filter = MapFilter()

    fun submit(order: List<String>, conditions: MapFilter) {
        if (ids == order && filter == conditions) return
        filter = conditions
        ids = order
        notifyDataSetChanged()
    }

    override fun getCount() = ids.size
    override fun getItem(position: Int) = points.getValue(ids[position])
    override fun getItemId(position: Int) = position.toLong()

    private inner class Row(view: View) {
        val number: TextView = view.findViewById(R.id.stop_number)
        val name: TextView = view.findViewById(R.id.stop_name)
        val code: TextView = view.findViewById(R.id.stop_code)
        val target: View = view.findViewById(R.id.locate_stop)
        val button: Button = view.findViewById(R.id.remove_stop)
        lateinit var id: String

        init {
            number.typeface = caption
            name.typeface = station
            code.typeface = caption
            button.typeface = caption
            target.setOnClickListener { locate(id) }
            button.setOnClickListener { remove(id) }
        }
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: inflater.inflate(R.layout.itinerary_stop, parent, false).also { it.tag = Row(it) }
        val row = view.tag as Row
        val stop = getItem(position)
        row.id = stop.id
        row.number.text = parent.context.getString(R.string.stop_ordinal, position + 1)
        row.name.text = stop.name
        val outside = !filter.matches(stop)
        row.code.text = if (outside) parent.context.getString(R.string.outside_filter, stop.id) else stop.id
        val target = parent.context.getString(R.string.locate_stop, stop.id, stop.name)
        row.target.contentDescription = if (outside) parent.context.getString(R.string.outside_filter, target) else target
        row.button.contentDescription = parent.context.getString(R.string.remove_stop, stop.id)
        return view
    }
}

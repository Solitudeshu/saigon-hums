package vn.edu.saigonhums.sheet

import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import vn.edu.saigonhums.ExhibitionType
import vn.edu.saigonhums.R
import vn.edu.saigonhums.data.Access
import vn.edu.saigonhums.data.Exhibit
import vn.edu.saigonhums.data.Session
import vn.edu.saigonhums.state.MapSelection

internal class SessionTickets(private val group: LinearLayout, private val book: (Exhibit, Session) -> Unit) {
    fun show(point: Exhibit?, state: MapSelection) {
        group.removeAllViews()
        group.visibility = if (point == null || point.sessions.isEmpty()) View.GONE else View.VISIBLE
        if (point == null) return
        val context = group.context
        for (session in point.sessions) {
            val ticket = LayoutInflater.from(context).inflate(R.layout.session_ticket, group, false)
            ticket.findViewById<TextView>(R.id.session_meta).apply {
                typeface = ExhibitionType.caption(context)
                text = context.getString(R.string.session_meta, session.id, session.time, session.capacity)
            }
            ticket.findViewById<TextView>(R.id.session_name).apply {
                typeface = ExhibitionType.station(context)
                text = session.name
            }
            val available = state.available(session)
            ticket.findViewById<TextView>(R.id.seats).apply {
                typeface = ExhibitionType.caption(context)
                text = context.getString(R.string.seats, available)
            }
            ticket.findViewById<Button>(R.id.book).apply {
                typeface = ExhibitionType.caption(context)
                val action = when {
                    session.id in state.bookings -> R.string.booked
                    point.access is Access.Closed -> R.string.room_closed
                    available <= 0 -> R.string.full
                    else -> R.string.book
                }
                setText(action)
                isEnabled = action == R.string.book
                setOnClickListener { book(point, session) }
            }
            group.addView(ticket)
        }
    }
}

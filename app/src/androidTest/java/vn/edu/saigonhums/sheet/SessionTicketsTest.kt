package vn.edu.saigonhums.sheet

import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import org.junit.Assert.*
import org.junit.Test
import vn.edu.saigonhums.MainActivity
import vn.edu.saigonhums.R
import vn.edu.saigonhums.data.Access
import vn.edu.saigonhums.data.Exhibition
import vn.edu.saigonhums.state.MapSelection

class SessionTicketsTest {
    @Test fun closedWorkshopShowsCapacityAndAnUnavailableAction() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val closed = Exhibition.exhibits.single { it.id == "K02-P01" }.copy(access = Access.Closed("Bảo trì"))
                val group = LinearLayout(activity)
                SessionTickets(group) { _, _ -> fail("Closed venue accepted a booking") }.show(closed, MapSelection())
                assertEquals("Còn 9 chỗ", group.findViewById<TextView>(R.id.seats).text.toString())
                val button = group.findViewById<Button>(R.id.book)
                assertFalse(button.isEnabled)
                assertEquals("Phòng tạm đóng", button.text.toString())
            }
        }
    }
}

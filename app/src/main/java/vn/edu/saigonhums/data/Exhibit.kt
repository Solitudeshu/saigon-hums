package vn.edu.saigonhums.data

enum class PointType { STATION, BOOTH, WORKSHOP, HALL }

sealed interface Footprint {
    val x: Float
    val y: Float

    data class Circle(override val x: Float, override val y: Float, val radius: Float) : Footprint
    data class Box(
        override val x: Float,
        override val y: Float,
        val width: Float,
        val height: Float,
    ) : Footprint
}

sealed interface Access {
    data object Open : Access
    data class Closed(val reason: String) : Access
}

enum class Sound(val stationName: String, val description: String) {
    BICYCLE_BELL("Chuông xe đầu hẻm", "Hai tiếng chuông xe đạp ngân từ đầu con hẻm dẫn vào chợ."),
    COFFEE_DRIPS("Cà phê phin", "Từng giọt cà phê rơi qua phin trong quán vừa mở cửa."),
    NOON_FAN("Quạt trưa", "Cánh quạt quay đều trong căn gác giữa buổi trưa."),
    RAIN_ON_TIN("Mưa trên mái tôn", "Hạt mưa gõ dày rồi thưa trên mái hiên bằng tôn."),
    RIVER_WATER("Nước vỗ bến sông", "Sóng vỗ từng đợt vào bậc đá khi bến sông lên đèn."),
    NIGHT_CRICKETS("Dế đêm", "Tiếng dế râm ran giữa những khoảng lặng sau nửa đêm."),
}

data class Session(
    val id: String,
    val name: String,
    val time: String,
    val capacity: Int,
    val reserved: Int,
) {
    val initiallyAvailable: Int get() = capacity - reserved
}

data class Exhibit(
    val id: String,
    val zoneId: String,
    val type: PointType,
    val name: String,
    val description: String,
    val footprint: Footprint,
    val access: Access = Access.Open,
    val sound: Sound? = null,
    val sessions: List<Session> = emptyList(),
)

data class Zone(val id: String, val name: String, val bounds: Footprint.Box, val exhibits: List<Exhibit>)

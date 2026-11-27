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

enum class Sound(val stationName: String, val description: String, val seconds: Int) {
    BICYCLE_BELL("Chuông xe đầu hẻm", "Chuông xe vừa khuất đầu hẻm. Tiếng líp xe khác lại gần.", 84),
    COFFEE_DRIPS("Cà phê phin", "Nước rót qua phin, giọt thưa dần. Chiếc thìa chạm thành tách.", 88),
    NOON_FAN("Quạt trưa", "Gió quét ngang căn gác. Mỗi vòng trở lại có một tiếng cót két nhỏ.", 96),
    RAIN_ON_TIN("Mưa trên mái tôn", "Mưa dồn trên mái hiên. Khi mưa ngớt, máng xối vẫn nhỏ giọt.", 108),
    RIVER_WATER("Nước vỗ bến sông", "Máy đò xa dần. Sóng tới sau, vỗ từng bậc đá bên bến.", 100),
    NIGHT_CRICKETS("Dế đêm", "Từ hai phía của bờ cỏ, tiếng dế gọi rồi đợi nhau đáp lại.", 112),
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

package vn.edu.saigonhums.data

private data class ZoneProgram(
    val name: String,
    val sound: Sound,
    val ambience: String,
    val booths: Pair<String, String>,
    val venue: Venue? = null,
)

private data class Venue(val type: PointType, val name: String, val description: String, val session: Session)

object Exhibition {
    private val program = listOf(
        ZoneProgram("Chợ sớm", Sound.BICYCLE_BELL, "tiếng rao xen lẫn tiếng bánh xe lăn trên nền chợ",
            "Sạp rau đầu chợ" to "Gánh hàng rong"),
        ZoneProgram("Phố thức giấc", Sound.COFFEE_DRIPS, "nhịp dọn bàn và kéo ghế trong những quán cóc",
            "Quầy cà phê phin" to "Sạp báo sáng",
            Venue(PointType.WORKSHOP, "Phòng thực hành", "Thử thu tiếng động từ vật dụng hằng ngày.",
                Session("WS-01", "Thu tiếng đồ vật", "09:30", 12, 3))),
        ZoneProgram("Giữa trưa", Sound.NOON_FAN, "tiếng quạt đều đều trong những căn gác nghỉ trưa",
            "Quán cơm trưa" to "Quầy nước sâm",
            Venue(PointType.HALL, "Hội trường giữa trưa", "Buổi nghe chung về những âm thanh trong chợ.",
                Session("HALL-01", "Nhịp sống chợ", "12:00", 20, 20))),
        ZoneProgram("Mưa chiều", Sound.RAIN_ON_TIN, "tiếng nước mưa chảy dọc mái hiên",
            "Hiên sửa xe" to "Sạp áo mưa"),
        ZoneProgram("Lên đèn", Sound.RIVER_WATER, "tiếng sóng vỗ bậc đá bên bến sông",
            "Quầy vé phà" to "Gánh bánh bên sông",
            Venue(PointType.WORKSHOP, "Phòng phối âm", "Thực hành ghép âm nước và tiếng tàu qua bến.",
                Session("WS-02", "Phối âm bến sông", "18:00", 10, 0))),
        ZoneProgram("Sau nửa đêm", Sound.NIGHT_CRICKETS, "tiếng côn trùng vọng qua những con hẻm vắng",
            "Xe hủ tiếu đêm" to "Quán trà khuya",
            Venue(PointType.HALL, "Hội trường đêm", "Khám phá thành phố bằng thính giác khi đèn tắt.",
                Session("HALL-02", "Nghe Sài Gòn trong bóng tối", "20:00", 20, 19))),
    )

    val zones = arrange(2)
    val landscapeZones by lazy { arrange(3) }
    val exhibits: List<Exhibit> = zones.flatMap { it.exhibits }

    private fun arrange(columns: Int) = program.mapIndexed { index, entry -> createZone(index, entry, columns) }

    private fun createZone(index: Int, program: ZoneProgram, columns: Int): Zone {
        val zoneId = "K" + twoDigits(index + 1)
        val left = 16f + index % columns * 256f
        val top = 16f + index / columns * 222f
        val bounds = Footprint.Box(left + 114f, top + 100f, 228f, 200f)
        val points = buildList {
            repeat(24) { slot ->
                val number = twoDigits(slot + 1)
                val sound = program.sound.takeIf { slot == 0 }
                val position = Footprint.Circle(left + 24 + slot % 6 * 36, top + 46 + slot / 6 * 29, 9f)
                val access = if (zoneId == "K01" && slot == 23) {
                    Access.Closed("Trạm đang thay tai nghe.")
                } else Access.Open
                add(Exhibit("$zoneId-T$number", zoneId, PointType.STATION,
                    sound?.stationName ?: "Trạm $number · ${program.name}",
                    sound?.description ?: "Tại đây có thể nghe ${program.ambience}.",
                    position, access, sound))
            }
            listOf(program.booths.first, program.booths.second).forEachIndexed { slot, name ->
                add(Exhibit("$zoneId-G" + twoDigits(slot + 1), zoneId, PointType.BOOTH, name,
                    "Ghé $name trong khu ${program.name} để khám phá ${program.ambience}.",
                    Footprint.Box(left + 35 + slot * 66, top + 171, 48f, 26f)))
            }
            program.venue?.let { venue ->
                val suffix = if (venue.type == PointType.WORKSHOP) "P01" else "H01"
                add(Exhibit("$zoneId-$suffix", zoneId, venue.type, venue.name, venue.description,
                    Footprint.Box(left + 177, top + 171, 64f, 34f), sessions = listOf(venue.session)))
            }
        }
        return Zone(zoneId, program.name, bounds, points)
    }

    private fun twoDigits(value: Int) = value.toString().padStart(2, '0')
}

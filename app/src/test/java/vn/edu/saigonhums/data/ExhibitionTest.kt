package vn.edu.saigonhums.data

import org.junit.Assert.*
import org.junit.Test
import vn.edu.saigonhums.R
import vn.edu.saigonhums.audio.previewResources

class ExhibitionTest {
    private val zones = Exhibition.zones
    private val points = Exhibition.exhibits
    private val byId = points.associateBy { it.id }

    @Test fun landscapeRefoldsTheSameStopsIntoThreeColumns() {
        val wide = Exhibition.landscapeZones
        assertEquals(3, wide.map { it.bounds.x }.distinct().size)
        assertEquals(2, wide.map { it.bounds.y }.distinct().size)
        for ((regular, folded) in zones.zip(wide)) {
            assertEquals(regular.id, folded.id)
            assertEquals(regular.exhibits.map { it.id }, folded.exhibits.map { it.id })
            for ((a, b) in regular.exhibits.zip(folded.exhibits)) {
                assertEquals(a, b.copy(footprint = a.footprint))
                assertEquals(a.footprint.x - regular.bounds.x, b.footprint.x - folded.bounds.x, 0f)
                assertEquals(a.footprint.y - regular.bounds.y, b.footprint.y - folded.bounds.y, 0f)
            }
        }
    }

    @Test fun sixZonesHaveExpectedTotals() {
        assertEquals(listOf("Chợ sớm", "Phố thức giấc", "Giữa trưa", "Mưa chiều", "Lên đèn", "Sau nửa đêm"),
            zones.map { it.name })
        assertEquals(mapOf(PointType.STATION to 144, PointType.BOOTH to 12, PointType.WORKSHOP to 2,
            PointType.HALL to 2), points.groupingBy { it.type }.eachCount())
        assertEquals(160, points.size)
        assertEquals(160, byId.size)
        for (zone in zones) {
            assertEquals(24, zone.exhibits.count { it.type == PointType.STATION })
            assertEquals(2, zone.exhibits.count { it.type == PointType.BOOTH })
            assertTrue(zone.exhibits.all { it.zoneId == zone.id })
        }
    }

    @Test fun pointIdsHaveStableOrderAndVenueLocations() {
        val venues = mapOf(2 to "P01", 3 to "H01", 5 to "P01", 6 to "H01")
        for ((index, zone) in zones.withIndex()) {
            val prefix = "K0${index + 1}"
            assertEquals(prefix, zone.id)
            val suffixes = (1..24).map { "T" + it.toString().padStart(2, '0') } +
                listOf("G01", "G02") + listOfNotNull(venues[index + 1])
            assertEquals(suffixes.map { "$prefix-$it" }, zone.exhibits.map { it.id })
        }
    }

    @Test fun featuredStationsAndOnlyBundledSoundsHavePreviews() {
        val sounds = listOf(Sound.BICYCLE_BELL, Sound.COFFEE_DRIPS, Sound.NOON_FAN,
            Sound.RAIN_ON_TIN, Sound.RIVER_WATER, Sound.NIGHT_CRICKETS)
        assertEquals((1..6).map { "K0$it-T01" }, points.filter { it.sound != null }.map { it.id })
        sounds.forEachIndexed { index, sound ->
            val station = byId.getValue("K0${index + 1}-T01")
            assertEquals(sound, station.sound)
            assertEquals(sound.stationName, station.name)
            assertEquals(Access.Open, station.access)
        }
        val resources = listOf(R.raw.bicycle_bell, R.raw.coffee_drips, R.raw.noon_fan,
            R.raw.rain_on_tin, R.raw.river_water, R.raw.night_crickets)
        assertEquals(sounds.zip(resources).toMap(), previewResources)
    }

    @Test fun fixturesIncludeAClosedStationAndAnOpenSilentStation() {
        val reason = (byId.getValue("K01-T24").access as Access.Closed).reason
        assertTrue(reason.isNotBlank())
        assertEquals(Access.Open, byId.getValue("K01-T02").access)
        assertNull(byId.getValue("K01-T02").sound)
        assertFalse(zones.first().exhibits.any { it.type == PointType.HALL })
    }

    @Test fun sessionsMatchTheProgramAndInitialSeatCounts() {
        val expected = mapOf(
            "K02-P01" to Session("WS-01", "Thu tiếng đồ vật", "09:30", 12, 3),
            "K03-H01" to Session("HALL-01", "Nhịp sống chợ", "12:00", 20, 20),
            "K05-P01" to Session("WS-02", "Phối âm bến sông", "18:00", 10, 0),
            "K06-H01" to Session("HALL-02", "Nghe Sài Gòn trong bóng tối", "20:00", 20, 19),
        )
        assertEquals(expected.keys, points.filter { it.sessions.isNotEmpty() }.map { it.id }.toSet())
        for ((id, session) in expected) {
            assertEquals(Access.Open, byId.getValue(id).access)
            assertEquals(listOf(session), byId.getValue(id).sessions)
        }
        assertEquals(listOf(9, 0, 10, 1), expected.keys.map { byId.getValue(it).sessions.single().initiallyAvailable })
    }

    @Test fun stationGridsAndFootprintsFitInsideTheirZone() {
        for (zone in zones) {
            val bounds = zone.bounds
            val stations = zone.exhibits.filter { it.type == PointType.STATION }
            assertEquals(6, stations.map { it.footprint.x }.distinct().size)
            assertEquals(4, stations.map { it.footprint.y }.distinct().size)
            assertEquals(24, stations.map { it.footprint.x to it.footprint.y }.distinct().size)
            for (point in zone.exhibits) {
                val shape = point.footprint
                val (halfWidth, halfHeight) = when (shape) {
                    is Footprint.Circle -> shape.radius to shape.radius
                    is Footprint.Box -> shape.width / 2 to shape.height / 2
                }
                assertTrue(point.id, halfWidth > 0 && halfHeight > 0)
                assertTrue(point.id, kotlin.math.abs(shape.x - bounds.x) + halfWidth <= bounds.width / 2)
                assertTrue(point.id, kotlin.math.abs(shape.y - bounds.y) + halfHeight <= bounds.height / 2)
            }
        }
    }
}

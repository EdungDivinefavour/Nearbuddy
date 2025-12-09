package ca.edung.nearbuddy.utils

import org.junit.Assert.*
import org.junit.Test

class DistanceUtilsTest {

    @Test
    fun `latDelta calculates correct latitude delta`() {
        val delta = DistanceUtils.latDelta(111.0)
        assertEquals(1.0, delta, 0.01)
    }

    @Test
    fun `lngDelta varies with latitude`() {
        val radius = 111.0
        val deltaEquator = DistanceUtils.lngDelta(0.0, radius)
        val deltaHighLat = DistanceUtils.lngDelta(60.0, radius)
        assertTrue(deltaHighLat > deltaEquator)
    }

    @Test
    fun `haversineDistance calculates distance correctly`() {
        val distance = DistanceUtils.haversineDistance(43.65, -79.38, 45.50, -73.57)
        assertEquals(500.0, distance, 50.0)
    }
}


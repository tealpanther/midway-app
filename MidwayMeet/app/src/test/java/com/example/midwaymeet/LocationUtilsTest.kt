package com.example.midwaymeet

import com.example.midwaymeet.utils.LocationUtils
import org.junit.Test
import org.junit.Assert.*

class LocationUtilsTest {
    
    @Test
    fun testCalculateMidpoint() {
        // Test known coordinates (New York and Los Angeles)
        val nyLat = 40.7128
        val nyLon = -74.0060
        val laLat = 34.0522
        val laLon = -118.2437
        
        val midpoint = LocationUtils.calculateMidpoint(nyLat, nyLon, laLat, laLon)
        
        // Expected midpoint approximately near Colorado
        assertTrue(midpoint.first > 37.0 && midpoint.first < 39.0)
        assertTrue(midpoint.second > -102.0 && midpoint.second < -100.0)
    }
    
    @Test
    fun testCalculateDistance() {
        // Test distance between two close points
        val distance = LocationUtils.calculateDistance(40.7128, -74.0060, 40.7138, -74.0070)
        
        // Should be approximately 0.137 km
        assertTrue(distance > 0.13 && distance < 0.14)
    }
}
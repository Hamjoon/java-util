package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class TrackingMap_toString_10_SBTest {

    @Test
    public void testToString() {
        // Create a TrackingMap and populate it
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>();
        trackingMap.put("one", 1);
        trackingMap.put("two", 2);

        // Build an equivalent plain HashMap for expected output
        Map<String, Integer> expected = new HashMap<>();
        expected.put("one", 1);
        expected.put("two", 2);

        // Verify that toString mirrors the internal map's toString
        assertEquals(expected.toString(), trackingMap.toString());

        // Modify the map and verify the string representation updates accordingly
        trackingMap.remove("one");
        expected.remove("one");
        assertEquals(expected.toString(), trackingMap.toString());

        // Clear the map and verify the empty representation
        trackingMap.clear();
        expected.clear();
        assertEquals(expected.toString(), trackingMap.toString());
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_isEmpty_7_SBDTest {

    @Test
    public void testIsEmpty() {
        // Create a fresh TrackingMap instance – it should be empty initially.
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();
        assertTrue("A newly created TrackingMap must be empty", map.isEmpty());

        // Add a single entry and verify that the map is no longer empty.
        map.put("key", 42);
        assertFalse("TrackingMap should report not empty after a put()", map.isEmpty());

        // Remove all entries and confirm that the map reports empty again.
        map.clear();
        assertTrue("TrackingMap should be empty after clear()", map.isEmpty());
    }
}

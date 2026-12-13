package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_size_6_SBTest {

    @Test
    public void testSize() {
        // Create an empty TrackingMap (the underlying map is a plain HashMap)
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Verify that a newly created map reports size 0
        assertEquals("Empty map should have size 0", 0, map.size());

        // Add three distinct entries
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Map should report size 3 after three puts", 3, map.size());

        // Updating an existing key must not change the size
        map.put("two", 22);
        assertEquals("Updating an existing key should not affect size", 3, map.size());

        // Remove one entry and verify size decreases
        map.remove("one");
        assertEquals("Map should report size 2 after a removal", 2, map.size());

        // Clear the map and verify size returns to 0
        map.clear();
        assertEquals("Map should be empty after clear()", 0, map.size());
    }
}

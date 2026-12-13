package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import java.util.HashMap;
import static org.junit.Assert.*;

public class TrackingMap_get_1_STest {

    @Test
    public void testGet() {
        // TrackingMap does not have a no‑arg constructor; wrap a regular HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Populate the map with some entries
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify that get returns the correct value for an existing key
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // Verify that get returns null for a key that is not present
        assertNull(map.get("four"));

        // Verify that get does not modify the map's size or contents
        int expectedSize = 3;
        assertEquals(expectedSize, map.size());
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsKey("two"));
        assertTrue(map.containsKey("three"));
        assertFalse(map.containsKey("four"));

        // Verify that get works with a null key if the map permits it
        map.put(null, 99);
        assertEquals(Integer.valueOf(99), map.get(null));

        // Clean up the null entry to keep the map consistent for further tests
        map.remove(null);
        assertNull(map.get(null));
    }
}

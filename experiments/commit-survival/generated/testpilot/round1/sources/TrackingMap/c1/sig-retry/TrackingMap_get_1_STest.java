package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Tests for {@link TrackingMap#get(Object)}.
 */
public class TrackingMap_get_1_STest {

    @Test
    public void testGet() {
        // Create a fresh TrackingMap and populate it with a few entries.
        Map<String, Integer> map = new TrackingMap<String, Integer>();
        map.put("one", 1);
        map.put("two", 2);

        // Verify that a present key returns the correct value.
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // Verify that a missing key returns null and does not change the map size.
        int sizeBefore = map.size();
        assertNull(map.get("three"));
        assertEquals(sizeBefore, map.size());

        // Verify that a null key is handled correctly (should return null if not present).
        assertNull(map.get(null));

        // Adding a null key/value pair and then retrieving it.
        map.put(null, 99);
        assertEquals(Integer.valueOf(99), map.get(null));
    }
}

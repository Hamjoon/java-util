package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_get_1_STest {

    @Test
    public void testGet() {
        // Create a TrackingMap and populate it with a few entries.
        // TrackingMap does not have a no‑arg constructor, so we wrap an empty HashMap.
        TrackingMap<String, String> map = new TrackingMap<>(new HashMap<>());

        map.put("first", "one");
        map.put("second", "two");
        map.put("third", "three");

        // Capture the size before any get operations
        int sizeBefore = map.size();

        // Verify that get returns the correct values for existing keys
        assertEquals("one", map.get("first"));
        assertEquals("two", map.get("second"));
        assertEquals("three", map.get("third"));

        // Verify that get returns null for a key that is not present
        assertNull(map.get("nonexistent"));

        // Ensure that calling get does not modify the map's size or contents
        assertEquals(sizeBefore, map.size());
        assertEquals("one", map.get("first"));   // repeat to confirm idempotence
        assertEquals(sizeBefore, map.size());
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_remove_5_SUTest {

    @Test
    public void testRemove() {
        // Create a TrackingMap and populate it with some entries.
        // TrackingMap does not provide a no‑arg constructor, so we wrap a regular HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify initial size and contents
        assertEquals(3, map.size());
        assertTrue(map.containsKey("two"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // Remove an existing key and verify the returned value
        Integer removed = map.remove("two");
        assertEquals(Integer.valueOf(2), removed);

        // After removal the key should no longer be present
        assertFalse(map.containsKey("two"));
        assertNull(map.get("two"));
        assertEquals(2, map.size());

        // Removing a key that does not exist should return null and not affect the map
        Integer notPresent = map.remove("non-existent");
        assertNull(notPresent);
        assertEquals(2, map.size());

        // Ensure the remaining entries are still intact
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsKey("three"));
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(3), map.get("three"));
    }
}

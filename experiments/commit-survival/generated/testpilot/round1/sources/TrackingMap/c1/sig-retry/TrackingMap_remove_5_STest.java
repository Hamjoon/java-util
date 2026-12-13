package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_remove_5_STest {

    @Test
    public void testRemove() {
        // Create a TrackingMap and populate it with some entries
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify initial size
        assertEquals(3, map.size());

        // Remove an existing key and verify the returned value
        Integer removedValue = map.remove("two");
        assertEquals(Integer.valueOf(2), removedValue);

        // After removal, size should decrease and the key should no longer be present
        assertEquals(2, map.size());
        assertFalse(map.containsKey("two"));
        assertNull(map.get("two"));

        // Removing a non‑existent key should return null and leave the map unchanged
        Integer nonExistentRemoval = map.remove("nonexistent");
        assertNull(nonExistentRemoval);
        assertEquals(2, map.size()); // size unchanged
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsKey("three"));
    }
}

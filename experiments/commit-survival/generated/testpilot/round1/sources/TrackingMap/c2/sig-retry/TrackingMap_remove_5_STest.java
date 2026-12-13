package com.cedarsoftware.util;

import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class TrackingMap_remove_5_STest {

    @Test
    public void testRemove() {
        // Arrange: create a TrackingMap and populate it
        // TrackingMap in this library is not generic, so we use the raw type.
        TrackingMap map = new TrackingMap();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Pre‑condition: no removals have been recorded yet
        Map removedBefore = map.getRemoved();
        assertTrue("Removed map should be empty before any removal", removedBefore.isEmpty());

        // Act: remove an existing key
        Integer removedValue = (Integer) map.remove("b");

        // Assert: remove returns the previous value
        assertEquals("remove should return the previous value associated with the key",
                Integer.valueOf(2), removedValue);
        // Assert: key is no longer present in the map
        assertFalse("Map should no longer contain the removed key", map.containsKey("b"));
        // Assert: size reflects the removal
        assertEquals("Map size should be decremented after removal", 2, map.size());

        // Assert: tracking information records the removal
        Map removedAfter = map.getRemoved();
        assertTrue("TrackingMap should record the removed key", removedAfter.containsKey("b"));
        assertEquals("TrackingMap should store the original value for the removed key",
                Integer.valueOf(2), removedAfter.get("b"));

        // Act: attempt to remove a non‑existent key
        Integer missing = (Integer) map.remove("z");

        // Assert: remove returns null for missing key
        assertNull("remove should return null when the key is not present", missing);
        // Assert: tracking does not record a removal for a missing key
        assertFalse("TrackingMap should not record a removal for a non‑existent key",
                removedAfter.containsKey("z"));
        // Assert: map size remains unchanged
        assertEquals("Map size should remain unchanged when removing a missing key", 2, map.size());
    }
}

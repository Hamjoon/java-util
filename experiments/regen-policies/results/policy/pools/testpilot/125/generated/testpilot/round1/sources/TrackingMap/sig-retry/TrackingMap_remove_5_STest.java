package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_remove_5_STest {

    @Test
    public void testRemove() {
        // Arrange: create a TrackingMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Act: remove an existing key
        Integer removedValue = map.remove("two");

        // Assert: the correct value is returned and the map is updated
        assertEquals(Integer.valueOf(2), removedValue);
        assertFalse("Key \"two\" should no longer be present", map.containsKey("two"));
        assertEquals("Map size should decrease after removal", 2, map.size());

        // Act: attempt to remove a non‑existent key
        Integer missingValue = map.remove("four");

        // Assert: null is returned and the map remains unchanged
        assertNull("Removing a missing key should return null", missingValue);
        assertEquals("Map size should remain unchanged when removing a missing key", 2, map.size());
    }
}

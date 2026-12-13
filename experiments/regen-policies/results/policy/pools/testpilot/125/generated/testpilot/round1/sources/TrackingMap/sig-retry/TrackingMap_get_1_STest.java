package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;

public class TrackingMap_get_1_STest {

    @Test
    public void testGet() {
        // Arrange: create a TrackingMap and populate it with known entries
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Act & Assert: existing key returns the correct value
        Integer value = map.get("two");
        assertEquals("The value for key \"two\" should be 2", Integer.valueOf(2), value);

        // Act & Assert: non‑existing key returns null
        assertNull("The value for a missing key should be null", map.get("four"));

        // Verify that the map's size and contents are unchanged after the gets
        assertEquals("Map size should remain 3 after get operations", 3, map.size());
        assertTrue("Map should still contain key \"one\"", map.containsKey("one"));
        assertTrue("Map should still contain key \"three\"", map.containsKey("three"));
        assertFalse("Map should not contain key \"four\"", map.containsKey("four"));
    }
}

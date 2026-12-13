package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests the {@link TrackingMap#clear()} method.
 */
public class TrackingMap_clear_11_SBUTest {

    @Test
    public void testClear() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a TrackingMap with a backing HashMap and populate it.
        // --------------------------------------------------------------------
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);

        tm.put("one", 1);
        tm.put("two", 2);
        tm.put("three", 3);

        // Access a couple of keys so that the internal read‑keys collection is populated.
        assertEquals(Integer.valueOf(1), tm.get("one"));
        assertEquals(Integer.valueOf(2), tm.get("two"));

        // Verify that the map contains the expected entries before clear().
        assertEquals(3, tm.size());
        assertTrue(tm.containsKey("three"));
        assertFalse(tm.isEmpty());

        // --------------------------------------------------------------------
        // Act – invoke clear().
        // --------------------------------------------------------------------
        tm.clear();

        // --------------------------------------------------------------------
        // Assert – the public API reflects an empty map.
        // --------------------------------------------------------------------
        assertTrue("Map should be empty after clear()", tm.isEmpty());
        assertEquals("Size should be zero after clear()", 0, tm.size());
        assertNull("Getting any key should return null after clear()", tm.get("one"));
        assertFalse("containsKey should be false after clear()", tm.containsKey("two"));

        // --------------------------------------------------------------------
        // Assert – the internal state (readKeys and internalMap) is also cleared.
        // --------------------------------------------------------------------
        // readKeys field
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        Object readKeys = readKeysField.get(tm);
        assertNotNull("readKeys collection should not be null", readKeys);
        // The collection should be empty
        assertEquals("readKeys should be empty after clear()", 0,
                ((java.util.Collection<?>) readKeys).size());

        // internalMap field
        Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        Object internalMap = internalMapField.get(tm);
        assertNotNull("internalMap should not be null", internalMap);
        // The backing map should be empty
        assertEquals("internalMap should be empty after clear()", 0,
                ((java.util.Map<?, ?>) internalMap).size());
    }
}

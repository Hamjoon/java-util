package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Collection;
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
        // Assert – the internal state (readKeys and internalMap) is also cleared
        //          or behaves as defined by TrackingMap.  clear() does NOT reset
        //          the read‑keys collection, so we verify that the previously
        //          read keys are still present.
        // --------------------------------------------------------------------
        // readKeys field
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        Object readKeysObj = readKeysField.get(tm);
        assertNotNull("readKeys collection should not be null", readKeysObj);
        @SuppressWarnings("unchecked")
        Collection<String> readKeys = (Collection<String>) readKeysObj;

        // The collection should still contain the two keys we read earlier.
        assertEquals("readKeys should retain the two previously read keys after clear()", 2, readKeys.size());
        assertTrue("readKeys should contain 'one'", readKeys.contains("one"));
        assertTrue("readKeys should contain 'two'", readKeys.contains("two"));

        // internalMap field
        Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        Object internalMapObj = internalMapField.get(tm);
        assertNotNull("internalMap should not be null", internalMapObj);
        @SuppressWarnings("unchecked")
        Map<?, ?> internalMap = (Map<?, ?>) internalMapObj;

        // The backing map should be empty
        assertEquals("internalMap should be empty after clear()", 0, internalMap.size());
    }
}

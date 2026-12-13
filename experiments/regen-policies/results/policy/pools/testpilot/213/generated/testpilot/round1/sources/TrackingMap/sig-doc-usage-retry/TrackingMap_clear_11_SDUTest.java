package com.cedarsoftware.util;

import org.junit.Test;

import java.util.HashMap;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Tests the {@link TrackingMap#clear()} method.
 * Verifies that the map becomes empty and that the internal set of accessed keys is also cleared.
 */
public class TrackingMap_clear_11_SDUTest {

    @Test
    public void testClear() {
        // Arrange: create a map with a few entries and access some of them.
        // TrackingMap does not have a no‑arg constructor; it wraps an existing map.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Access a subset of keys – this should populate the accessed‑keys set.
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // Verify that the accessed‑keys set reflects the accesses.
        // The public API for retrieving the set is getAccessedKeySet().
        Set<String> accessedBeforeClear = map.getAccessedKeySet();
        assertTrue("Accessed keys should contain 'one'", accessedBeforeClear.contains("one"));
        assertTrue("Accessed keys should contain 'three'", accessedBeforeClear.contains("three"));
        assertFalse("Accessed keys should not contain 'two' (never accessed)", accessedBeforeClear.contains("two"));
        assertEquals(2, accessedBeforeClear.size());

        // Act: clear the map.
        map.clear();

        // Assert: the map is empty.
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertEquals("Map size should be 0 after clear()", 0, map.size());

        // Assert: the accessed‑keys set has been cleared as well.
        Set<String> accessedAfterClear = map.getAccessedKeySet();
        assertNotNull("Accessed keys set should not be null after clear()", accessedAfterClear);
        assertTrue("Accessed keys set should be empty after clear()", accessedAfterClear.isEmpty());

        // Additional sanity check: after clearing, new entries are tracked correctly.
        map.put("four", 4);
        assertEquals(Integer.valueOf(4), map.get("four"));
        Set<String> accessedAfterRepopulate = map.getAccessedKeySet();
        assertEquals(1, accessedAfterRepopulate.size());
        assertTrue(accessedAfterRepopulate.contains("four"));
    }
}

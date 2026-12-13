package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests the {@link TrackingMap#clear()} method.
 * Verifies that the map becomes empty and that the internal set of accessed keys is also cleared.
 */
public class TrackingMap_clear_11_SDUTest {

    @Test
    public void testClear() {
        // Arrange: create a map with a few entries and access some of them
        TrackingMap<String, Integer> map = new TrackingMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Access a subset of keys – this should populate the accessed‑keys set
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // Verify that the accessed‑keys set reflects the accesses
        Set<String> accessedBeforeClear = map.getAccessedKeys();
        assertTrue("Accessed keys should contain 'one'", accessedBeforeClear.contains("one"));
        assertTrue("Accessed keys should contain 'three'", accessedBeforeClear.contains("three"));
        assertFalse("Accessed keys should not contain 'two' (never accessed)", accessedBeforeClear.contains("two"));
        assertEquals(2, accessedBeforeClear.size());

        // Act: clear the map
        map.clear();

        // Assert: the map is empty
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertEquals("Map size should be 0 after clear()", 0, map.size());

        // Assert: the accessed‑keys set has been cleared as well
        Set<String> accessedAfterClear = map.getAccessedKeys();
        assertNotNull("Accessed keys set should not be null after clear()", accessedAfterClear);
        assertTrue("Accessed keys set should be empty after clear()", accessedAfterClear.isEmpty());

        // Additional sanity check: after clearing, new entries are tracked correctly
        map.put("four", 4);
        assertEquals(Integer.valueOf(4), map.get("four"));
        Set<String> accessedAfterRepopulate = map.getAccessedKeys();
        assertEquals(1, accessedAfterRepopulate.size());
        assertTrue(accessedAfterRepopulate.contains("four"));
    }
}

package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Set;

/**
 * Tests the {@code clear()} method of {@link TrackingMap}.
 * The test verifies that:
 * <ul>
 *   <li>All entries are removed from the map.</li>
 *   <li>The internal set that records accessed keys is also cleared.</li>
 * </ul>
 */
public class TrackingMap_clear_11_SDTest {

    @Test
    public void testClear() {
        // Arrange: create a TrackingMap with an explicit backing map and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<String, Integer>());
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Access a couple of keys so that the accessed‑keys set is populated
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // Verify pre‑conditions
        assertEquals(3, map.size());
        Set<String> accessedBeforeClear = map.getAccessedKeySet();   // method name in current API
        assertTrue(accessedBeforeClear.contains("one"));
        assertTrue(accessedBeforeClear.contains("two"));
        assertFalse(accessedBeforeClear.contains("three"));

        // Act: clear the map
        map.clear();

        // Assert: the map is empty
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertEquals("Size should be 0 after clear()", 0, map.size());

        // Assert: the accessed‑keys set has been cleared as well
        Set<String> accessedAfterClear = map.getAccessedKeySet();
        assertTrue("Accessed keys set should be empty after clear()", accessedAfterClear.isEmpty());

        // Additional sanity check: after clear we can reuse the map normally
        map.put("four", 4);
        assertEquals(Integer.valueOf(4), map.get("four"));
        assertEquals(1, map.size());
        assertTrue(map.getAccessedKeySet().contains("four"));
    }
}

package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Arrays;
import java.util.Set;

/**
 * Tests the {@code containsKey(Object)} method of {@link TrackingMap}.
 * The test verifies that the method returns the correct boolean result
 * and that the queried key is recorded in the map's read‑key tracking set.
 */
public class TrackingMap_containsKey_3_SBTest {

    @Test
    public void testContainsKey() {
        // Arrange: create a backing map with two entries and wrap it in a TrackingMap
        Map<String, Integer> backing = new HashMap<>();
        backing.put("one", 1);
        backing.put("two", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);

        // Pre‑condition: no keys have been read yet
        Set<String> readKeys = tm.getReadKeySet();          // <-- correct accessor
        assertTrue("Read‑key set should be empty before any operation", readKeys.isEmpty());

        // Act & Assert: existing key
        assertTrue("containsKey should return true for an existing key", tm.containsKey("one"));
        readKeys = tm.getReadKeySet();                      // refresh after the call
        assertTrue("Read‑key set must contain the queried existing key", readKeys.contains("one"));

        // Act & Assert: non‑existing key
        assertFalse("containsKey should return false for a missing key", tm.containsKey("three"));
        readKeys = tm.getReadKeySet();                      // refresh after the call
        assertTrue("Read‑key set must contain the queried missing key as well",
                readKeys.containsAll(Arrays.asList("one", "three")));

        // Verify that the underlying map content is unchanged
        assertEquals("Value associated with 'one' must still be 1", Integer.valueOf(1), tm.get("one"));
        assertEquals("Map size must remain unchanged", 2, tm.size());
    }
}

package com.cedarsoftware.util;

import org.junit.Test;

import java.util.HashMap;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Tests the {@link TrackingMap#remove(Object)} method.
 *
 * The test verifies that:
 * <ul>
 *   <li>The method returns the previous value associated with the key.</li>
 *   <li>The key is removed from the map.</li>
 *   <li>The key is also removed from the internal set of accessed keys.</li>
 *   <li>Removing a non‑existent key returns {@code null} and does not affect the accessed‑key set.</li>
 * </ul>
 */
public class TrackingMap_remove_5_SDUTest {

    @Test
    public void testRemove() {
        // Arrange: create a TrackingMap backed by a regular HashMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        // Access a key so that it appears in the accessed‑key set
        Integer accessedValue = map.get("alpha");
        assertEquals(Integer.valueOf(10), accessedValue);

        // Verify that the accessed‑key set contains the accessed key
        Set<String> accessedKeys = map.getAccessedKeySet();
        assertTrue("Accessed keys should contain 'alpha' after get()", accessedKeys.contains("alpha"));
        assertFalse("Accessed keys should not contain 'beta' before any access", accessedKeys.contains("beta"));

        // Act: remove the accessed key
        Integer removedValue = map.remove("alpha");

        // Assert: remove returns the previous value
        assertEquals("remove should return the previous value associated with the key",
                     Integer.valueOf(10), removedValue);

        // The map no longer contains the key
        assertFalse("Map should no longer contain the removed key", map.containsKey("alpha"));
        assertEquals("Map size should be reduced by one", 2, map.size());

        // The accessed‑key set no longer contains the removed key
        assertFalse("Accessed keys should no longer contain the removed key",
                    map.getAccessedKeySet().contains("alpha"));

        // Act: attempt to remove a key that does not exist
        Integer missingRemoval = map.remove("delta");

        // Assert: removal of a non‑existent key returns null and does not affect the map or accessed set
        assertNull("Removing a non‑existent key should return null", missingRemoval);
        assertEquals("Map size should remain unchanged after removing a missing key", 2, map.size());

        // accessed set should still be empty (no other keys have been accessed)
        assertTrue("Accessed keys set should be empty after removing a missing key",
                   map.getAccessedKeySet().isEmpty());
    }
}

package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Set;

/**
 * Tests the {@code remove(Object)} method of {@link TrackingMap}.
 * Verifies that the method returns the previous value, removes the key
 * from the map, and also removes the key from the set of accessed keys.
 */
public class TrackingMap_remove_5_SDTest {

    @Test
    public void testRemove() {
        // Arrange: create a TrackingMap backed by a regular HashMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("a", 1);
        map.put("b", 2);

        // Act: access one of the keys so it is recorded as "accessed"
        assertEquals(Integer.valueOf(1), map.get("a"));

        // Assert: the accessed‑keys set contains the accessed key only
        Set<String> accessedBefore = map.getAccessed();   // <-- method that returns the set of accessed keys
        assertTrue("Accessed set should contain 'a'", accessedBefore.contains("a"));
        assertFalse("Accessed set should not contain 'b'", accessedBefore.contains("b"));

        // Act: remove the accessed key
        Integer removedValue = map.remove("a");

        // Assert: remove returns the previous value and the key is gone from the map
        assertEquals("remove should return the previous value", Integer.valueOf(1), removedValue);
        assertFalse("Map should no longer contain key 'a' after removal", map.containsKey("a"));

        // Assert: the accessed‑keys set no longer contains the removed key
        Set<String> accessedAfter = map.getAccessed();
        assertFalse("Accessed set should no longer contain 'a' after removal", accessedAfter.contains("a"));

        // Act & Assert: removing a non‑existent key returns null and does not affect accessed set
        assertNull("Removing a non‑existent key should return null", map.remove("nonexistent"));
        assertFalse("Accessed set should not contain a key that was never accessed",
                map.getAccessed().contains("nonexistent"));
    }
}

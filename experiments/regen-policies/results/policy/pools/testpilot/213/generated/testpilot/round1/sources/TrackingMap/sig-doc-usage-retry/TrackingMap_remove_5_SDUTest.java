package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code remove(Object)} method of {@link TrackingMap}.
 */
public class TrackingMap_remove_5_SDUTest {

    /**
     * Helper that obtains the set of accessed keys from a {@link TrackingMap}.
     * The {@code TrackingMap} implementation used in this project does not expose
     * a public {@code getAccessedKeys()} method, so we retrieve it via reflection.
     *
     * @param map the map to inspect
     * @return the (unmodifiable) set of keys that have been accessed
     */
    @SuppressWarnings("unchecked")
    private static Set<String> accessedKeys(TrackingMap<String, Integer> map) {
        try {
            // First try a public method named getAccessedKeys()
            return (Set<String>) map.getClass()
                                    .getMethod("getAccessedKeys")
                                    .invoke(map);
        } catch (NoSuchMethodException ignored) {
            // Fall back to a private field named "accessed"
            try {
                java.lang.reflect.Field field = map.getClass()
                                                   .getDeclaredField("accessed");
                field.setAccessible(true);
                return (Set<String>) field.get(map);
            } catch (Exception e) {
                throw new RuntimeException("Unable to obtain accessed‑keys set", e);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to invoke getAccessedKeys()", e);
        }
    }

    @Test
    public void testRemove() {
        // Create a TrackingMap with an underlying HashMap
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> map = new TrackingMap<>(backing);

        // Populate the map
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        // Access a key so that it is recorded in the accessed‑keys set
        assertEquals(Integer.valueOf(10), map.get("alpha"));
        Set<String> accessedBefore = accessedKeys(map);
        assertTrue("Key 'alpha' should be recorded as accessed", accessedBefore.contains("alpha"));
        assertFalse("Key 'beta' should not be recorded as accessed yet", accessedBefore.contains("beta"));

        // Remove an existing key
        Integer removedValue = map.remove("alpha");
        assertEquals("remove should return the previous value", Integer.valueOf(10), removedValue);
        assertFalse("Map should no longer contain the removed key", map.containsKey("alpha"));
        assertNull("get on a removed key should return null", map.get("alpha"));

        // The accessed‑keys set must also have the key removed
        Set<String> accessedAfter = accessedKeys(map);
        assertFalse("Removed key must be removed from accessed‑keys set", accessedAfter.contains("alpha"));

        // Remove a key that was never accessed
        Integer removedBeta = map.remove("beta");
        assertEquals("remove should return the previous value for 'beta'", Integer.valueOf(20), removedBeta);
        assertFalse("Map should no longer contain 'beta'", map.containsKey("beta"));
        assertFalse("Accessed‑keys set should not contain 'beta' (it was never accessed)",
                accessedKeys(map).contains("beta"));

        // Attempt to remove a non‑existent key
        assertNull("Removing a non‑existent key should return null", map.remove("delta"));
    }
}

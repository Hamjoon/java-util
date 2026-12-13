package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Set;
import java.lang.reflect.Field;

/**
 * Tests the {@code remove(Object)} method of {@link TrackingMap}.
 * The test verifies that:
 * <ul>
 *   <li>The previous value is returned.</li>
 *   <li>The key is removed from the underlying map.</li>
 *   <li>The internal {@code readKeys} set continues to track keys that have been read,
 *       even after they are removed from the map.</li>
 *   <li>Removing a non‑existent key returns {@code null} and does not affect the {@code readKeys} set.</li>
 * </ul>
 */
public class TrackingMap_remove_5_SBDTest {

    @Test
    public void testRemove() throws Exception {
        // Arrange: create a TrackingMap with a backing HashMap and populate it.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        // Access a key so that it is recorded in the internal readKeys set.
        assertEquals(Integer.valueOf(10), map.get("alpha"));

        // Use reflection to obtain the private readKeys field.
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);

        // Verify that the accessed key is indeed recorded.
        assertTrue("readKeys should contain 'alpha' after get()", readKeys.contains("alpha"));
        assertFalse("readKeys should not contain 'beta' before any access", readKeys.contains("beta"));

        // Act: remove the accessed key.
        Integer removedValue = map.remove("alpha");

        // Assert: the correct previous value is returned.
        assertEquals("remove should return the previous value associated with the key",
                     Integer.valueOf(10), removedValue);
        // The key should no longer be present in the map.
        assertFalse("Map should no longer contain the removed key", map.containsKey("alpha"));
        // The key should still be present in the readKeys set (readKeys tracks reads, not removals).
        assertTrue("readKeys should still contain the key that was read before removal", readKeys.contains("alpha"));

        // Act: attempt to remove a key that does not exist.
        Integer missingRemoval = map.remove("delta");

        // Assert: removal of a non‑existent key returns null and does not affect readKeys.
        assertNull("Removing a non‑existent key should return null", missingRemoval);
        // readKeys should remain unchanged (still contains 'alpha' and nothing else).
        assertEquals("readKeys should contain exactly the keys that were read", 
                     Set.of("alpha"), readKeys);

        // Additional sanity check: remove an unaccessed but present key.
        Integer betaRemoved = map.remove("beta");
        assertEquals(Integer.valueOf(20), betaRemoved);
        assertFalse(map.containsKey("beta"));
        // Since "beta" was never accessed, it should not be in readKeys.
        assertFalse("readKeys should not contain 'beta' because it was never read", readKeys.contains("beta"));
        // readKeys should still only contain 'alpha'.
        assertEquals("readKeys should still contain only the previously read key", 
                     Set.of("alpha"), readKeys);
    }
}

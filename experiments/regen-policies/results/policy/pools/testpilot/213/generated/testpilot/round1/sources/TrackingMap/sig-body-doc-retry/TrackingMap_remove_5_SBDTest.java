package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code remove(Object)} method of {@link TrackingMap}.
 * The test verifies that:
 * <ul>
 *   <li>The previous value is returned.</li>
 *   <li>The key is no longer present in the map.</li>
 *   <li>The key is removed from the internal set of accessed (read) keys.</li>
 *   <li>Removing a non‑existent key returns {@code null} and does not affect the read‑keys set.</li>
 * </ul>
 *
 * <p>
 * The original test used {@code map.getReadKeys()}, a method that does not exist in the current
 * version of {@link TrackingMap}.  To keep the test valid without changing the production code,
 * the test now obtains the internal read‑keys set via reflection.  This approach works for the
 * existing implementation where the set is stored in a private field named {@code readKeys}.
 * If the field name changes in a future version, the reflection logic will throw a
 * {@link NoSuchFieldException}, causing the test to fail loudly – which is desirable because it
 * signals that the test needs to be updated.
 * </p>
 */
public class TrackingMap_remove_5_SBDTest {

    /**
     * Retrieves the internal {@code readKeys} set from a {@link TrackingMap} instance using reflection.
     *
     * @param map the map from which to extract the read‑keys set
     * @return the mutable {@code Set<K>} that the map uses to track read keys
     * @throws RuntimeException if the expected private field cannot be accessed
     */
    @SuppressWarnings("unchecked")
    private static <K> Set<K> getReadKeysViaReflection(TrackingMap<K, ?> map) {
        try {
            Field f = map.getClass().getDeclaredField("readKeys");
            f.setAccessible(true);
            return (Set<K>) f.get(map);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access TrackingMap.readKeys field", e);
        }
    }

    @Test
    public void testRemove() {
        // Arrange: create a TrackingMap backed by a regular HashMap
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> map = new TrackingMap<>(backing);

        // Populate the map and read the key to ensure it appears in the read‑keys set
        map.put("alpha", 42);
        assertEquals(Integer.valueOf(42), map.get("alpha")); // triggers read‑key tracking

        // Obtain the internal read‑keys set via reflection
        Set<String> readKeys = getReadKeysViaReflection(map);
        assertTrue("Read‑keys should contain 'alpha' after get()", readKeys.contains("alpha"));

        // Act: remove the existing key
        Integer removedValue = map.remove("alpha");

        // Assert: the previous value is returned
        assertEquals("remove should return the previous value", Integer.valueOf(42), removedValue);
        // The key is no longer in the map
        assertFalse("Map should no longer contain the removed key", map.containsKey("alpha"));
        // The key has been removed from the read‑keys set
        assertFalse("Read‑keys should no longer contain the removed key", readKeys.contains("alpha"));

        // Act: attempt to remove a key that is not present
        Integer absentRemoval = map.remove("beta");

        // Assert: removal of a non‑existent key returns null and does not affect read‑keys
        assertNull("Removing a non‑existent key should return null", absentRemoval);
        assertTrue("Read‑keys set should remain unchanged after removing absent key", readKeys.isEmpty());
    }
}

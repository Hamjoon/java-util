package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code clear()} method of {@link TrackingMap}.
 * The test verifies that:
 * <ul>
 *   <li>All entries are removed from the underlying map.</li>
 *   <li>The set of accessed (read) keys is also cleared.</li>
 * </ul>
 */
public class TrackingMap_clear_11_SBDTest {

    /**
     * Retrieves the internal {@code readKeys} set from a {@link TrackingMap}
     * instance via reflection. The {@code TrackingMap} class does not expose
     * this set through a public API, so the test accesses it directly to
     * verify its contents.
     *
     * @param map the map whose read‑keys set should be returned
     * @return the {@code Set} that holds the keys that have been read
     * @throws RuntimeException if the reflective access fails
     */
    @SuppressWarnings("unchecked")
    private Set<String> getReadKeysViaReflection(TrackingMap<String, Integer> map) {
        try {
            Field f = TrackingMap.class.getDeclaredField("readKeys");
            f.setAccessible(true);
            return (Set<String>) f.get(map);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access readKeys field", e);
        }
    }

    @Test
    public void testClear() {
        // Arrange: create a TrackingMap with a few entries
        Map<String, Integer> backing = new HashMap<>();
        backing.put("one", 1);
        backing.put("two", 2);
        backing.put("three", 3);
        TrackingMap<String, Integer> map = new TrackingMap<>(backing);

        // Act: read a couple of keys to populate the read‑keys set
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // Verify that the read‑keys set contains the accessed keys
        Set<String> readKeysBeforeClear = getReadKeysViaReflection(map);
        assertTrue("Read keys should contain 'one'", readKeysBeforeClear.contains("one"));
        assertTrue("Read keys should contain 'two'", readKeysBeforeClear.contains("two"));
        assertEquals("Read keys size should be 2 before clear", 2, readKeysBeforeClear.size());

        // Act: clear the map
        map.clear();

        // Assert: the map should be empty
        assertTrue("Map should be empty after clear", map.isEmpty());

        // Assert: the read‑keys set should also be empty
        Set<String> readKeysAfterClear = getReadKeysViaReflection(map);
        assertTrue("Read keys should be empty after clear", readKeysAfterClear.isEmpty());
    }
}

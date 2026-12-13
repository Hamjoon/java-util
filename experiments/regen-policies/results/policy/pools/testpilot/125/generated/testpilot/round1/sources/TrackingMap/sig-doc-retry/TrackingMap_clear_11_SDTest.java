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
 *   <li>The internal set of accessed keys is also cleared.</li>
 *   <li>The map behaves normally after being cleared.</li>
 * </ul>
 */
public class TrackingMap_clear_11_SDTest {

    @Test
    public void testClear() {
        // Arrange: create a TrackingMap and populate it.
        // TrackingMap does not have a no‑arg generic constructor; it expects a backing map.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Access a subset of keys.
        assertEquals(Integer.valueOf(1), map.get("alpha"));
        assertEquals(Integer.valueOf(3), map.get("gamma"));

        // Verify that the accessed‑keys set reflects the accesses.
        // The public API for the accessed‑key collection is getAccessedKeySet().
        Set<String> accessedBeforeClear = map.getAccessedKeySet();
        assertTrue("Accessed keys should contain 'alpha'", accessedBeforeClear.contains("alpha"));
        assertTrue("Accessed keys should contain 'gamma'", accessedBeforeClear.contains("gamma"));
        assertFalse("Accessed keys should not contain 'beta'", accessedBeforeClear.contains("beta"));
        assertEquals(2, accessedBeforeClear.size());

        // Act: clear the map.
        map.clear();

        // Assert: the map is empty.
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertEquals("Size should be 0 after clear()", 0, map.size());

        // Assert: the accessed‑keys set has been cleared.
        Set<String> accessedAfterClear = map.getAccessedKeySet();
        assertNotNull("Accessed keys set should not be null after clear()", accessedAfterClear);
        assertTrue("Accessed keys set should be empty after clear()", accessedAfterClear.isEmpty());

        // Additional sanity check: map works normally after being cleared.
        map.put("delta", 4);
        assertEquals(Integer.valueOf(4), map.get("delta"));
        assertEquals(1, map.size());
        assertTrue("Newly accessed key should be recorded",
                map.getAccessedKeySet().contains("delta"));
    }
}

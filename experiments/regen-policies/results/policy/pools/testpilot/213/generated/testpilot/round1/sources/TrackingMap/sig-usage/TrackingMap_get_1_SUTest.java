package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code get(Object)} method of {@link TrackingMap}.
 * The test verifies that:
 * <ul>
 *   <li>The correct value is returned for an existing key.</li>
 *   <li>Calling {@code get} on a missing key returns {@code null}.</li>
 *   <li>Accessing a key via {@code get} marks the entry as used, so it is retained after {@code expungeUnused()}.</li>
 *   <li>Entries that were never accessed are removed by {@code expungeUnused()}.</li>
 * </ul>
 */
public class TrackingMap_get_1_SUTest {

    @Test
    public void testGet() {
        // Arrange: create a backing map with two entries.
        Map<String, String> backing = new HashMap<>();
        backing.put("a", "alpha");
        backing.put("b", "beta");

        // Wrap the backing map with TrackingMap.
        TrackingMap<String, String> tracker = new TrackingMap<>(backing);

        // Act & Assert: get a non‑existent key returns null.
        assertNull("Getting a missing key should return null", tracker.get("c"));

        // Act: retrieve an existing entry.
        String value = tracker.get("a");

        // Assert: the correct value is returned.
        assertEquals("alpha", value);

        // At this point only key "a" has been accessed.
        // Expunge entries that were never accessed.
        tracker.expungeUnused();

        // Assert: the accessed entry remains.
        assertTrue("Accessed key 'a' should remain after expungeUnused()", tracker.containsKey("a"));
        assertEquals("alpha", tracker.get("a")); // still returns the value

        // Assert: the never‑accessed entry has been removed.
        assertFalse("Never accessed key 'b' should be removed after expungeUnused()", tracker.containsKey("b"));
        assertNull("Getting removed key 'b' should now return null", tracker.get("b"));
    }
}

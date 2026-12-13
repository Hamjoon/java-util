package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link TrackingMap#get(Object)} method.
 *
 * The test verifies that:
 * <ul>
 *   <li>The correct value is returned for an existing key.</li>
 *   <li>{@code null} is returned for a missing key.</li>
 *   <li>The accessed key is recorded so that {@link TrackingMap#expungeUnused()}
 *       retains it while removing keys that were never accessed.</li>
 * </ul>
 */
public class TrackingMap_get_1_SDUTest {

    @Test
    public void testGet() {
        // Arrange: create a backing map with three entries.
        Map<String, String> backing = new HashMap<>();
        backing.put("a", "alpha");
        backing.put("b", "beta");
        backing.put("c", "gamma");

        // Wrap the backing map with TrackingMap.
        TrackingMap<String, String> tracker = new TrackingMap<>(backing);

        // Act: retrieve an existing key and a non‑existent key.
        String valueA = tracker.get("a");
        String missing = tracker.get("missing");

        // Assert: the returned values are as expected.
        assertEquals("alpha", valueA);
        assertNull(missing);

        // At this point only key "a" has been accessed.
        // Expunge unused entries – keys "b" and "c" should be removed.
        tracker.expungeUnused();

        // Verify that the accessed key remains.
        assertTrue("Key 'a' should still be present after expungeUnused()", tracker.containsKey("a"));
        assertEquals("alpha", tracker.get("a")); // still returns the correct value

        // Verify that the never‑accessed keys have been removed.
        assertFalse("Key 'b' should have been removed by expungeUnused()", tracker.containsKey("b"));
        assertFalse("Key 'c' should have been removed by expungeUnused()", tracker.containsKey("c"));
    }
}

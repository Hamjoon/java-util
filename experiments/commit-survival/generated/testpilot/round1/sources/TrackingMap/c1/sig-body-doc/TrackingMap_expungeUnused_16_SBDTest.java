package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link TrackingMap#expungeUnused()} method.
 * The method should remove any entries that have not been accessed via {@code get}
 * or {@code containsKey} since the map was created or since the last call to
 * {@code expungeUnused()}.
 */
public class TrackingMap_expungeUnused_16_SBDTest {

    @Test
    public void testExpungeUnused() {
        // Arrange: create a TrackingMap backed by a regular HashMap and populate it.
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backing);
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);
        trackingMap.put("c", 3);

        // Act: access some of the entries.
        // Access "a" via get()
        assertEquals(Integer.valueOf(1), trackingMap.get("a"));
        // Access "b" via containsKey()
        assertTrue(trackingMap.containsKey("b"));
        // Do NOT access "c"

        // Call expungeUnused() – it should remove the entry for "c" only.
        trackingMap.expungeUnused();

        // Assert: only the accessed keys remain.
        assertEquals("Map should contain exactly 2 entries after expungeUnused", 2, trackingMap.size());
        assertTrue("Key 'a' should still be present", trackingMap.containsKey("a"));
        assertTrue("Key 'b' should still be present", trackingMap.containsKey("b"));
        assertFalse("Key 'c' should have been removed", trackingMap.containsKey("c"));
        assertNull("Value for removed key 'c' should be null", trackingMap.get("c"));
    }
}

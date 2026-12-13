package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code expungeUnused()} method of {@link TrackingMap}.
 * The method should remove any entries that have not been accessed via {@code get()}
 * or {@code containsKey()} since the map was created or since the last call to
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
        // "a" is accessed via get()
        assertEquals(Integer.valueOf(1), trackingMap.get("a"));
        // "b" is accessed via containsKey()
        assertTrue(trackingMap.containsKey("b"));
        // "c" is *not* accessed.

        // Now expunge the unused entries.
        trackingMap.expungeUnused();

        // Assert: only the accessed keys remain.
        assertTrue("Key 'a' should remain after expungeUnused", trackingMap.containsKey("a"));
        assertTrue("Key 'b' should remain after expungeUnused", trackingMap.containsKey("b"));
        assertFalse("Key 'c' should have been removed by expungeUnused", trackingMap.containsKey("c"));

        // Also verify the map size reflects the removal.
        assertEquals("Map should contain exactly 2 entries after expungeUnused", 2, trackingMap.size());

        // Verify the values are still correct for the remaining keys.
        assertEquals(Integer.valueOf(1), trackingMap.get("a"));
        assertEquals(Integer.valueOf(2), trackingMap.get("b"));
    }
}
